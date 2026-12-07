package com.example.studentmarket.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studentmarket.ui.screens.auth.LoginScreen
import com.example.studentmarket.ui.screens.auth.RegisterScreen
import com.example.studentmarket.viewmodel.AuthViewModel

@Composable
fun AppNavGraph(authViewModel: AuthViewModel = viewModel()) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()

    LaunchedEffect(Unit) {
        authViewModel.checkCurrentUser()
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { role ->
                    val dest = if (role == "admin") "admin_dashboard" else "customer_home"
                    navController.navigate(dest) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate("customer_home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // Màn hình tạm kiểm tra phân quyền Customer (sẽ thay bằng HomeScreen ở Giai đoạn 3)
        composable("customer_home") {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Xin chào Sinh viên: ${currentUser?.fullName ?: ""}", fontWeight = FontWeight.Bold)
                Text("Vai trò: ${currentUser?.role} | SĐT: ${currentUser?.phone}")
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = {
                    authViewModel.logout()
                    navController.navigate("login") { popUpTo(0) }
                }) {
                    Text("Đăng xuất")
                }
            }
        }

        // Màn hình tạm kiểm tra phân quyền Admin (sẽ thay bằng AdminDashboardScreen ở Giai đoạn 5)
        composable("admin_dashboard") {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("TRANG QUẢN TRỊ ADMIN", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Quản trị viên: ${currentUser?.fullName ?: ""}")
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = {
                    authViewModel.logout()
                    navController.navigate("login") { popUpTo(0) }
                }) {
                    Text("Đăng xuất")
                }
            }
        }
    }
}