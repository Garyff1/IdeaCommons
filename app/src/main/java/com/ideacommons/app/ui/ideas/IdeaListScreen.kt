package com.ideacommons.app.ui.ideas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ideacommons.app.data.model.CreativeCommonsLicense
import com.ideacommons.app.data.model.IdeaTag
import com.ideacommons.app.ui.components.EmptyStateView
import com.ideacommons.app.ui.components.ErrorView
import com.ideacommons.app.ui.components.IdeaCard
import com.ideacommons.app.ui.components.LoadingIndicator

/**
 * Main idea browsing screen with search, filter, and list display.
 * Features a large top app bar, search field, tag/license filter chips, and the idea list.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IdeaListScreen(
    onIdeaClick: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onExportClick: () -> Unit,
    viewModel: IdeaListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showFilters by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("创意广场") },
                scrollingBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(Icons.Filled.FilterList, contentDescription = "筛选")
                    }
                    IconButton(onClick = onExportClick) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = "导出数据")
                    }
                    IconButton(onClick = onSubmitClick) {
                        Icon(Icons.Filled.Add, contentDescription = "提交创意")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search bar
            TextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.setSearchQuery(it)
                },
                placeholder = { Text("搜索创意...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            viewModel.setSearchQuery("")
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "清除")
                        }
                    }
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Filter row
            if (showFilters) {
                FilterSection(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }

            // Content area
            when {
                uiState.isLoading -> {
                    LoadingIndicator()
                }
                uiState.error != null -> {
                    ErrorView(
                        message = uiState.error!!,
                        onRetry = { viewModel.refresh() }
                    )
                }
                uiState.filteredIdeas.isEmpty() -> {
                    EmptyStateView(
                        title = if (uiState.ideas.isEmpty()) "还没有创意" else "没有匹配的创意",
                        subtitle = if (uiState.ideas.isEmpty()) "成为第一个分享灵感的人吧！" else "试试调整筛选条件",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.filteredIdeas,
                            key = { it.id }
                        ) { idea ->
                            IdeaCard(
                                idea = idea,
                                onClick = { onIdeaClick(idea.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Collapsible filter section with tag chips and license selector.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(
    viewModel: IdeaListViewModel,
    uiState: IdeaListUiState
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        // Tag filter chips
        Text(
            text = "按分类筛选",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IdeaTag.entries.filter { it != IdeaTag.OTHER }.forEach { tag ->
                val isSelected = tag.displayName in uiState.filter.selectedTags
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.toggleTagFilter(tag.displayName) },
                    label = { Text(tag.displayName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // License filter chips
        Text(
            text = "按授权协议筛选",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CreativeCommonsLicense.entries.forEach { license ->
                val isSelected = uiState.filter.selectedLicense == license
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        viewModel.setLicenseFilter(if (isSelected) null else license)
                    },
                    label = {
                        Text(
                            license.displayName,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}
