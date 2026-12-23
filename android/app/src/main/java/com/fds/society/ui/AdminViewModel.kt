package com.fds.society.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fds.society.core.BanglaUtils
import com.fds.society.core.SessionManager
import com.fds.society.data.ApiClient
import com.fds.society.data.CreateAdjustmentRequest
import com.fds.society.data.CreateContributionRequest
import com.fds.society.data.CreateInvestmentRequest
import com.fds.society.data.CreateMemberRequest
import com.fds.society.data.CreatePollRequest
import com.fds.society.data.FundAdjustmentDto
import com.fds.society.data.InvestmentDto
import com.fds.society.data.LoanDto
import com.fds.society.data.MemberDto
import com.fds.society.data.PollDto
import com.fds.society.data.UpdateInvestmentStatusRequest
import com.fds.society.data.UpdateLoanStatusRequest
import com.fds.society.data.UpdatePollStatusRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminPaymentStats(
    val currentMonth: String = "",
    val currentYear: Int = 0,
    val paidMembers: Int = 0,
    val unpaidMembers: Int = 0,
    val currentMonthAmount: Double = 0.0,
    val totalFundContributions: Double = 0.0,
    val totalFundNetAdjustments: Double = 0.0,
    val totalBalance: Double = 0.0
)

data class AdminUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val adminName: String = "Admin",
    val members: List<MemberDto> = emptyList(),
    val fundAdjustments: List<FundAdjustmentDto> = emptyList(),
    val loans: List<LoanDto> = emptyList(),
    val investments: List<InvestmentDto> = emptyList(),
    val polls: List<PollDto> = emptyList(),
    val stats: AdminPaymentStats = AdminPaymentStats(),
    val error: String? = null,
    val message: String? = null,
    val unauthorized: Boolean = false
)

class AdminViewModel(
    private val apiClient: ApiClient,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminUiState(adminName = sessionManager.adminName ?: "Admin")
    )
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val membersRes = apiClient.api.getAdminMembers()
                if (membersRes.code() == 401) {
                    _uiState.update { it.copy(isLoading = false, unauthorized = true) }
                    return@launch
                }
                val members = membersRes.takeIf { it.isSuccessful }?.body().orEmpty()
                val adjustments = try {
                    apiClient.api.getFundAdjustments().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val loans = try {
                    apiClient.api.getAdminLoans().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val investments = try {
                    apiClient.api.getInvestments().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val polls = try {
                    apiClient.api.getAdminPolls().takeIf { it.isSuccessful }?.body().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        adminName = sessionManager.adminName ?: "Admin",
                        members = members,
                        fundAdjustments = adjustments,
                        loans = loans,
                        investments = investments,
                        polls = polls,
                        stats = computeStats(members, adjustments),
                        error = if (!membersRes.isSuccessful) apiClient.extractError(membersRes) else null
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

    /**
     * Exact current-month stats in Asia/Dhaka matching commit 4b5d5dc.
     */
    private fun computeStats(
        members: List<MemberDto>,
        fundAdjustments: List<FundAdjustmentDto>
    ): AdminPaymentStats {
        val (currentMonth, currentYear) = BanglaUtils.currentMonthYearDhaka()
        var paid = 0
        var unpaid = 0
        var monthAmount = 0.0
        var totalContributions = 0.0
        var totalPersonalAdj = 0.0

        members.forEach { member ->
            val currentPayment = member.contributions.firstOrNull {
                it.month.padStart(2, '0') == currentMonth && it.year == currentYear
            }
            if (currentPayment != null) {
                paid++
                monthAmount += currentPayment.amount
            } else {
                unpaid++
            }
            totalContributions += member.contributions.sumOf { it.amount }
            totalPersonalAdj += member.adjustments.sumOf {
                if (it.type == "INTEREST") it.amount else -it.amount
            }
        }

        val globalAdj = fundAdjustments.sumOf {
            if (it.type == "INTEREST") it.amount else -it.amount
        }

        return AdminPaymentStats(
            currentMonth = currentMonth,
            currentYear = currentYear,
            paidMembers = paid,
            unpaidMembers = unpaid,
            currentMonthAmount = monthAmount,
            totalFundContributions = totalContributions,
            totalFundNetAdjustments = totalPersonalAdj + globalAdj,
            totalBalance = totalContributions + totalPersonalAdj + globalAdj
        )
    }

    fun addMember(name: String, phone: String, email: String, address: String, onSuccess: () -> Unit) {
        if (name.trim().isEmpty()) {
            _uiState.update { it.copy(error = "সদস্যের নাম লিখুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.createMember(
                    CreateMemberRequest(
                        name = name.trim(),
                        phone = phone.trim().ifBlank { null },
                        email = email.trim().ifBlank { null },
                        address = address.trim().ifBlank { null }
                    )
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "নতুন সদস্য সফলভাবে যোগ করা হয়েছে") }
                    onSuccess()
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun addContribution(
        memberId: String,
        month: String,
        yearText: String,
        amountText: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        val year = yearText.trim().toIntOrNull()
        val amount = amountText.trim().toDoubleOrNull()
        if (memberId.isBlank() || year == null || amount == null || amount <= 0.0) {
            _uiState.update { it.copy(error = "সদস্য, বছর ও সঠিক টাকার পরিমাণ দিন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.createContribution(
                    CreateContributionRequest(
                        memberId = memberId,
                        month = month.padStart(2, '0'),
                        year = year,
                        amount = amount,
                        description = description.trim().ifBlank { null }
                    )
                )
                if (res.isSuccessful) {
                    _uiState.update {
                        it.copy(isSubmitting = false, message = "চাঁদা সফলভাবে জমা হয়েছে (SMS প্রেরণ প্রক্রিয়াধীন)")
                    }
                    onSuccess()
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    /**
     * Supports decimal amounts and sends admin Bearer auth header automatically (commit cd81a36).
     */
    fun addAdjustment(
        type: String,
        amountText: String,
        description: String,
        target: String,
        memberId: String?,
        onSuccess: () -> Unit
    ) {
        val amount = amountText.trim().toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _uiState.update { it.copy(error = "সঠিক পরিমাণ লিখুন (দশমিক সমর্থিত)") }
            return
        }
        if (target == "specific" && memberId.isNullOrBlank()) {
            _uiState.update { it.copy(error = "নির্দিষ্ট সদস্য নির্বাচন করুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.createAdjustment(
                    CreateAdjustmentRequest(
                        type = type,
                        amount = amount,
                        description = description.trim().ifBlank { null },
                        target = target,
                        memberId = if (target == "specific") memberId else null
                    )
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "হিসাব সমন্বয় সফলভাবে সম্পন্ন হয়েছে") }
                    onSuccess()
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun updateLoanStatus(loanId: String, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.updateLoanStatus(UpdateLoanStatusRequest(loanId, status))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "লোনের অবস্থা আপডেট হয়েছে") }
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun addInvestment(project: String, amountText: String, description: String, onSuccess: () -> Unit) {
        val amount = amountText.trim().toDoubleOrNull()
        if (project.trim().isEmpty() || amount == null || amount <= 0.0) {
            _uiState.update { it.copy(error = "প্রকল্পের নাম ও সঠিক টাকার পরিমাণ লিখুন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.createInvestment(
                    CreateInvestmentRequest(amount, project.trim(), description.trim().ifBlank { null })
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "বিনিয়োগ সফলভাবে যোগ হয়েছে") }
                    onSuccess()
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun markInvestmentReturned(investmentId: String, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.updateInvestmentStatus(
                    investmentId,
                    UpdateInvestmentStatusRequest(status)
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "বিনিয়োগের অবস্থা আপডেট হয়েছে") }
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun createPoll(question: String, options: List<String>, onSuccess: () -> Unit) {
        val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
        if (question.trim().isEmpty() || cleanOptions.size < 2) {
            _uiState.update { it.copy(error = "প্রশ্ন এবং কমপক্ষে ২টি অপশন দিন") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.createPoll(CreatePollRequest(question.trim(), cleanOptions))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "নতুন পোল তৈরি হয়েছে") }
                    onSuccess()
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun togglePollActive(pollId: String, active: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val res = apiClient.api.updatePollStatus(UpdatePollStatusRequest(pollId, active))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, message = "পোলের অবস্থা আপডেট হয়েছে") }
                    loadAll()
                } else {
                    _uiState.update { it.copy(isSubmitting = false, error = apiClient.extractError(res)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = e.localizedMessage) }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, message = null) }
    }
}
