package com.ideacommons.app.util

/**
 * Application-wide constants.
 */
object Constants {

    /** SharedPreferences / DataStore key for first-launch flag. */
    const val PREFS_FIRST_LAUNCH = "first_launch_completed"

    /** Firestore collection names. */
    const val COLLECTION_IDEAS = "ideas"
    const val COLLECTION_USERS = "users"
    const val SUB_COLLECTION_COMMENTS = "comments"

    /** Default display name for users who haven't set one. */
    const val DEFAULT_DISPLAY_NAME = "匿名用户"

    /** Maximum length for comment text. */
    const val MAX_COMMENT_LENGTH = 1000

    /** Maximum length for idea summary. */
    const val MAX_SUMMARY_LENGTH = 5000

    /** Maximum length for detailed description. */
    const val MAX_DETAIL_LENGTH = 20000
}
