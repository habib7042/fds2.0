package com.fds.society.data

import com.google.gson.annotations.SerializedName

// --- Auth ---
data class AdminLoginRequest(
    val username: String,
    val password: String
)

data class AdminInfo(
    val id: String = "",
    val username: String = "",
    val name: String = ""
)

data class AdminLoginResponse(
    val token: String = "",
    val admin: AdminInfo = AdminInfo()
)

data class MemberLoginRequest(
    val phone: String,
    val pin: String
)

data class MemberSummary(
    val id: String = "",
    val name: String = "",
    val accountNumber: String = ""
)

data class MemberLoginResponse(
    val message: String? = null,
    val member: MemberSummary = MemberSummary()
)

data class StatsResponse(
    val count: Int = 0
)

data class ApiErrorResponse(
    val error: String? = null,
    val message: String? = null
)

// --- Core Entities ---
data class ContributionDto(
    val id: String = "",
    val memberId: String = "",
    val month: String = "",
    val year: Int = 0,
    val amount: Double = 0.0,
    val paymentDate: String? = null,
    val description: String? = null,
    val createdAt: String? = null
)

data class AccountAdjustmentDto(
    val id: String = "",
    val memberId: String? = null,
    val type: String = "INTEREST", // "CHARGE" | "INTEREST"
    val amount: Double = 0.0,
    val date: String? = null,
    val description: String? = null,
    val createdAt: String? = null
)

data class FundAdjustmentDto(
    val id: String = "",
    val type: String = "INTEREST", // "CHARGE" | "INTEREST"
    val amount: Double = 0.0,
    val date: String? = null,
    val description: String? = null,
    val createdAt: String? = null
)

data class MemberDto(
    val id: String = "",
    val accountNumber: String = "",
    val name: String = "",
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val dob: String? = null,
    val nid: String? = null,
    val fatherName: String? = null,
    val motherName: String? = null,
    val maritalStatus: String? = null,
    val nomineeName: String? = null,
    val nomineeNid: String? = null,
    val nomineeRelation: String? = null,
    val profileImage: String? = null,
    val nomineeImage: String? = null,
    val createdAt: String? = null,
    val contributions: List<ContributionDto> = emptyList(),
    val adjustments: List<AccountAdjustmentDto> = emptyList(),
    val fundAdjustments: List<FundAdjustmentDto>? = null,
    val memberCount: Int? = null,
    val isVerified: Boolean? = null
)

// --- Loans ---
data class LoanMemberRef(
    val name: String = "",
    val accountNumber: String = ""
)

data class LoanDto(
    val id: String = "",
    val memberId: String = "",
    val amount: Double = 0.0,
    val purpose: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED, PAID
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val member: LoanMemberRef? = null
)

data class CreateLoanRequest(
    val amount: Double,
    val purpose: String
)

data class UpdateLoanStatusRequest(
    val id: String,
    val status: String
)

// --- Investments ---
data class InvestmentDto(
    val id: String = "",
    val amount: Double = 0.0,
    val project: String = "",
    val status: String = "ACTIVE", // ACTIVE | RETURNED
    val date: String? = null,
    val description: String? = null
)

data class CreateInvestmentRequest(
    val amount: Double,
    val project: String,
    val description: String? = null
)

data class UpdateInvestmentStatusRequest(
    val status: String
)

// --- Admin Requests ---
data class CreateMemberRequest(
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null
)

data class CreateContributionRequest(
    val memberId: String,
    val month: String,
    val year: Int,
    val amount: Double,
    val description: String? = null
)

data class CreateAdjustmentRequest(
    val type: String, // "CHARGE" | "INTEREST"
    val amount: Double,
    val description: String? = null,
    val target: String, // "all" | "specific"
    val memberId: String? = null
)

data class AdjustmentActionResponse(
    val success: Boolean = false,
    val type: String? = null
)

// --- Community ---
data class PostAuthorDto(
    val id: String = "",
    val name: String = "",
    val profileImage: String? = null,
    val accountNumber: String? = null
)

data class LikeDto(
    val id: String = "",
    val authorId: String = "",
    val postId: String = ""
)

data class CommentDto(
    val id: String = "",
    val content: String = "",
    val authorId: String = "",
    val postId: String = "",
    val createdAt: String? = null,
    val author: PostAuthorDto? = null
)

data class PostDto(
    val id: String = "",
    val content: String = "",
    val image: String? = null,
    val authorId: String = "",
    val createdAt: String? = null,
    val author: PostAuthorDto? = null,
    val likes: List<LikeDto> = emptyList(),
    val comments: List<CommentDto> = emptyList()
)

data class LikePostRequest(
    val authorId: String
)

data class LikePostResponse(
    val liked: Boolean = false
)

data class CreateCommentRequest(
    val content: String,
    val authorId: String
)

// --- Polls ---
data class VoteCountWrapper(
    val votes: Int = 0
)

data class PollVoteDto(
    val id: String = "",
    val voterId: String = "",
    val pollId: String = "",
    val optionId: String = ""
)

data class PollOptionDto(
    val id: String = "",
    val text: String = "",
    val pollId: String = "",
    val votes: List<PollVoteDto>? = null,
    @SerializedName("_count")
    val count: VoteCountWrapper? = null
) {
    fun voteTotal(): Int = votes?.size ?: count?.votes ?: 0
}

data class PollDto(
    val id: String = "",
    val question: String = "",
    val creatorId: String = "",
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val options: List<PollOptionDto> = emptyList(),
    val votes: List<PollVoteDto>? = null,
    @SerializedName("_count")
    val count: VoteCountWrapper? = null
) {
    fun totalVotes(): Int = votes?.size ?: count?.votes ?: options.sumOf { it.voteTotal() }
}

data class VotePollRequest(
    val voterId: String,
    val optionId: String
)

data class CreatePollRequest(
    val question: String,
    val options: List<String>
)

data class UpdatePollStatusRequest(
    val id: String,
    val isActive: Boolean
)
