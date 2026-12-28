package cn.hgz.gongshi.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EdgeCaseTest {
    @Test
    fun jsonRoundTripEscapesAndNumbers() {
        val text = "{\"s\":\"a\\\"b\\\\c\\n\\t\\u0001中文\",\"n\":1.5e2,\"neg\":-0.25,\"t\":true,\"f\":false,\"z\":null,\"a\":[1,2,3],\"o\":{}}"
        val v = Json.parse(text)
        val obj = v.asObj()!!
        assertEquals("a\"b\\c\n\t\u0001中文", obj.fields["s"]!!.asStr())
        assertEquals(150.0, obj.fields["n"]!!.asNum()!!, 0.0)
        assertEquals(-0.25, obj.fields["neg"]!!.asNum()!!, 0.0)
        assertEquals(true, obj.fields["t"]!!.asBool())
        assertEquals(false, obj.fields["f"]!!.asBool())
        assertTrue(obj.fields["z"] is JsonValue.Null)
        assertEquals(3, obj.fields["a"]!!.asArr()!!.items.size)
        assertTrue(obj.fields["o"]!!.asObj()!!.fields.isEmpty())

        val round = Json.parse(Json.stringify(obj)).asObj()!!
        assertEquals(Json.stringify(v), Json.stringify(JsonValue.Obj(round.fields)))
        val pretty = Json.stringify(v, pretty = true)
        assertTrue(pretty.contains("\n"))
        assertEquals(obj.fields["s"]!!.asStr(), Json.parse(pretty).asObj()!!.fields["s"]!!.asStr())

        // empty collections and scalar helpers
        assertEquals("[]", Json.stringify(jsonArr()))
        assertEquals("{}", Json.stringify(JsonValue.Obj()))
        assertEquals("null", Json.stringify(jsonStr(null)))
        assertEquals("null", Json.stringify(jsonNum(Double.NaN)))
        assertEquals("null", Json.stringify(jsonBool(null)))
        assertEquals("7", Json.stringify(jsonInt(7)))
        assertEquals("9007199254740992", Json.stringify(jsonLong(9007199254740992L)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun jsonRejectsTrailingContent() {
        Json.parse("{\"a\":1} trailing")
    }

    @Test
    fun jsonRejectsMalformedInputs() {
        for (bad in listOf("", "{", "[1,]", "{\"a\" 1}", "\"unterminated", "tru", "{\"a\":1,}")) {
            try {
                Json.parse(bad)
                throw AssertionError("expected parse failure for: $bad")
            } catch (e: IllegalArgumentException) {
                // expected
            } catch (e: IndexOutOfBoundsException) {
                // also acceptable for unterminated input
            }
        }
    }

    @Test
    fun defaultAndEmptyStatesNormalizeSafely() {
        val ds = defaultState(2026)
        assertEquals("m1", ds.meta.activeMember)
        assertEquals("j1", ds.meta.activeJob)
        assertEquals(2026, ds.profile.year)
        ds.members.clear()
        ds.normalize()
        assertEquals(1, ds.members.size)
        assertEquals("我", ds.members[0].name)
        assertEquals(1, ds.members[0].jobs.size)
        ds.members[0].jobs.clear()
        ds.members[0].name = "  "
        ds.members[0].color = ""
        ds.normalize()
        assertEquals("成员 1", ds.members[0].name)
        assertEquals(MCOLORS[0], ds.members[0].color)
        assertEquals(1, ds.members[0].jobs.size)
        assertEquals("工作", ds.members[0].jobs[0].name)
        assertEquals("j1", ds.members[0].jobs[0].id)

        val empty = WorkState()
        empty.members.clear()
        val ledger = Engine.viewOf(empty)
        assertEquals(0.0, Engine.hoursOf(ledger, "2026-01-01"), 0.0)
        assertEquals(0.0, Engine.dayCents(ledger, "2026-01-01"), 0.0)
        val stats = Engine.yearStats(ledger, 2026)
        assertEquals(0.0, stats.hours, 0.0)
        assertEquals(0, stats.days)
        assertEquals(0.0, stats.payCents, 0.0)
        assertTrue(Engine.jobs(empty).isEmpty())
    }

    @Test
    fun parseStateFallsBackToDefaultsForMissingFields() {
        val st = parseState(Json.parse("{\"v\":3}").asObj()!!)
        assertEquals(1, st.members.size)
        assertEquals(LocalDate.now().year, st.profile.year)
        assertEquals(1, st.members[0].jobs.size)
        assertNull(st.members[0].goal)
        st.normalize()
        assertEquals(3, st.v)
    }

    @Test
    fun backupImportRejectsUnrelatedJson() {
        val st = defaultState(2026)
        for (bad in listOf("[]", "{\"foo\":1}", "not json")) {
            try {
                Backup.importJson(st, bad, ImportMode.MERGE)
                throw AssertionError("expected failure for $bad")
            } catch (e: IllegalArgumentException) {
                // expected
            }
        }
        try {
            Backup.parseBackup("[]")
            throw AssertionError("expected failure")
        } catch (e: IllegalArgumentException) {
            // expected
        }
    }

    @Test
    fun xlsxReaderDatesAndGridFallback() {
        assertEquals("2026-01-02", XlsxReader.serialToDate("46024"))
        assertEquals("1900-01-01", XlsxReader.normalizeDate("1900-1-1"))
        assertEquals("2026-03-05", XlsxReader.normalizeDate("2026年3月5日"))
        assertEquals("", XlsxReader.normalizeDate("nonsense"))
        assertEquals("", XlsxReader.serialToDate("0"))

        // A workbook without the standard sheet name falls back to scanning the 12x31 grid.
        val rows = MutableList(33) { MutableList<XlsxCell?>(20) { null } }
        // rows 3..7 (days 1..5), column 9 (month 1)
        for (i in 0 until 5) rows[2 + i][8] = XlsxCell(8.0 + i)
        val bytes = XlsxWriter.build(listOf(XlsxSheetSpec("任意表", rows = rows)))
        val wb = XlsxReader.parseWorkbook(bytes)
        assertEquals(listOf("任意表"), wb.names)
        val ex = XlsxReader.extract(wb)
        assertEquals(listOf("任意表"), ex.found)
        assertEquals(5, ex.days.size)
        val y = LocalDate.now().year
        assertEquals(8.0, ex.days["$y-01-01"]!!.hours, 0.0)
        assertEquals(12.0, ex.days["$y-01-05"]!!.hours, 0.0)
        assertTrue(ex.notes.isEmpty())
        assertTrue(ex.payouts.isEmpty())
        assertFalse(ex.found.isEmpty())
    }

    @Test
    fun xlsxWriterKeepsEmptyInlineStringCell() {
        val bytes = XlsxWriter.build(listOf(XlsxSheetSpec("S", rows = listOf(listOf(XlsxCell("a"), XlsxCell("", 3))))))
        val wb = XlsxReader.parseWorkbook(bytes)
        assertNotNull(wb)
        // Empty inline string is emitted (5.25 behaviour) rather than skipped.
        val xml = java.util.zip.ZipInputStream(bytes.inputStream()).use { z ->
            var found = ""
            while (true) {
                val e = z.nextEntry ?: break
                if (e.name == "xl/worksheets/sheet1.xml") found = z.readBytes().toString(Charsets.UTF_8)
            }
            found
        }
        assertTrue(xml.contains("t=\"inlineStr\""))
        assertTrue(xml.contains("<t xml:space=\"preserve\"></t>"))
    }
}
