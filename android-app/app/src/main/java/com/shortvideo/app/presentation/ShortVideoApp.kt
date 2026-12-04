package com.shortvideo.app.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shortvideo.app.presentation.navigation.AppNavHost
import com.shortvideo.app.presentation.navigation.Screen

/** Compose 根：底部导航 + NavHost。 */
@Composable
fun ShortVideoApp() {
    val navController: NavHostController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == Screen.Feed.route ||
        currentRoute == Screen.Discover.route ||
        currentRoute == Screen.Publish.route ||
        currentRoute == Screen.Message.route ||
        currentRoute?.startsWith("profile/") == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                ShortVideoBottomBar(currentRoute = currentRoute, navController = navController)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
private fun ShortVideoBottomBar(
    currentRoute: String?,
    navController: NavHostController,
) {
    val tabs = listOf(
        BottomTab(Screen.Feed.route, "首页", Icons.Filled.Home),
        BottomTab(Screen.Discover.route, "发现", Icons.Filled.Explore),
        BottomTab(Screen.Publish.route, "发布", Icons.Filled.VideoCall),
        BottomTab(Screen.Message.route, "消息", Icons.AutoMirrored.Filled.Message),
        BottomTab(Screen.Profile.createRoute("me"), "我", Icons.Filled.Person),
    )

    NavigationBar {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route ||
                (tab.route.startsWith("profile/") && currentRoute?.startsWith("profile/") == true)
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != tab.route) {
                        navController.navigate(tab.route) {
                            popUpTo(Screen.Feed.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
            )
        }
    }
}
