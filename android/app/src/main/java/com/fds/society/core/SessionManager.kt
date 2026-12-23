package com.fds.society.core

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SessionRole {
    NONE, MEMBER, ADMIN
}

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("fds_session_prefs", Context.MODE_PRIVATE)

    private val _darkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, false))
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    var adminToken: String?
        get() = prefs.getString(KEY_ADMIN_TOKEN, null)
        set(value) { prefs.edit().putString(KEY_ADMIN_TOKEN, value).apply() }

    var adminName: String?
        get() = prefs.getString(KEY_ADMIN_NAME, null)
        set(value) { prefs.edit().putString(KEY_ADMIN_NAME, value).apply() }

    var adminId: String?
        get() = prefs.getString(KEY_ADMIN_ID, null)
        set(value) { prefs.edit().putString(KEY_ADMIN_ID, value).apply() }

    var memberId: String?
        get() = prefs.getString(KEY_MEMBER_ID, null)
        set(value) { prefs.edit().putString(KEY_MEMBER_ID, value).apply() }

    var memberAccount: String?
        get() = prefs.getString(KEY_MEMBER_ACCOUNT, null)
        set(value) { prefs.edit().putString(KEY_MEMBER_ACCOUNT, value).apply() }

    var memberName: String?
        get() = prefs.getString(KEY_MEMBER_NAME, null)
        set(value) { prefs.edit().putString(KEY_MEMBER_NAME, value).apply() }

    var memberSessionCookie: String?
        get() = prefs.getString(KEY_MEMBER_COOKIE, null)
        set(value) { prefs.edit().putString(KEY_MEMBER_COOKIE, value).apply() }

    var memberCookieExpiry: Long
        get() = prefs.getLong(KEY_MEMBER_COOKIE_EXP, 0L)
        set(value) { prefs.edit().putLong(KEY_MEMBER_COOKIE_EXP, value).apply() }

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
        _darkTheme.value = enabled
    }

    fun saveAdminSession(token: String, id: String, name: String) {
        clearMemberSession()
        prefs.edit()
            .putString(KEY_ADMIN_TOKEN, token)
            .putString(KEY_ADMIN_ID, id)
            .putString(KEY_ADMIN_NAME, name)
            .apply()
    }

    fun saveMemberSession(id: String, accountNumber: String, name: String) {
        clearAdminSession()
        prefs.edit()
            .putString(KEY_MEMBER_ID, id)
            .putString(KEY_MEMBER_ACCOUNT, accountNumber)
            .putString(KEY_MEMBER_NAME, name)
            .apply()
    }

    fun clearAdminSession() {
        prefs.edit()
            .remove(KEY_ADMIN_TOKEN)
            .remove(KEY_ADMIN_ID)
            .remove(KEY_ADMIN_NAME)
            .apply()
    }

    fun clearMemberSession() {
        prefs.edit()
            .remove(KEY_MEMBER_ID)
            .remove(KEY_MEMBER_ACCOUNT)
            .remove(KEY_MEMBER_NAME)
            .remove(KEY_MEMBER_COOKIE)
            .remove(KEY_MEMBER_COOKIE_EXP)
            .apply()
    }

    fun clearAll() {
        clearAdminSession()
        clearMemberSession()
    }

    fun currentRole(): SessionRole {
        return when {
            !adminToken.isNullOrBlank() -> SessionRole.ADMIN
            !memberAccount.isNullOrBlank() &&
                !memberSessionCookie.isNullOrBlank() &&
                (memberCookieExpiry == 0L || memberCookieExpiry > System.currentTimeMillis()) -> SessionRole.MEMBER
            else -> SessionRole.NONE
        }
    }

    companion object {
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_ADMIN_TOKEN = "admin_token"
        private const val KEY_ADMIN_ID = "admin_id"
        private const val KEY_ADMIN_NAME = "admin_name"
        private const val KEY_MEMBER_ID = "member_id"
        private const val KEY_MEMBER_ACCOUNT = "member_account"
        private const val KEY_MEMBER_NAME = "member_name"
        private const val KEY_MEMBER_COOKIE = "member_session_cookie"
        private const val KEY_MEMBER_COOKIE_EXP = "member_session_cookie_exp"
    }
}
