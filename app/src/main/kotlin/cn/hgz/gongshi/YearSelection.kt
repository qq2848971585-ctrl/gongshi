package cn.hgz.gongshi

import cn.hgz.gongshi.engine.DayRecord
import cn.hgz.gongshi.engine.Ledger
import java.util.TreeSet

/** True when a day record carries meaningful data visible in the yearly views. */
fun dayHasRecord(rec: DayRecord): Boolean {
    val h = if (rec.rawNumber) 0.0 else rec.hours
    if (h.isFinite() && h > 0.0) return true
    if (rec.note.isNotEmpty()) return true
    val costs = rec.costs ?: return false
    return costs.values.any { it.isFinite() && it > 0.0 }
}

private fun yearOfDate(date: String): Int? {
    if (date.length < 4) return null
    val y = date.substring(0, 4).toIntOrNull() ?: return null
    if (y !in 1970..2200) return null
    if (date.length >= 5 && date[4] != '-') return null
    return y
}

/** Years with any day record, payout or deduction in the current ledger view. */
fun ledgerRecordYears(ledger: Ledger): List<Int> {
    val years = TreeSet<Int>()
    for ((k, rec) in ledger.days) {
        if (!dayHasRecord(rec)) continue
        yearOfDate(k)?.let { years.add(it) }
    }
    for (p in ledger.payouts) yearOfDate(p.date)?.let { years.add(it) }
    for (d in ledger.deductions) yearOfDate(d.date)?.let { years.add(it) }
    return years.toList()
}

fun ledgerHasYearRecords(ledger: Ledger, year: Int): Boolean {
    if (year !in 1970..2200) return false
    for ((k, rec) in ledger.days) {
        if (yearOfDate(k) == year && dayHasRecord(rec)) return true
    }
    if (ledger.payouts.any { yearOfDate(it.date) == year }) return true
    return ledger.deductions.any { yearOfDate(it.date) == year }
}

/** Selectable year buttons: current natural year is always present, plus any year with records. */
fun ledgerAvailableYears(ledger: Ledger, currentYear: Int): List<Int> {
    val years = TreeSet<Int>(ledgerRecordYears(ledger))
    years.add(currentYear)
    return years.toList()
}

/** If the selected historical year loses its last record, jump back to the current natural year. */
fun normalizedSelectedYear(ledger: Ledger, selectedYear: Int, currentYear: Int): Int {
    if (selectedYear == currentYear) return selectedYear
    return if (ledgerHasYearRecords(ledger, selectedYear)) selectedYear else currentYear
}

/** After import/restore: current natural year if it has records, else the latest year with records. */
fun preferredYearAfterImport(ledger: Ledger, currentYear: Int): Int {
    if (ledgerHasYearRecords(ledger, currentYear)) return currentYear
    return ledgerRecordYears(ledger).maxOrNull() ?: currentYear
}
