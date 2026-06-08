package com.ideacommons.app.ui.ideas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideacommons.app.data.model.Comment
import com.ideacommons.app.data.model.Idea
import com.ideacommons.app.data.repository.AuthRepository
import com.ideacommons.app.data.repository.CommentGroup
import com.ideacommons.app.data.repository.CommentRepository
import com.ideacommons.app.data.repository.IdeaRepository
import com.ideacommons.app.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the idea detail screen.
 */
data class IdeaDetailUiState(
    val idea: Idea? = null,
    val commentGroups: List<CommentGroup> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingComments: Boolean = true,
    val isSubmittingComment: Boolean = false,
    val error: String? = null,
    val commentError: String? = null,
    val isLoggedIn: Boolean = false,
    val currentUserId: String? = null,
    val currentUserName: String = ""
)

/**
 * ViewModel for the idea detail screen.
 * Manages idea data, comments, and comment submission.
 */
class IdeaDetailViewModel(
    private val ideaRepository: IdeaRepository = IdeaRepository(),
    private val commentRepository: CommentRepository = CommentRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(IdeaDetailUiState(
        isLoggedIn = authRepository.isLoggedIn,
        currentUserId = authRepository.currentUserId,
        currentUserName = authRepository.currentUserName
    ))
    val uiState: StateFlow<IdeaDetailUiState> = _uiState.asStateFlow()

    private var currentIdeaId: String? = null

    /**
     * Loads idea detail and comments.
     */
    fun loadIdea(ideaId: String) {
        currentIdeaId = ideaId
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = ideaRepository.getIdeaById(ideaId)) {
                is RepositoryResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        idea = result.data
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
        loadComments(ideaId)
    }

    /**
     * Loads comments for the current idea.
     */
    fun loadComments(ideaId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingComments = true, commentError = null)

            when (val result = commentRepository.getGroupedComments(ideaId)) {
                is RepositoryResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoadingComments = false,
                        commentGroups = result.data
                    )
                }
                is RepositoryResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoadingComments = false,
                        commentError = result.message
                    )
                }
                is RepositoryResult.Loading -> { /* handled above */ }
            }
        }
    }

    /**
     * Submits a comment to the current idea.
     */
    fun submitComment(content: String, parentId: String? = null) {
        val ideaId = currentIdeaId ?: return
        if (content.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmittingComment = true)
            val authorId = _uiState.value.currentUserId
            val authorName = _uiState.value.currentUserName

            if (authorId == null) {
                _uiState.value = _uiState.value.copy(
                    isSubmittingComment = false,
                    commentError = "请先登录"
                )
                return@launch
            }

            when (val result = commentRepository.addComment(
                ideaId = ideaId,
                content = content,
                authorId = authorId,
                authorName = authorName,
                parentId = parentId
            )) {
                is RepositoryResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSubmittingComment = false)
                    // Reload comments
                    loadComments(ideaId)
                }
                is RepositoryResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmittingComment = false,
                        commentError = result.message
                    )
                }
                is RepositoryResult.Loading -> { /* handled above */ }
            }
        }
    }

    fun clearCommentError() {
        _uiState.value = _uiState.value.copy(commentError = null)
    }

    fun refresh() {
        currentIdeaId?.let { loadIdea(it) }
    }
}
