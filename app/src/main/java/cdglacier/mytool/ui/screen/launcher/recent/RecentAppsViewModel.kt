package cdglacier.mytool.ui.screen.launcher.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cdglacier.mytool.data.repository.AppUsageRepository
import cdglacier.mytool.domain.usecase.GetRecentAppsUseCase
import cdglacier.mytool.domain.usecase.LaunchAppUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecentAppsViewModel @Inject constructor(
    private val getRecentAppsUseCase: GetRecentAppsUseCase,
    private val appUsageRepository: AppUsageRepository,
    private val launchAppUseCase: LaunchAppUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecentAppsUiState())
    val uiState: StateFlow<RecentAppsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val hasPermission = appUsageRepository.hasUsageAccess()
            if (!hasPermission) {
                _uiState.update { it.copy(isLoading = false, hasPermission = false, items = emptyList()) }
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, hasPermission = true) }
            val items = getRecentAppsUseCase()
            _uiState.update { it.copy(isLoading = false, items = items) }
        }
    }

    fun onAppClick(packageName: String) {
        launchAppUseCase(packageName)
    }
}
