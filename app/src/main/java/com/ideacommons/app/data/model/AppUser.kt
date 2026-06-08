package com.ideacommons.app.data.model

import com.google.firebase.Timestamp

/**
 * User profile data stored in the "users" Firestore collection.
 *
 * @property id Firebase Auth UID (matches Authentication user ID).
 * @property displayName User's chosen display name.
 * @property email Email address from Firebase Auth.
 * @property photoUrl Optional profile photo URL.
 * @property createdAt Account creation timestamp.
 */
data class AppUser(
    val id: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val createdAt: Timestamp? = null
)
