package com.example.earthquakes_explorer_v2.navigation

import com.example.earthquakes_explorer_v2.R

enum class NavItem(val route: String, val icon: Int, val title: String) {
    Home("home", R.drawable.home, "Home"),
    Reports("reports", R.drawable.reports, "Reports"),
    Settings("settings", R.drawable.settings, "Settings"),
    AddReport("addReport", R.drawable.settings, "Add Report")
}