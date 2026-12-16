package cdglacier.mytool.ui.screen.launcher.recent

import cdglacier.mytool.domain.usecase.RecentApp

data class RecentAppsUiState(
    val isLoading: Boolean = true,
    val hasPermission: Boolean = true,
    val items: List<RecentApp> = emptyList(),
)
