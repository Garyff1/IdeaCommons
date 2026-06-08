package com.ideacommons.app.data.repository

import com.google.firebase.Timestamp
import com.ideacommons.app.data.model.AppUser
import com.ideacommons.app.data.remote.FirebaseDataSource

/**
 * Repository handling all authentication and user profile operations.
 * Manages Firebase Auth state and the Firestore "users" collection.
 */
class AuthRepository(private val dataSource: FirebaseDataSource = FirebaseDataSource()) {

    /** True if a user is currently signed in. */
    val isLoggedIn: Boolean get() = dataSource.isLoggedIn

    /** The current Firebase user's UID, or null if not signed in. */
    val currentUserId: String? get() = dataSource.currentUser?.uid

    /** The current Firebase user's display name, or empty string. */
    val currentUserName: String
        get() = dataSource.currentUser?.displayName
            ?: dataSource.currentUser?.email
            ?: "匿名用户"

    /** The current Firebase user's email, or null. */
    val currentUserEmail: String? get() = dataSource.currentUser?.email

    // --- Authentication ---

    /**
     * Registers a new user with email and password.
     * Automatically creates a user profile document in Firestore.
     */
    suspend fun register(email: String, password: String, displayName: String): RepositoryResult<AppUser> {
        return try {
            val firebaseUser = dataSource.registerWithEmail(email, password)
            val appUser = AppUser(
                id = firebaseUser.uid,
                displayName = displayName.trim(),
                email = email,
                createdAt = Timestamp.now()
            )
            // Save user profile to Firestore
            dataSource.setUserProfile(firebaseUser.uid, mapOf(
                "id" to appUser.id,
                "displayName" to appUser.displayName,
                "email" to appUser.email,
                "photoUrl" to "",
                "createdAt" to Timestamp.now()
            ))
            // Update Firebase Auth profile
            val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(displayName.trim())
                .build()
            firebaseUser.updateProfile(profileUpdates)

            RepositoryResult.Success(appUser)
        } catch (e: com.google.firebase.auth.FirebaseAuthUserCollisionException) {
            RepositoryResult.Error("该邮箱已被注册")
        } catch (e: com.google.firebase.auth.FirebaseAuthWeakPasswordException) {
            RepositoryResult.Error("密码强度不足，至少需要6位字符")
        } catch (e: Exception) {
            RepositoryResult.Error("注册失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Signs in with email and password.
     */
    suspend fun login(email: String, password: String): RepositoryResult<AppUser> {
        return try {
            val firebaseUser = dataSource.signInWithEmail(email, password)
            val appUser = AppUser(
                id = firebaseUser.uid,
                displayName = firebaseUser.displayName ?: email,
                email = email
            )
            RepositoryResult.Success(appUser)
        } catch (e: com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
            RepositoryResult.Error("邮箱或密码错误")
        } catch (e: com.google.firebase.auth.FirebaseAuthInvalidUserException) {
            RepositoryResult.Error("该邮箱未注册")
        } catch (e: Exception) {
            RepositoryResult.Error("登录失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Signs in anonymously. Useful for browsing and commenting without commitment.
     */
    suspend fun loginAnonymously(): RepositoryResult<AppUser> {
        return try {
            val firebaseUser = dataSource.signInAnonymously()
            val appUser = AppUser(
                id = firebaseUser.uid,
                displayName = "匿名用户"
            )
            RepositoryResult.Success(appUser)
        } catch (e: Exception) {
            RepositoryResult.Error("匿名登录失败: ${e.localizedMessage}", e)
        }
    }

    /** Signs out the current user. */
    fun logout() {
        dataSource.signOut()
    }

    // --- User Profiles ---

    /**
     * Fetches a user profile by their Auth UID.
     */
    suspend fun getUserProfile(userId: String): RepositoryResult<AppUser> {
        return try {
            val data = dataSource.getUserProfile(userId)
            if (data != null) {
                val user = AppUser(
                    id = userId,
                    displayName = data["displayName"] as? String ?: "",
                    email = data["email"] as? String ?: "",
                    photoUrl = data["photoUrl"] as? String ?: "",
                    createdAt = data["createdAt"] as? Timestamp
                )
                RepositoryResult.Success(user)
            } else {
                RepositoryResult.Error("用户不存在")
            }
        } catch (e: Exception) {
            RepositoryResult.Error("获取用户信息失败: ${e.localizedMessage}", e)
        }
    }

    /**
     * Updates the current user's display name.
     */
    suspend fun updateDisplayName(newName: String): RepositoryResult<Unit> {
        return try {
            val uid = currentUserId ?: return RepositoryResult.Error("未登录")
            val updates = mapOf("displayName" to newName.trim())
            dataSource.setUserProfile(uid, dataSource.getUserProfile(uid)?.plus(updates) ?: updates)
            dataSource.currentUser?.updateProfile(
                com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(newName.trim())
                    .build()
            )
            RepositoryResult.Success(Unit)
        } catch (e: Exception) {
            RepositoryResult.Error("更新昵称失败: ${e.localizedMessage}", e)
        }
    }
}
