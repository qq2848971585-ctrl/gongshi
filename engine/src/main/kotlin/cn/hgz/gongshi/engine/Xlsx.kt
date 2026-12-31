package cn.hgz.gongshi.engine

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import java.util.zip.CRC32
import java.util.zip.ZipInputStream

// ---------------------------------------------------------------------------
// XLSX reader: port of 5.25 XLSXRead (unzip + sharedStrings + workbook/sheets)
// ---------------------------------------------------------------------------

data class XlsxExtract(
    val days: LinkedHashMap<String, DayRecord> = LinkedHashMap(),
    val payouts: MutableList<Payout> = mutableListOf(),
    var profileName: String? = null,
    var profileYear: Int? = null,
    val rates: MutableList<Rate> = mutableListOf(),
    val notes: LinkedHashMap<String, String> = LinkedHashMap(),
    val found: MutableList<String> = mutableListOf(),
)

class XlsxSheet internal constructor(
    internal val cells: Map<Long, String>,
    val maxRow: Int,
    val maxCol: Int,
) {
    fun get(r: Int, c: Int): String = cells[(r.toLong() shl 32) or (c.toLong() and 0xffffffffL)] ?: ""
    internal fun key(r: Int, c: Int): Long = (r.toLong() shl 32) or (c.toLong() and 0xffffffffL)
}

data class XlsxWorkbook(
    val names: List<String>,
    val sheets: LinkedHashMap<String, XlsxSheet?>,
)

object XlsxReader {
    private val SI_RE = Regex("""<si>([\s\S]*?)</si>""")
    private val T_RE = Regex("""<t[^>]*>([\s\S]*?)</t>""")
    private val REL_RE = Regex("""<Relationship[^>]*Id="([^"]+)"[^>]*Target="([^"]+)"""")
    private val SHEET_RE = Regex("""<sheet[^>]*name="([^"]+)"[^>]*r:id="([^"]+)"""")
    private val CELL_RE = Regex("""<c r="([A-Z]+)(\d+)"([^>]*?)(?:/>|>([\s\S]*?)</c>)""")
    private val TYPE_RE = Regex("""t="([^"]+)"""")
    private val V_RE = Regex("""<v>([\s\S]*?)</v>""")
    private val INLINE_T_RE = Regex("""<t[^>]*>([\s\S]*?)</t>""")
    private val NUM_RE = Regex("""^\d+(\.\d+)?$""")
    private val DATE_Y_RE = Regex("""^(\d{4})[-/年.](\d{1,2})[-/月.](\d{1,2})""")
    private val DATE_MD_RE = Regex("""^(\d{1,2})[-/月.](\d{1,2})""")

    private fun unesc(s: String): String =
        s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace(Regex("""&#(\d+);""")) { m ->
                val code = m.groupValues[1].toIntOrNull() ?: return@replace m.value
                if (code in 0..0xFFFF) code.toChar().toString() else m.value
            }
            .replace("&amp;", "&")

    private fun pad2(n: Int): String = if (n < 10) "0$n" else n.toString()

    fun jsParseFloat(s: String?): Double? {
        if (s == null) return null
        val m = Regex("""^\s*([+-]?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?)""").find(s) ?: return null
        return m.groupValues[1].toDoubleOrNull()
    }

    fun jsParseInt(s: String?): Int? {
        if (s == null) return null
        val m = Regex("""^\s*([+-]?\d+)""").find(s) ?: return null
        val t = m.groupValues[1]
        return t.toIntOrNull() ?: t.toDoubleOrNull()?.let {
            if (it.isFinite()) it.toInt() else null
        }
    }

    private fun unzip(bytes: ByteArray): LinkedHashMap<String, ByteArray> {
        val files = LinkedHashMap<String, ByteArray>()
        try {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                val buf = ByteArray(16384)
                while (true) {
                    val e = zis.nextEntry ?: break
                    if (!e.isDirectory) {
                        val out = ByteArrayOutputStream()
                        while (true) {
                            val n = zis.read(buf)
                            if (n <= 0) break
                            out.write(buf, 0, n)
                        }
                        files[e.name] = out.toByteArray()
                    }
                }
            }
        } catch (e: Exception) {
            throw IllegalArgumentException("不是有效的 zip", e)
        }
        return files
    }

    private fun decode(b: ByteArray?): String? = b?.toString(StandardCharsets.UTF_8)

    private fun sharedStrings(files: Map<String, ByteArray>): List<String> {
        val xml = decode(files["xl/sharedStrings.xml"]) ?: return emptyList()
        val out = ArrayList<String>()
        for (m in SI_RE.findAll(xml)) {
            val sb = StringBuilder()
            for (t in T_RE.findAll(m.groupValues[1])) sb.append(t.groupValues[1])
            out.add(unesc(sb.toString()))
        }
        return out
    }

    private fun sheetNames(files: Map<String, ByteArray>): List<Pair<String, String>> {
        val wb = decode(files["xl/workbook.xml"])
        val rel = decode(files["xl/_rels/workbook.xml.rels"])
        if (wb == null || rel == null) return emptyList()
        val rmap = HashMap<String, String>()
        for (m in REL_RE.findAll(rel)) {
            val target = m.groupValues[2].replace(Regex("""^/?xl/"""), "")
            rmap[m.groupValues[1]] = target
        }
        val out = ArrayList<Pair<String, String>>()
        for (m in SHEET_RE.findAll(wb)) {
            val name = unesc(m.groupValues[1])
            val target = rmap[m.groupValues[2]] ?: ""
            val path = if (target.startsWith("xl/")) target else "xl/$target"
            out.add(name to path)
        }
        return out
    }

    private fun colIndex(letters: String): Int {
        var n = 0
        for (ch in letters) n = n * 26 + (ch.code - 64)
        return n
    }

    private fun readSheet(files: Map<String, ByteArray>, path: String, sst: List<String>): XlsxSheet? {
        val xml = decode(files[path]) ?: return null
        val cells = HashMap<Long, String>()
        var maxRow = 0
        var maxCol = 0
        for (m in CELL_RE.findAll(xml)) {
            val col = colIndex(m.groupValues[1])
            val row = m.groupValues[2].toIntOrNull() ?: continue
            val attrs = m.groupValues[3]
            val body = m.groupValues[4]
            val t = TYPE_RE.find(attrs)?.groupValues?.get(1)
            val v = V_RE.find(body)?.groupValues?.get(1)
            var value = ""
            if (t == "s") {
                val idx = v?.toIntOrNull()
                value = if (idx != null && idx >= 0 && idx < sst.size) sst[idx] else ""
            } else if (t == "inlineStr") {
                val im = INLINE_T_RE.find(body)
                value = if (im != null) unesc(im.groupValues[1]) else ""
            } else if (v != null) value = v
            if (value.isEmpty()) continue
            val key = (row.toLong() shl 32) or (col.toLong() and 0xffffffffL)
            cells[key] = value
            if (row > maxRow) maxRow = row
            if (col > maxCol) maxCol = col
        }
        return XlsxSheet(cells, maxRow, maxCol)
    }

    fun parseWorkbook(bytes: ByteArray): XlsxWorkbook {
        val files = unzip(bytes)
        val sst = sharedStrings(files)
        val names = sheetNames(files)
        val byName = LinkedHashMap<String, XlsxSheet?>()
        for ((name, path) in names) byName[name] = readSheet(files, path, sst)
        return XlsxWorkbook(names.map { it.first }, byName)
    }

    fun serialToDate(raw: String): String {
        val v = jsParseFloat(raw) ?: return ""
        if (!v.isFinite() || v <= 0) return ""
        val ms = jsRound((v - 25569.0) * 86400000.0)
        return try {
            val d = Instant.ofEpochMilli(ms.toLong()).atZone(ZoneOffset.UTC).toLocalDate()
            "${d.year}-${pad2(d.monthValue)}-${pad2(d.dayOfMonth)}"
        } catch (e: Exception) {
            ""
        }
    }

    fun normalizeDate(raw: String?): String {
        if (raw.isNullOrEmpty()) return ""
        val s = raw.trim()
        DATE_Y_RE.find(s)?.let { m ->
            val y = m.groupValues[1]
            val mo = m.groupValues[2].toIntOrNull() ?: return ""
            val d = m.groupValues[3].toIntOrNull() ?: return ""
            return "$y-${pad2(mo)}-${pad2(d)}"
        }
        DATE_MD_RE.find(s)?.let { m ->
            val mo = m.groupValues[1].toIntOrNull() ?: return ""
            val d = m.groupValues[2].toIntOrNull() ?: return ""
            return "${LocalDate.now().year}-${pad2(mo)}-${pad2(d)}"
        }
        return ""
    }

    private fun tryGrid(ws: XlsxSheet, out: XlsxExtract): Boolean {
        if (ws.maxRow < 4) return false
        var hits = 0
        for (m in 1..12) for (d in 1..31) {
            val v = jsParseFloat(ws.get(2 + d, 8 + m))
            if (v != null && v.isFinite() && v > 0 && v <= 24) hits++
        }
        if (hits < 5) return false
        val y = LocalDate.now().year
        for (m in 1..12) for (d in 1..31) {
            val h = jsParseFloat(ws.get(2 + d, 8 + m))
            if (h == null || !h.isFinite() || h <= 0) continue
            out.days["$y-${pad2(m)}-${pad2(d)}"] = DayRecord(hours = minOf(24.0, h), note = "")
        }
        return true
    }

    fun extract(wb: XlsxWorkbook): XlsxExtract {
        val out = XlsxExtract()
        val ws = wb.sheets["工时记录"]
        if (ws == null) {
            for ((name, sheet) in wb.sheets) {
                if (sheet != null && tryGrid(sheet, out)) {
                    out.found.add(name)
                    break
                }
            }
            return out
        }
        out.found.add("工时记录")

        val name = ws.get(2, 3)
        var year = jsParseInt(ws.get(2, 7))
        if (year == null || year !in 1900..2200) {
            val title = ws.get(1, 1)
            year = Regex("""(19\d{2}|20\d{2}|21\d{2})\s*年""").find(title)?.groupValues?.get(1)?.toIntOrNull()
        }
        if (name.isNotEmpty()) out.profileName = name.trim()
        if (year != null && year > 1900 && year < 2200) out.profileYear = year

        val base = jsParseFloat(ws.get(4, 3)) ?: 0.0
        val next = jsParseFloat(ws.get(5, 3)) ?: 0.0
        val switchRaw = ws.get(4, 6)
        val switchDate = if (NUM_RE.matches(switchRaw)) serialToDate(switchRaw) else normalizeDate(switchRaw)
        val yearForRate = if (year != null && year != 0) year else 2026
        if (base > 0) out.rates.add(Rate("$yearForRate-01-01", base))
        if (next > 0 && switchDate.isNotEmpty()) out.rates.add(Rate(switchDate, next))

        val Y = out.profileYear ?: year?.takeIf { it != 0 } ?: LocalDate.now().year
        for (m in 1..12) for (d in 1..31) {
            val cell = ws.get(2 + d, 8 + m)
            val h = jsParseFloat(cell)
            if (h == null || !h.isFinite() || h <= 0) continue
            val key = "$Y-${pad2(m)}-${pad2(d)}"
            out.days[key] = DayRecord(hours = minOf(24.0, jsRound(h * 100.0) / 100.0), note = "")
        }

        val wn = wb.sheets["每日备注"]
        if (wn != null) {
            val y0 = LocalDate.of(Y, 1, 1)
            for (r in 5..400) {
                val note = wn.get(r, 8).trim()
                if (note.isEmpty()) continue
                val dt = y0.plusDays((r - 5).toLong())
                val k = "${dt.year}-${pad2(dt.monthValue)}-${pad2(dt.dayOfMonth)}"
                val day = out.days[k]
                if (day != null) day.note = note else out.notes[k] = note
            }
        }

        val wp = wb.sheets["发薪记录"]
        if (wp != null) {
            for (q in 5..200) {
                val amt = jsParseFloat(wp.get(q, 4))
                if (amt == null || !amt.isFinite() || amt <= 0) continue
                val raw = wp.get(q, 3)
                val dd = if (NUM_RE.matches(raw)) serialToDate(raw) else normalizeDate(raw)
                if (dd.isEmpty()) continue
                out.payouts.add(Payout(date = dd, amount = jsRound(amt * 100.0) / 100.0))
            }
        }
        return out
    }
}

// ---------------------------------------------------------------------------
// XLSX writer: port of 5.25 XLSXWriter (store-only zip + inline strings)
// ---------------------------------------------------------------------------

data class XlsxCell(val v: Any?, val s: Int = 0)

class XlsxSheetSpec(
    val name: String,
    val cols: List<Double> = emptyList(),
    val rows: List<List<XlsxCell?>>,
    val merges: List<String> = emptyList(),
    val rowH: Map<Int, Double> = emptyMap(),
)

object XlsxWriter {
    private const val STYLES = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
        "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +
        "<numFmts count=\"4\">" +
        "<numFmt numFmtId=\"164\" formatCode=\"0.0\"/>" +
        "<numFmt numFmtId=\"165\" formatCode=\"&quot;¥&quot;#,##0.00\"/>" +
        "<numFmt numFmtId=\"166\" formatCode=\"yyyy-mm-dd\"/>" +
        "<numFmt numFmtId=\"167\" formatCode=\"0.00\"/>" +
        "</numFmts>" +
        "<fonts count=\"4\">" +
        "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>" +
        "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>" +
        "<font><b/><sz val=\"15\"/><name val=\"Calibri\"/></font>" +
        "<font><b/><sz val=\"11\"/><color rgb=\"FFC2410C\"/><name val=\"Calibri\"/></font>" +
        "</fonts>" +
        "<fills count=\"4\">" +
        "<fill><patternFill patternType=\"none\"/></fill>" +
        "<fill><patternFill patternType=\"gray125\"/></fill>" +
        "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFFFF1E6\"/><bgColor indexed=\"64\"/></patternFill></fill>" +
        "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFF7F1EA\"/><bgColor indexed=\"64\"/></patternFill></fill>" +
        "</fills>" +
        "<borders count=\"2\">" +
        "<border><left/><right/><top/><bottom/><diagonal/></border>" +
        "<border><left style=\"thin\"><color rgb=\"FFD5CBBF\"/></left><right style=\"thin\"><color rgb=\"FFD5CBBF\"/></right>" +
        "<top style=\"thin\"><color rgb=\"FFD5CBBF\"/></top><bottom style=\"thin\"><color rgb=\"FFD5CBBF\"/></bottom><diagonal/></border>" +
        "</borders>" +
        "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>" +
        "<cellXfs count=\"9\">" +
        "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>" +
        "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"><alignment vertical=\"center\"/></xf>" +
        "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>" +
        "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"><alignment horizontal=\"center\"/></xf>" +
        "<xf numFmtId=\"165\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\"><alignment horizontal=\"right\"/></xf>" +
        "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"><alignment horizontal=\"center\"/></xf>" +
        "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"><alignment horizontal=\"center\"/></xf>" +
        "<xf numFmtId=\"165\" fontId=\"1\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>" +
        "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"><alignment horizontal=\"left\"/></xf>" +
        "</cellXfs>" +
        "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>" +
        "</styleSheet>"

    private fun esc(s: String): String =
        s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun colName(n0: Int): String {
        var n = n0
        val sb = StringBuilder()
        while (n > 0) {
            val r = (n - 1) % 26
            sb.insert(0, ('A'.code + r).toChar())
            n = (n - 1) / 26
        }
        return sb.toString()
    }

    private fun sheetXml(sh: XlsxSheetSpec): String {
        val out = StringBuilder()
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        out.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        if (sh.cols.isNotEmpty()) {
            out.append("<cols>")
            sh.cols.forEachIndexed { i, w ->
                out.append("<col min=\"").append(i + 1).append("\" max=\"").append(i + 1)
                    .append("\" width=\"").append(formatJsNumber(w)).append("\" customWidth=\"1\"/>")
            }
            out.append("</cols>")
        }
        out.append("<sheetData>")
        sh.rows.forEachIndexed { ri, row ->
            val r = ri + 1
            val h = sh.rowH[ri]
            out.append("<row r=\"").append(r).append('"')
            if (h != null && h != 0.0) out.append(" ht=\"").append(formatJsNumber(h)).append("\" customHeight=\"1\"")
            out.append('>')
            row.forEachIndexed { ci, cell ->
                if (cell == null) return@forEachIndexed
                val v = cell.v ?: return@forEachIndexed
                val ref = colName(ci + 1) + r
                val s = cell.s
                if (v is Number) {
                    val d = v.toDouble()
                    if (!d.isFinite()) return@forEachIndexed
                    out.append("<c r=\"").append(ref).append("\" s=\"").append(s).append("\"><v>")
                        .append(formatJsNumber(d)).append("</v></c>")
                } else {
                    out.append("<c r=\"").append(ref).append("\" s=\"").append(s)
                        .append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                        .append(esc(v.toString())).append("</t></is></c>")
                }
            }
            out.append("</row>")
        }
        out.append("</sheetData>")
        if (sh.merges.isNotEmpty()) {
            out.append("<mergeCells count=\"").append(sh.merges.size).append("\">")
            for (m in sh.merges) out.append("<mergeCell ref=\"").append(m).append("\"/>")
            out.append("</mergeCells>")
        }
        out.append("</worksheet>")
        return out.toString()
    }

    private fun zipStore(files: List<Pair<String, ByteArray>>): ByteArray {
        val cal = Calendar.getInstance()
        val dosTime = (((cal.get(Calendar.HOUR_OF_DAY) shl 11) or (cal.get(Calendar.MINUTE) shl 5) or (cal.get(Calendar.SECOND) / 2)) and 0xFFFF)
        val dosDate = ((((cal.get(Calendar.YEAR) - 1980) shl 9) or ((cal.get(Calendar.MONTH) + 1) shl 5) or cal.get(Calendar.DAY_OF_MONTH)) and 0xFFFF)
        val parts = ArrayList<ByteArray>()
        val central = ArrayList<ByteArray>()
        var offset = 0
        for ((nameStr, data) in files) {
            val name = nameStr.toByteArray(StandardCharsets.UTF_8)
            val crc = CRC32().also { it.update(data) }.value.toInt()
            val lh = ByteBuffer.allocate(30 + name.size).order(ByteOrder.LITTLE_ENDIAN)
            lh.putInt(0x04034b50)
            lh.putShort(20)
            lh.putShort(0)
            lh.putShort(0)
            lh.putShort(dosTime.toShort())
            lh.putShort(dosDate.toShort())
            lh.putInt(crc)
            lh.putInt(data.size)
            lh.putInt(data.size)
            lh.putShort(name.size.toShort())
            lh.putShort(0)
            lh.put(name)
            parts.add(lh.array())
            parts.add(data)

            val ch = ByteBuffer.allocate(46 + name.size).order(ByteOrder.LITTLE_ENDIAN)
            ch.putInt(0x02014b50)
            ch.putShort(20)
            ch.putShort(20)
            ch.putShort(0)
            ch.putShort(0)
            ch.putShort(dosTime.toShort())
            ch.putShort(dosDate.toShort())
            ch.putInt(crc)
            ch.putInt(data.size)
            ch.putInt(data.size)
            ch.putShort(name.size.toShort())
            ch.putShort(0)
            ch.putShort(0)
            ch.putShort(0)
            ch.putShort(0)
            ch.putInt(0)
            ch.putInt(offset)
            ch.put(name)
            central.add(ch.array())
            offset += 30 + name.size + data.size
        }
        val cdSize = central.sumOf { it.size }
        val eocd = ByteBuffer.allocate(22).order(ByteOrder.LITTLE_ENDIAN)
        eocd.putInt(0x06054b50)
        eocd.putShort(0)
        eocd.putShort(0)
        eocd.putShort(files.size.toShort())
        eocd.putShort(files.size.toShort())
        eocd.putInt(cdSize)
        eocd.putInt(offset)
        eocd.putShort(0)
        val out = ByteArrayOutputStream(offset + cdSize + 22)
        for (p in parts) out.write(p)
        for (c in central) out.write(c)
        out.write(eocd.array())
        return out.toByteArray()
    }

    fun build(sheets: List<XlsxSheetSpec>): ByteArray {
        val contentTypes = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
            "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
            "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
            "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
            "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>" +
            sheets.indices.joinToString("") { i ->
                "<Override PartName=\"/xl/worksheets/sheet${i + 1}.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
            } + "</Types>"
        val rels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>" +
            "</Relationships>"
        val workbook = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
            "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>" +
            sheets.mapIndexed { i, s ->
                "<sheet name=\"${esc(s.name)}\" sheetId=\"${i + 1}\" r:id=\"rId${i + 1}\"/>"
            }.joinToString("") + "</sheets></workbook>"
        val wbRels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            sheets.indices.joinToString("") { i ->
                "<Relationship Id=\"rId${i + 1}\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet${i + 1}.xml\"/>"
            } +
            "<Relationship Id=\"rId${sheets.size + 1}\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>" +
            "</Relationships>"
        val files = ArrayList<Pair<String, ByteArray>>()
        files.add("[Content_Types].xml" to contentTypes.toByteArray(StandardCharsets.UTF_8))
        files.add("_rels/.rels" to rels.toByteArray(StandardCharsets.UTF_8))
        files.add("xl/workbook.xml" to workbook.toByteArray(StandardCharsets.UTF_8))
        files.add("xl/_rels/workbook.xml.rels" to wbRels.toByteArray(StandardCharsets.UTF_8))
        files.add("xl/styles.xml" to STYLES.toByteArray(StandardCharsets.UTF_8))
        sheets.forEachIndexed { i, s ->
            files.add("xl/worksheets/sheet${i + 1}.xml" to sheetXml(s).toByteArray(StandardCharsets.UTF_8))
        }
        return zipStore(files)
    }
}
