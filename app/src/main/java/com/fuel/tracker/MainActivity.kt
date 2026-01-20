package com.fuel.tracker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abid.fueltracker.screens.AddEntryScreen
import com.fuel.tracker.screens.HistoryScreen
import com.fuel.tracker.screens.HomeScreen
import com.abid.fueltracker.ui.theme.FuelTrackerTheme
import com.fuel.tracker.viewmodel.FuelViewModel
import com.fuel.tracker.screens.OnboardingScreen
import androidx.core.content.edit

// ... imports


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Check if onboarding is completed
        val sharedPref = getPreferences(Context.MODE_PRIVATE)
        val isOnboardingCompleted = sharedPref.getBoolean("IS_ONBOARDING_COMPLETED", false)

        setContent {
            FuelTrackerTheme {
                // State to control Onboarding visibility
                var showOnboarding by remember { mutableStateOf(!isOnboardingCompleted) }

                // State to control Main Navigation (Home vs Add vs History)
                var currentScreen by remember { mutableStateOf("home") }

                // Initialize ViewModel here so it persists across screen changes
                val viewModel: FuelViewModel = viewModel()

                if (showOnboarding) {
                    OnboardingScreen(
                        onFinish = {
                            sharedPref.edit(){
                            putBoolean("IS_ONBOARDING_COMPLETED", true)
                        }
                            showOnboarding = false
                        }
                    )
                } else {
                    // This 'when' block handles the actual navigation
                    when (currentScreen) {
                        "home" -> HomeScreen(
                            viewModel = viewModel,
                            onNavigateToAddEntry = { currentScreen = "add" },
                            onNavigateToHistory = { currentScreen = "history" }
                        )
                        "add" -> AddEntryScreen(
                            viewModel = viewModel,
                            onNavigateBack = { currentScreen = "home" }
                        )
                        "history" -> HistoryScreen(
                            viewModel = viewModel,
                            onNavigateBack = { currentScreen = "home" }
                        )
                    }
                }
            }
        }
    }
}


@Preview
@Composable
fun FuelTrackerApp() {
    val viewModel: FuelViewModel = viewModel()
    var currentScreen by remember { mutableStateOf("home") }

    when (currentScreen) {
        "home" -> HomeScreen(
            viewModel = viewModel,
            onNavigateToAddEntry = { currentScreen = "add" },
            onNavigateToHistory = { currentScreen = "history" }
        )
        "add" -> AddEntryScreen(
            viewModel = viewModel,
            onNavigateBack = { currentScreen = "home" }
        )
        "history" -> HistoryScreen(
            viewModel = viewModel,
            onNavigateBack = { currentScreen = "home" }
        )
    }
}