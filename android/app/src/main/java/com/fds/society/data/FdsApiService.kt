package com.fds.society.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path

interface FdsApiService {
    // --- Public / Auth ---
    @GET("api/stats")
    suspend fun getStats(): Response<StatsResponse>

    @POST("api/auth/login")
    suspend fun adminLogin(@Body request: AdminLoginRequest): Response<AdminLoginResponse>

    @POST("api/auth/member-login")
    suspend fun memberLogin(@Body request: MemberLoginRequest): Response<MemberLoginResponse>

    // --- Member ---
    @GET("api/member/{accountNumber}")
    suspend fun getMember(@Path("accountNumber") accountNumber: String): Response<MemberDto>

    @Multipart
    @PATCH("api/member/{accountNumber}")
    suspend fun updateMemberProfile(
        @Path("accountNumber") accountNumber: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profileImage: MultipartBody.Part? = null,
        @Part nomineeImage: MultipartBody.Part? = null
    ): Response<MemberDto>

    @GET("api/loans")
    suspend fun getMemberLoans(): Response<List<LoanDto>>

    @POST("api/loans")
    suspend fun createLoan(@Body request: CreateLoanRequest): Response<LoanDto>

    // --- Community ---
    @GET("api/community/posts")
    suspend fun getPosts(): Response<List<PostDto>>

    @Multipart
    @POST("api/community/posts")
    suspend fun createPost(
        @Part("content") content: RequestBody,
        @Part image: MultipartBody.Part? = null
    ): Response<PostDto>

    @POST("api/community/posts/{postId}/like")
    suspend fun toggleLike(
        @Path("postId") postId: String,
        @Body request: LikePostRequest
    ): Response<LikePostResponse>

    @POST("api/community/posts/{postId}/comment")
    suspend fun addComment(
        @Path("postId") postId: String,
        @Body request: CreateCommentRequest
    ): Response<CommentDto>

    @GET("api/community/polls")
    suspend fun getCommunityPolls(): Response<List<PollDto>>

    @POST("api/community/polls/{pollId}/vote")
    suspend fun votePoll(
        @Path("pollId") pollId: String,
        @Body request: VotePollRequest
    ): Response<PollVoteDto>

    // --- Admin ---
    @GET("api/admin/members")
    suspend fun getAdminMembers(): Response<List<MemberDto>>

    @POST("api/admin/members")
    suspend fun createMember(@Body request: CreateMemberRequest): Response<MemberDto>

    @POST("api/admin/contributions")
    suspend fun createContribution(@Body request: CreateContributionRequest): Response<ContributionDto>

    @GET("api/admin/adjustments")
    suspend fun getFundAdjustments(): Response<List<FundAdjustmentDto>>

    @POST("api/admin/adjustments")
    suspend fun createAdjustment(@Body request: CreateAdjustmentRequest): Response<AdjustmentActionResponse>

    @GET("api/admin/loans")
    suspend fun getAdminLoans(): Response<List<LoanDto>>

    @PATCH("api/admin/loans")
    suspend fun updateLoanStatus(@Body request: UpdateLoanStatusRequest): Response<LoanDto>

    @GET("api/admin/investments")
    suspend fun getInvestments(): Response<List<InvestmentDto>>

    @POST("api/admin/investments")
    suspend fun createInvestment(@Body request: CreateInvestmentRequest): Response<InvestmentDto>

    @PATCH("api/admin/investments/{id}")
    suspend fun updateInvestmentStatus(
        @Path("id") id: String,
        @Body request: UpdateInvestmentStatusRequest
    ): Response<InvestmentDto>

    @GET("api/admin/polls")
    suspend fun getAdminPolls(): Response<List<PollDto>>

    @POST("api/admin/polls")
    suspend fun createPoll(@Body request: CreatePollRequest): Response<PollDto>

    @PATCH("api/admin/polls")
    suspend fun updatePollStatus(@Body request: UpdatePollStatusRequest): Response<PollDto>
}
