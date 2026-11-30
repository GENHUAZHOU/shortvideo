package com.shortvideo.app.presentation.navigation

/** 所有页面路由集中定义。 */
sealed class Screen(val route: String) {
    data object Feed : Screen("feed")
    data object Discover : Screen("discover")
    data object Publish : Screen("publish")
    data object Message : Screen("message")
    data object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
    data object Login : Screen("login")
    data object Comment : Screen("comment/{videoId}") {
        fun createRoute(videoId: String) = "comment/$videoId"
    }
    data object CreatorCenter : Screen("creator_center")
}
