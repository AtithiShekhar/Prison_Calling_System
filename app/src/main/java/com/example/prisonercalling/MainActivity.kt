package com.example.prisonercalling

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prisonercalling.ui.theme.PrisonManagementTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            PrisonManagementTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "splash"
                ) {
                    composable("splash") {
                        SplashScreen(navController)
                    }
                    composable("login_selection") {
                        LoginSelectionScreen(navController)
                    }
                    composable("admin_login") {
                        AdminLoginScreen(navController)
                    }
                    composable("prisoner_login") {
                        PrisonerLoginScreen(navController)
                    }
                    composable("admin_home") {
                        AdminHomeScreen(navController)
                    }
                    composable("add_prisoner_1") {
                        AddPrisonerScreen1(navController)
                    }
                    composable("add_prisoner_2") {
                        AddPrisonerScreen2(navController)
                    }
                    composable("add_prisoner_3") {
                        AddPrisonerScreen3(navController)
                    }
                    composable("prisoner_home/{cardNumber}") { backStackEntry ->
                        val cardNumber = backStackEntry.arguments?.getString("cardNumber") ?: ""
                        PrisonerHomeScreen(navController, cardNumber)
                    }
                    composable(
                        "video_call/{cardNumber}/{receiverName}/{receiverPhone}",
                        arguments = listOf(
                            navArgument("cardNumber") { type = NavType.StringType },
                            navArgument("receiverName") { type = NavType.StringType },
                            navArgument("receiverPhone") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val cardNumber = backStackEntry.arguments?.getString("cardNumber") ?: ""
                        val receiverName = backStackEntry.arguments?.getString("receiverName") ?: ""
                        val receiverPhone = backStackEntry.arguments?.getString("receiverPhone") ?: ""
                        VideoCallScreen(navController, cardNumber, receiverName, receiverPhone) } } } } } }
