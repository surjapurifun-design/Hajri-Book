package com.gulab.workerbook.data

import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

object WorkerBookCalculations {

    fun roundOneDecimal(value: Double): Double {
        return (value * 10.0).roundToInt() / 10.0
    }

    fun formatHajri(value: Double): String {
        return String.format(Locale.US, "%.1f", roundOneDecimal(value))
    }

    fun formatHajriCompact(value: Double): String {
        val rounded = roundOneDecimal(value)
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    fun sanitizeHajri(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return 0.0
        return roundOneDecimal(max(0.0, value))
    }

    fun sanitizeAdvance(value: Int): Int {
        return max(0, value)
    }

    fun recordFor(
        data: WorkerBookData,
        date: String,
        workerId: Int
    ): AttendanceRecord {
        return data.records[date]?.get(workerId.toString()) ?: AttendanceRecord()
    }

    fun calculateDaySummary(data: WorkerBookData, date: String): DaySummary {
        var totalHajri = 0.0
        var totalWages = 0
        var totalAdvance = 0

        data.workers.forEach { worker ->
            val rec = recordFor(data, date, worker.id)
            totalHajri += rec.hajri
            totalWages += (rec.hajri * worker.rate).roundToInt()
            totalAdvance += rec.advance
        }

        return DaySummary(
            totalHajri = roundOneDecimal(totalHajri),
            totalWages = totalWages,
            totalAdvance = totalAdvance
        )
    }

    fun calculateWorkerPeriodSummary(
        data: WorkerBookData,
        worker: Worker,
        monthFilter: String
    ): WorkerMonthSummary {
        var hajri = 0.0
        var advance = 0
        val workerKey = worker.id.toString()

        data.records.forEach { (date, dayMap) ->
            if (monthFilter == MONTH_FILTER_ALL || date.startsWith(monthFilter)) {
                val rec = dayMap[workerKey]
                if (rec != null) {
                    hajri += rec.hajri
                    advance += rec.advance
                }
            }
        }

        val roundedHajri = roundOneDecimal(hajri)
        val earned = (roundedHajri * worker.rate).roundToInt()
        return WorkerMonthSummary(
            worker = worker,
            totalHajri = roundedHajri,
            totalEarned = earned,
            totalAdvance = advance
        )
    }

    fun calculateHisabSummary(
        data: WorkerBookData,
        monthFilter: String
    ): HisabSummary {
        val rows = data.workers.map { worker ->
            calculateWorkerPeriodSummary(data, worker, monthFilter)
        }
        return HisabSummary(
            rows = rows,
            totalHajri = roundOneDecimal(rows.sumOf { it.totalHajri }),
            totalEarned = rows.sumOf { it.totalEarned },
            totalAdvance = rows.sumOf { it.totalAdvance }
        )
    }

    fun getWorkerDailyEntries(
        data: WorkerBookData,
        worker: Worker,
        monthFilter: String
    ): List<WorkerDailyEntry> {
        val workerKey = worker.id.toString()
        return data.records
            .filter { (date, _) ->
                monthFilter == MONTH_FILTER_ALL || date.startsWith(monthFilter)
            }
            .toSortedMap()
            .mapNotNull { (date, dayMap) ->
                val rec = dayMap[workerKey] ?: return@mapNotNull null
                if (rec.hajri == 0.0 && rec.advance == 0 && rec.note.isBlank()) {
                    return@mapNotNull null
                }
                WorkerDailyEntry(
                    date = date,
                    hajri = roundOneDecimal(rec.hajri),
                    earned = (rec.hajri * worker.rate).roundToInt(),
                    advance = rec.advance,
                    note = rec.note
                )
            }
    }

    fun availableMonths(data: WorkerBookData, currentMonth: String): List<String> {
        val months = mutableSetOf<String>()
        if (currentMonth.length == 7) {
            months.add(currentMonth)
        }
        data.records.keys.forEach { date ->
            if (date.length >= 7) {
                months.add(date.substring(0, 7))
            }
        }
        return months.sortedDescending()
    }

    fun nextWorkerId(workers: List<Worker>): Int {
        return (workers.maxOfOrNull { it.id } ?: 0) + 1
    }

    fun updateRecord(
        data: WorkerBookData,
        date: String,
        workerId: Int,
        transform: (AttendanceRecord) -> AttendanceRecord
    ): WorkerBookData {
        val workerKey = workerId.toString()
        val existingDayMap = data.records[date]?.toMutableMap() ?: mutableMapOf()
        val current = existingDayMap[workerKey] ?: AttendanceRecord()
        val updated = transform(current).let {
            it.copy(
                hajri = sanitizeHajri(it.hajri),
                advance = sanitizeAdvance(it.advance)
            )
        }

        if (updated.hajri == 0.0 && updated.advance == 0 && updated.note.isBlank()) {
            existingDayMap.remove(workerKey)
        } else {
            existingDayMap[workerKey] = updated
        }

        val updatedRecords = data.records.toMutableMap()
        if (existingDayMap.isEmpty()) {
            updatedRecords.remove(date)
        } else {
            updatedRecords[date] = existingDayMap
        }
        return data.copy(records = updatedRecords)
    }

    fun buildWhatsAppText(
        data: WorkerBookData,
        monthFilter: String,
        monthDisplayLabel: String
    ): String {
        val summary = calculateHisabSummary(data, monthFilter)
        val sb = StringBuilder()
        sb.appendLine("*Sn Sharma Hajri Book - Hisab*")
        sb.appendLine("Period: $monthDisplayLabel")
        sb.appendLine("----------------------------")
        if (summary.rows.isEmpty()) {
            sb.appendLine("No workers added yet.")
        } else {
            summary.rows.forEachIndexed { idx, row ->
                sb.appendLine(
                    "${idx + 1}. ${row.worker.name} (Rate: ₹${row.worker.rate})\n" +
                        "   Hajri: ${formatHajri(row.totalHajri)} | Earned: ₹${row.totalEarned}\n" +
                        "   Advance: ₹${row.totalAdvance} | Baki: ₹${row.netBaki}"
                )
            }
        }
        sb.appendLine("----------------------------")
        sb.appendLine("Total Hajri: ${formatHajri(summary.totalHajri)}")
        sb.appendLine("Total Earned: ₹${summary.totalEarned}")
        sb.appendLine("Total Advance: ₹${summary.totalAdvance}")
        sb.append("*Net Baki: ₹${summary.netBaki}*")
        return sb.toString()
    }

    fun buildSingleWorkerWhatsAppText(
        data: WorkerBookData,
        worker: Worker,
        monthFilter: String,
        monthDisplayLabel: String
    ): String {
        val summary = calculateWorkerPeriodSummary(data, worker, monthFilter)
        val entries = getWorkerDailyEntries(data, worker, monthFilter)
        val sb = StringBuilder()
        sb.appendLine("*Sn Sharma Hajri Book - Worker Hisab*")
        sb.appendLine("Worker: ${worker.name}")
        sb.appendLine("Rate: ₹${worker.rate}/hajri")
        if (worker.phone.isNotBlank()) {
            sb.appendLine("Phone: ${worker.phone}")
        }
        sb.appendLine("Period: $monthDisplayLabel")
        sb.appendLine("----------------------------")
        sb.appendLine("Total Hajri: ${formatHajri(summary.totalHajri)}")
        sb.appendLine("Total Earned: ₹${summary.totalEarned}")
        sb.appendLine("Total Advance: ₹${summary.totalAdvance}")
        sb.appendLine("*Net Baki: ₹${summary.netBaki}*")
        if (entries.isNotEmpty()) {
            sb.appendLine("----------------------------")
            sb.appendLine("Daily Details:")
            entries.forEach { entry ->
                val notePart = if (entry.note.isNotBlank()) " (${entry.note})" else ""
                sb.appendLine(
                    "${entry.date}: ${formatHajri(entry.hajri)} hajri | ₹${entry.earned} | Adv ₹${entry.advance}$notePart"
                )
            }
        }
        return sb.toString().trimEnd()
    }
}
