package com.ideacommons.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.ideacommons.app.data.model.CreativeCommonsLicense
import com.ideacommons.app.data.model.Idea
import com.ideacommons.app.data.remote.FirebaseDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

/**
 * Repository for managing Idea data.
 * Abstracts the Firebase data source and provides domain-level operations.
 * Follows the single-source-of-truth pattern.
 */
class IdeaRepository(private val dataSource: FirebaseDataSource = FirebaseDataSource()) {

    /**
     * Observes all ideas as a Flow. Emits updated lists on each fetch.
     * Handles loading, success, and error states.
     */
    fun observeAllIdeas(): Flow<RepositoryResult<List<Idea>>> = flow {
        emit(RepositoryResult.Loading)
        try {
            val snapshots = dataSource.getAllIdeaSnapshots()
            val ideas = snapshots.mapNotNull { it.toIdea() }
            emit(RepositoryResult.Success(ideas))
        } catch (e: Exception) {
            emit(RepositoryResult.Error("获取创意列表失败: ${e.localizedMessage}", e))
        }
    }

    /**
     * Fetches a single idea by its document ID.
     */
    suspend fun getIdeaById(ideaId: String): RepositoryResult<Idea> {
        return try {
            val doc = dataSource.ideasCollection.document(ideaId).get().await()
            if (doc.exists()) {
                val idea = doc.toIdea() ?: return RepositoryResult.Error("数据解析失败")
                RepositoryResult.Success(idea)
            } else {
                RepositoryResult.Error("创意不存在")
            }
        } catch (e: Exception) {
            RepositoryResult.Error("获取创意详情失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Fetches all ideas authored by a specific user.
     */
    suspend fun getIdeasByAuthor(authorId: String): RepositoryResult<List<Idea>> {
        return try {
            val snapshots = dataSource.getIdeasByAuthor(authorId)
            val ideas = snapshots.mapNotNull { it.toIdea() }
            RepositoryResult.Success(ideas)
        } catch (e: Exception) {
            RepositoryResult.Error("获取用户创意失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Submits a new idea to Firestore.
     * Returns the generated document ID on success.
     */
    suspend fun createIdea(
        title: String,
        tags: List<String>,
        summary: String,
        license: CreativeCommonsLicense,
        detailedDescription: String,
        contactLink: String,
        authorId: String,
        authorName: String
    ): RepositoryResult<String> {
        return try {
            if (title.isBlank()) return RepositoryResult.Error("标题不能为空")
            if (summary.isBlank()) return RepositoryResult.Error("核心概述不能为空")

            val data = mapOf<String, Any?>(
                "title" to title.trim(),
                "tags" to tags,
                "summary" to summary.trim(),
                "license" to license.code,
                "detailedDescription" to detailedDescription.trim(),
                "contactLink" to contactLink.trim(),
                "authorId" to authorId,
                "authorName" to authorName,
                "createdAt" to Timestamp.now(),
                "updatedAt" to Timestamp.now()
            )
            val docId = dataSource.addIdea(data)
            RepositoryResult.Success(docId)
        } catch (e: Exception) {
            RepositoryResult.Error("提交创意失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Exports all ideas as a JSON string for the data export feature.
     * Returns the JSON string on success.
     */
    suspend fun exportAllIdeasAsJson(): RepositoryResult<String> {
        return try {
            val snapshots = dataSource.getAllIdeaSnapshots()
            val jsonList = snapshots.mapNotNull { doc ->
                val idea = doc.toIdea() ?: return@mapNotNull null
                mapOf(
                    "id" to idea.id,
                    "title" to idea.title,
                    "tags" to idea.tags,
                    "summary" to idea.summary,
                    "license" to idea.license,
                    "authorName" to idea.authorName,
                    "createdAt" to (idea.createdAt?.toDate()?.time ?: 0L)
                )
            }
            val gson = com.google.gson.GsonBuilder().setPrettyPrinting().create()
            val json = gson.toJson(jsonList)
            RepositoryResult.Success(json)
        } catch (e: Exception) {
            RepositoryResult.Error("导出失败: ${e.localizedMessage}", e)
        }
    }
}

// --- Extension functions for mapping Firestore documents ---

/**
 * Converts a Firestore DocumentSnapshot to an [Idea] domain object.
 * Returns null if the document data is null or required fields are missing.
 */
private fun DocumentSnapshot.toIdea(): Idea? {
    val data = data ?: return null
    return try {
        Idea(
            id = id,
            title = data["title"] as? String ?: "",
            tags = (data["tags"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            summary = data["summary"] as? String ?: "",
            license = data["license"] as? String ?: CreativeCommonsLicense.CC_BY_SA_40.code,
            detailedDescription = data["detailedDescription"] as? String ?: "",
            contactLink = data["contactLink"] as? String ?: "",
            authorId = data["authorId"] as? String ?: "",
            authorName = data["authorName"] as? String ?: "",
            createdAt = data["createdAt"] as? Timestamp,
            updatedAt = data["updatedAt"] as? Timestamp
        )
    } catch (e: Exception) {
        null
    }
}

