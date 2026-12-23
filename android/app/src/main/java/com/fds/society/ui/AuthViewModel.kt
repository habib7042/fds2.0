package com.fds.society.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fds.society.core.SessionManager
import com.fds.society.core.SessionRole
import com.fds.society.data.AdminLoginRequest
import com.fds.society.data.ApiClient
import com.fds.society.data.MemberLoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val memberCount: Int? = null,
    val sessionRole: SessionRole = SessionRole.NONE
)

class AuthViewModel(
    private val apiClient: ApiClient,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(sessionRole = sessionManager.currentRole())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        fetchStats()
    }

    fun fetchStats() {
        viewModelScope.launch {
            try {
                val res = apiClient.api.getStats()
                if (res.isSuccessful) {
                    res.body()?.let { stats ->
                        _uiState.update { it.copy(memberCount = stats.count) }
                    }
                }
            } catch (_: Exception) {
                // Non-fatal on login screen
            }
        }
    }

    fun loginMember(phone: String, pin: String, onSuccess: () -> Unit) {
        val cleanPhone = phone.trim()
        val cleanPin = pin.trim()
        if (cleanPhone.isEmpty() || cleanPin.isEmpty()) {
            _uiState.update { it.copy(error = "মোবাইল নম্বর এবং পিন লিখুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val res = apiClient.api.memberLogin(MemberLoginRequest(cleanPhone, cleanPin))
                if (res.isSuccessful && res.body() != null) {
                    val member = res.body()!!.member
                    sessionManager.saveMemberSession(
                        id = member.id,
                        accountNumber = member.accountNumber,
                        name = member.name
                    )
                    _uiState.update {
                        it.copy(isLoading = false, sessionRole = SessionRole.MEMBER)
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = apiClient.extractError(res, "লগইন ব্যর্থ হয়েছে। মোবাইল বা পিন যাচাই করুন।")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "ইন্টারনেট সংযোগ যাচাই করুন (${e.localizedMessage ?: "error"})"
                    )
                }
            }
        }
    }

    fun loginAdmin(username: String, password: String, onSuccess: () -> Unit) {
        val cleanUser = username.trim()
        val cleanPass = password
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            _uiState.update { it.copy(error = "ইউজারনেম এবং পাসওয়ার্ড লিখুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val res = apiClient.api.adminLogin(AdminLoginRequest(cleanUser, cleanPass))
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    sessionManager.saveAdminSession(
                        token = body.token,
                        id = body.admin.id,
                        name = body.admin.name
                    )
                    _uiState.update {
                        it.copy(isLoading = false, sessionRole = SessionRole.ADMIN)
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = apiClient.extractError(res, "ভুল ইউজারনেম বা পাসওয়ার্ড")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "ইন্টারনেট সংযোগ যাচাই করুন (${e.localizedMessage ?: "error"})"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun logout() {
        sessionManager.clearAll()
        apiClient.cookieJar.clear()
        _uiState.update { it.copy(sessionRole = SessionRole.NONE, error = null) }
    }
}
