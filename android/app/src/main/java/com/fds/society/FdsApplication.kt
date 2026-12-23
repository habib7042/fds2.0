package com.fds.society

import android.app.Application
import com.fds.society.core.SessionManager
import com.fds.society.data.ApiClient

class FdsApplication : Application() {
    lateinit var sessionManager: SessionManager
        private set
    lateinit var apiClient: ApiClient
        private set

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        apiClient = ApiClient(sessionManager)
    }
}
