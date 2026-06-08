package com.ideacommons.app

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Application class for Idea Commons.
 * Initializes Firebase and provides application-level configuration.
 */
class IdeaCommonsApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        FirebaseApp.initializeApp(this)
    }

    companion object {
        lateinit var instance: IdeaCommonsApp
            private set
    }
}
