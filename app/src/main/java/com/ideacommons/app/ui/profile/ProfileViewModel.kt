package com.ideacommons.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideacommons.app.data.model.Idea
import com.ideacommons.app.data.repository.AuthRepository
import com.ideacommons.app.data.repository.IdeaRepository
import com.ideacommons.app.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the profile screen.
 */
data class ProfileUiState(
    val isLoggedIn: Boolean = false,
    val userId: String? = null,
    val displayName: String = "",
    val email: String = "",
    val userIdeas: List<Idea> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel for the user profile screen.
 * Shows user info and their submitted ideas.
 */
class ProfileViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val ideaRepository: IdeaRepository = IdeaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(
        isLoggedIn = authRepository.isLoggedIn,
        userId = authRepository.currentUserId,
        displayName = authRepository.currentUserName,
        email = authRepository.currentUserEmail ?: ""
    ))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.isLoggedIn) {
            loadUserIdeas()
        }
    }

    /** Fetches ideas submitted by the current user. */
    private fun loadUserIdeas() {
        val userId = _uiState.value.userId ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = ideaRepository.getIdeasByAuthor(userId)) {
                is RepositoryResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        userIdeas = result.data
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

    /** Refreshes the user's idea list. */
    fun refresh() {
        loadUserIdeas()
    }

    /** Signs out the current user. */
    fun logout() {
        authRepository.logout()
        _uiState.value = ProfileUiState(isLoggedIn = false)
    }
}
