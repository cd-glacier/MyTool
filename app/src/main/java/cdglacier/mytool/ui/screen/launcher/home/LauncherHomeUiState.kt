package cdglacier.mytool.ui.screen.launcher.home

import cdglacier.mytool.data.repository.LauncherAppInfo

data class LauncherHomeUiState(
    val favoriteSlots: List<LauncherAppInfo?> = emptyList(),
    val picker: AppPickerUiState? = null,
)

data class AppPickerUiState(
    val slotIndex: Int,
    val query: String = "",
    val allApps: List<LauncherAppInfo> = emptyList(),
) {
    val filtered: List<LauncherAppInfo>
        get() = if (query.isBlank()) allApps
        else allApps.filter { it.label.contains(query, ignoreCase = true) }
}
