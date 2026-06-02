package com.dandai.aigenerator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dandai.aigenerator.ui.screen.HomeScreen
import com.dandai.aigenerator.ui.screen.PlaceholderScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Home.route
    ) {
        composable(AppRoute.Home.route) {
            HomeScreen(onOpenSettings = { navController.navigate(AppRoute.Settings.route) })
        }
        composable(AppRoute.Settings.route) {
            PlaceholderScreen(title = "设置", onBack = navController::navigateUp)
        }
        composable(AppRoute.PromptEdit.route) {
            PlaceholderScreen(title = "编辑提示词", onBack = navController::navigateUp)
        }
        composable(AppRoute.ImagePreview.route) {
            PlaceholderScreen(title = "图片预览", onBack = navController::navigateUp)
        }
        composable(AppRoute.HistoryDetail.route) {
            PlaceholderScreen(title = "历史详情", onBack = navController::navigateUp)
        }
    }
}
