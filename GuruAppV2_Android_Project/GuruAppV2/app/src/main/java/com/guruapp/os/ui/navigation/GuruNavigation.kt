package com.guruapp.os.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.guruapp.os.ui.analytics.AnalyticsScreen
import com.guruapp.os.ui.dashboard.DashboardScreen
import com.guruapp.os.ui.farm.FarmScreen
import com.guruapp.os.ui.fitness.FitnessScreen
import com.guruapp.os.ui.more.MoreScreen
import com.guruapp.os.ui.planner.ChallengeScreen
import com.guruapp.os.ui.routine.RoutineScreen
import com.guruapp.os.ui.settings.SettingsScreen
import com.guruapp.os.ui.solar.SolarScreen
import com.guruapp.os.ui.splash.SplashScreen
import com.guruapp.os.ui.theme.GoldPrimary
import com.guruapp.os.ui.youtube.YouTubeScreen

sealed class GuruRoute(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Splash : GuruRoute("splash", "Splash")
    data object Home : GuruRoute("home", "Home", Icons.Default.Home)
    data object Planner : GuruRoute("planner", "Planner", Icons.Default.CalendarMonth)
    data object Business : GuruRoute("business", "Business", Icons.Default.WbSunny)
    data object Fitness : GuruRoute("fitness", "Fitness", Icons.Default.FitnessCenter)
    data object More : GuruRoute("more", "More", Icons.Default.GridView)

    // Secondary routes accessible from More & Dashboard
    data object YouTube : GuruRoute("youtube", "YouTube Studio")
    data object Farm : GuruRoute("farm", "Farm Management")
    data object Routine : GuruRoute("routine", "Daily Routine")
    data object Analytics : GuruRoute("analytics", "Analytics")
    data object Settings : GuruRoute("settings", "Settings")
}

private val bottomNavItems = listOf(
    GuruRoute.Home,
    GuruRoute.Planner,
    GuruRoute.Business,
    GuruRoute.Fitness,
    GuruRoute.More
)

@Composable
fun GuruAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute != GuruRoute.Splash.route

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route ||
                            (item == GuruRoute.More && currentRoute in listOf(
                                GuruRoute.YouTube.route,
                                GuruRoute.Farm.route,
                                GuruRoute.Routine.route,
                                GuruRoute.Analytics.route,
                                GuruRoute.Settings.route
                            ))
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = {
                                item.icon?.let {
                                    Icon(imageVector = it, contentDescription = item.label)
                                }
                            },
                            label = { Text(item.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldPrimary,
                                selectedTextColor = GoldPrimary,
                                indicatorColor = GoldPrimary.copy(alpha = 0.16f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = GuruRoute.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(GuruRoute.Splash.route) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(GuruRoute.Home.route) {
                            popUpTo(GuruRoute.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(GuruRoute.Home.route) {
                DashboardScreen(
                    onNavigate = { target ->
                        if (target in bottomNavItems.map { it.route }) {
                            navigateTopLevel(target)
                        } else {
                            navController.navigate(target) { launchSingleTop = true }
                        }
                    }
                )
            }
            composable(GuruRoute.Planner.route) {
                ChallengeScreen()
            }
            composable(GuruRoute.Business.route) {
                SolarScreen()
            }
            composable(GuruRoute.Fitness.route) {
                FitnessScreen()
            }
            composable(GuruRoute.More.route) {
                MoreScreen(
                    onNavigate = { target ->
                        navController.navigate(target) { launchSingleTop = true }
                    }
                )
            }
            composable(GuruRoute.YouTube.route) {
                YouTubeScreen(onBack = { navController.popBackStack() })
            }
            composable(GuruRoute.Farm.route) {
                FarmScreen(onBack = { navController.popBackStack() })
            }
            composable(GuruRoute.Routine.route) {
                RoutineScreen(onBack = { navController.popBackStack() })
            }
            composable(GuruRoute.Analytics.route) {
                AnalyticsScreen(onBack = { navController.popBackStack() })
            }
            composable(GuruRoute.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
