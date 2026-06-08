package com.ideacommons.app.ui.ideas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ideacommons.app.data.model.Idea
import com.ideacommons.app.data.model.IdeaFilter
import com.ideacommons.app.data.repository.IdeaRepository
import com.ideacommons.app.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the idea list screen.
 */
data class IdeaListUiState(
    val isLoading: Boolean = true,
    val ideas: List<Idea> = emptyList(),
    val filteredIdeas: List<Idea> = emptyList(),
    val filter: IdeaFilter = IdeaFilter(),
    val error: String? = null
)

/**
 * ViewModel for the idea list screen.
 * Manages fetching, filtering, and observing ideas from Firestore.
 */
class IdeaListViewModel(
    private val ideaRepository: IdeaRepository = IdeaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(IdeaListUiState())
    val uiState: StateFlow<IdeaListUiState> = _uiState.asStateFlow()

    init {
        loadIdeas()
    }

    /** Fetches all ideas from the repository. */
    fun loadIdeas() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            ideaRepository.observeAllIdeas().collect { result ->
                when (result) {
                    is RepositoryResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            ideas = result.data,
                            filteredIdeas = applyFilter(result.data, _uiState.value.filter)
                        )
                    }
                    is RepositoryResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    is RepositoryResult.Loading -> { /* already handled */ }
                }
            }
        }
    }

    /** Updates the tag filter. */
    fun toggleTagFilter(tag: String) {
        val current = _uiState.value.filter
        val newTags = if (tag in current.selectedTags) {
            current.selectedTags - tag
        } else {
            current.selectedTags + tag
        }
        updateFilter(current.copy(selectedTags = newTags))
    }

    /** Updates the license filter. */
    fun setLicenseFilter(license: com.ideacommons.app.data.model.CreativeCommonsLicense?) {
        val current = _uiState.value.filter
        updateFilter(current.copy(selectedLicense = license))
    }

    /** Updates the search query filter. */
    fun setSearchQuery(query: String) {
        val current = _uiState.value.filter
        updateFilter(current.copy(searchQuery = query))
    }

    /** Clears all filters. */
    fun clearFilters() {
        updateFilter(IdeaFilter())
    }

    /** Refreshes the idea list from the server. */
    fun refresh() {
        loadIdeas()
    }

    private fun updateFilter(newFilter: IdeaFilter) {
        val allIdeas = _uiState.value.ideas
        _uiState.value = _uiState.value.copy(
            filter = newFilter,
            filteredIdeas = applyFilter(allIdeas, newFilter)
        )
    }

    /**
     * Applies the current filter criteria to the full idea list.
     */
    private fun applyFilter(ideas: List<Idea>, filter: IdeaFilter): List<Idea> {
        return ideas.filter { idea ->
            // Tag filter: idea must contain ALL selected tags
            val matchesTags = filter.selectedTags.isEmpty() ||
                    filter.selectedTags.all { it in idea.tags }

            // License filter
            val matchesLicense = filter.selectedLicense == null ||
                    idea.license == filter.selectedLicense.code

            // Text search
            val query = filter.searchQuery.trim().lowercase()
            val matchesSearch = query.isEmpty() ||
                    idea.title.lowercase().contains(query) ||
                    idea.summary.lowercase().contains(query)

            matchesTags && matchesLicense && matchesSearch
        }
    }
}
