package com.javastudio.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.ui.navigation.MainTabRoutes
import com.javastudio.mobile.ui.navigation.Routes
import com.javastudio.mobile.ui.screens.editor.EditorScreen
import com.javastudio.mobile.ui.screens.home.HomeScreen
import com.javastudio.mobile.ui.screens.learn.InteractiveLearnScreen
import com.javastudio.mobile.ui.screens.learn.LearnScreen
import com.javastudio.mobile.ui.screens.learn.LessonScreen
import com.javastudio.mobile.ui.screens.practice.ChallengeScreen
import com.javastudio.mobile.ui.screens.practice.PracticeScreen
import com.javastudio.mobile.ui.screens.projects.ProjectScreen
import com.javastudio.mobile.ui.screens.projects.ProjectsScreen
import com.javastudio.mobile.ui.screens.settings.SettingsScreen

private data class MainDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val destinations = listOf(
    MainDestination(Routes.Home, "Home", Icons.Outlined.Home),
    MainDestination(Routes.Projects, "Projects", Icons.Outlined.FolderOpen),
    MainDestination(Routes.Learn, "Learn", Icons.Outlined.School),
    MainDestination(Routes.Practice, "Practice", Icons.Outlined.Code),
    MainDestination(Routes.Settings, "Settings", Icons.Outlined.Settings),
)

@Composable
fun JavaStudioApp(
    application: JavaStudioApplication,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showMainNavigation = currentRoute in MainTabRoutes
    val wideLayout = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 720

    fun navigateMain(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(Modifier.fillMaxSize()) {
        if (showMainNavigation && wideLayout) {
            NavigationRail(
                modifier = Modifier.width(76.dp),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                destinations.forEach { destination ->
                    NavigationRailItem(
                        selected = currentRoute == destination.route,
                        onClick = { navigateMain(destination.route) },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showMainNavigation && !wideLayout) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        destinations.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = { navigateMain(destination.route) },
                                icon = { Icon(destination.icon, contentDescription = destination.label) },
                                label = { Text(destination.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.Home,
                ) {
                    composable(Routes.Home) {
                        HomeScreen(
                            application = application,
                            onOpenProjects = { navigateMain(Routes.Projects) },
                            onCreateProject = { navigateMain(Routes.Projects) },
                            onOpenProject = { id -> navController.navigate(Routes.project(id)) },
                            onOpenFile = { projectId, path -> navController.navigate(Routes.editor(projectId, path)) },
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onOpenChallenge = { id -> navController.navigate(Routes.challenge(id)) },
                        )
                    }
                    composable(Routes.Projects) {
                        ProjectsScreen(
                            application = application,
                            onOpenProject = { id -> navController.navigate(Routes.project(id)) },
                            onCreateProject = { projectId ->
                                navController.navigate(Routes.project(projectId))
                            },
                        )
                    }
                    composable(Routes.Learn) {
                        LearnScreen(
                            application = application,
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                        )
                    }
                    composable(Routes.Practice) {
                        PracticeScreen(
                            application = application,
                            onOpenChallenge = { id -> navController.navigate(Routes.challenge(id)) },
                        )
                    }
                    composable(Routes.Settings) {
                        SettingsScreen(application = application)
                    }
                    composable(
                        route = Routes.ProjectPattern,
                        arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
                    ) { entry ->
                        val projectId = entry.arguments?.getString("projectId").orEmpty()
                        ProjectScreen(
                            application = application,
                            projectId = projectId,
                            onBack = { navController.popBackStack() },
                            onOpenFile = { path -> navController.navigate(Routes.editor(projectId, path)) },
                        )
                    }
                    composable(
                        route = Routes.EditorPattern,
                        arguments = listOf(
                            navArgument("projectId") { type = NavType.StringType },
                            navArgument("path") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                        ),
                    ) { entry ->
                        val projectId = entry.arguments?.getString("projectId").orEmpty()
                        val path = entry.arguments?.getString("path").orEmpty()
                        EditorScreen(
                            application = application,
                            projectId = projectId,
                            initialPath = path,
                            onBack = { navController.popBackStack() },
                            onOpenInteractiveLesson = { lessonId ->
                                navController.navigate(Routes.interactiveLesson(lessonId))
                            },
                        )
                    }
                    composable(
                        route = Routes.LessonPattern,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        LessonScreen(
                            application = application,
                            lessonId = lessonId,
                            onBack = { navController.popBackStack() },
                            onOpenInteractive = { navController.navigate(Routes.interactiveLesson(lessonId)) },
                        )
                    }
                    composable(
                        route = Routes.InteractiveLessonPattern,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        InteractiveLearnScreen(
                            application = application,
                            lessonId = lessonId,
                            onBack = { navController.popBackStack() },
                            onOpenLab = { projectId, path ->
                                navController.navigate(Routes.editor(projectId, path))
                            },
                        )
                    }
                    composable(
                        route = Routes.ChallengePattern,
                        arguments = listOf(navArgument("challengeId") { type = NavType.StringType }),
                    ) { entry ->
                        val challengeId = entry.arguments?.getString("challengeId").orEmpty()
                        ChallengeScreen(
                            application = application,
                            challengeId = challengeId,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
