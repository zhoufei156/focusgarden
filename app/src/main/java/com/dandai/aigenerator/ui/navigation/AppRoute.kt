package com.dandai.aigenerator.ui.navigation

sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Settings : AppRoute("settings")
    data object PromptEdit : AppRoute("prompt_edit")
    data object ImagePreview : AppRoute("image_preview")
    data object HistoryDetail : AppRoute("history_detail")
}
