package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute

@Serializable
data object DashboardRoute

@Serializable
data object QuestsRoute

@Serializable
data object TrackerRoute

@Serializable
data object ToolsRoute

@Serializable
data class ToolDetailRoute(val toolId: String)

@Serializable
data object CardsRoute

@Serializable
data object SettingsRoute

object MiniToolIds {
    const val FOCUS = "focus"
    const val MEDITATION = "meditation"
    const val CALORIES = "calories"
    const val BOOKS = "books"
    const val SCREEN_TIME = "screentime"
    const val DOPAMINE_DETOX = "detox"
    const val SLEEP = "sleep"
    const val HYDRATION_JOURNAL = "hydration_journal"
}
