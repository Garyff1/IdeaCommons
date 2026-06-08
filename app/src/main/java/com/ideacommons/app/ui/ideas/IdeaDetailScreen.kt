package com.ideacommons.app.ui.ideas

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ideacommons.app.data.model.CreativeCommonsLicense
import com.ideacommons.app.data.model.Idea
import com.ideacommons.app.data.repository.CommentGroup
import com.ideacommons.app.ui.components.ErrorView
import com.ideacommons.app.ui.components.IdeaTagChip
import com.ideacommons.app.ui.components.LoadingIndicator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Idea detail screen showing full idea content, license info, contact/group link,
 * and threaded comments.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaDetailScreen(
    ideaId: String,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: IdeaDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(ideaId) {
        viewModel.loadIdea(ideaId)
    }

    LaunchedEffect(uiState.commentError) {
        uiState.commentError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearCommentError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("创意详情") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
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
            uiState.idea != null -> {
                IdeaDetailContent(
                    idea = uiState.idea!!,
                    commentGroups = uiState.commentGroups,
                    isLoadingComments = uiState.isLoadingComments,
                    isSubmittingComment = uiState.isSubmittingComment,
                    isLoggedIn = uiState.isLoggedIn,
                    currentUserName = uiState.currentUserName,
                    currentUserId = uiState.currentUserId,
                    onCommentSubmit = { content, parentId ->
                        viewModel.submitComment(content, parentId)
                    },
                    onNavigateToLogin = onNavigateToLogin,
                    onRefreshComments = { viewModel.loadComments(ideaId) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

/**
 * Scrollable content for the idea detail, organized into sections.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdeaDetailContent(
    idea: Idea,
    commentGroups: List<CommentGroup>,
    isLoadingComments: Boolean,
    isSubmittingComment: Boolean,
    isLoggedIn: Boolean,
    currentUserName: String,
    currentUserId: String?,
    onCommentSubmit: (String, String?) -> Unit,
    onNavigateToLogin: () -> Unit,
    onRefreshComments: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // =====================================================================
        // Header: Title, author, date
        // =====================================================================
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = idea.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = idea.authorName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (idea.createdAt != null) {
                    Text(
                        text = " · ${formatDate(idea.createdAt.toDate())}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tags
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                idea.tags.forEach { tag ->
                    IdeaTagChip(tagName = tag)
                }
            }
        }

        // =====================================================================
        // License section
        // =====================================================================
        LicenseSection(license = idea.licenseEnum)

        // =====================================================================
        // Summary section
        // =====================================================================
        SectionCard(title = "核心概述") {
            Text(
                text = idea.summary,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // =====================================================================
        // Detailed description (optional)
        // =====================================================================
        if (idea.detailedDescription.isNotBlank()) {
            SectionCard(title = "执行设想") {
                Text(
                    text = idea.detailedDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // =====================================================================
        // Contact / Group link section
        // =====================================================================
        SectionCard(title = "加入团队") {
            if (idea.contactLink.isNotBlank()) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(idea.contactLink))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Groups, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("对此感兴趣？加入群组")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Chat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "作者暂未公开联系方式，可以先在评论区留言",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // =====================================================================
        // License protection notice
        // =====================================================================
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "本创意核心概述受所选协议保护，使用前请遵守条款。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "点击查看 ${idea.licenseEnum.displayName} 完整协议",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(idea.licenseEnum.url))
                                context.startActivity(intent)
                            }
                            .padding(top = 4.dp)
                    )
                }
            }
        }

        // =====================================================================
        // Comments section
        // =====================================================================
        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        CommentsSection(
            commentGroups = commentGroups,
            isLoadingComments = isLoadingComments,
            isSubmittingComment = isSubmittingComment,
            isLoggedIn = isLoggedIn,
            currentUserName = currentUserName,
            onCommentSubmit = onCommentSubmit,
            onNavigateToLogin = onNavigateToLogin,
            onRefresh = onRefreshComments
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * License display section with icon, name, description, and link.
 */
@Composable
private fun LicenseSection(license: CreativeCommonsLicense) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CC icon badge
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "CC",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = license.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = license.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Reusable section card with a title header.
 */
@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

// =============================================================================
// Comments
// =============================================================================

@Composable
private fun CommentsSection(
    commentGroups: List<CommentGroup>,
    isLoadingComments: Boolean,
    isSubmittingComment: Boolean,
    isLoggedIn: Boolean,
    currentUserName: String,
    onCommentSubmit: (String, String?) -> Unit,
    onNavigateToLogin: () -> Unit,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "评论",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Comment composer
        if (isLoggedIn) {
            CommentComposer(
                onSubmit = { content -> onCommentSubmit(content, null) },
                isSubmitting = isSubmittingComment,
                placeholder = "写下你的想法..."
            )
        } else {
            OutlinedButton(
                onClick = onNavigateToLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("登录后发表评论")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Comments list
        when {
            isLoadingComments -> {
                LoadingIndicator(message = "加载评论中...")
            }
            commentGroups.isEmpty() -> {
                Text(
                    text = "暂无评论，来发表第一条评论吧",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            else -> {
                commentGroups.forEach { group ->
                    CommentCard(
                        authorName = group.comment.authorName,
                        content = group.comment.content,
                        timestamp = group.comment.createdAt?.toDate(),
                        isTopLevel = true,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Replies
                    group.replies.forEach { reply ->
                        CommentCard(
                            authorName = reply.authorName,
                            content = reply.content,
                            timestamp = reply.createdAt?.toDate(),
                            isTopLevel = false,
                            modifier = Modifier.padding(start = 32.dp, bottom = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentComposer(
    onSubmit: (String) -> Unit,
    isSubmitting: Boolean,
    placeholder: String = "写下你的评论..."
) {
    var text by remember { mutableStateOf("") }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(placeholder) },
            minLines = 1,
            maxLines = 4,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = {
                if (text.isNotBlank() && !isSubmitting) {
                    onSubmit(text.trim())
                    text = ""
                }
            },
            enabled = text.isNotBlank() && !isSubmitting
        ) {
            Icon(
                imageVector = Icons.Filled.Send,
                contentDescription = "发送",
                tint = if (text.isNotBlank()) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun CommentCard(
    authorName: String,
    content: String,
    timestamp: Date?,
    isTopLevel: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isTopLevel) {
                Icon(
                    imageVector = Icons.Outlined.Link,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = authorName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (timestamp != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatDate(timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/** Formats a Date as "yyyy-MM-dd HH:mm". */
private fun formatDate(date: Date): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(date)
}
