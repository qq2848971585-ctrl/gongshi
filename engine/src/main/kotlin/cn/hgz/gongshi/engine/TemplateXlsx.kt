package cn.hgz.gongshi.engine

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Fill the original template.xlsx while preserving formulas, styles, charts,
 * drawings and the seven original sheets. Ported 1:1 from the 5.25 native helper.
 */
object TemplateXlsx {
    private val COLS = arrayOf("I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T")
    private val TAGCOLS = arrayOf("I", "J", "K", "L", "M", "N")

    private class Sst(xml0: String?) {
        val added = StringBuilder()
        var next: Int
        val xml: String = xml0 ?: ""

        init {
            next = countSi(xml)
        }

        fun add(s: String): Int {
            val i = next
            next = i + 1
            added.append("<si><t xml:space=\"preserve\">").append(esc(s)).append("</t></si>")
            return i
        }

        fun write(): String {
            if (added.isEmpty()) return xml
            var out = xml.replace("</sst>", added.toString() + "</sst>")
            Regex("<sst([^>]*?)count=\"\\d+\"").find(out)?.let { m ->
                out = replaceRange(out, m.range.first, m.range.last + 1, "<sst${m.groupValues[1]}count=\"$next\"")
            }
            Regex("<sst([^>]*?)uniqueCount=\"\\d+\"").find(out)?.let { m ->
                out = replaceRange(out, m.range.first, m.range.last + 1, "<sst${m.groupValues[1]}uniqueCount=\"$next\"")
            }
            return out
        }

        companion object {
            private fun countSi(s: String): Int {
                var i = 0
                var count = 0
                while (true) {
                    val idx = s.indexOf("<si>", i)
                    if (idx < 0) return count
                    count++
                    i = idx + 4
                }
            }
        }
    }

    private fun esc(s: String): String =
        s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun strOf(v: JsonValue?): String = when (v) {
        null, JsonValue.Null -> ""
        is JsonValue.Str -> v.value
        is JsonValue.Num -> v.raw
        is JsonValue.Bool -> v.value.toString()
        else -> ""
    }

    private fun mStr(o: JsonValue.Obj, key: String, def: String): String {
        val v = o.fields[key]
        return if (v == null || v is JsonValue.Null) def else strOf(v)
    }

    private fun mNum(o: JsonValue.Obj, key: String, def: Double): Double = when (val v = o.fields[key]) {
        is JsonValue.Num -> v.value
        else -> def
    }

    private fun mArr(o: JsonValue.Obj, key: String): List<JsonValue> =
        (o.fields[key] as? JsonValue.Arr)?.items ?: emptyList()

    private fun mObj(o: JsonValue.Obj, key: String): JsonValue.Obj =
        o.fields[key] as? JsonValue.Obj ?: JsonValue.Obj()

    private fun objOf(v: JsonValue?): JsonValue.Obj = v as? JsonValue.Obj ?: JsonValue.Obj()

    private fun bytes(s: String): ByteArray = s.toByteArray(StandardCharsets.UTF_8)
    private fun str(b: ByteArray?): String? = b?.toString(StandardCharsets.UTF_8)

    private fun unzip(data: ByteArray): LinkedHashMap<String, ByteArray> {
        val out = LinkedHashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(data)).use { zis ->
            val buf = ByteArray(16384)
            while (true) {
                val e = zis.nextEntry ?: break
                if (!e.isDirectory) {
                    val baos = ByteArrayOutputStream()
                    while (true) {
                        val n = zis.read(buf)
                        if (n <= 0) break
                        baos.write(buf, 0, n)
                    }
                    out[e.name] = baos.toByteArray()
                }
            }
        }
        return out
    }

    private fun zip(files: LinkedHashMap<String, ByteArray>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.setLevel(9)
            for ((name, data) in files) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(data)
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    fun buildFrom(template: ByteArray, map: JsonValue.Obj): ByteArray {
        val files = unzip(template)
        val s1 = str(files["xl/worksheets/sheet1.xml"])
        val s3 = str(files["xl/worksheets/sheet3.xml"])
        val s4 = str(files["xl/worksheets/sheet4.xml"])
        var workbookXml = str(files["xl/workbook.xml"])
        val sst = Sst(str(files["xl/sharedStrings.xml"]))

        if (s1 != null) files["xl/worksheets/sheet1.xml"] = bytes(patchMainSheet(s1, map, sst))
        if (s4 != null) files["xl/worksheets/sheet4.xml"] = bytes(patchPayroll(s4, mArr(map, "payouts")))
        if (s3 != null) {
            files["xl/worksheets/sheet3.xml"] = bytes(
                patchTags(
                    patchNotes(s3, mObj(map, "notes"), mNum(map, "year", 2026.0).toInt(), sst),
                    mObj(map, "costs"), mArr(map, "tagNames"), mNum(map, "year", 2026.0).toInt(), sst
                )
            )
        }

        val deductions = mArr(map, "deductions")
        if (!(deductions.isEmpty() && s4 == null)) {
            files["xl/worksheets/sheet6.xml"] = bytes(buildDeductionSheet(deductions, sst))
            files["[Content_Types].xml"] = bytes(addContentType(str(files["[Content_Types].xml"])))
            files["xl/_rels/workbook.xml.rels"] = bytes(addRel(str(files["xl/_rels/workbook.xml.rels"])))
            if (workbookXml != null) {
                workbookXml = if (workbookXml.contains("<sheet name=\"使用说明\"")) {
                    workbookXml.replace(
                        "<sheet name=\"使用说明\"",
                        "<sheet name=\"扣款项\" sheetId=\"6\" r:id=\"rIdDed\"/><sheet name=\"使用说明\""
                    )
                } else {
                    workbookXml.replace("</sheets>", "<sheet name=\"扣款项\" sheetId=\"6\" r:id=\"rIdDed\"/></sheets>")
                }
                files["xl/workbook.xml"] = bytes(workbookXml)
            }
        }

        var tagNames = mArr(map, "tagNames")
        if (tagNames.isEmpty()) tagNames = listOf("路费", "吃饭", "住宿", "工地").map { JsonValue.Str(it) }
        val sharedKey = "xl/sharedStrings.xml"
        files["xl/worksheets/sheet7.xml"] = bytes(
            buildTagSheet(mObj(map, "costs"), tagNames, mNum(map, "year", 2026.0).toInt(), sst)
        )
        files["[Content_Types].xml"] = bytes(addContentTypeFor(str(files["[Content_Types].xml"]), "sheet7"))
        files["xl/_rels/workbook.xml.rels"] = bytes(addRelFor(str(files["xl/_rels/workbook.xml.rels"]), "rIdTag", "sheet7"))
        if (workbookXml != null) {
            workbookXml = insertSheetBefore(workbookXml, "使用说明", "<sheet name=\"报销项目\" sheetId=\"7\" r:id=\"rIdTag\"/>")
            files["xl/workbook.xml"] = bytes(workbookXml)
        }

        val jobs = mArr(map, "jobs")
        if (jobs.size > 1) {
            var sheetNo = 8
            var jobIdx = 1
            while (jobIdx < jobs.size) {
                val obj = jobs[jobIdx] as? JsonValue.Obj ?: JsonValue.Obj()
                val sheetName = "sheet$sheetNo"
                files["xl/worksheets/$sheetName.xml"] = bytes(buildJobSheet(obj, mNum(map, "year", 2026.0).toInt(), sst))
                files["[Content_Types].xml"] = bytes(addContentTypeFor(str(files["[Content_Types].xml"]), sheetName))
                files["xl/_rels/workbook.xml.rels"] = bytes(
                    addRelFor(str(files["xl/_rels/workbook.xml.rels"]), "rIdJ$jobIdx", sheetName)
                )
                if (workbookXml != null) {
                    workbookXml = insertSheetAfter(
                        workbookXml, "工时记录",
                        "<sheet name=\"工时记录-${sheetNameSafe(mStr(obj, "name", "单位" + (jobIdx + 1)))}\" sheetId=\"$sheetNo\" r:id=\"rIdJ$jobIdx\"/>"
                    )
                    files["xl/workbook.xml"] = bytes(workbookXml)
                }
                sheetNo++
                jobIdx++
            }
        }

        if (files.containsKey(sharedKey)) files[sharedKey] = bytes(sst.write())

        if (workbookXml != null) {
            var replaced = workbookXml.replace("<calcPr ", "<calcPr fullCalcOnLoad=\"1\" ")
            if (replaced.contains("<calcPr") && !replaced.contains("fullCalcOnLoad")) {
                replaced = replaced.replace("<calcPr", "<calcPr fullCalcOnLoad=\"1\"")
            }
            files["xl/workbook.xml"] = bytes(replaced)
        }
        return zip(files)
    }

    private fun patchMainSheet(str0: String, map: JsonValue.Obj, sst: Sst): String {
        val name = mStr(map, "name", "")
        val year = mNum(map, "year", 2026.0)
        val yearInt = year.toInt()
        val base = mNum(map, "base", 0.0)
        val newRate = mNum(map, "newRate", 0.0)
        val switchDate = mStr(map, "switchDate", "")
        val days = mObj(map, "days")
        var str = str0
        if (name.isNotEmpty()) str = setShared(str, "C2", sst.add(name), "4")
        var out = setNumber(str, "G2", year, "5")
        if (base > 0) out = setNumber(out, "C4", base, "11")
        out = if (newRate > 0) setNumber(out, "C5", newRate, "11") else clearCell(out, "C5", "11")
        out = if (switchDate.length == 10) setNumber(out, "F4", serial(switchDate), "12") else clearCell(out, "F4", "12")
        for (i in 1..12) {
            val col = COLS[i - 1]
            for (d in 1..31) {
                val cell = col + (d + 2)
                val v = mNum(days, String.format(Locale.US, "%04d-%02d-%02d", yearInt, i, d), 0.0)
                out = if (v > 0) setNumber(out, cell, v, "9") else clearCell(out, cell, "9")
            }
        }
        return out
    }

    private fun patchPayroll(str0: String, list: List<JsonValue>): String {
        var str = str0
        for (i in 0 until 24) {
            val row = (i + 5).toString()
            if (i < list.size) {
                val obj = list[i] as? JsonValue.Obj ?: JsonValue.Obj()
                val date = mStr(obj, "date", "")
                str = setNumber(str, "B$row", (i + 1).toDouble(), "56")
                str = setNumber(str, "C$row", if (date.length == 10) serial(date) else 0.0, "57")
                str = setNumber(str, "D$row", mNum(obj, "amount", 0.0), "58")
            } else {
                str = clearCell(str, "B$row", "56")
                str = clearCell(str, "C$row", "57")
                str = clearCell(str, "D$row", "58")
            }
        }
        return str
    }

    private fun patchNotes(str0: String, map: JsonValue.Obj, year: Int, sst: Sst): String {
        if (map.fields.isEmpty()) return str0
        var str = str0
        for ((key, value) in map.fields) {
            val note = strOf(value)
            if (key.length != 10 || note.isEmpty()) continue
            val y = key.substring(0, 4).toIntOrNull() ?: continue
            if (y != year) continue
            val mo = key.substring(5, 7).toIntOrNull() ?: continue
            val d = key.substring(8, 10).toIntOrNull() ?: continue
            val row = dayOfYear(year, mo, d) + 4
            str = setShared(str, "H$row", sst.add(note), "55")
        }
        return str
    }

    private fun dayOfYear(y: Int, m: Int, d: Int): Int = try {
        java.time.LocalDate.of(y, m, d).dayOfYear
    } catch (e: Exception) {
        0
    }

    private fun buildDeductionSheet(list: List<JsonValue>, sst: Sst): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sb.append("<sheetPr><tabColor rgb=\"FFF4B183\"/><pageSetUpPr fitToPage=\"1\"/></sheetPr>")
        var i = 4
        sb.append("<dimension ref=\"B1:F").append(maxOf(5, list.size + 4)).append("\"/>")
        sb.append("<sheetViews><sheetView workbookViewId=\"0\" showGridLines=\"0\"/></sheetViews>")
        sb.append("<sheetFormatPr defaultRowHeight=\"15.0\" defaultColWidth=\"10\"/>")
        sb.append("<cols><col min=\"1\" max=\"1\" customWidth=\"1\" width=\"2.1992188\"/>")
        sb.append("<col min=\"2\" max=\"2\" customWidth=\"1\" width=\"7.0\"/>")
        sb.append("<col min=\"3\" max=\"3\" customWidth=\"1\" width=\"15.0\"/>")
        sb.append("<col min=\"4\" max=\"4\" width=\"12.0\"/>")
        sb.append("<col min=\"5\" max=\"5\" width=\"14.0\"/>")
        sb.append("<col min=\"6\" max=\"6\" width=\"36.0\"/></cols>")
        sb.append("<sheetData>")
        sb.append("<row r=\"1\" spans=\"2:6\" ht=\"39.75\" customHeight=\"1\">")
        sb.append("<c r=\"B1\" s=\"27\" t=\"s\"><v>").append(sst.add("扣款项")).append("</v></c>")
        sb.append("<c r=\"C1\" s=\"27\"/><c r=\"D1\" s=\"27\"/><c r=\"E1\" s=\"27\"/><c r=\"F1\" s=\"27\"/></row>")
        sb.append("<row r=\"2\" spans=\"2:6\" ht=\"7.5\" customHeight=\"1\"/>")
        val headers = arrayOf("序号", "日期", "类型", "金额(元)", "备注")
        val hcols = arrayOf("B", "C", "D", "E", "F")
        sb.append("<row r=\"3\" spans=\"2:6\" ht=\"30.0\" customHeight=\"1\">")
        for (k in 0 until 5) {
            sb.append("<c r=\"").append(hcols[k]).append("3\" s=\"48\" t=\"s\"><v>")
                .append(sst.add(headers[k])).append("</v></c>")
        }
        sb.append("</row>")
        var idx = 0
        var total = 0.0
        while (true) {
            if (idx >= list.size) {
                sb.append("<row r=\"").append(i).append("\" spans=\"2:6\" ht=\"21.75\" customHeight=\"1\">")
                sb.append("<c r=\"B").append(i).append("\" s=\"56\" t=\"s\"><v>").append(sst.add("合计")).append("</v></c>")
                sb.append("<c r=\"C").append(i).append("\" s=\"57\" t=\"s\"><v>")
                    .append(sst.add("共 ${list.size} 笔")).append("</v></c>")
                sb.append("<c r=\"D").append(i).append("\" s=\"59\"/>")
                sb.append("<c r=\"E").append(i).append("\" s=\"58\"><v>").append(total).append("</v></c>")
                sb.append("<c r=\"F").append(i).append("\" s=\"60\"/></row>")
                sb.append("</sheetData>")
                sb.append("<pageMargins left=\"0.7\" right=\"0.7\" top=\"0.75\" bottom=\"0.75\" header=\"0.3\" footer=\"0.3\"/>")
                sb.append("</worksheet>")
                return sb.toString()
            }
            val obj = list[idx] as? JsonValue.Obj ?: JsonValue.Obj()
            val date = mStr(obj, "date", "")
            val amount = mNum(obj, "amount", 0.0)
            total += amount
            sb.append("<row r=\"").append(i).append("\" spans=\"2:6\" ht=\"21.75\" customHeight=\"1\">")
            idx++
            sb.append("<c r=\"B").append(i).append("\" s=\"56\"><v>").append(idx).append("</v></c>")
            sb.append("<c r=\"C").append(i).append("\" s=\"57\"><v>")
                .append(if (date.length == 10) serial(date) else 0.0).append("</v></c>")
            sb.append("<c r=\"D").append(i).append("\" s=\"59\" t=\"s\"><v>")
                .append(sst.add(mStr(obj, "kind", "其它"))).append("</v></c>")
            sb.append("<c r=\"E").append(i).append("\" s=\"58\"><v>").append(amount).append("</v></c>")
            val note = mStr(obj, "note", "")
            sb.append("<c r=\"F").append(i).append("\" s=\"60\"")
            if (note.isEmpty()) sb.append("/>") else sb.append(" t=\"s\"><v>").append(sst.add(note)).append("</v></c>")
            sb.append("</row>")
            i++
        }
    }

    private fun sheetNameSafe(s0: String?): String {
        var s = (s0 ?: "单位").replace(Regex("[\\\\/:?*\\[\\]]"), "")
        if (s.isEmpty()) s = "单位"
        return if (s.length > 18) s.substring(0, 18) else s
    }

    private fun insertSheetBefore(str: String, name: String, insert: String): String {
        val find = "<sheet name=\"$name\""
        return if (str.contains(find)) str.replace(find, insert + find) else str.replace("</sheets>", insert + "</sheets>")
    }

    private fun insertSheetAfter(str: String, name: String, insert: String): String {
        val m = Regex("<sheet name=\"${Regex.escape(name)}\"[^>]*/>").find(str)
        return if (m != null) {
            val end = m.range.last + 1
            str.substring(0, end) + insert + str.substring(end)
        } else str.replace("</sheets>", insert + "</sheets>")
    }

    private fun addContentTypeFor(str: String?, sheet: String): String {
        if (str == null || str.contains("$sheet.xml")) return str ?: ""
        return str.replace(
            "</Types>",
            "<Override PartName=\"/xl/worksheets/$sheet.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/></Types>"
        )
    }

    private fun addRelFor(str: String?, rid: String, sheet: String): String {
        if (str == null || str.contains("Id=\"$rid\"")) return str ?: ""
        return str.replace(
            "</Relationships>",
            "<Relationship Id=\"$rid\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/$sheet.xml\"/></Relationships>"
        )
    }

    private fun addContentType(str: String?): String {
        if (str == null || str.contains("sheet6.xml")) return str ?: ""
        return str.replace(
            "</Types>",
            "<Override PartName=\"/xl/worksheets/sheet6.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/></Types>"
        )
    }

    private fun addRel(str: String?): String {
        if (str == null || str.contains("rIdDed")) return str ?: ""
        return str.replace(
            "</Relationships>",
            "<Relationship Id=\"rIdDed\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet6.xml\"/></Relationships>"
        )
    }

    private fun patchTags(str0: String, map: JsonValue.Obj, list: List<JsonValue>, year: Int, sst: Sst): String {
        var str = str0
        for (i in TAGCOLS.indices) {
            val label = if (i < list.size) strOf(list[i]) else ""
            str = upsertString(str, TAGCOLS[i] + "4", "$label(元)", "48", sst)
        }
        for ((key, value) in map.fields) {
            if (key.length != 10) continue
            val y = key.substring(0, 4).toIntOrNull() ?: continue
            if (y != year) continue
            val mo = key.substring(5, 7).toIntOrNull() ?: continue
            val d = key.substring(8, 10).toIntOrNull() ?: continue
            val row = dayOfYear(year, mo, d) + 4
            val obj = objOf(value)
            for (i in TAGCOLS.indices) {
                val name = if (i < list.size) strOf(list[i]) else ""
                str = upsertNumber(str, TAGCOLS[i] + row, mNum(obj, name, 0.0), "58")
            }
        }
        return str
    }

    private fun buildTagSheet(map: JsonValue.Obj, tagNames: List<JsonValue>, year: Int, sst: Sst): String {
        val size = tagNames.size
        val i3 = size + 3
        val i6 = size + 4
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sb.append("<sheetPr><tabColor rgb=\"FFA9D08E\"/><pageSetUpPr fitToPage=\"1\"/></sheetPr>")
        sb.append("<dimension ref=\"B1:").append(colLetter(i3 + 1)).append("16\"/>")
        sb.append("<sheetViews><sheetView workbookViewId=\"0\" showGridLines=\"0\"/></sheetViews>")
        sb.append("<sheetFormatPr defaultRowHeight=\"15.0\" defaultColWidth=\"10\"/>")
        sb.append("<cols><col min=\"1\" max=\"1\" customWidth=\"1\" width=\"2.1992188\"/>")
        sb.append("<col min=\"2\" max=\"2\" customWidth=\"1\" width=\"9.0\"/>")
        for (i4 in 0 until size) {
            val c = i4 + 3
            sb.append("<col min=\"").append(c).append("\" max=\"").append(c).append("\" width=\"11.0\"/>")
        }
        sb.append("<col min=\"").append(i3).append("\" max=\"").append(i3).append("\" width=\"13.0\"/>")
        sb.append("<col min=\"").append(i6).append("\" max=\"").append(i6).append("\" width=\"15.0\"/></cols>")
        sb.append("<sheetData>")
        sb.append("<row r=\"1\" ht=\"30\" customHeight=\"1\">")
        sb.append("<c r=\"B1\" s=\"27\" t=\"s\"><v>").append(sst.add("报销项目\u3000$year 年")).append("</v></c>")
        var c = 3
        while (c <= i3) {
            sb.append("<c r=\"").append(colLetter(c)).append("1\" s=\"27\"/>")
            c++
        }
        sb.append("</row><row r=\"2\" ht=\"7.5\" customHeight=\"1\"/>")
        sb.append("<row r=\"3\" ht=\"26\" customHeight=\"1\">")
        sb.append("<c r=\"B3\" s=\"48\" t=\"s\"><v>").append(sst.add("月份")).append("</v></c>")
        for (i9 in 0 until size) {
            sb.append("<c r=\"").append(colLetter(i9 + 3)).append("3\" s=\"48\" t=\"s\"><v>")
                .append(sst.add(strOf(tagNames[i9]) + "(元)")).append("</v></c>")
        }
        sb.append("<c r=\"").append(colLetter(i3)).append("3\" s=\"48\" t=\"s\"><v>")
            .append(sst.add("本月合计(元)")).append("</v></c>")
        sb.append("<c r=\"").append(colLetter(i6)).append("3\" s=\"48\" t=\"s\"><v>")
            .append(sst.add("有报销天数")).append("</v></c></row>")

        val totals = DoubleArray(size)
        var totalDays = 0
        var grand = 0.0
        for (month in 1..12) {
            val rowVals = DoubleArray(size)
            var anyDays = 0
            var rowSum = 0.0
            for ((key, value) in map.fields) {
                if (key.length != 10) continue
                val y = key.substring(0, 4).toIntOrNull() ?: continue
                val mo = key.substring(5, 7).toIntOrNull() ?: continue
                if (y != year || mo != month) continue
                val obj = objOf(value)
                var any = false
                for (k in 0 until size) {
                    val v = mNum(obj, strOf(tagNames[k]), 0.0)
                    if (v > 0) {
                        rowVals[k] += v
                        rowSum += v
                        any = true
                    }
                }
                if (any) anyDays++
            }
            val row = month + 3
            sb.append("<row r=\"").append(row).append("\" ht=\"20\" customHeight=\"1\">")
            sb.append("<c r=\"B").append(row).append("\" s=\"55\" t=\"s\"><v>").append(sst.add("$month 月")).append("</v></c>")
            for (k in 0 until size) {
                sb.append("<c r=\"").append(colLetter(k + 3)).append(row).append("\" s=\"58\">")
                if (rowVals[k] > 0) sb.append("<v>").append(fmtNum(rowVals[k])).append("</v>")
                sb.append("</c>")
                totals[k] += rowVals[k]
            }
            sb.append("<c r=\"").append(colLetter(i3)).append(row).append("\" s=\"58\">")
            if (rowSum > 0) sb.append("<v>").append(fmtNum(rowSum)).append("</v>")
            sb.append("</c>")
            sb.append("<c r=\"").append(colLetter(i6)).append(row).append("\" s=\"55\"><v>")
                .append(anyDays).append("</v></c></row>")
            totalDays += anyDays
            grand += rowSum
        }
        sb.append("<row r=\"16\" ht=\"22\" customHeight=\"1\">")
        sb.append("<c r=\"B16\" s=\"56\" t=\"s\"><v>").append(sst.add("合计")).append("</v></c>")
        for (k in 0 until size) {
            sb.append("<c r=\"").append(colLetter(k + 3)).append("16\" s=\"56\"><v>")
                .append(fmtNum(totals[k])).append("</v></c>")
        }
        sb.append("<c r=\"").append(colLetter(i3)).append("16\" s=\"56\"><v>").append(fmtNum(grand)).append("</v></c>")
        sb.append("<c r=\"").append(colLetter(i6)).append("16\" s=\"56\"><v>").append(totalDays).append("</v></c></row>")
        sb.append("</sheetData>")
        sb.append("<pageMargins left=\"0.7\" right=\"0.7\" top=\"0.75\" bottom=\"0.75\" header=\"0.3\" footer=\"0.3\"/>")
        sb.append("</worksheet>")
        return sb.toString()
    }

    private fun buildJobSheet(map: JsonValue.Obj, yearD: Int, sst: Sst): String {
        val name = mStr(map, "name", "单位")
        val days = mObj(map, "days")
        val base = mNum(map, "base", 0.0)
        val newRate = mNum(map, "newRate", 0.0)
        val switchDate = mStr(map, "switchDate", "")
        val switchSerial = if (switchDate.length == 10) serial(switchDate) else 0.0
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sb.append("<sheetPr><tabColor rgb=\"FFF4B183\"/><pageSetUpPr fitToPage=\"1\"/></sheetPr>")
        sb.append("<dimension ref=\"B1:N36\"/>")
        sb.append("<sheetViews><sheetView workbookViewId=\"0\" showGridLines=\"0\"/></sheetViews>")
        sb.append("<sheetFormatPr defaultRowHeight=\"15.0\" defaultColWidth=\"10\"/>")
        sb.append("<cols><col min=\"1\" max=\"1\" width=\"2.1992188\"/>")
        sb.append("<col min=\"2\" max=\"2\" width=\"9.0\"/>")
        sb.append("<col min=\"3\" max=\"14\" width=\"6.6\"/></cols>")
        sb.append("<sheetData>")
        sb.append("<row r=\"1\" ht=\"30\" customHeight=\"1\"><c r=\"B1\" s=\"27\" t=\"s\"><v>")
            .append(sst.add("工时记录 · $name\u3000$yearD 年")).append("</v></c>")
        for (c in 3..14) sb.append("<c r=\"").append(colLetter(c)).append("1\" s=\"27\"/>")
        sb.append("</row>")
        sb.append("<row r=\"2\" ht=\"22\" customHeight=\"1\">")
        sb.append("<c r=\"B2\" s=\"48\" t=\"s\"><v>").append(sst.add("原时薪")).append("</v></c>")
        sb.append("<c r=\"C2\" s=\"58\"><v>").append(base).append("</v></c>")
        sb.append("<c r=\"E2\" s=\"48\" t=\"s\"><v>").append(sst.add("调薪后")).append("</v></c>")
        sb.append("<c r=\"F2\" s=\"58\">")
        if (newRate > 0) sb.append("<v>").append(newRate).append("</v>")
        sb.append("</c>")
        sb.append("<c r=\"G2\" s=\"48\" t=\"s\"><v>").append(sst.add("调薪日")).append("</v></c>")
        sb.append("<c r=\"H2\" s=\"57\">")
        if (switchSerial > 0) sb.append("<v>").append(switchSerial).append("</v>")
        sb.append("</c></row>")
        sb.append("<row r=\"3\" ht=\"7.5\" customHeight=\"1\"/>")
        sb.append("<row r=\"4\" ht=\"24\" customHeight=\"1\">")
        sb.append("<c r=\"B4\" s=\"48\" t=\"s\"><v>").append(sst.add("日期")).append("</v></c>")
        for (m in 1..12) {
            sb.append("<c r=\"").append(colLetter(m + 2)).append("4\" s=\"48\" t=\"s\"><v>")
                .append(sst.add("${m}月")).append("</v></c>")
        }
        sb.append("</row>")
        val sums = DoubleArray(13)
        for (d in 1..31) {
            val row = d + 4
            sb.append("<row r=\"").append(row).append("\" ht=\"18\" customHeight=\"1\">")
            sb.append("<c r=\"B").append(row).append("\" s=\"55\"><v>").append(d).append("</v></c>")
            for (m in 1..12) {
                val h = dayHours(days, yearD, m, d)
                sb.append("<c r=\"").append(colLetter(m + 2)).append(row).append("\" s=\"55\"")
                if (h > 0) {
                    sb.append("><v>").append(fmtNum(h)).append("</v></c>")
                    sums[m] += h
                } else {
                    sb.append("/>")
                }
            }
            sb.append("</row>")
        }
        sb.append("<row r=\"36\" ht=\"22\" customHeight=\"1\">")
        sb.append("<c r=\"B36\" s=\"56\" t=\"s\"><v>").append(sst.add("合计")).append("</v></c>")
        for (m in 1..12) {
            sb.append("<c r=\"").append(colLetter(m + 2)).append("36\" s=\"56\">")
            if (sums[m] > 0) sb.append("<v>").append(fmtNum(sums[m])).append("</v>")
            sb.append("</c>")
        }
        sb.append("</row>")
        sb.append("</sheetData>")
        sb.append("<pageMargins left=\"0.7\" right=\"0.7\" top=\"0.75\" bottom=\"0.75\" header=\"0.3\" footer=\"0.3\"/>")
        sb.append("</worksheet>")
        return sb.toString()
    }

    private fun dayHours(days: JsonValue.Obj, year: Int, month: Int, day: Int): Double {
        val v = days.fields[String.format(Locale.US, "%04d-%02d-%02d", year, month, day)] ?: return 0.0
        return try {
            when (v) {
                is JsonValue.Num -> v.value
                is JsonValue.Str -> v.value.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    private fun fmtNum(d: Double): String {
        return if (Math.abs(d - Math.rint(d)) < 1.0E-9) {
            Math.rint(d).toLong().toString()
        } else {
            (Math.round(d * 10.0) / 10.0).toString()
        }
    }

    private fun colLetter(i0: Int): String {
        var i = i0
        val sb = StringBuilder()
        while (i > 0) {
            val r = i - 1
            sb.insert(0, (r % 26 + 65).toChar())
            i = r / 26
        }
        return sb.toString()
    }

    private fun cellPattern(cell: String): Regex =
        Regex("<c r=\"$cell\"([^>]*?)(/>|>.*?</c>)", RegexOption.DOT_MATCHES_ALL)

    private fun styleOf(attrs: String, def: String): String =
        Regex("\\bs=\"(\\d+)\"").find(attrs)?.groupValues?.get(1) ?: def

    private fun replaceRange(str: String, start: Int, endExclusive: Int, replacement: String): String =
        str.substring(0, start) + replacement + str.substring(endExclusive)

    private fun setNumber(str: String, cell: String, d: Double, style: String): String {
        val m = cellPattern(cell).find(str) ?: return str
        val s = styleOf(m.groupValues[1], style)
        val value = if (Math.abs(d - Math.rint(d)) < 1.0E-9) Math.rint(d).toLong().toString() else d.toString()
        return replaceRange(str, m.range.first, m.range.last + 1, "<c r=\"$cell\" s=\"$s\"><v>$value</v></c>")
    }

    private fun clearCell(str: String, cell: String, style: String): String {
        val m = cellPattern(cell).find(str) ?: return str
        val s = styleOf(m.groupValues[1], style)
        return replaceRange(str, m.range.first, m.range.last + 1, "<c r=\"$cell\" s=\"$s\"/>")
    }

    private fun setShared(str: String, cell: String, sharedIndex: Int, style: String): String {
        val m = cellPattern(cell).find(str) ?: return str
        val s = styleOf(m.groupValues[1], style)
        return replaceRange(
            str, m.range.first, m.range.last + 1,
            "<c r=\"$cell\" s=\"$s\" t=\"s\"><v>$sharedIndex</v></c>"
        )
    }

    @Suppress("unused")
    private fun setString(str: String, cell: String, value: String, style: String): String {
        val m = cellPattern(cell).find(str) ?: return str
        val s = styleOf(m.groupValues[1], style)
        return replaceRange(
            str, m.range.first, m.range.last + 1,
            "<c r=\"$cell\" s=\"$s\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${esc(value)}</t></is></c>"
        )
    }

    private fun upsertString(str: String, cell: String, value: String, style: String, sst: Sst): String {
        val m = cellPattern(cell).find(str)
        if (m != null) {
            val s = styleOf(m.groupValues[1], style)
            val replacement = if (value.isEmpty()) "<c r=\"$cell\" s=\"$s\"/>"
            else "<c r=\"$cell\" s=\"$s\" t=\"s\"><v>${sst.add(value)}</v></c>"
            return replaceRange(str, m.range.first, m.range.last + 1, replacement)
        }
        var i2 = 0
        while (i2 < cell.length && cell[i2].isLetter()) i2++
        val colPart = cell.substring(0, i2)
        val rowPart = cell.substring(i2)
        val rm = Regex("<row r=\"$rowPart\"([^>]*?)(/>|>(.*?)</row>)", RegexOption.DOT_MATCHES_ALL).find(str) ?: return str
        val colIdx = colIndex(colPart)
        val group = rm.groupValues[3]
        val cellRe = Regex("<c r=\"([A-Z]+)$rowPart\"")
        var insertPos = -1
        for (cm in cellRe.findAll(group)) {
            if (colIndex(cm.groupValues[1]) > colIdx) {
                insertPos = cm.range.first
                break
            }
        }
        val newCell = if (value.isEmpty()) "<c r=\"$cell\" s=\"$style\"/>"
        else "<c r=\"$cell\" s=\"$style\" t=\"s\"><v>${sst.add(value)}</v></c>"
        val content = if (insertPos >= 0) group.substring(0, insertPos) + newCell + group.substring(insertPos)
        else group + newCell
        val replacement = "<row r=\"$rowPart\"${rm.groupValues[1]}>$content</row>"
        return replaceRange(str, rm.range.first, rm.range.last + 1, replacement)
    }

    private fun upsertNumber(str: String, cell: String, d: Double, style: String): String {
        val m = cellPattern(cell).find(str)
        if (m != null) {
            val s = styleOf(m.groupValues[1], style)
            val replacement = if (d > 0) "<c r=\"$cell\" s=\"$s\"><v>${fmtNum(d)}</v></c>"
            else "<c r=\"$cell\" s=\"$s\"/>"
            return replaceRange(str, m.range.first, m.range.last + 1, replacement)
        }
        if (d <= 0) return str
        val newCell = "<c r=\"$cell\" s=\"$style\"><v>${fmtNum(d)}</v></c>"
        val rowRe = Regex("<row r=\"(\\d+)\"([^>]*?)(/>|>(.*?)</row>)", RegexOption.DOT_MATCHES_ALL)
        val rowPart = cell.replace(Regex("[A-Z]"), "")
        val colPart = cell.replace(Regex("\\d"), "")
        for (rm in rowRe.findAll(str)) {
            if (rm.groupValues[1] != rowPart) continue
            val colIdx = colIndex(colPart)
            val group = rm.groupValues[4]
            val cellRe = Regex("<c r=\"([A-Z]+)${rm.groupValues[1]}\"")
            var insertPos = -1
            for (cm in cellRe.findAll(group)) {
                if (colIndex(cm.groupValues[1]) > colIdx) {
                    insertPos = cm.range.first
                    break
                }
            }
            val content = if (insertPos >= 0) group.substring(0, insertPos) + newCell + group.substring(insertPos)
            else group + newCell
            val replacement = "<row r=\"${rm.groupValues[1]}\"${rm.groupValues[2]}>$content</row>"
            return replaceRange(str, rm.range.first, rm.range.last + 1, replacement)
        }
        return str
    }

    private fun colIndex(s: String): Int {
        var i = 0
        for (ch in s) i = i * 26 + (ch - 'A') + 1
        return i
    }

    private fun serial(s: String): Double {
        return try {
            val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(s) ?: return 0.0
            val cal = Calendar.getInstance()
            cal.clear()
            cal.set(1899, 11, 30)
            Math.rint((parse.time - cal.timeInMillis) / 86400000.0)
        } catch (e: Exception) {
            0.0
        }
    }
}
