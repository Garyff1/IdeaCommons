package com.ideacommons.app.data.model

import com.google.firebase.Timestamp

/**
 * Comment data model stored as a sub-collection under each idea document.
 * Supports one level of nested replies via [parentId].
 *
 * @property id Firestore document ID (auto-generated).
 * @property content The comment text.
 * @property authorId Firebase Auth UID of the commenter.
 * @property authorName Display name of the commenter.
 * @property parentId Null for top-level comments; set to another comment's ID for replies.
 * @property createdAt Firestore server timestamp.
 */
data class Comment(
    val id: String = "",
    val content: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val parentId: String? = null,
    val createdAt: Timestamp? = null
) {
    /** True if this is a top-level comment (not a reply). */
    val isTopLevel: Boolean get() = parentId == null || parentId.isEmpty()
}
