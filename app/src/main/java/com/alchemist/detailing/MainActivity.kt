package com.alchemist.detailing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.alchemist.detailing.ui.navigation.Dest
import com.alchemist.detailing.ui.navigation.bottomDests
import com.alchemist.detailing.ui.screens.CalculatorScreen
import com.alchemist.detailing.ui.screens.GuideScreen
import com.alchemist.detailing.ui.screens.HistoryScreen
import com.alchemist.detailing.ui.screens.ShelfScreen
import com.alchemist.detailing.ui.theme.Amber
import com.alchemist.detailing.ui.theme.CardDark
import com.alchemist.detailing.ui.theme.DetailingAlchemistTheme
import com.alchemist.detailing.ui.theme.Graphite
import com.alchemist.detailing.ui.theme.NeonCyan
import com.alchemist.detailing.ui.theme.TextSecondary
import com.alchemist.detailing.viewmodel.AlchemistViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DetailingAlchemistTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val vm: AlchemistViewModel = viewModel()
    Scaffold(
        containerColor = Graphite,
        bottomBar = {
            NavigationBar(containerColor = CardDark, contentColor = NeonCyan) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                bottomDests.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.title) },
                        label = { Text(dest.title, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            indicatorColor = NeonCyan.copy(alpha = 0.15f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Dest.Calculator.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Dest.Calculator.route) { CalculatorScreen(vm) }
            composable(Dest.Shelf.route) { ShelfScreen(vm) }
            composable(Dest.Guide.route) { GuideScreen() }
            composable(Dest.History.route) { HistoryScreen(vm) }
        }
    }
}
