package com.shortvideo.app.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.shortvideo.app.presentation.auth.LoginScreen
import com.shortvideo.app.presentation.comment.CommentSheet
import com.shortvideo.app.presentation.discover.DiscoverScreen
import com.shortvideo.app.presentation.feed.FeedScreen
import com.shortvideo.app.presentation.message.MessageScreen
import com.shortvideo.app.presentation.profile.ProfileScreen
import com.shortvideo.app.presentation.publish.PublishScreen

/** 应用全部路由图。 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Feed.route,
        modifier = modifier,
    ) {
        composable(Screen.Feed.route) {
            FeedScreen(
                onOpenComments = { videoId ->
                    navController.navigate(Screen.Comment.createRoute(videoId))
                },
            )
        }

        composable(Screen.Discover.route) {
            DiscoverScreen()
        }

        composable(Screen.Publish.route) {
            PublishScreen(
                onPublished = {
                    navController.navigate(Screen.Feed.route) {
                        popUpTo(Screen.Feed.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Message.route) {
            MessageScreen()
        }

        composable(
            route = Screen.Profile.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { entry ->
            val userId = entry.arguments?.getString("userId").orEmpty()
            ProfileScreen(
                userId = userId,
                onOpenCreatorCenter = { navController.navigate(Screen.CreatorCenter.route) },
                onOpenLogin = { navController.navigate(Screen.Login.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Feed.route) {
                        popUpTo(Screen.Feed.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(onLoginSuccess = { navController.popBackStack() })
        }

        composable(
            route = Screen.Comment.route,
            arguments = listOf(navArgument("videoId") { type = NavType.StringType }),
        ) { entry ->
            val videoId = entry.arguments?.getString("videoId").orEmpty()
            CommentSheet(
                videoId = videoId,
                onDismiss = { navController.popBackStack() },
            )
        }

        composable(Screen.CreatorCenter.route) {
            CreatorCenterScreen(onBack = { navController.popBackStack() })
        }
    }
}

/** 创作者中心骨架：数据概览与发布入口。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatorCenterScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("创作者中心") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("创作数据", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CreatorStatCard("作品", "12")
                CreatorStatCard("获赞", "3.4万")
                CreatorStatCard("粉丝", "1.2万")
            }
            Button(onClick = {}) { Text("发布新作品") }
            OutlinedButton(onClick = {}) { Text("数据中心") }
        }
    }
}

@Composable
private fun CreatorStatCard(label: String, value: String) {
    Card {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = value, style = MaterialTheme.typography.titleLarge)
            Text(text = label, style = MaterialTheme.typography.bodySmall)
        }
    }
}
