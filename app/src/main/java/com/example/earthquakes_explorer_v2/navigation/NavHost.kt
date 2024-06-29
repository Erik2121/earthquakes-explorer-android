package com.example.earthquakes_explorer_v2.navigation

import android.annotation.SuppressLint
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.earthquakes_explorer_v2.screens.ui.home.HomeScreen
import com.example.earthquakes_explorer_v2.screens.ui.reports.AddReportScreen
import com.example.earthquakes_explorer_v2.screens.ui.reports.Reports
import com.example.earthquakes_explorer_v2.screens.ui.settings.SettingsScreen


import com.google.firebase.auth.FirebaseAuth

private lateinit var auth: FirebaseAuth

@Composable
fun NavigationHost(
    navController: NavHostController,
    @SuppressLint("ModifierParameter") padding: Modifier
) {
    auth = FirebaseAuth.getInstance()
    NavHost(navController, startDestination = NavItem.Home.route) {
        composable(NavItem.Home.route) { HomeScreen(auth) }
        composable(NavItem.Reports.route) { Reports(navController) }
        composable(NavItem.Settings.route) { SettingsScreen() }
        composable(NavItem.AddReport.route) { AddReportScreen(navController) }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        NavItem.Home,
        NavItem.Reports,
        NavItem.Settings
    )

    NavigationBar() {
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(painterResource(id = item.icon), contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
