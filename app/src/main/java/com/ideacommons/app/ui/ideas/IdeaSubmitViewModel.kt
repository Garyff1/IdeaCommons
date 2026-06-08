package com.ideacommons.app.ui.ideas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideacommons.app.data.model.CreativeCommonsLicense
import com.ideacommons.app.data.repository.AuthRepository
import com.ideacommons.app.data.repository.IdeaRepository
import com.ideacommons.app.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the idea submission form.
 */
data class IdeaSubmitUiState(
    val title: String = "",
    val summary: String = "",
    val detailedDescription: String = "",
    val contactLink: String = "",
    val selectedTags: Set<String> = emptySet(),
    val selectedLicense: CreativeCommonsLicense = CreativeCommonsLicense.CC_BY_SA_40,
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false,
    val submittedId: String? = null,
    val error: String? = null,
    val isLoggedIn: Boolean = false
)

/**
 * ViewModel for the idea submission screen.
 * Handles form state, validation, and submission to Firestore.
 */
class IdeaSubmitViewModel(
    private val ideaRepository: IdeaRepository = IdeaRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(IdeaSubmitUiState(
        isLoggedIn = authRepository.isLoggedIn
    ))
    val uiState: StateFlow<IdeaSubmitUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateSummary(summary: String) {
        _uiState.value = _uiState.value.copy(summary = summary)
    }

    fun updateDetailedDescription(desc: String) {
        _uiState.value = _uiState.value.copy(detailedDescription = desc)
    }

    fun updateContactLink(link: String) {
        _uiState.value = _uiState.value.copy(contactLink = link)
    }

    fun toggleTag(tag: String) {
        val current = _uiState.value.selectedTags
        _uiState.value = _uiState.value.copy(
            selectedTags = if (tag in current) current - tag else current + tag
        )
    }

    fun setLicense(license: CreativeCommonsLicense) {
        _uiState.value = _uiState.value.copy(selectedLicense = license)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Validates and submits the idea to Firestore.
     * Returns false if validation fails.
     */
    fun submitIdea(): Boolean {
        val state = _uiState.value

        // Validation
        if (state.title.isBlank()) {
            _uiState.value = state.copy(error = "请填写创意标题")
            return false
        }
        if (state.title.length > 100) {
            _uiState.value = state.copy(error = "标题不能超过100个字符")
            return false
        }
        if (state.selectedTags.isEmpty()) {
            _uiState.value = state.copy(error = "请至少选择一个分类标签")
            return false
        }
        if (state.summary.isBlank()) {
            _uiState.value = state.copy(error = "请填写核心概述")
            return false
        }
        if (state.summary.length > 5000) {
            _uiState.value = state.copy(error = "核心概述不能超过5000个字符")
            return false
        }

        val authorId = authRepository.currentUserId
        if (authorId == null) {
            _uiState.value = state.copy(error = "请先登录")
            return false
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = ideaRepository.createIdea(
                title = state.title.trim(),
                tags = state.selectedTags.toList(),
                summary = state.summary.trim(),
                license = state.selectedLicense,
                detailedDescription = state.detailedDescription.trim(),
                contactLink = state.contactLink.trim(),
                authorId = authorId,
                authorName = authRepository.currentUserName
            )) {
                is RepositoryResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSubmitted = true,
                        submittedId = result.data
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
        return true
    }
}
