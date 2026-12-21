package com.gulab.workerbook.data

import com.google.gson.annotations.SerializedName

const val MAX_WORKERS = 500
const val MONTH_FILTER_ALL = "all"

data class Worker(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("rate") val rate: Int,
    @SerializedName("phone") val phone: String = ""
)

data class AttendanceRecord(
    @SerializedName("hajri") val hajri: Double = 0.0,
    @SerializedName("adv") val advance: Int = 0,
    @SerializedName("note") val note: String = ""
)

data class WorkerBookData(
    @SerializedName("workers") val workers: List<Worker> = emptyList(),
    @SerializedName("records") val records: Map<String, Map<String, AttendanceRecord>> = emptyMap()
) {
    companion object {
        fun initialSeed(): WorkerBookData = WorkerBookData(
            workers = emptyList(),
            records = emptyMap()
        )
    }
}

data class WorkerMonthSummary(
    val worker: Worker,
    val totalHajri: Double,
    val totalEarned: Int,
    val totalAdvance: Int
) {
    val netBaki: Int get() = totalEarned - totalAdvance
}

data class DaySummary(
    val totalHajri: Double,
    val totalWages: Int,
    val totalAdvance: Int
)

data class HisabSummary(
    val rows: List<WorkerMonthSummary>,
    val totalHajri: Double,
    val totalEarned: Int,
    val totalAdvance: Int
) {
    val netBaki: Int get() = totalEarned - totalAdvance
}

data class WorkerDailyEntry(
    val date: String,
    val hajri: Double,
    val earned: Int,
    val advance: Int,
    val note: String
)
