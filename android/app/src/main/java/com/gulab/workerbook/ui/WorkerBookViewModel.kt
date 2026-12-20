package com.gulab.workerbook.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gulab.workerbook.data.MAX_WORKERS
import com.gulab.workerbook.data.MONTH_FILTER_ALL
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.data.WorkerBookCalculations
import com.gulab.workerbook.data.WorkerBookData
import com.gulab.workerbook.data.WorkerBookRepository
import com.gulab.workerbook.pdf.PdfReportGenerator
import com.gulab.workerbook.util.DateUtils
import com.gulab.workerbook.util.ShareUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val label: String) {
    DAILY("Daily Hajri"),
    WORKERS("Rate & Mazdoor"),
    HISAB("Hisab & PDF")
}

data class WorkerBookUiState(
    val isLoading: Boolean = true,
    val data: WorkerBookData = WorkerBookData.initialSeed(),
    val selectedDate: String = DateUtils.todayIso(),
    val selectedMonth: String = DateUtils.currentMonth(),
    val activeTab: AppTab = AppTab.DAILY,
    val editingWorker: Worker? = null,
    val isGeneratingPdf: Boolean = false
) {
    val availableMonths: List<String>
        get() = WorkerBookCalculations.availableMonths(data, DateUtils.currentMonth())

    val remainingSlots: Int
        get() = (MAX_WORKERS - data.workers.size).coerceAtLeast(0)
}

class WorkerBookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkerBookRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(WorkerBookUiState())
    val uiState: StateFlow<WorkerBookUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.dataFlow.collect { loaded ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        data = loaded
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun shiftDate(deltaDays: Int) {
        _uiState.update { state ->
            state.copy(selectedDate = DateUtils.shiftDays(state.selectedDate, deltaDays))
        }
    }

    fun setDate(isoDate: String) {
        _uiState.update { it.copy(selectedDate = isoDate) }
    }

    fun setMonthFilter(monthKey: String) {
        _uiState.update { it.copy(selectedMonth = monthKey) }
    }

    fun stepHajri(workerId: Int, delta: Double) {
        updateCurrentDateRecord(workerId) { rec ->
            rec.copy(hajri = WorkerBookCalculations.sanitizeHajri(rec.hajri + delta))
        }
    }

    fun setHajri(workerId: Int, value: Double) {
        updateCurrentDateRecord(workerId) { rec ->
            rec.copy(hajri = WorkerBookCalculations.sanitizeHajri(value))
        }
    }

    fun setAdvance(workerId: Int, advance: Int) {
        updateCurrentDateRecord(workerId) { rec ->
            rec.copy(advance = WorkerBookCalculations.sanitizeAdvance(advance))
        }
    }

    fun setNote(workerId: Int, note: String) {
        updateCurrentDateRecord(workerId) { rec ->
            rec.copy(note = note)
        }
    }

    private fun updateCurrentDateRecord(
        workerId: Int,
        transform: (com.gulab.workerbook.data.AttendanceRecord) -> com.gulab.workerbook.data.AttendanceRecord
    ) {
        val currentState = _uiState.value
        val updatedData = WorkerBookCalculations.updateRecord(
            data = currentState.data,
            date = currentState.selectedDate,
            workerId = workerId,
            transform = transform
        )
        persist(updatedData)
    }

    fun startEditingWorker(worker: Worker) {
        _uiState.update { it.copy(editingWorker = worker, activeTab = AppTab.WORKERS) }
    }

    fun cancelEditingWorker() {
        _uiState.update { it.copy(editingWorker = null) }
    }

    fun saveWorker(nameRaw: String, rateRaw: String, phoneRaw: String): String? {
        val name = nameRaw.trim()
        val rate = rateRaw.trim().toIntOrNull()
        val phone = phoneRaw.trim()

        if (name.isEmpty()) return "Mazdoor ka naam zaroori hai."
        if (rate == null || rate <= 0) return "Sahi daily rate (₹) dalein."
        if (phone.isNotEmpty() && phone.length < 7) return "Sahi phone number dalein ya khali chhodein."

        val state = _uiState.value
        val editing = state.editingWorker

        val updatedWorkers = if (editing != null) {
            state.data.workers.map { w ->
                if (w.id == editing.id) w.copy(name = name, rate = rate, phone = phone) else w
            }
        } else {
            if (state.data.workers.size >= MAX_WORKERS) {
                return "Maximum $MAX_WORKERS mazdoor hi add kar sakte hain."
            }
            val newId = WorkerBookCalculations.nextWorkerId(state.data.workers)
            state.data.workers + Worker(id = newId, name = name, rate = rate, phone = phone)
        }

        val updatedData = state.data.copy(workers = updatedWorkers)
        _uiState.update { it.copy(editingWorker = null) }
        persist(updatedData)
        emitMessage(if (editing != null) "$name update ho gaya." else "$name add ho gaya.")
        return null
    }

    fun deleteWorker(worker: Worker) {
        val state = _uiState.value
        val workerKey = worker.id.toString()
        val updatedWorkers = state.data.workers.filterNot { it.id == worker.id }
        val updatedRecords = state.data.records.mapValues { (_, dayMap) ->
            dayMap.filterKeys { it != workerKey }
        }.filterValues { it.isNotEmpty() }

        val editingCleared = if (state.editingWorker?.id == worker.id) null else state.editingWorker
        _uiState.update { it.copy(editingWorker = editingCleared) }
        persist(state.data.copy(workers = updatedWorkers, records = updatedRecords))
        emitMessage("${worker.name} delete ho gaya.")
    }

    fun exportMonthlyPdf(shareInsteadOfDownload: Boolean) {
        val state = _uiState.value
        if (state.isGeneratingPdf) return

        val monthLabel = DateUtils.formatMonthLabel(state.selectedMonth)
        val context = getApplication<Application>().applicationContext

        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val result = withContext(Dispatchers.IO) {
                    PdfReportGenerator.generateMonthlyHisabPdf(
                        context = context,
                        data = state.data,
                        monthFilter = state.selectedMonth,
                        monthLabel = monthLabel,
                        saveToDownloads = !shareInsteadOfDownload
                    )
                }
                if (shareInsteadOfDownload) {
                    ShareUtils.sharePdfFile(context, result.cacheFile, "Hisab Report - $monthLabel")
                } else {
                    emitMessage("PDF saved: ${result.savedLocationMessage ?: result.displayName}")
                    ShareUtils.openPdfFile(context, result.cacheFile)
                }
            } catch (e: Exception) {
                emitMessage("PDF banate waqt error: ${e.message ?: "unknown"}")
            } finally {
                _uiState.update { it.copy(isGeneratingPdf = false) }
            }
        }
    }

    fun exportWorkerPdf(worker: Worker, shareInsteadOfDownload: Boolean) {
        val state = _uiState.value
        if (state.isGeneratingPdf) return

        val monthLabel = DateUtils.formatMonthLabel(state.selectedMonth)
        val context = getApplication<Application>().applicationContext

        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val result = withContext(Dispatchers.IO) {
                    PdfReportGenerator.generateWorkerDetailPdf(
                        context = context,
                        data = state.data,
                        worker = worker,
                        monthFilter = state.selectedMonth,
                        monthLabel = monthLabel,
                        saveToDownloads = !shareInsteadOfDownload
                    )
                }
                if (shareInsteadOfDownload) {
                    ShareUtils.sharePdfFile(context, result.cacheFile, "${worker.name} Hisab - $monthLabel")
                } else {
                    emitMessage("PDF saved: ${result.savedLocationMessage ?: result.displayName}")
                    ShareUtils.openPdfFile(context, result.cacheFile)
                }
            } catch (e: Exception) {
                emitMessage("Worker PDF error: ${e.message ?: "unknown"}")
            } finally {
                _uiState.update { it.copy(isGeneratingPdf = false) }
            }
        }
    }

    fun shareMonthlyWhatsAppText() {
        val state = _uiState.value
        val monthLabel = DateUtils.formatMonthLabel(state.selectedMonth)
        val text = WorkerBookCalculations.buildWhatsAppText(
            data = state.data,
            monthFilter = state.selectedMonth,
            monthDisplayLabel = monthLabel
        )
        ShareUtils.shareWhatsAppText(getApplication<Application>().applicationContext, text)
    }

    fun shareWorkerWhatsAppText(worker: Worker) {
        val state = _uiState.value
        val monthLabel = DateUtils.formatMonthLabel(state.selectedMonth)
        val text = WorkerBookCalculations.buildSingleWorkerWhatsAppText(
            data = state.data,
            worker = worker,
            monthFilter = state.selectedMonth,
            monthDisplayLabel = monthLabel
        )
        ShareUtils.shareWhatsAppText(
            getApplication<Application>().applicationContext,
            text,
            "${worker.name} ka Hisab Share karein"
        )
    }

    fun ensureValidMonthFilter() {
        val state = _uiState.value
        if (state.selectedMonth != MONTH_FILTER_ALL && state.selectedMonth !in state.availableMonths) {
            _uiState.update { it.copy(selectedMonth = DateUtils.currentMonth()) }
        }
    }

    private fun persist(updated: WorkerBookData) {
        _uiState.update { it.copy(data = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.save(updated)
        }
    }

    private fun emitMessage(message: String) {
        _messages.tryEmit(message)
    }
}
