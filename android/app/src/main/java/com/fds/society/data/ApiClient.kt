package com.fds.society.data

import com.fds.society.BuildConfig
import com.fds.society.core.SessionManager
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(private val sessionManager: SessionManager) {
    val cookieJar = PersistentCookieJar(sessionManager)
    private val gson = Gson()

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val builder = original.newBuilder()
            .header("Accept", "application/json")

        // Always attach admin Bearer token for /api/admin/* endpoints
        // (matching commit cd81a36 fix for finance adjustment form).
        if (path.startsWith("/api/admin/")) {
            val token = sessionManager.adminToken
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
        }
        chain.proceed(builder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    val api: FdsApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(FdsApiService::class.java)

    fun <T> extractError(response: Response<T>, fallback: String = "একটি সমস্যা হয়েছে"): String {
        val raw = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!raw.isNullOrBlank()) {
            try {
                val err = gson.fromJson(raw, ApiErrorResponse::class.java)
                if (!err?.error.isNullOrBlank()) return err.error!!
                if (!err?.message.isNullOrBlank()) return err.message!!
            } catch (_: Exception) {
            }
        }
        return when (response.code()) {
            401 -> "অননুমোদিত অ্যাক্সেস — আবার লগইন করুন"
            404 -> "তথ্য পাওয়া যায়নি"
            in 500..599 -> "সার্ভারে সমস্যা হয়েছে (${response.code()})"
            else -> fallback
        }
    }
}
