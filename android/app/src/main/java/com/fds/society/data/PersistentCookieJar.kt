package com.fds.society.data

import com.fds.society.core.SessionManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/**
 * Persists the HttpOnly `member_session` cookie across app restarts
 * so member dashboard, loans, profile updates, and community routes stay authenticated.
 */
class PersistentCookieJar(private val sessionManager: SessionManager) : CookieJar {
    private val cache = mutableListOf<Cookie>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookies.forEach { cookie ->
            cache.removeAll { it.name == cookie.name && it.domain == cookie.domain }
            cache.add(cookie)
            if (cookie.name == MEMBER_COOKIE_NAME) {
                sessionManager.memberSessionCookie = cookie.value
                sessionManager.memberCookieExpiry = cookie.expiresAt
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        cache.removeAll { it.expiresAt < now }
        if (cache.none { it.name == MEMBER_COOKIE_NAME }) {
            val savedValue = sessionManager.memberSessionCookie
            val savedExpiry = sessionManager.memberCookieExpiry
            if (!savedValue.isNullOrBlank() && (savedExpiry == 0L || savedExpiry > now)) {
                val restored = Cookie.Builder()
                    .name(MEMBER_COOKIE_NAME)
                    .value(savedValue)
                    .domain(url.host)
                    .path("/")
                    .expiresAt(if (savedExpiry > now) savedExpiry else now + 24 * 60 * 60 * 1000L)
                    .httpOnly()
                    .secure()
                    .build()
                cache.add(restored)
            }
        }
        return cache.filter { it.matches(url) }
    }

    fun clear() {
        cache.clear()
        sessionManager.memberSessionCookie = null
        sessionManager.memberCookieExpiry = 0L
    }

    companion object {
        const val MEMBER_COOKIE_NAME = "member_session"
    }
}
