package com.fds.society

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fds.society.core.SessionRole
import com.fds.society.ui.AdminViewModel
import com.fds.society.ui.AuthViewModel
import com.fds.society.ui.MemberViewModel
import com.fds.society.ui.screens.AdminHomeScreen
import com.fds.society.ui.screens.LoginScreen
import com.fds.society.ui.screens.MemberHomeScreen
import com.fds.society.ui.screens.PolicyScreen
import com.fds.society.ui.theme.FdsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as FdsApplication
        val sessionManager = app.sessionManager
        val apiClient = app.apiClient

        setContent {
            val isDark by sessionManager.darkTheme.collectAsState()
            val navController = rememberNavController()

            val authViewModel = remember { AuthViewModel(apiClient, sessionManager) }
            val memberViewModel = remember { MemberViewModel(apiClient, sessionManager) }
            val adminViewModel = remember { AdminViewModel(apiClient, sessionManager) }

            val authState by authViewModel.uiState.collectAsState()
            val startDestination = remember {
                when (sessionManager.currentRole()) {
                    SessionRole.MEMBER -> "member"
                    SessionRole.ADMIN -> "admin"
                    SessionRole.NONE -> "login"
                }
            }

            FdsTheme(darkTheme = isDark) {
                NavHost(navController = navController, startDestination = startDestination) {
                    composable("login") {
                        LoginScreen(
                            uiState = authState,
                            isDark = isDark,
                            onToggleTheme = { sessionManager.setDarkTheme(!isDark) },
                            onMemberLogin = { phone, pin ->
                                authViewModel.loginMember(phone, pin) {
                                    navController.navigate("member") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            },
                            onAdminLogin = { user, pass ->
                                authViewModel.loginAdmin(user, pass) {
                                    navController.navigate("admin") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            },
                            onOpenPolicy = { navController.navigate("policy") },
                            onClearError = { authViewModel.clearError() }
                        )
                    }
                    composable("member") {
                        MemberHomeScreen(
                            viewModel = memberViewModel,
                            isDark = isDark,
                            onToggleTheme = { sessionManager.setDarkTheme(!isDark) },
                            onOpenPolicy = { navController.navigate("policy") },
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("admin") {
                        AdminHomeScreen(
                            viewModel = adminViewModel,
                            isDark = isDark,
                            onToggleTheme = { sessionManager.setDarkTheme(!isDark) },
                            onOpenPolicy = { navController.navigate("policy") },
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("policy") {
                        // Visiting Policy never clears session — back returns right to panel (commit eecaf96)
                        PolicyScreen(
                            memberCount = authState.memberCount,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
