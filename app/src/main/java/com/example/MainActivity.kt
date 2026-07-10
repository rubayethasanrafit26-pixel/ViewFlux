package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VideoViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: VideoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Determine whether to display the Bottom Navigation Bar
                val showBottomBar = currentRoute != null && 
                        !currentRoute.startsWith("detail") && 
                        currentRoute != "upload"

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = Color(0xFF121212), // Elegant Deep Slate
                                tonalElevation = 0.dp,
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .testTag("main_bottom_bar")
                                    .border(1.dp, Color.White.copy(alpha = 0.05f)) // subtle top outline
                            ) {
                                val itemColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF06B6D4), // Cyan active icon
                                    unselectedIconColor = Color(0xFF94A3B8), // Muted slate inactive
                                    selectedTextColor = Color.White,
                                    unselectedTextColor = Color(0xFF94A3B8),
                                    indicatorColor = Color(0xFF06B6D4).copy(alpha = 0.12f)
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = {
                                        navController.navigate("home") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home,
                                            contentDescription = "Home"
                                        )
                                    },
                                    label = { Text("Home", fontSize = 10.sp, fontWeight = if (currentRoute == "home") FontWeight.Bold else FontWeight.Normal) },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_home_item")
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "shorts",
                                    onClick = {
                                        navController.navigate("shorts") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == "shorts") Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow,
                                            contentDescription = "Shorts"
                                        )
                                    },
                                    label = { Text("Shorts", fontSize = 10.sp, fontWeight = if (currentRoute == "shorts") FontWeight.Bold else FontWeight.Normal) },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_shorts_item")
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "studio",
                                    onClick = {
                                        navController.navigate("studio") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == "studio") Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                                            contentDescription = "Studio"
                                        )
                                    },
                                    label = { Text("Studio", fontSize = 10.sp, fontWeight = if (currentRoute == "studio") FontWeight.Bold else FontWeight.Normal) },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_studio_item")
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "library",
                                    onClick = {
                                        navController.navigate("library") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == "library") Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary,
                                            contentDescription = "Library"
                                        )
                                    },
                                    label = { Text("Library", fontSize = 10.sp, fontWeight = if (currentRoute == "library") FontWeight.Bold else FontWeight.Normal) },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_library_item")
                                )

                                NavigationBarItem(
                                    selected = currentRoute == "admin",
                                    onClick = {
                                        navController.navigate("admin") {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == "admin") Icons.Filled.Security else Icons.Outlined.Security,
                                            contentDescription = "Admin"
                                        )
                                    },
                                    label = { Text("Admin", fontSize = 10.sp, fontWeight = if (currentRoute == "admin") FontWeight.Bold else FontWeight.Normal) },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_admin_item")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onVideoClick = { videoId ->
                                    viewModel.selectVideo(videoId)
                                    navController.navigate("detail/$videoId")
                                }
                            )
                        }

                        composable("shorts") {
                            ShortsScreen(viewModel = viewModel)
                        }

                        composable("studio") {
                            CreatorStudioScreen(
                                viewModel = viewModel,
                                onNavigateToUpload = { navController.navigate("upload") }
                            )
                        }

                        composable("upload") {
                            UploadVideoScreen(
                                viewModel = viewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable("library") {
                            LibraryScreen(
                                viewModel = viewModel,
                                onVideoClick = { videoId ->
                                    viewModel.selectVideo(videoId)
                                    navController.navigate("detail/$videoId")
                                }
                            )
                        }

                        composable("admin") {
                            AdminPanelScreen(viewModel = viewModel)
                        }

                        composable(
                            route = "detail/{videoId}",
                            arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                        ) {
                            VideoDetailScreen(
                                viewModel = viewModel,
                                onBackClick = { navController.popBackStack() },
                                onRelatedVideoClick = { relId ->
                                    viewModel.selectVideo(relId)
                                    // Navigate and clear stack if we're details back & forth
                                    navController.navigate("detail/$relId") {
                                        popUpTo("home")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
