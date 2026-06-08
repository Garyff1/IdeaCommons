package com.ideacommons.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.ideacommons.app.data.model.Comment
import com.ideacommons.app.data.remote.FirebaseDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository for managing comments on ideas.
 * Each comment belongs to a specific idea's sub-collection in Firestore.
 */
class CommentRepository(private val dataSource: FirebaseDataSource = FirebaseDataSource()) {

    /**
     * Observes all comments for a given idea as a Flow.
     * Emits updated lists on each fetch.
     */
    fun observeComments(ideaId: String): Flow<RepositoryResult<List<Comment>>> = flow {
        emit(RepositoryResult.Loading)
        try {
            val snapshots = dataSource.getCommentSnapshots(ideaId)
            val comments = snapshots.mapNotNull { it.toComment() }
            emit(RepositoryResult.Success(comments))
        } catch (e: Exception) {
            emit(RepositoryResult.Error("获取评论失败: ${e.localizedMessage}", e))
        }
    }

    /**
     * Adds a comment to an idea.
     *
     * @param ideaId The parent idea's document ID.
     * @param content Comment text.
     * @param authorId Firebase Auth UID.
     * @param authorName Display name.
     * @param parentId Null for top-level, or another comment's ID for a reply.
     * @return The generated comment document ID on success.
     */
    suspend fun addComment(
        ideaId: String,
        content: String,
        authorId: String,
        authorName: String,
        parentId: String? = null
    ): RepositoryResult<String> {
        return try {
            if (content.isBlank()) return RepositoryResult.Error("评论内容不能为空")
            if (authorId.isBlank()) return RepositoryResult.Error("请先登录")

            val data = mapOf<String, Any?>(
                "content" to content.trim(),
                "authorId" to authorId,
                "authorName" to authorName,
                "parentId" to (parentId ?: ""),
                "createdAt" to Timestamp.now()
            )
            val docId = dataSource.addComment(ideaId, data)
            RepositoryResult.Success(docId)
        } catch (e: Exception) {
            RepositoryResult.Error("发表评论失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Fetches all top-level comments for an idea and groups their replies.
     * Useful for displaying threaded comments in the UI.
     */
    suspend fun getGroupedComments(ideaId: String): RepositoryResult<List<CommentGroup>> {
        return try {
            val snapshots = dataSource.getCommentSnapshots(ideaId)
            val allComments = snapshots.mapNotNull { it.toComment() }

            val topLevel = allComments.filter { it.isTopLevel }
            val topLevelIds = topLevel.map { it.id }.toSet()

            // Replies are comments whose parentId matches a top-level comment ID
            val replies = allComments.filter { !it.isTopLevel && it.parentId in topLevelIds }

            // Orphan replies (parent comment not found) are treated as top-level
            val orphanReplies = allComments.filter { !it.isTopLevel && it.parentId !in topLevelIds }

            val groups = topLevel.map { comment ->
                CommentGroup(
                    comment = comment,
                    replies = replies.filter { it.parentId == comment.id }
                )
            }

            // Append orphan replies as standalone entries
            val allGroups = groups + orphanReplies.map {
                CommentGroup(comment = it, replies = emptyList())
            }

            RepositoryResult.Success(allGroups.sortedBy { it.comment.createdAt?.toDate()?.time ?: 0L })
        } catch (e: Exception) {
            RepositoryResult.Error("获取评论失败: ${e.localizedMessage}", e)
        }
    }
}

/**
 * Groups a top-level comment with its nested replies.
 */
data class CommentGroup(
    val comment: Comment,
    val replies: List<Comment>
)

/**
 * Converts a Firestore DocumentSnapshot to a [Comment] domain object.
 */
private fun DocumentSnapshot.toComment(): Comment? {
    val data = data ?: return null
    return try {
        Comment(
            id = id,
            content = data["content"] as? String ?: "",
            authorId = data["authorId"] as? String ?: "",
            authorName = data["authorName"] as? String ?: "",
            parentId = data["parentId"] as? String?,
            createdAt = data["createdAt"] as? Timestamp
        )
    } catch (e: Exception) {
        null
    }
}
