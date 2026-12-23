package com.fds.society.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fds.society.core.SessionManager
import com.fds.society.data.ApiClient
import com.fds.society.data.CreateCommentRequest
import com.fds.society.data.CreateLoanRequest
import com.fds.society.data.LikePostRequest
import com.fds.society.data.LoanDto
import com.fds.society.data.MemberDto
import com.fds.society.data.PollDto
import com.fds.society.data.PostDto
import com.fds.society.data.VotePollRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

data class MemberUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val member: MemberDto? = null,
    val loans: List<LoanDto> = emptyList(),
    val posts: List<PostDto> = emptyList(),
    val polls: List<PollDto> = emptyList(),
    val error: String? = null,
    val message: String? = null,
    val unauthorized: Boolean = false
)

class MemberViewModel(
    private val apiClient: ApiClient,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemberUiState())
    val uiState: StateFlow<MemberUiState> = _uiState.asStateFlow()

    val currentMemberId: String
        get() = _uiState.value.member?.id ?: sessionManager.memberId.orEmpty()

    fun loadAll() {
        val account = sessionManager.memberAccount ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val memberRes = apiClient.api.getMember(account)
                if (memberRes.code() == 401) {
                    _uiState.update { it.copy(isLoading = false, unauthorized = true) }
                    return@launch
                }
                val member = if (memberRes.isSuccessful) memberRes.body() else null
                if (member != null) {
                    sessionManager.memberId = member.id
                    sessionManager.memberName = member.name
                }

                val loans = try {
                    apiClient.api.getMemberLoans().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val posts = try {
                    apiClient.api.getPosts().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val polls = try {
                    apiClient.api.getCommunityPolls().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        member = member ?: it.member,
                        loans = loans,
                        posts = posts,
                        polls = polls,
                        error = if (member == null) apiClient.extractError(memberRes, "তথ্য লোড করতে ব্যর্থ হয়েছে") else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "সংযোগ সমস্যা: ${e.localizedMessage ?: "পুনরায় চেষ্টা করুন"}"
                    )
                }
            }
        }
    }

    fun applyLoan(amountText: String, purpose: String, onSuccess: () -> Unit) {
        val amount = amountText.trim().toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _uiState.update { it.copy(error = "সঠিক লোনের পরিমাণ লিখুন") }
            return
        }
        if (purpose.trim().isEmpty()) {
            _uiState.update { it.copy(error = "লোনের উদ্দেশ্য লিখুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.createLoan(CreateLoanRequest(amount, purpose.trim()))
                if (res.isSuccessful && res.body() != null) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            loans = listOf(res.body()!!) + it.loans,
                            message = "লোনের আবেদন সফলভাবে জমা হয়েছে"
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(isSubmitting = false, error = apiClient.extractError(res, "আবেদন ব্যর্থ হয়েছে"))
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun createPost(context: Context, content: String, imageUri: Uri?, onSuccess: () -> Unit) {
        if (content.trim().isEmpty() && imageUri == null) {
            _uiState.update { it.copy(error = "পোস্টের লেখা অথবা ছবি যুক্ত করুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val contentBody = content.trim().toRequestBody("text/plain".toMediaTypeOrNull())
                val imagePart = imageUri?.let { uriToMultipart(context, it, "image") }
                val res = apiClient.api.createPost(contentBody, imagePart)
                if (res.isSuccessful && res.body() != null) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            posts = listOf(res.body()!!) + it.posts,
                            message = "পোস্ট প্রকাশিত হয়েছে"
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(isSubmitting = false, error = apiClient.extractError(res, "পোস্ট করতে ব্যর্থ"))
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun toggleLike(postId: String) {
        val memberId = currentMemberId
        if (memberId.isEmpty()) return
        viewModelScope.launch {
            try {
                val res = apiClient.api.toggleLike(postId, LikePostRequest(memberId))
                if (res.isSuccessful) {
                    val refresh = apiClient.api.getPosts()
                    if (refresh.isSuccessful && refresh.body() != null) {
                        _uiState.update { it.copy(posts = refresh.body()!!) }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun addComment(postId: String, content: String, onDone: () -> Unit) {
        val memberId = currentMemberId
        if (memberId.isEmpty() || content.trim().isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            try {
                val res = apiClient.api.addComment(postId, CreateCommentRequest(content.trim(), memberId))
                if (res.isSuccessful) {
                    val refresh = apiClient.api.getPosts()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            posts = refresh.body() ?: it.posts,
                            message = "মন্তব্য যুক্ত হয়েছে"
                        )
                    }
                    onDone()
                } else {
                    _uiState.update {
                        it.copy(isSubmitting = false, error = apiClient.extractError(res))
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun votePoll(pollId: String, optionId: String) {
        val memberId = currentMemberId
        if (memberId.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.votePoll(pollId, VotePollRequest(memberId, optionId))
                if (res.isSuccessful) {
                    val refresh = apiClient.api.getCommunityPolls()
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            polls = refresh.body() ?: it.polls,
                            message = "আপনার ভোট গৃহীত হয়েছে"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isSubmitting = false, error = apiClient.extractError(res, "ভোট দেওয়া যায়নি"))
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun updateProfile(
        context: Context,
        fields: Map<String, String>,
        profileImageUri: Uri?,
        nomineeImageUri: Uri?,
        onSuccess: () -> Unit
    ) {
        val account = sessionManager.memberAccount ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val partMap = HashMap<String, RequestBody>()
                fields.forEach { (key, value) ->
                    partMap[key] = value.trim().toRequestBody("text/plain".toMediaTypeOrNull())
                }
                val profilePart = profileImageUri?.let { uriToMultipart(context, it, "profileImage") }
                val nomineePart = nomineeImageUri?.let { uriToMultipart(context, it, "nomineeImage") }
                val res = apiClient.api.updateMemberProfile(
                    accountNumber = account,
                    fields = partMap,
                    profileImage = profilePart,
                    nomineeImage = nomineePart
                )
                if (res.isSuccessful) {
                    loadAll()
                    _uiState.update { it.copy(isSubmitting = false, message = "প্রোফাইল সফলভাবে আপডেট হয়েছে") }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(isSubmitting = false, error = apiClient.extractError(res, "প্রোফাইল আপডেট ব্যর্থ"))
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, message = null) }
    }

    private fun uriToMultipart(context: Context, uri: Uri, fieldName: String): MultipartBody.Part? {
        return try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            var fileName = "upload-${System.currentTimeMillis()}.jpg"
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) fileName = c.getString(idx) ?: fileName
                }
            }
            val body = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData(fieldName, fileName, body)
        } catch (_: Exception) {
            null
        }
    }
}
