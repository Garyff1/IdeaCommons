package com.ideacommons.app.data.repository

/**
 * Generic wrapper for repository operation results.
 * Provides a consistent way to handle loading, success, and error states across the app.
 *
 * @param T The type of data returned on success.
 */
sealed class RepositoryResult<out T> {
    data class Success<T>(val data: T) : RepositoryResult<T>()
    data class Error(val message: String, val exception: Throwable? = null) : RepositoryResult<Nothing>()
    data object Loading : RepositoryResult<Nothing>()
}
