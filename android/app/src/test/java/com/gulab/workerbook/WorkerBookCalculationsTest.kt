package com.gulab.workerbook

import com.gulab.workerbook.data.AttendanceRecord
import com.gulab.workerbook.data.MONTH_FILTER_ALL
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.data.WorkerBookCalculations
import com.gulab.workerbook.data.WorkerBookData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkerBookCalculationsTest {

    private val sampleData = WorkerBookData(
        workers = listOf(
            Worker(id = 1, name = "Sns", rate = 270, phone = "9664778848"),
            Worker(id = 2, name = "Jay", rate = 230, phone = "")
        ),
        records = mapOf(
            "2026-12-01" to mapOf(
                "1" to AttendanceRecord(hajri = 1.0, advance = 100, note = "Brick work"),
                "2" to AttendanceRecord(hajri = 0.5, advance = 0, note = "Half day")
            ),
            "2026-12-02" to mapOf(
                "1" to AttendanceRecord(hajri = 1.5, advance = 50, note = "Overtime")
            ),
            "2026-11-30" to mapOf(
                "1" to AttendanceRecord(hajri = 1.0, advance = 200, note = "Last month")
            )
        )
    )

    @Test
    fun calculateDaySummary_computesHajriWagesAndAdvance() {
        val summary = WorkerBookCalculations.calculateDaySummary(sampleData, "2026-12-01")
        assertEquals(1.5, summary.totalHajri, 0.001)
        assertEquals(385, summary.totalWages) // 270 + 115
        assertEquals(100, summary.totalAdvance)
    }

    @Test
    fun calculateWorkerPeriodSummary_filtersByMonth() {
        val sns = sampleData.workers.first()
        val decSummary = WorkerBookCalculations.calculateWorkerPeriodSummary(sampleData, sns, "2026-12")
        assertEquals(2.5, decSummary.totalHajri, 0.001)
        assertEquals(675, decSummary.totalEarned)
        assertEquals(150, decSummary.totalAdvance)
        assertEquals(525, decSummary.netBaki)
    }

    @Test
    fun calculateHisabSummary_allMonthsIncludesEveryRecord() {
        val all = WorkerBookCalculations.calculateHisabSummary(sampleData, MONTH_FILTER_ALL)
        assertEquals(4.0, all.totalHajri, 0.001)
        assertEquals(1060, all.totalEarned) // 3.5*270=945 + 0.5*230=115
        assertEquals(350, all.totalAdvance)
        assertEquals(710, all.netBaki)
    }

    @Test
    fun updateRecord_cleansUpEmptyRecordAndSanitizesNegativeValues() {
        val afterNegative = WorkerBookCalculations.updateRecord(sampleData, "2026-12-05", 1) {
            it.copy(hajri = -2.0, advance = -50, note = "")
        }
        assertFalse(afterNegative.records.containsKey("2026-12-05"))

        val afterAdd = WorkerBookCalculations.updateRecord(sampleData, "2026-12-05", 2) {
            it.copy(hajri = 1.0, advance = 40, note = "Plaster")
        }
        val rec = WorkerBookCalculations.recordFor(afterAdd, "2026-12-05", 2)
        assertEquals(1.0, rec.hajri, 0.001)
        assertEquals(40, rec.advance)
        assertEquals("Plaster", rec.note)
    }

    @Test
    fun buildWhatsAppText_containsWorkerAndTotals() {
        val text = WorkerBookCalculations.buildWhatsAppText(sampleData, "2026-12", "December 2026")
        assertTrue(text.contains("Sn Sharma Hajri Book"))
        assertTrue(text.contains("Sns"))
        assertTrue(text.contains("Net Baki"))
    }

    @Test
    fun formatHajriCompact_stripsTrailingZeroForWholeNumbers() {
        assertEquals("4", WorkerBookCalculations.formatHajriCompact(4.0))
        assertEquals("0", WorkerBookCalculations.formatHajriCompact(0.0))
        assertEquals("1.5", WorkerBookCalculations.formatHajriCompact(1.5))
    }
}
