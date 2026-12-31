package cn.hgz.gongshi.engine

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * Publishes the 5.25 JS / original native TemplateXlsx behaviour as the oracle.
 * All fixtures and expected results under src/test/resources/golden are
 * synthetic (sanitised) and were generated from the 5.25 implementation.
 */
class GoldenRegressionTest {
    private val template: ByteArray by lazy { bytes("/golden/template.xlsx") }
    private val failures = ArrayList<String>()

    private fun fail(msg: String) { failures.add(msg) }

    private fun text(path: String): String =
        resourceStream(path).use { it.readBytes().toString(Charsets.UTF_8) }

    private fun bytes(path: String): ByteArray = resourceStream(path).use { it.readBytes() }

    private fun resourceStream(path: String): java.io.InputStream =
        javaClass.getResourceAsStream(path) ?: error("missing test resource $path")

    private fun numEq(a: Double, b: Double): Boolean {
        if (a.isNaN() && b.isNaN()) return true
        if (a == 0.0 && b == 0.0) return true
        return a == b
    }

    private fun diffJson(got: JsonValue?, exp: JsonValue?, path: String, out: ArrayList<String>) {
        if (out.size >= 12) return
        when {
            exp == null || exp is JsonValue.Null -> if (got != null && got !is JsonValue.Null) out.add("$path: expected null got $got")
            got == null || got is JsonValue.Null -> out.add("$path: expected $exp got null")
            exp is JsonValue.Num && got is JsonValue.Num ->
                if (!numEq(got.value, exp.value)) out.add("$path: number expected ${exp.raw} got ${got.raw}")
            exp is JsonValue.Str && got is JsonValue.Str ->
                if (got.value != exp.value) out.add("$path: string expected '${exp.value}' got '${got.value}'")
            exp is JsonValue.Bool && got is JsonValue.Bool ->
                if (got.value != exp.value) out.add("$path: bool expected ${exp.value} got ${got.value}")
            exp is JsonValue.Arr && got is JsonValue.Arr -> {
                if (got.items.size != exp.items.size) {
                    out.add("$path: array size expected ${exp.items.size} got ${got.items.size}")
                }
                for (i in 0 until minOf(got.items.size, exp.items.size)) {
                    diffJson(got.items[i], exp.items[i], "$path[$i]", out)
                }
            }
            exp is JsonValue.Obj && got is JsonValue.Obj -> {
                val keys = LinkedHashSet<String>()
                keys.addAll(exp.fields.keys); keys.addAll(got.fields.keys)
                for (k in keys) {
                    if (!got.fields.containsKey(k)) out.add("$path.$k: missing key")
                    else if (!exp.fields.containsKey(k)) out.add("$path.$k: extra key = ${got.fields[k]}")
                    else diffJson(got.fields[k], exp.fields[k], "$path.$k", out)
                }
            }
            else -> out.add("$path: type mismatch expected $exp got $got")
        }
    }

    private fun compareJson(name: String, got: JsonValue?, expText: String) {
        val exp = Json.parse(expText)
        val out = ArrayList<String>()
        diffJson(got, exp, name, out)
        if (out.isNotEmpty()) fail(out.joinToString("\n"))
    }

    private fun compareText(name: String, got: String, exp: String) {
        if (got != exp) {
            var i = 0
            while (i < minOf(got.length, exp.length) && got[i] == exp[i]) i++
            fail("$name: text differs at $i (len got ${got.length} exp ${exp.length})\n  got: ${got.substring(maxOf(0, i - 60), minOf(got.length, i + 120))}\n  exp: ${exp.substring(maxOf(0, i - 60), minOf(exp.length, i + 120))}")
        }
    }

    private fun unzipEntries(bytes: ByteArray): Map<String, ByteArray> {
        val out = LinkedHashMap<String, ByteArray>()
        ZipInputStream(bytes.inputStream()).use { zis ->
            val buf = ByteArray(16384)
            while (true) {
                val e = zis.nextEntry ?: break
                if (!e.isDirectory) {
                    val bo = ByteArrayOutputStream()
                    while (true) {
                        val n = zis.read(buf)
                        if (n <= 0) break
                        bo.write(buf, 0, n)
                    }
                    out[e.name] = bo.toByteArray()
                }
            }
        }
        return out
    }

    private fun sha256(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

    private fun compareZipHash(name: String, bytes: ByteArray, manifestPath: String) {
        val gotEntries = unzipEntries(bytes)
        val expObj = Json.parse(text(manifestPath)).asObj() ?: error("bad manifest $manifestPath")
        val expKeys = expObj.fields.keys.sorted()
        val gotKeys = gotEntries.keys.sorted()
        if (expKeys != gotKeys) {
            fail("$name: zip entries differ\n got=$gotKeys\n exp=$expKeys")
            return
        }
        for (k in expKeys) {
            val exp = (expObj.fields[k] as JsonValue.Str).value
            val got = sha256(gotEntries[k]!!)
            if (got != exp) {
                val s = gotEntries[k]!!.toString(Charsets.UTF_8)
                fail("$name/$k sha256 differs (got ${s.length} chars, entry hash $got, expected $exp)\n  preview: ${s.take(160)}")
            }
        }
    }

    private fun metricsObj(state: WorkState): JsonValue.Obj {
        val y = state.profile.year
        val active = Engine.viewMetricsJson(Engine.viewOf(state), y)
        val prev = state.meta.activeJob
        state.meta.activeJob = TAG_ALL
        val all = Engine.viewMetricsJson(Engine.viewOf(state), y)
        state.meta.activeJob = prev
        val members = JsonValue.Arr()
        for (m in state.members) {
            val mo = JsonValue.Obj()
            mo.fields["id"] = jsonStr(m.id)
            mo.fields["name"] = jsonStr(m.name)
            mo.fields["color"] = jsonStr(m.color)
            mo.fields["goal"] = m.goal?.toJson() ?: JsonValue.Null
            val jobs = JsonValue.Arr()
            for (j in m.jobs) {
                val jo = JsonValue.Obj()
                jo.fields["id"] = jsonStr(j.id)
                jo.fields["name"] = jsonStr(j.name)
                jo.fields["color"] = jsonStr(j.color)
                jo.fields["metrics"] = Engine.viewMetricsJson(j, y)
                jobs.items.add(jo)
            }
            mo.fields["jobs"] = jobs
            members.items.add(mo)
        }
        return jsonObj(
            "profileYear" to jsonInt(y),
            "active" to active,
            "all" to all,
            "members" to members,
        )
    }

    private fun fixture(name: String): WorkState = Backup.parseBackup(text("/golden/fixtures/$name.json"))

    private fun compareDataset(name: String) {
        val st = fixture(name)
        // metrics
        compareJson("$name/metrics", metricsObj(st), text("/golden/out/$name/metrics.json"))
        // export JSON
        compareJson("$name/export", st.toJson(), text("/golden/out/$name/export.json"))
        // CSV / print active
        compareText("$name/csv", Exporter.buildCsv(st), text("/golden/out/$name/csv.txt"))
        compareText("$name/print", Exporter.buildPrintHtml(st), text("/golden/out/$name/print.html"))

        // all view CSV / print / build xlsx
        val prev = st.meta.activeJob
        st.meta.activeJob = TAG_ALL
        compareText("$name/csv-all", Exporter.buildCsv(st), text("/golden/out/$name/csv-all.txt"))
        compareText("$name/print-all", Exporter.buildPrintHtml(st), text("/golden/out/$name/print-all.html"))
        val xlsxAll = Exporter.buildXlsx(st, "2026-12-07 23:31")
        compareZipHash("$name/build-all.xlsx", xlsxAll, "/golden/xlsx/$name-build-all.json")

        // template payload + output all view
        val payloadAll = Exporter.templatePayload(st)
        compareJson("$name/template-payload-all", payloadAll, text("/golden/out/$name/template-payload-all.json"))
        val tplAll = TemplateXlsx.buildFrom(template, payloadAll, 11)
        compareZipHash("$name/template-all.xlsx", tplAll, "/golden/xlsx/$name-template-all.json")

        st.meta.activeJob = prev

        // xlsx build active
        val xlsx = Exporter.buildXlsx(st, "2026-12-07 23:31")
        compareZipHash("$name/build.xlsx", xlsx, "/golden/xlsx/$name-build.json")

        // template payload + output active
        val payload = Exporter.templatePayload(st)
        compareJson("$name/template-payload", payload, text("/golden/out/$name/template-payload.json"))
        val tplBytes = TemplateXlsx.buildFrom(template, payload, 11)
        compareZipHash("$name/template.xlsx", tplBytes, "/golden/xlsx/$name-template.json")

        if (name == "v3-main") {
            compareJson(
                "workbooks/template-main",
                workbookObj(XlsxReader.parseWorkbook(tplBytes)),
                text("/golden/workbooks/template-main.json"),
            )
            compareJson(
                "workbooks/template-all",
                workbookObj(XlsxReader.parseWorkbook(tplAll)),
                text("/golden/workbooks/template-all.json"),
            )
            compareJson(
                "workbooks/build-main",
                workbookObj(XlsxReader.parseWorkbook(xlsx)),
                text("/golden/workbooks/build-main.json"),
            )
        }
    }

    private fun workbookObj(wb: XlsxWorkbook): JsonValue.Obj {
        val names = JsonValue.Arr(wb.names.map { jsonStr(it) }.toMutableList())
        return jsonObj("names" to names, "extracted" to extractObj(XlsxReader.extract(wb)))
    }

    private fun extractObj(got: XlsxExtract): JsonValue.Obj {
        val days = JsonValue.Obj()
        for ((k, v) in got.days) {
            days.fields[k] = jsonObj("hours" to jsonNum(v.hours), "note" to jsonStr(v.note))
        }
        val payouts = JsonValue.Arr()
        for (p in got.payouts) {
            payouts.items.add(jsonObj("date" to jsonStr(p.date), "amount" to jsonNum(p.amount)))
        }
        val profile = JsonValue.Obj()
        if (got.profileName != null) profile.fields["name"] = jsonStr(got.profileName)
        if (got.profileYear != null) profile.fields["year"] = jsonInt(got.profileYear)
        val rates = JsonValue.Arr()
        for (r in got.rates) rates.items.add(jsonObj("effectiveFrom" to jsonStr(r.effectiveFrom), "rate" to jsonNum(r.rate)))
        val notes = JsonValue.Obj()
        for ((k, v) in got.notes) notes.fields[k] = jsonStr(v)
        val found = JsonValue.Arr(got.found.map { jsonStr(it) }.toMutableList())
        val o = JsonValue.Obj()
        o.fields["days"] = days
        o.fields["payouts"] = payouts
        o.fields["profile"] = profile
        o.fields["rates"] = rates
        o.fields["notes"] = notes
        o.fields["found"] = found
        return o
    }

    private fun extractFromGolden(obj: JsonValue.Obj): XlsxExtract {
        val ex = XlsxExtract()
        obj.fields["days"].asObj()?.fields?.forEach { (k, v) ->
            val o = v.asObj()!!
            ex.days[k] = DayRecord(hours = o.num("hours"), note = o.str("note"))
        }
        obj.fields["payouts"].asArr()?.items?.forEach { v ->
            val o = v.asObj()!!
            ex.payouts.add(Payout(date = o.str("date"), amount = o.num("amount")))
        }
        obj.fields["profile"].asObj()?.let {
            ex.profileName = it.fields["name"].asStr()
            ex.profileYear = it.fields["year"]?.asNum()?.toInt()
        }
        obj.fields["rates"].asArr()?.items?.forEach { v ->
            val o = v.asObj()!!
            ex.rates.add(Rate(o.str("effectiveFrom"), o.num("rate")))
        }
        obj.fields["notes"].asObj()?.fields?.forEach { (k, v) -> ex.notes[k] = v.asStr() ?: "" }
        obj.fields["found"].asArr()?.items?.forEach { ex.found.add(it.asStr() ?: "") }
        return ex
    }

    @Test
    fun datasetsMatch525Golden() {
        for (name in listOf("v3-main", "v3-main-j2", "v3-main-m2", "legacy-flat", "jobs-backup")) {
            compareDataset(name)
        }
        assertNoFailures()
    }

    @Test
    fun jsonImportMergeAndReplaceMatch525Golden() {
        data class Case(val name: String, val base: String, val imp: String, val mode: ImportMode)
        val cases = listOf(
            Case("main-into-legacy-merge", "legacy-flat", "v3-main", ImportMode.MERGE),
            Case("main-into-legacy-replace", "legacy-flat", "v3-main", ImportMode.REPLACE),
            Case("main-into-main-merge", "v3-main", "v3-main", ImportMode.MERGE),
            Case("main-into-main-replace", "v3-main", "v3-main", ImportMode.REPLACE),
            Case("legacy-into-main-merge", "v3-main", "legacy-flat", ImportMode.MERGE),
            Case("legacy-into-main-replace", "v3-main", "legacy-flat", ImportMode.REPLACE),
            Case("jobs-into-main-merge", "v3-main", "jobs-backup", ImportMode.MERGE),
            Case("jobs-into-main-replace", "v3-main", "jobs-backup", ImportMode.REPLACE),
        )
        for (c in cases) {
            val st = fixture(c.base)
            Backup.importJson(st, text("/golden/fixtures/${c.imp}.json"), c.mode)
            compareJson("imports/${c.name}/export", st.toJson(), text("/golden/imports/${c.name}.json"))
            val expState = parseState(Json.parse(text("/golden/imports/${c.name}.json")).asObj()!!)
            compareJson(
                "imports/${c.name}/metrics",
                metricsObj(st),
                Json.stringify(metricsObj(expState)),
            )
        }
        assertNoFailures()
    }

    @Test
    fun xlsxImportMergeAndReplaceMatch525Golden() {
        data class Case(val name: String, val base: String, val mode: ImportMode)
        val cases = listOf(
            Case("tpl-main-into-legacy-merge", "legacy-flat", ImportMode.MERGE),
            Case("tpl-main-into-legacy-replace", "legacy-flat", ImportMode.REPLACE),
            Case("tpl-main-into-main-merge", "v3-main", ImportMode.MERGE),
            Case("tpl-main-into-main-replace", "v3-main", ImportMode.REPLACE),
        )
        val wb = XlsxReader.parseWorkbook(bytes("/golden/template-java.xlsx"))
        val extracted = XlsxReader.extract(wb)
        compareJson(
            "xlsx-imports/template-java.got",
            extractObj(extracted),
            text("/golden/xlsx-imports/tpl-main-into-main-merge.got.json"),
        )
        for (c in cases) {
            val st = fixture(c.base)
            val gotGolden = Json.parse(text("/golden/xlsx-imports/${c.name}.got.json")).asObj()!!
            Backup.applyXlsx(st, extractFromGolden(gotGolden), c.mode)
            compareJson("xlsx-imports/${c.name}/export", st.toJson(), text("/golden/xlsx-imports/${c.name}.json"))
        }
        assertNoFailures()
    }

    @Test
    fun xlsxImportRoundTripFromOwnExportMatches525Golden() {
        val st = fixture("v3-main")
        val tpl = TemplateXlsx.buildFrom(template, Exporter.templatePayload(st), 11)
        val wb = XlsxReader.parseWorkbook(tpl)
        val extracted = XlsxReader.extract(wb)
        compareJson(
            "template-java.got",
            extractObj(extracted),
            text("/golden/xlsx-imports/tpl-main-into-main-merge.got.json"),
        )
        // Applying our own extracted template onto the same state in replace mode matches golden.
        Backup.applyXlsx(st, extracted, ImportMode.REPLACE)
        compareJson(
            "xlsx/tpl-main-into-main-replace/export",
            st.toJson(),
            text("/golden/xlsx-imports/tpl-main-into-main-replace.json"),
        )
        assertNoFailures()
    }

    private fun assertNoFailures() {
        if (failures.isNotEmpty()) {
            val msg = failures.joinToString("\n\n")
            println("GOLDEN FAILURES (${failures.size}):\n$msg")
            assertTrue("Golden mismatches (${failures.size}):\n$msg", false)
        }
    }
}
