package com.undef.manoslocales.ui.login

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.undef.manoslocales.ui.data.SessionManager
import com.undef.manoslocales.ui.database.UserViewModel
import com.undef.manoslocales.ui.database.UserViewModelFactory

@Composable
fun AuthNavGraph(
    navController: NavHostController,
    onLoginSuccess: (role: String) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val sessionManager = remember { SessionManager(application) }

    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(application, sessionManager)
    )

    val goToVerification = { email: String, uid: String ->
        navController.navigate("verification/${Uri.encode(email)}/$uid") {
            popUpTo("login")
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(
                viewModel = userViewModel,
                onLoginSuccess = onLoginSuccess,
                onRegisterClick = { navController.navigate("register") },
                onForgotPasswordClick = { navController.navigate("forgotpassword") },
                onUnverified = goToVerification
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = userViewModel,
                onRegisterSuccess = goToVerification,
                onLoginClick = { navController.popBackStack("login", inclusive = false) }
            )
        }

        composable("verification/{email}/{uid}") { backStack ->
            val email = backStack.arguments?.getString("email") ?: ""
            val uid = backStack.arguments?.getString("uid") ?: ""

            VerificationScreen(
                email = email,
                uid = uid,
                viewModel = userViewModel,
                onVerificationSuccess = { navController.popBackStack("login", inclusive = false) },
                onBack = { navController.popBackStack() }
            )
        }

        composable("forgotpassword") {
            ForgotPasswordScreen(
                userViewModel = userViewModel,
                onBackToLoginClick = { navController.popBackStack() },
                onCodeSent = { email ->
                    navController.navigate("reset_verification/${Uri.encode(email)}")
                }
            )
        }

        composable("reset_verification/{email}") { backStack ->
            val email = backStack.arguments?.getString("email") ?: ""

            ResetVerificationScreen(
                email = email,
                viewModel = userViewModel,
                onBack = { navController.popBackStack("login", inclusive = false) }
            )
        }
    }
}
