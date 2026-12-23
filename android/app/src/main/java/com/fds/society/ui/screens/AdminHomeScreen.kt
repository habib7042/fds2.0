package com.fds.society.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Poll
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fds.society.core.BanglaUtils
import com.fds.society.data.FundAdjustmentDto
import com.fds.society.data.InvestmentDto
import com.fds.society.data.LoanDto
import com.fds.society.data.MemberDto
import com.fds.society.data.PollDto
import com.fds.society.ui.AdminUiState
import com.fds.society.ui.AdminViewModel
import com.fds.society.ui.components.EmptyStateCard
import com.fds.society.ui.components.FdsTopBar
import com.fds.society.ui.components.GlassCard
import com.fds.society.ui.components.GlossHeroCard
import com.fds.society.ui.components.GlossPrimaryButton
import com.fds.society.ui.components.GlossStatCard
import com.fds.society.ui.components.GlossyBackground
import com.fds.society.ui.components.LoanStatusBadge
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
import com.fds.society.ui.theme.StatVioletEnd
import com.fds.society.ui.theme.StatVioletStart

@Composable
fun AdminHomeScreen(
    viewModel: AdminViewModel,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenPolicy: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Global quick dialogs triggered from Overview or Members
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var depositTarget by remember { mutableStateOf<Triple<MemberDto?, String, Int>?>(null) }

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
                        title = "অ্যাডমিন ড্যাশবোর্ড",
                        subtitle = state.adminName,
                        isDark = isDark,
                        onToggleTheme = onToggleTheme,
                        onOpenPolicy = onOpenPolicy,
                        trailing = {
                            IconButton(onClick = { viewModel.loadAll() }) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "রিফ্রেশ")
                            }
                            IconButton(onClick = onLogout) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "লগআউট",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = LocalFdsColors.current.glassStrongSurface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    listOf(
                        Triple(0, "সারাংশ", Icons.Outlined.Dashboard),
                        Triple(1, "সদস্য", Icons.Outlined.Groups),
                        Triple(2, "অর্থ", Icons.Outlined.AccountBalance),
                        Triple(3, "পোল", Icons.Outlined.Poll)
                    ).forEach { (idx, label, icon) ->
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
                if (state.isLoading && state.members.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("অ্যাডমিন তথ্য লোড হচ্ছে...")
                        }
                    }
                } else {
                    when (currentTab) {
                        0 -> AdminOverviewTab(
                            state = state,
                            onAddMember = { showAddMemberDialog = true },
                            onAddDeposit = {
                                val (m, y) = BanglaUtils.currentMonthYearDhaka()
                                depositTarget = Triple(state.members.firstOrNull(), m, y)
                            },
                            onJumpFinance = { currentTab = 2 }
                        )
                        1 -> AdminMembersTab(
                            state = state,
                            onAddMember = { showAddMemberDialog = true },
                            onOpenDeposit = { member, month, year ->
                                depositTarget = Triple(member, month, year)
                            }
                        )
                        2 -> AdminFinanceTab(
                            state = state,
                            viewModel = viewModel
                        )
                        3 -> AdminPollsTab(
                            polls = state.polls,
                            isSubmitting = state.isSubmitting,
                            onCreatePoll = viewModel::createPoll,
                            onToggleActive = viewModel::togglePollActive
                        )
                    }
                }
            }
        }
    }

    if (showAddMemberDialog) {
        AddMemberDialog(
            isSubmitting = state.isSubmitting,
            onDismiss = { showAddMemberDialog = false },
            onSubmit = { name, phone, email, address ->
                viewModel.addMember(name, phone, email, address) { showAddMemberDialog = false }
            }
        )
    }

    depositTarget?.let { (initialMember, initMonth, initYear) ->
        AddContributionDialog(
            members = state.members,
            initialMember = initialMember,
            initialMonth = initMonth,
            initialYear = initYear,
            isSubmitting = state.isSubmitting,
            onDismiss = { depositTarget = null },
            onSubmit = { memberId, month, year, amount, desc ->
                viewModel.addContribution(memberId, month, year, amount, desc) {
                    depositTarget = null
                }
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    state: AdminUiState,
    onAddMember: () -> Unit,
    onAddDeposit: () -> Unit,
    onJumpFinance: () -> Unit
) {
    val stats = state.stats
    val monthLabel = "${BanglaUtils.monthNameBn(stats.currentMonth)} ${BanglaUtils.toBanglaNumber(stats.currentYear)}"
    val totalMembers = state.members.size
    val payProgress = if (totalMembers > 0) stats.paidMembers.toFloat() / totalMembers.toFloat() else 0f
    val pendingLoans = state.loans.count { it.status == "PENDING" }
    val activeInvestments = state.investments.count { it.status == "ACTIVE" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlossHeroCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "মোট ফান্ড ব্যালেন্স",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = BanglaUtils.formatTaka(stats.totalBalance, showDecimals = true),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "মোট চাঁদা: ${BanglaUtils.formatTaka(stats.totalFundContributions)} • সমন্বয়: ${BanglaUtils.formatTaka(stats.totalFundNetAdjustments, true)}",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        item {
            SectionTitle(
                title = "চলতি মাসের পরিসংখ্যান",
                subtitle = "$monthLabel (বাংলাদেশ সময়)"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossStatCard(
                    title = "মোট সদস্য",
                    value = "${BanglaUtils.toBanglaNumber(totalMembers)} জন",
                    subtitle = "নিবন্ধিত",
                    icon = Icons.Outlined.Groups,
                    startColor = StatBlueStart,
                    endColor = StatBlueEnd,
                    modifier = Modifier.weight(1f)
                )
                GlossStatCard(
                    title = "জমা (চলতি মাস)",
                    value = BanglaUtils.formatTaka(stats.currentMonthAmount),
                    subtitle = monthLabel,
                    icon = Icons.Outlined.AttachMoney,
                    startColor = StatEmeraldStart,
                    endColor = StatEmeraldEnd,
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
                    title = "পরিশোধিত সদস্য",
                    value = "${BanglaUtils.toBanglaNumber(stats.paidMembers)} জন",
                    subtitle = "চলতি মাসে জমা দিয়েছেন",
                    icon = Icons.Outlined.CheckCircle,
                    startColor = StatVioletStart,
                    endColor = StatVioletEnd,
                    modifier = Modifier.weight(1f)
                )
                GlossStatCard(
                    title = "বকেয়া সদস্য",
                    value = "${BanglaUtils.toBanglaNumber(stats.unpaidMembers)} জন",
                    subtitle = "এখনো জমা বাকি",
                    icon = Icons.Outlined.WarningAmber,
                    startColor = StatRoseStart,
                    endColor = StatRoseEnd,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "চলতি মাসের আদায় অগ্রগতি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${BanglaUtils.toBanglaNumber((payProgress * 100).toInt())}%",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { payProgress },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossStatCard(
                    title = "অপেক্ষমাণ লোন",
                    value = "${BanglaUtils.toBanglaNumber(pendingLoans)} টি",
                    subtitle = "মোট ${BanglaUtils.toBanglaNumber(state.loans.size)} টি আবেদন",
                    icon = Icons.Outlined.RequestQuote,
                    startColor = StatAmberStart,
                    endColor = StatAmberEnd,
                    modifier = Modifier.weight(1f).clickable(onClick = onJumpFinance)
                )
                GlossStatCard(
                    title = "সক্রিয় বিনিয়োগ",
                    value = "${BanglaUtils.toBanglaNumber(activeInvestments)} টি",
                    subtitle = "মোট ${BanglaUtils.toBanglaNumber(state.investments.size)} টি প্রকল্প",
                    icon = Icons.Outlined.TrendingUp,
                    startColor = StatEmeraldStart,
                    endColor = StatBlueEnd,
                    modifier = Modifier.weight(1f).clickable(onClick = onJumpFinance)
                )
            }
        }

        item {
            SectionTitle(title = "দ্রুত কার্যক্রম")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossPrimaryButton(
                    text = "নতুন সদস্য",
                    icon = Icons.Outlined.PersonAdd,
                    onClick = onAddMember,
                    modifier = Modifier.weight(1f)
                )
                GlossPrimaryButton(
                    text = "চাঁদা জমা",
                    icon = Icons.Outlined.Add,
                    onClick = onAddDeposit,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AdminMembersTab(
    state: AdminUiState,
    onAddMember: () -> Unit,
    onOpenDeposit: (MemberDto, String, Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var viewMode by remember { mutableIntStateOf(0) } // 0 = List, 1 = Payment Matrix
    val (currentMonth, currentYear) = BanglaUtils.currentMonthYearDhaka()
    var matrixYear by remember { mutableIntStateOf(currentYear) }

    val filtered = remember(state.members, search) {
        if (search.isBlank()) state.members
        else state.members.filter {
            it.name.contains(search, ignoreCase = true) ||
                it.accountNumber.contains(search) ||
                it.phone.orEmpty().contains(search)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("নাম / হিসাব / ফোন খুঁজুন") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onAddMember,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = "নতুন সদস্য", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = viewMode == 0,
                    onClick = { viewMode = 0 },
                    label = { Text("সদস্য তালিকা") }
                )
                FilterChip(
                    selected = viewMode == 1,
                    onClick = { viewMode = 1 },
                    label = { Text("পেমেন্ট ম্যাট্রিক্স") }
                )
                if (viewMode == 1) {
                    FilterChip(
                        selected = false,
                        onClick = { matrixYear = if (matrixYear == currentYear) currentYear - 1 else currentYear },
                        label = { Text("সাল: ${BanglaUtils.toBanglaNumber(matrixYear)}") }
                    )
                }
            }
        }

        if (viewMode == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { member ->
                    val paidThisMonth = member.contributions.any {
                        it.month.padStart(2, '0') == currentMonth && it.year == currentYear
                    }
                    val balance = BanglaUtils.calculateMemberBalance(
                        member = member,
                        globalAdjustments = state.fundAdjustments,
                        totalMemberCount = state.members.size.coerceAtLeast(1)
                    )
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${member.name} (#${BanglaUtils.toBanglaNumber(member.accountNumber)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = member.phone?.takeIf { it.isNotBlank() } ?: "মোবাইল নেই",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalFdsColors.current.mutedText
                                )
                            }
                            StatusBadge(
                                label = if (paidThisMonth) "পরিশোধিত" else "বকেয়া",
                                backgroundColor = if (paidThisMonth) Color(0x2810B981) else Color(0x28EF4444),
                                contentColor = if (paidThisMonth) LocalFdsColors.current.success else MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ব্যালেন্স", style = MaterialTheme.typography.labelSmall, color = LocalFdsColors.current.mutedText)
                                Text(
                                    BanglaUtils.formatTaka(balance.total, true),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenDeposit(member, currentMonth, currentYear) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("চাঁদা যোগ")
                            }
                        }
                    }
                }
            }
        } else {
            // Clickable payment matrix (respects commit eecaf96)
            val months = (1..12).map { it.toString().padStart(2, '0') }
            val scrollState = rememberScrollState()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                        Text(
                            text = "যেকোনো ঘরে ট্যাপ করে ${BanglaUtils.toBanglaNumber(matrixYear)} সালের চাঁদা যোগ করুন",
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalFdsColors.current.mutedText
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "সদস্য",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(110.dp).padding(horizontal = 6.dp),
                            fontSize = 12.sp
                        )
                        months.forEach { m ->
                            Text(
                                BanglaUtils.monthShortBn(m),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.width(56.dp).padding(horizontal = 2.dp)
                            )
                        }
                    }
                }
                items(filtered, key = { "mx-${it.id}" }) { member ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.width(110.dp).padding(horizontal = 6.dp)) {
                            Text(
                                member.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "#${BanglaUtils.toBanglaNumber(member.accountNumber)}",
                                fontSize = 10.sp,
                                color = LocalFdsColors.current.mutedText
                            )
                        }
                        months.forEach { m ->
                            val payment = member.contributions.firstOrNull {
                                it.month.padStart(2, '0') == m && it.year == matrixYear
                            }
                            val paid = payment != null
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(34.dp)
                                    .padding(horizontal = 2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (paid) Color(0x3010B981) else Color(0x20EF4444))
                                    .border(
                                        1.dp,
                                        if (paid) Color(0xFF10B981) else Color(0x66EF4444),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (!paid) onOpenDeposit(member, m, matrixYear)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (paid) "✓" else "+",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (paid) LocalFdsColors.current.success else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFinanceTab(
    state: AdminUiState,
    viewModel: AdminViewModel
) {
    var subTab by remember { mutableIntStateOf(0) } // 0=Adjustments, 1=Loans, 2=Investments
    var showAdjDialog by remember { mutableStateOf(false) }
    var showInvDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("সমন্বয়") })
            FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text("লোন (${BanglaUtils.toBanglaNumber(state.loans.size)})") })
            FilterChip(selected = subTab == 2, onClick = { subTab = 2 }, label = { Text("বিনিয়োগ") })
        }

        when (subTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlossPrimaryButton(
                        text = "নতুন মুনাফা / চার্জ সমন্বয়",
                        icon = Icons.Outlined.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showAdjDialog = true }
                    )
                }
                item { SectionTitle(title = "গ্লোবাল ফান্ড সমন্বয়ের তালিকা") }
                if (state.fundAdjustments.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            title = "কোনো সমন্বয় নেই",
                            message = "মুনাফা বা চার্জ যুক্ত করলে এখানে দেখা যাবে।"
                        )
                    }
                } else {
                    items(state.fundAdjustments, key = { it.id }) { adj ->
                        FundAdjustmentRow(adj)
                    }
                }
            }
            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.loans.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.RequestQuote,
                            title = "কোনো লোন আবেদন নেই",
                            message = "সদস্যরা লোনের আবেদন করলে এখানে দেখানো হবে।"
                        )
                    }
                } else {
                    items(state.loans, key = { it.id }) { loan ->
                        AdminLoanCard(
                            loan = loan,
                            isSubmitting = state.isSubmitting,
                            onStatusChange = { status -> viewModel.updateLoanStatus(loan.id, status) }
                        )
                    }
                }
            }
            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlossPrimaryButton(
                        text = "নতুন বিনিয়োগ যোগ করুন",
                        icon = Icons.Outlined.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showInvDialog = true }
                    )
                }
                if (state.investments.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.TrendingUp,
                            title = "কোনো বিনিয়োগ নেই",
                            message = "নতুন প্রকল্পে বিনিয়োগ যোগ করুন।"
                        )
                    }
                } else {
                    items(state.investments, key = { it.id }) { inv ->
                        AdminInvestmentCard(
                            investment = inv,
                            isSubmitting = state.isSubmitting,
                            onToggleStatus = { newStatus -> viewModel.markInvestmentReturned(inv.id, newStatus) }
                        )
                    }
                }
            }
        }
    }

    if (showAdjDialog) {
        AddAdjustmentDialog(
            members = state.members,
            isSubmitting = state.isSubmitting,
            onDismiss = { showAdjDialog = false },
            onSubmit = { type, amount, desc, target, memberId ->
                viewModel.addAdjustment(type, amount, desc, target, memberId) {
                    showAdjDialog = false
                }
            }
        )
    }
    if (showInvDialog) {
        AddInvestmentDialog(
            isSubmitting = state.isSubmitting,
            onDismiss = { showInvDialog = false },
            onSubmit = { project, amount, desc ->
                viewModel.addInvestment(project, amount, desc) {
                    showInvDialog = false
                }
            }
        )
    }
}

@Composable
private fun FundAdjustmentRow(adj: FundAdjustmentDto) {
    val isInterest = adj.type == "INTEREST"
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isInterest) "মুনাফা (INTEREST)" else "চার্জ (CHARGE)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = adj.description?.takeIf { it.isNotBlank() } ?: BanglaUtils.formatIsoDateBn(adj.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalFdsColors.current.mutedText
                )
            }
            Text(
                text = (if (isInterest) "+" else "-") + BanglaUtils.formatTaka(adj.amount, true),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isInterest) LocalFdsColors.current.success else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun AdminLoanCard(
    loan: LoanDto,
    isSubmitting: Boolean,
    onStatusChange: (String) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = loan.member?.name ?: "সদস্য",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "হিসাব: #${BanglaUtils.toBanglaNumber(loan.member?.accountNumber.orEmpty())}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalFdsColors.current.mutedText
                )
            }
            LoanStatusBadge(loan.status)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = BanglaUtils.formatTaka(loan.amount),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = loan.purpose, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (loan.status == "PENDING") {
                OutlinedButton(
                    enabled = !isSubmitting,
                    onClick = { onStatusChange("APPROVED") },
                    modifier = Modifier.weight(1f)
                ) { Text("অনুমোদন", color = LocalFdsColors.current.success) }
                OutlinedButton(
                    enabled = !isSubmitting,
                    onClick = { onStatusChange("REJECTED") },
                    modifier = Modifier.weight(1f)
                ) { Text("প্রত্যাখ্যান", color = MaterialTheme.colorScheme.error) }
            } else if (loan.status == "APPROVED") {
                OutlinedButton(
                    enabled = !isSubmitting,
                    onClick = { onStatusChange("PAID") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("পরিশোধিত হিসেবে চিহ্নিত করুন") }
            }
        }
    }
}

@Composable
private fun AdminInvestmentCard(
    investment: InvestmentDto,
    isSubmitting: Boolean,
    onToggleStatus: (String) -> Unit
) {
    val active = investment.status == "ACTIVE"
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(investment.project, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    BanglaUtils.formatIsoDateBn(investment.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalFdsColors.current.mutedText
                )
            }
            StatusBadge(
                label = if (active) "সক্রিয়" else "ফেরত এসেছে",
                backgroundColor = if (active) Color(0x28F59E0B) else Color(0x2810B981),
                contentColor = if (active) LocalFdsColors.current.warning else LocalFdsColors.current.success
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = BanglaUtils.formatTaka(investment.amount, true),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        if (!investment.description.isNullOrBlank()) {
            Text(investment.description, style = MaterialTheme.typography.bodyMedium, color = LocalFdsColors.current.mutedText)
        }
        if (active) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                enabled = !isSubmitting,
                onClick = { onToggleStatus("RETURNED") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ফেরত এসেছে (RETURNED) চিহ্নিত করুন")
            }
        }
    }
}

@Composable
private fun AdminPollsTab(
    polls: List<PollDto>,
    isSubmitting: Boolean,
    onCreatePoll: (String, List<String>, () -> Unit) -> Unit,
    onToggleActive: (String, Boolean) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlossPrimaryButton(
                text = "নতুন পোল তৈরি করুন",
                icon = Icons.Outlined.Add,
                modifier = Modifier.fillMaxWidth(),
                onClick = { showCreateDialog = true }
            )
        }
        if (polls.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Poll,
                    title = "কোনো পোল নেই",
                    message = "সদস্যদের মতামত নিতে নতুন পোল তৈরি করুন।"
                )
            }
        } else {
            items(polls, key = { it.id }) { poll ->
                val total = poll.totalVotes().coerceAtLeast(0)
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
                        Switch(
                            checked = poll.isActive,
                            enabled = !isSubmitting,
                            onCheckedChange = { onToggleActive(poll.id, it) }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    poll.options.forEach { option ->
                        val votes = option.voteTotal()
                        val ratio = if (total > 0) votes.toFloat() / total.toFloat() else 0f
                        Column(modifier = Modifier.padding(vertical = 3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(option.text, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${BanglaUtils.toBanglaNumber(votes)} ভোট (${BanglaUtils.toBanglaNumber((ratio * 100).toInt())}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalFdsColors.current.mutedText
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePollDialog(
            isSubmitting = isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { q, opts -> onCreatePoll(q, opts) { showCreateDialog = false } }
        )
    }
}

@Composable
private fun AddMemberDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("নতুন সদস্য যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("নাম *") }, singleLine = true)
                OutlinedTextField(
                    phone, { phone = it },
                    label = { Text("মোবাইল নম্বর") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(
                    email, { email = it },
                    label = { Text("ইমেইল") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
                OutlinedTextField(address, { address = it }, label = { Text("ঠিকানা") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = !isSubmitting, onClick = { onSubmit(name, phone, email, address) }) {
                Text(if (isSubmitting) "সংরক্ষণ হচ্ছে..." else "যোগ করুন")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun AddContributionDialog(
    members: List<MemberDto>,
    initialMember: MemberDto?,
    initialMonth: String,
    initialYear: Int,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    var selectedMember by remember { mutableStateOf(initialMember ?: members.firstOrNull()) }
    var memberMenuExpanded by remember { mutableStateOf(false) }
    var month by remember { mutableStateOf(initialMonth) }
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var year by remember { mutableStateOf(initialYear.toString()) }
    var amount by remember { mutableStateOf("1000") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("মাসিক চাঁদা জমা দিন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(
                        onClick = { memberMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedMember?.let { "${it.name} (#${it.accountNumber})" } ?: "সদস্য নির্বাচন")
                    }
                    DropdownMenu(expanded = memberMenuExpanded, onDismissRequest = { memberMenuExpanded = false }) {
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = { Text("${m.name} (#${m.accountNumber})") },
                                onClick = {
                                    selectedMember = m
                                    memberMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Box {
                    OutlinedButton(
                        onClick = { monthMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("মাস: ${BanglaUtils.monthNameBn(month)}")
                    }
                    DropdownMenu(expanded = monthMenuExpanded, onDismissRequest = { monthMenuExpanded = false }) {
                        (1..12).forEach { m ->
                            val code = m.toString().padStart(2, '0')
                            DropdownMenuItem(
                                text = { Text(BanglaUtils.monthNameBn(code)) },
                                onClick = {
                                    month = code
                                    monthMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    year, { year = it },
                    label = { Text("বছর") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    amount, { amount = it },
                    label = { Text("টাকার পরিমাণ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(description, { description = it }, label = { Text("বিবরণ (ঐচ্ছিক)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting && selectedMember != null,
                onClick = { onSubmit(selectedMember!!.id, month, year, amount, description) }
            ) {
                Text(if (isSubmitting) "জমা হচ্ছে..." else "জমা করুন")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun AddAdjustmentDialog(
    members: List<MemberDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String?) -> Unit
) {
    var type by remember { mutableStateOf("INTEREST") }
    var target by remember { mutableStateOf("all") }
    var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
    var memberMenuExpanded by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("মুনাফা / চার্জ সমন্বয়", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "INTEREST", onClick = { type = "INTEREST" }, label = { Text("মুনাফা (+)") })
                    FilterChip(selected = type == "CHARGE", onClick = { type = "CHARGE" }, label = { Text("চার্জ (-)") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = target == "all", onClick = { target = "all" }, label = { Text("সকল সদস্য") })
                    FilterChip(selected = target == "specific", onClick = { target = "specific" }, label = { Text("নির্দিষ্ট সদস্য") })
                }
                if (target == "specific") {
                    Box {
                        OutlinedButton(onClick = { memberMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(selectedMember?.let { "${it.name} (#${it.accountNumber})" } ?: "সদস্য নির্বাচন")
                        }
                        DropdownMenu(expanded = memberMenuExpanded, onDismissRequest = { memberMenuExpanded = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text("${m.name} (#${m.accountNumber})") },
                                    onClick = { selectedMember = m; memberMenuExpanded = false }
                                )
                            }
                        }
                    }
                }
                // Allows decimal amounts matching commit cd81a36
                OutlinedTextField(
                    amount, { amount = it },
                    label = { Text("পরিমাণ (দশমিক সমর্থিত, যেমন 125.50)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(description, { description = it }, label = { Text("বিবরণ") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = { onSubmit(type, amount, description, target, selectedMember?.id) }
            ) { Text(if (isSubmitting) "সংরক্ষণ হচ্ছে..." else "সংরক্ষণ করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun AddInvestmentDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var project by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("নতুন বিনিয়োগ", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(project, { project = it }, label = { Text("প্রকল্পের নাম *") }, singleLine = true)
                OutlinedTextField(
                    amount, { amount = it },
                    label = { Text("টাকার পরিমাণ *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(description, { description = it }, label = { Text("বিবরণ") })
            }
        },
        confirmButton = {
            TextButton(enabled = !isSubmitting, onClick = { onSubmit(project, amount, description) }) {
                Text(if (isSubmitting) "যোগ হচ্ছে..." else "যোগ করুন")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun CreatePollDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, List<String>) -> Unit
) {
    var question by remember { mutableStateOf("") }
    var option1 by remember { mutableStateOf("") }
    var option2 by remember { mutableStateOf("") }
    var option3 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("নতুন পোল তৈরি করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(question, { question = it }, label = { Text("পোলের প্রশ্ন *") })
                OutlinedTextField(option1, { option1 = it }, label = { Text("অপশন ১ *") }, singleLine = true)
                OutlinedTextField(option2, { option2 = it }, label = { Text("অপশন ২ *") }, singleLine = true)
                OutlinedTextField(option3, { option3 = it }, label = { Text("অপশন ৩ (ঐচ্ছিক)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = { onSubmit(question, listOf(option1, option2, option3)) }
            ) { Text(if (isSubmitting) "তৈরি হচ্ছে..." else "তৈরি করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
