package com.ideacommons.app.ui.ideas

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideacommons.app.data.repository.IdeaRepository
import com.ideacommons.app.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * UI state for the data export screen.
 */
data class ExportUiState(
    val isLoading: Boolean = false,
    val jsonData: String? = null,
    val isExported: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel for exporting all ideas as a JSON dataset.
 */
class ExportViewModel(
    private val ideaRepository: IdeaRepository = IdeaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportUiState())
    val uiState: StateFlow<ExportUiState> = _uiState.asStateFlow()

    /**
     * Fetches all ideas and generates a JSON string.
     */
    fun loadExportData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = ideaRepository.exportAllIdeasAsJson()) {
                is RepositoryResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        jsonData = result.data
                    )
                }
                is RepositoryResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is RepositoryResult.Loading -> { /* handled above */ }
            }
        }
    }

    /**
     * Saves the JSON data to a file and triggers a share intent.
     */
    fun exportToFile(context: Context) {
        val json = _uiState.value.jsonData ?: return

        try {
            val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: context.filesDir
            val file = File(downloadsDir, "idea_commons_export_${System.currentTimeMillis()}.json")
            file.writeText(json)

            // Share via system share sheet
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "导出创意数据集"))
            _uiState.value = _uiState.value.copy(isExported = true)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "导出文件失败: ${e.localizedMessage}"
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
