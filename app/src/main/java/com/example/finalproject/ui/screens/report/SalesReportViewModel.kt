package com.example.finalproject.ui.screens.report

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.LocalCsvReportFile
import com.example.finalproject.data.model.ParsedCsvReport
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.data.repository.WearIqRepository
import com.example.finalproject.utils.FileStorageHelper
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SalesReportUiState(
    val savedReports: List<LocalCsvReportFile> = emptyList(),
    val selectedPeriod: String = "ALL",
    val isLoadingFiles: Boolean = false,
    val isExporting: Boolean = false,
    val isReadingFile: Boolean = false,
    val openedReport: ParsedCsvReport? = null,
    val errorMessage: String? = null,
    val userRole: String = ""
)

sealed class SalesReportUiEvent {
    data class ShowSnackbar(val message: String, val isError: Boolean = false) : SalesReportUiEvent()
}

class SalesReportViewModel(
    private val repository: WearIqRepository,
    private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalesReportUiState())
    val uiState: StateFlow<SalesReportUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SalesReportUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.userRoleFlow.collect { role ->
                _uiState.update { it.copy(userRole = role.orEmpty()) }
            }
        }
        loadSavedReports()
    }

    fun selectPeriod(period: String) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun loadSavedReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFiles = true) }
            val files = FileStorageHelper.listSavedCsvReports(appContext)
            _uiState.update {
                it.copy(
                    savedReports = files,
                    isLoadingFiles = false
                )
            }
        }
    }

    fun exportSalesReport(period: String = _uiState.value.selectedPeriod) {
        if (_uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, errorMessage = null) }

            val exportResult = repository.exportTransactions(period = period)
            exportResult.onSuccess { exportData ->
                val saveResult = FileStorageHelper.saveSalesReportCsv(
                    context = appContext,
                    transactions = exportData.transactions,
                    periodLabel = period
                )

                saveResult.onSuccess { savedFile ->
                    val updatedList = FileStorageHelper.listSavedCsvReports(appContext)
                    _uiState.update {
                        it.copy(
                            savedReports = updatedList,
                            isExporting = false,
                            errorMessage = null
                        )
                    }
                    _uiEvent.send(
                        SalesReportUiEvent.ShowSnackbar(
                            "Laporan berhasil diekspor: ${savedFile.fileName}"
                        )
                    )
                    // Langsung buka pratinjau tabel CSV yang baru diekspor
                    openReport(savedFile)
                }.onFailure { ioError ->
                    val msg = ioError.message ?: "Gagal menyimpan berkas CSV ke penyimpanan lokal."
                    _uiState.update { it.copy(isExporting = false, errorMessage = msg) }
                    _uiEvent.send(SalesReportUiEvent.ShowSnackbar(msg, isError = true))
                }
            }.onFailure { apiError ->
                val msg = apiError.message ?: "Gagal mengambil data ekspor laporan dari server."
                _uiState.update { it.copy(isExporting = false, errorMessage = msg) }
                _uiEvent.send(SalesReportUiEvent.ShowSnackbar(msg, isError = true))
            }
        }
    }

    fun openReport(file: LocalCsvReportFile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isReadingFile = true, errorMessage = null) }
            val parseResult = FileStorageHelper.readAndParseCsvReport(file.filePath)
            parseResult.onSuccess { parsed ->
                _uiState.update {
                    it.copy(
                        isReadingFile = false,
                        openedReport = parsed,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                val msg = err.message ?: "Berkas CSV tidak dapat dibaca atau rusak."
                val refreshed = FileStorageHelper.listSavedCsvReports(appContext)
                _uiState.update {
                    it.copy(
                        isReadingFile = false,
                        savedReports = refreshed,
                        errorMessage = msg
                    )
                }
                _uiEvent.send(SalesReportUiEvent.ShowSnackbar(msg, isError = true))
            }
        }
    }

    fun closeOpenedReport() {
        _uiState.update { it.copy(openedReport = null) }
    }

    fun deleteReport(file: LocalCsvReportFile) {
        viewModelScope.launch {
            val deleted = FileStorageHelper.deleteCsvReport(appContext, file.filePath)
            val refreshed = FileStorageHelper.listSavedCsvReports(appContext)
            val closedIfActive = if (_uiState.value.openedReport?.fileName == file.fileName) {
                null
            } else {
                _uiState.value.openedReport
            }
            _uiState.update {
                it.copy(
                    savedReports = refreshed,
                    openedReport = closedIfActive
                )
            }
            if (deleted) {
                _uiEvent.send(
                    SalesReportUiEvent.ShowSnackbar("Arsip ${file.fileName} berhasil dihapus.")
                )
            } else {
                _uiEvent.send(
                    SalesReportUiEvent.ShowSnackbar(
                        "Gagal menghapus arsip ${file.fileName}.",
                        isError = true
                    )
                )
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appCtx = context.applicationContext
                    val repo = ApiClient.getRepository(appCtx)
                    return SalesReportViewModel(repo, appCtx) as T
                }
            }
    }
}
