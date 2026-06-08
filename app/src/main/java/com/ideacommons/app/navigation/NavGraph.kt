package com.ideacommons.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ideacommons.app.ui.auth.LoginScreen
import com.ideacommons.app.ui.auth.RegisterScreen
import com.ideacommons.app.ui.ideas.ExportScreen
import com.ideacommons.app.ui.ideas.IdeaDetailScreen
import com.ideacommons.app.ui.ideas.IdeaListScreen
import com.ideacommons.app.ui.ideas.IdeaSubmitScreen
import com.ideacommons.app.ui.profile.ProfileScreen
import com.ideacommons.app.ui.welcome.WelcomeScreen

// =============================================================================
// Route definitions
// =============================================================================

object Routes {
    const val WELCOME = "welcome"
    const val MAIN = "main"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val IDEA_LIST = "idea_list"
    const val IDEA_DETAIL = "idea_detail/{ideaId}"
    const val IDEA_SUBMIT = "idea_submit"
    const val PROFILE = "profile"
    const val EXPORT = "export"

    fun ideaDetail(ideaId: String) = "idea_detail/$ideaId"
}

// =============================================================================
// Bottom navigation destinations (within the main scaffold)
// =============================================================================

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Ideas : BottomNavItem(
        route = Routes.IDEA_LIST,
        label = "创意广场",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object Profile : BottomNavItem(
        route = Routes.PROFILE,
        label = "我的",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}

private val bottomNavItems = listOf(
    BottomNavItem.Ideas,
    BottomNavItem.Profile
)

// =============================================================================
// Root navigation host
// =============================================================================

/**
 * Top-level navigation host. Shows the welcome screen on first launch,
 * then the main app with bottom navigation.
 */
@Composable
fun IdeaCommonsNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME
    ) {
        composable(
            route = Routes.WELCOME,
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) }
        ) {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.MAIN,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) }
        ) {
            MainScaffold(rootNavController = navController)
        }

        composable(
            route = Routes.LOGIN,
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(300)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(300)) }
        ) {
            LoginScreen(
                onLoginSuccess = { navController.popBackStack() },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onSkip = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.REGISTER,
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(300)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(300)) }
        ) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.IDEA_DETAIL,
            arguments = listOf(navArgument("ideaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val ideaId = backStackEntry.arguments?.getString("ideaId") ?: return@composable
            IdeaDetailScreen(
                ideaId = ideaId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) }
            )
        }

        composable(
            route = Routes.IDEA_SUBMIT,
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(300)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(300)) }
        ) {
            IdeaSubmitScreen(
                onSubmitSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) }
            )
        }

        composable(
            route = Routes.EXPORT,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { fadeOut(tween(300)) }
        ) {
            ExportScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

// =============================================================================
// Main scaffold with bottom navigation bar
// =============================================================================

/**
 * The main screen container with a bottom navigation bar.
 * Hosts the idea list and profile screens as top-level tabs.
 * Also provides a FAB-like entry point for submitting new ideas via the top bar.
 */
@Composable
private fun MainScaffold(rootNavController: NavHostController) {
    val innerNavController = rememberNavController()
    val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Determine which bottom nav item is selected
    val currentRoute = currentDestination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            innerNavController.navigate(item.route) {
                                popUpTo(innerNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = innerNavController,
            startDestination = Routes.IDEA_LIST,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.IDEA_LIST) {
                IdeaListScreen(
                    onIdeaClick = { ideaId ->
                        rootNavController.navigate(Routes.ideaDetail(ideaId))
                    },
                    onSubmitClick = {
                        rootNavController.navigate(Routes.IDEA_SUBMIT)
                    },
                    onExportClick = {
                        rootNavController.navigate(Routes.EXPORT)
                    }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    onIdeaClick = { ideaId ->
                        rootNavController.navigate(Routes.ideaDetail(ideaId))
                    },
                    onLoginClick = {
                        rootNavController.navigate(Routes.LOGIN)
                    },
                    onNavigateToLogin = {
                        rootNavController.navigate(Routes.LOGIN)
                    }
                )
            }
        }
    }
}
