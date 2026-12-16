package com.example.countdownapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.countdownapp.ui.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String) {
    object Countdowns : Screen("countdowns", "Countdowns")
    object Addictions : Screen("addictions", "Addictions")
    object AddEvent : Screen("add_event", "Add Event")
    object ArchivedEvents : Screen("archived_events", "Archived Events")
    object AddictionDetail : Screen("addiction_detail/{programId}", "Addiction Detail") {
        fun createRoute(programId: String) = "addiction_detail/$programId"
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val navController = rememberNavController()
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Countdowns") },
                    label = { Text("Countdowns") },
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        navController.navigate(Screen.Countdowns.route) {
                            popUpTo(Screen.Countdowns.route) { inclusive = true }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Addictions") },
                    label = { Text("Addictions") },
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        navController.navigate(Screen.Addictions.route) {
                            popUpTo(Screen.Countdowns.route) { inclusive = false }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Countdowns.route) {
                composable(Screen.Countdowns.route) {
                    CountdownListScreen(
                        viewModel = viewModel,
                        onAddEventClick = { navController.navigate(Screen.AddEvent.route) },
                        onArchiveClick = { navController.navigate(Screen.ArchivedEvents.route) }
                    )
                }
                composable(Screen.Addictions.route) {
                    AddictionTrackerScreen(
                        viewModel = viewModel,
                        onProgramClick = { programId ->
                            navController.navigate(Screen.AddictionDetail.createRoute(programId))
                        }
                    )
                }
                composable(Screen.AddEvent.route) {
                    AddEventScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.ArchivedEvents.route) {
                    ArchivedEventsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("addiction_detail/{programId}") { backStackEntry ->
                    val programId = backStackEntry.arguments?.getString("programId") ?: ""
                    AddictionDetailScreen(
                        viewModel = viewModel,
                        programId = programId,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
