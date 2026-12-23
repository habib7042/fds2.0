package com.fds.society.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HowToVote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Poll
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fds.society.core.BanglaUtils
import com.fds.society.data.LoanDto
import com.fds.society.data.MemberDto
import com.fds.society.data.PollDto
import com.fds.society.data.PostDto
import com.fds.society.ui.MemberViewModel
import com.fds.society.ui.components.EmptyStateCard
import com.fds.society.ui.components.FdsTopBar
import com.fds.society.ui.components.GlassCard
import com.fds.society.ui.components.GlossPrimaryButton
import com.fds.society.ui.components.GlossStatCard
import com.fds.society.ui.components.GlossyBackground
import com.fds.society.ui.components.LoanStatusBadge
import com.fds.society.ui.components.MemberDigitalCard
import com.fds.society.ui.components.SectionTitle
import com.fds.society.ui.components.StatusBadge
import com.fds.society.ui.theme.LocalFdsColors
import com.fds.society.ui.theme.StatAmberEnd
import com.fds.society.ui.theme.StatAmberStart
import com.fds.society.ui.theme.StatBlueEnd
import com.fds.society.ui.theme.StatBlueStart
import com.fds.society.ui.theme.StatEmeraldEnd
import com.fds.society.ui.theme.StatEmeraldStart
import com.fds.society.ui.theme.StatRoseEnd
import com.fds.society.ui.theme.StatRoseStart

@Composable
fun MemberHomeScreen(
    viewModel: MemberViewModel,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenPolicy: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    LaunchedEffect(state.unauthorized) {
        if (state.unauthorized) onLogout()
    }

    LaunchedEffect(state.error, state.message) {
        val msg = state.error ?: state.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    GlossyBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Box(modifier = Modifier.statusBarsPadding()) {
                    FdsTopBar(
                        title = state.member?.name ?: "সদস্য ড্যাশবোর্ড",
                        subtitle = state.member?.let { "হিসাব: #${BanglaUtils.toBanglaNumber(it.accountNumber)}" }
                            ?: "Friends Development Society",
                        isDark = isDark,
                        onToggleTheme = onToggleTheme,
                        onOpenPolicy = onOpenPolicy,
                        trailing = {
                            IconButton(onClick = { viewModel.loadAll() }) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "রিফ্রেশ")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                val extras = LocalFdsColors.current
                NavigationBar(
                    containerColor = extras.glassStrongSurface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    val items = listOf(
                        Triple(0, "হোম", Icons.Outlined.Home),
                        Triple(1, "লোন", Icons.Outlined.RequestQuote),
                        Triple(2, "কমিউনিটি", Icons.Outlined.Forum),
                        Triple(3, "প্রোফাইল", Icons.Outlined.Person)
                    )
                    items.forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = currentTab == idx,
                            onClick = { currentTab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (state.isLoading && state.member == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("তথ্য লোড হচ্ছে...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    when (currentTab) {
                        0 -> MemberDashboardTab(member = state.member)
                        1 -> MemberLoansTab(
                            loans = state.loans,
                            isSubmitting = state.isSubmitting,
                            onApplyLoan = { amt, purpose, done -> viewModel.applyLoan(amt, purpose, done) }
                        )
                        2 -> MemberCommunityTab(
                            posts = state.posts,
                            polls = state.polls,
                            currentMemberId = viewModel.currentMemberId,
                            isSubmitting = state.isSubmitting,
                            onCreatePost = viewModel::createPost,
                            onToggleLike = viewModel::toggleLike,
                            onAddComment = viewModel::addComment,
                            onVotePoll = viewModel::votePoll
                        )
                        3 -> MemberProfileTab(
                            member = state.member,
                            isSubmitting = state.isSubmitting,
                            onUpdateProfile = viewModel::updateProfile,
                            onOpenPolicy = onOpenPolicy,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberDashboardTab(member: MemberDto?) {
    if (member == null) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                icon = Icons.Outlined.AccountBalanceWallet,
                title = "তথ্য পাওয়া যায়নি",
                message = "উপরের রিফ্রেশ বাটনে ট্যাপ করে পুনরায় চেষ্টা করুন।"
            )
        }
        return
    }

    val balance = BanglaUtils.calculateMemberBalance(member)
    val due = BanglaUtils.calculateDueDetails(member)
    val currentYearTotal = BanglaUtils.calculateCurrentYearTotal(member)
    val extras = LocalFdsColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Digital Member Card Hero
        item {
            MemberDigitalCard(member = member, balance = balance.total)
        }

        // Key Stat Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossStatCard(
                    title = "চলতি বছরের জমা",
                    value = BanglaUtils.formatTaka(currentYearTotal),
                    subtitle = "${BanglaUtils.toBanglaNumber(BanglaUtils.currentMonthYearDhaka().second)} সাল",
                    icon = Icons.Outlined.CalendarMonth,
                    startColor = StatBlueStart,
                    endColor = StatBlueEnd,
                    modifier = Modifier.weight(1f)
                )
                GlossStatCard(
                    title = if (due.dueAmount > 0) "বকেয়া" else "পরিশোধ অবস্থা",
                    value = if (due.dueAmount > 0) BanglaUtils.formatTaka(due.dueAmount) else "হালনাগাদ",
                    subtitle = if (due.dueMonths > 0) "${BanglaUtils.toBanglaNumber(due.dueMonths)} মাস বকেয়া" else "কোনো বকেয়া নেই",
                    icon = if (due.dueAmount > 0) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                    startColor = if (due.dueAmount > 0) StatRoseStart else StatEmeraldStart,
                    endColor = if (due.dueAmount > 0) StatRoseEnd else StatEmeraldEnd,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossStatCard(
                    title = "মোট চাঁদা",
                    value = BanglaUtils.formatTaka(balance.contributions),
                    subtitle = "${BanglaUtils.toBanglaNumber(member.contributions.size)} টি কিস্তি",
                    icon = Icons.Outlined.CreditCard,
                    startColor = StatEmeraldStart,
                    endColor = StatEmeraldEnd,
                    modifier = Modifier.weight(1f)
                )
                val netProfit = (balance.personalInterest + balance.globalInterestShare) -
                    (balance.personalCharge + balance.globalChargeShare)
                GlossStatCard(
                    title = "মুনাফা / চার্জ",
                    value = BanglaUtils.formatTaka(netProfit, showDecimals = true),
                    subtitle = "সমন্বিত হিসাব",
                    icon = if (netProfit >= 0) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown,
                    startColor = StatAmberStart,
                    endColor = StatAmberEnd,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Balance breakdown card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionTitle(title = "ব্যালেন্স বিবরণী")
                Spacer(modifier = Modifier.height(6.dp))
                BreakdownRow("মোট মাসিক চাঁদা", BanglaUtils.formatTaka(balance.contributions, true), extras.success)
                BreakdownRow("ব্যক্তিগত মুনাফা (+)", BanglaUtils.formatTaka(balance.personalInterest, true), extras.success)
                BreakdownRow("ফান্ড মুনাফার অংশ (+)", BanglaUtils.formatTaka(balance.globalInterestShare, true), extras.success)
                BreakdownRow("ব্যক্তিগত চার্জ (-)", BanglaUtils.formatTaka(balance.personalCharge, true), MaterialTheme.colorScheme.error)
                BreakdownRow("ফান্ড চার্জের অংশ (-)", BanglaUtils.formatTaka(balance.globalChargeShare, true), MaterialTheme.colorScheme.error)
            }
        }

        // Contribution history
        item {
            SectionTitle(
                title = "চাঁদা জমার ইতিহাস",
                subtitle = "মোট ${BanglaUtils.toBanglaNumber(member.contributions.size)} টি রেকর্ড"
            )
        }

        if (member.contributions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "কোনো জমা নেই",
                    message = "এখনো কোনো মাসিক চাঁদা রেকর্ড করা হয়নি।"
                )
            }
        } else {
            items(member.contributions, key = { it.id }) { c ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${BanglaUtils.monthNameBn(c.month)} ${BanglaUtils.toBanglaNumber(c.year)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = c.description?.takeIf { it.isNotBlank() }
                                    ?: BanglaUtils.formatIsoDateBn(c.paymentDate),
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.mutedText
                            )
                        }
                        Text(
                            text = BanglaUtils.formatTaka(c.amount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = extras.success
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalFdsColors.current.mutedText)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun MemberLoansTab(
    loans: List<LoanDto>,
    isSubmitting: Boolean,
    onApplyLoan: (amount: String, purpose: String, onSuccess: () -> Unit) -> Unit
) {
    var showApplyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlossPrimaryButton(
                text = "নতুন লোনের আবেদন করুন",
                icon = Icons.Outlined.Add,
                modifier = Modifier.fillMaxWidth(),
                onClick = { showApplyDialog = true }
            )
        }

        item {
            SectionTitle(
                title = "আমার লোনের তালিকা",
                subtitle = "মোট ${BanglaUtils.toBanglaNumber(loans.size)} টি আবেদন"
            )
        }

        if (loans.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.RequestQuote,
                    title = "কোনো লোন আবেদন নেই",
                    message = "প্রয়োজনে উপরের বাটন থেকে সহজেই লোনের আবেদন করুন।"
                )
            }
        } else {
            items(loans, key = { it.id }) { loan ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = BanglaUtils.formatTaka(loan.amount),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LoanStatusBadge(loan.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = loan.purpose,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "তারিখ: ${BanglaUtils.formatIsoDateBn(loan.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalFdsColors.current.mutedText
                    )
                }
            }
        }
    }

    if (showApplyDialog) {
        var amount by remember { mutableStateOf("") }
        var purpose by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) showApplyDialog = false },
            title = { Text("লোনের আবেদন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("লোনের পরিমাণ (টাকা)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { purpose = it },
                        label = { Text("লোনের উদ্দেশ্য") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSubmitting,
                    onClick = {
                        onApplyLoan(amount, purpose) { showApplyDialog = false }
                    }
                ) {
                    Text(if (isSubmitting) "জমা হচ্ছে..." else "আবেদন জমা দিন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun MemberCommunityTab(
    posts: List<PostDto>,
    polls: List<PollDto>,
    currentMemberId: String,
    isSubmitting: Boolean,
    onCreatePost: (android.content.Context, String, Uri?, () -> Unit) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String, () -> Unit) -> Unit,
    onVotePoll: (String, String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Posts, 1 = Polls
    var postText by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> selectedImageUri = uri }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp)
        ) {
            listOf(
                Triple(0, "কমিউনিটি পোস্ট", Icons.Outlined.Forum),
                Triple(1, "পোল ও ভোট", Icons.Outlined.Poll)
            ).forEach { (idx, label, icon) ->
                val selected = subTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { subTab = idx }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (selected) Color.White else LocalFdsColors.current.mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = if (selected) Color.White else LocalFdsColors.current.mutedText,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = postText,
                            onValueChange = { postText = it },
                            placeholder = { Text("কমিউনিটিতে কিছু লিখুন...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (selectedImageUri != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "ছবি নির্বাচিত হয়েছে ✓",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalFdsColors.current.success,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { selectedImageUri = null }) { Text("সরান") }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { imagePicker.launch("image/*") },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ছবি")
                            }
                            GlossPrimaryButton(
                                text = "পোস্ট করুন",
                                loading = isSubmitting,
                                onClick = {
                                    onCreatePost(context, postText, selectedImageUri) {
                                        postText = ""
                                        selectedImageUri = null
                                    }
                                },
                                modifier = Modifier.height(42.dp)
                            )
                        }
                    }
                }

                if (posts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Forum,
                            title = "এখনো কোনো পোস্ট নেই",
                            message = "প্রথম পোস্টটি করে আলোচনা শুরু করুন!"
                        )
                    }
                } else {
                    items(posts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            currentMemberId = currentMemberId,
                            onToggleLike = { onToggleLike(post.id) },
                            onAddComment = { text, done -> onAddComment(post.id, text, done) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (polls.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.HowToVote,
                            title = "কোনো পোল নেই",
                            message = "অ্যাডমিন নতুন পোল তৈরি করলে এখানে দেখা যাবে।"
                        )
                    }
                } else {
                    items(polls, key = { it.id }) { poll ->
                        CommunityPollCard(
                            poll = poll,
                            currentMemberId = currentMemberId,
                            isSubmitting = isSubmitting,
                            onVote = { optionId -> onVotePoll(poll.id, optionId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: PostDto,
    currentMemberId: String,
    onToggleLike: () -> Unit,
    onAddComment: (String, () -> Unit) -> Unit
) {
    var showComments by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    val liked = post.likes.any { it.authorId == currentMemberId }
    val extras = LocalFdsColors.current

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!post.author?.profileImage.isNullOrBlank()) {
                AsyncImage(
                    model = post.author?.profileImage,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(38.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (post.author?.name ?: "?").take(1),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = post.author?.name ?: "সদস্য",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = BanglaUtils.formatIsoDateBn(post.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.mutedText
                )
            }
        }
        if (post.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = post.content, style = MaterialTheme.typography.bodyLarge, lineHeight = 22.sp)
        }
        if (!post.image.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            AsyncImage(
                model = post.image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleLike)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "লাইক",
                    tint = if (liked) Color(0xFFE11D48) else extras.mutedText,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = BanglaUtils.toBanglaNumber(post.likes.size),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { showComments = !showComments }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "মন্তব্য",
                    tint = extras.mutedText,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = BanglaUtils.toBanglaNumber(post.comments.size),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (showComments) {
            Spacer(modifier = Modifier.height(8.dp))
            post.comments.forEach { comment ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = comment.author?.name ?: "সদস্য",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it },
                    placeholder = { Text("মন্তব্য লিখুন...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (commentDraft.isNotBlank()) {
                            onAddComment(commentDraft) { commentDraft = "" }
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "পাঠান", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun CommunityPollCard(
    poll: PollDto,
    currentMemberId: String,
    isSubmitting: Boolean,
    onVote: (String) -> Unit
) {
    val myVote = poll.votes?.firstOrNull { it.voterId == currentMemberId }
    val total = poll.totalVotes().coerceAtLeast(0)
    val extras = LocalFdsColors.current

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = poll.question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(
                label = if (poll.isActive) "চালু" else "বন্ধ",
                backgroundColor = if (poll.isActive) Color(0x2810B981) else Color(0x2864748B),
                contentColor = if (poll.isActive) extras.success else extras.mutedText
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        poll.options.forEach { option ->
            val optVotes = option.voteTotal()
            val ratio = if (total > 0) optVotes.toFloat() / total.toFloat() else 0f
            val isSelected = myVote?.optionId == option.id
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else extras.glassBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = poll.isActive && myVote == null && !isSubmitting) {
                        onVote(option.id)
                    }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isSelected) "✓ ${option.text}" else option.text,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${BanglaUtils.toBanglaNumber((ratio * 100).toInt())}% (${BanglaUtils.toBanglaNumber(optVotes)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.mutedText
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "মোট ভোট: ${BanglaUtils.toBanglaNumber(total)}" + if (myVote != null) " • আপনি ভোট দিয়েছেন" else "",
            style = MaterialTheme.typography.labelSmall,
            color = extras.mutedText
        )
    }
}

@Composable
private fun MemberProfileTab(
    member: MemberDto?,
    isSubmitting: Boolean,
    onUpdateProfile: (android.content.Context, Map<String, String>, Uri?, Uri?, () -> Unit) -> Unit,
    onOpenPolicy: () -> Unit,
    onLogout: () -> Unit
) {
    if (member == null) return
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }

    var phone by remember(member) { mutableStateOf(member.phone.orEmpty()) }
    var email by remember(member) { mutableStateOf(member.email.orEmpty()) }
    var address by remember(member) { mutableStateOf(member.address.orEmpty()) }
    var dob by remember(member) { mutableStateOf(member.dob.orEmpty()) }
    var nid by remember(member) { mutableStateOf(member.nid.orEmpty()) }
    var fatherName by remember(member) { mutableStateOf(member.fatherName.orEmpty()) }
    var motherName by remember(member) { mutableStateOf(member.motherName.orEmpty()) }
    var maritalStatus by remember(member) { mutableStateOf(member.maritalStatus.orEmpty()) }
    var nomineeName by remember(member) { mutableStateOf(member.nomineeName.orEmpty()) }
    var nomineeNid by remember(member) { mutableStateOf(member.nomineeNid.orEmpty()) }
    var nomineeRelation by remember(member) { mutableStateOf(member.nomineeRelation.orEmpty()) }
    var profileUri by remember { mutableStateOf<Uri?>(null) }
    var nomineeUri by remember { mutableStateOf<Uri?>(null) }

    val profilePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { profileUri = it }
    val nomineePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { nomineeUri = it }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!member.profileImage.isNullOrBlank()) {
                        AsyncImage(
                            model = member.profileImage,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member.name.take(1),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (member.isVerified == true) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    Icons.Rounded.Verified,
                                    contentDescription = "ভেরিফায়েড",
                                    tint = LocalFdsColors.current.success,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "হিসাব নম্বর: #${BanglaUtils.toBanglaNumber(member.accountNumber)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalFdsColors.current.mutedText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusBadge(
                            label = if (member.isVerified == true) "ভেরিফায়েড সদস্য" else "প্রোফাইল অসম্পূর্ণ",
                            backgroundColor = if (member.isVerified == true) Color(0x2810B981) else Color(0x28F59E0B),
                            contentColor = if (member.isVerified == true) LocalFdsColors.current.success else LocalFdsColors.current.warning
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionTitle(
                    title = "ব্যক্তিগত ও নমিনি তথ্য",
                    action = {
                        TextButton(onClick = { editing = !editing }) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (editing) "বাতিল" else "সম্পাদনা")
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (!editing) {
                    ProfileInfoRow("মোবাইল", member.phone)
                    ProfileInfoRow("ইমেইল", member.email)
                    ProfileInfoRow("ঠিকানা", member.address)
                    ProfileInfoRow("জন্ম তারিখ", member.dob)
                    ProfileInfoRow("এনআইডি", member.nid)
                    ProfileInfoRow("পিতার নাম", member.fatherName)
                    ProfileInfoRow("মাতার নাম", member.motherName)
                    ProfileInfoRow("বৈবাহিক অবস্থা", member.maritalStatus)
                    ProfileInfoRow("নমিনির নাম", member.nomineeName)
                    ProfileInfoRow("নমিনির এনআইডি", member.nomineeNid)
                    ProfileInfoRow("নমিনির সম্পর্ক", member.nomineeRelation)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileEditField("মোবাইল", phone) { phone = it }
                        ProfileEditField("ইমেইল", email) { email = it }
                        ProfileEditField("ঠিকানা", address) { address = it }
                        ProfileEditField("জন্ম তারিখ (YYYY-MM-DD)", dob) { dob = it }
                        ProfileEditField("এনআইডি নম্বর", nid) { nid = it }
                        ProfileEditField("পিতার নাম", fatherName) { fatherName = it }
                        ProfileEditField("মাতার নাম", motherName) { motherName = it }
                        ProfileEditField("বৈবাহিক অবস্থা", maritalStatus) { maritalStatus = it }
                        ProfileEditField("নমিনির নাম", nomineeName) { nomineeName = it }
                        ProfileEditField("নমিনির এনআইডি", nomineeNid) { nomineeNid = it }
                        ProfileEditField("নমিনির সাথে সম্পর্ক", nomineeRelation) { nomineeRelation = it }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { profilePicker.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (profileUri != null) "ছবি ✓" else "প্রোফাইল ছবি", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { nomineePicker.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (nomineeUri != null) "নমিনি ছবি ✓" else "নমিনি ছবি", fontSize = 12.sp)
                            }
                        }

                        GlossPrimaryButton(
                            text = "পরিবর্তন সংরক্ষণ করুন",
                            loading = isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onUpdateProfile(
                                    context,
                                    mapOf(
                                        "phone" to phone,
                                        "email" to email,
                                        "address" to address,
                                        "dob" to dob,
                                        "nid" to nid,
                                        "fatherName" to fatherName,
                                        "motherName" to motherName,
                                        "maritalStatus" to maritalStatus,
                                        "nomineeName" to nomineeName,
                                        "nomineeNid" to nomineeNid,
                                        "nomineeRelation" to nomineeRelation
                                    ),
                                    profileUri,
                                    nomineeUri
                                ) {
                                    editing = false
                                    profileUri = null
                                    nomineeUri = null
                                }
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenPolicy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("সংগঠনের নীতি ও বিধিমালা")
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("লগআউট করুন", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalFdsColors.current.mutedText)
        Text(
            text = value?.takeIf { it.isNotBlank() } ?: "—",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileEditField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
