package com.shortvideo.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.shortvideo.app.presentation.auth.LoginScreen
import com.shortvideo.app.presentation.comment.CommentSheet
import com.shortvideo.app.presentation.creator.CreatorCenterScreen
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
            CreatorCenterScreen(
                onBack = { navController.popBackStack() },
                onNavigateToPublish = {
                    navController.navigate(Screen.Publish.route) {
                        popUpTo(Screen.Feed.route) { inclusive = false }
                    }
                },
            )
        }
    }
}
