package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.repository.PrepRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local Room Database & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PrepRepository(database.prepDao())

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                // Instantiate ViewModel using the Factory pattern
                val prepViewModel: PrepViewModel = viewModel(
                    factory = PrepViewModelFactory(application, repository)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(navController = navController)
                        }
                        composable("dashboard") {
                            DashboardScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("daily_tracker") {
                            DailyTrackerScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("pomodoro") {
                            PomodoroScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("chapters") {
                            ChapterChecklistScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("mock_tests") {
                            MockTestTrackerScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("analytics") {
                            AnalyticsScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("ai_tutor") {
                            AiTutorScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("revision") {
                            RevisionPlannerScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("achievements") {
                            AchievementsScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("settings") {
                            SettingsScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("uploads_center") {
                            UploadsCenterScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("friend_chat") {
                            FriendChatScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("ai_test_setup") {
                            AiTestSetupScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("wrong_answer_notebook") {
                            WrongAnswerNotebookScreen(navController = navController, viewModel = prepViewModel)
                        }
                        composable("ai_test_active/{subject}/{difficulty}/{chapterIds}") { backStackEntry ->
                            val subject = backStackEntry.arguments?.getString("subject") ?: "Biology"
                            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "Medium"
                            val chapterIds = backStackEntry.arguments?.getString("chapterIds") ?: ""
                            AiTestActiveScreen(
                                navController = navController,
                                viewModel = prepViewModel,
                                subject = subject,
                                difficulty = difficulty,
                                chapterIds = chapterIds
                            )
                        }
                    }
                }
            }
        }
    }
}
