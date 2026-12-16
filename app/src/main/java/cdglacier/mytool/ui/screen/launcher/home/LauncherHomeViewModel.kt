package cdglacier.mytool.ui.screen.launcher.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cdglacier.mytool.data.repository.LauncherPreferencesRepository
import cdglacier.mytool.domain.usecase.GetFavoriteAppsUseCase
import cdglacier.mytool.domain.usecase.GetInstalledAppsUseCase
import cdglacier.mytool.domain.usecase.LaunchAppUseCase
import cdglacier.mytool.domain.usecase.SetFavoriteAppUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LauncherHomeViewModel @Inject constructor(
    private val getFavoriteAppsUseCase: GetFavoriteAppsUseCase,
    private val setFavoriteAppUseCase: SetFavoriteAppUseCase,
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val launchAppUseCase: LaunchAppUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LauncherHomeUiState(
            favoriteSlots = List(LauncherPreferencesRepository.FAVORITE_SLOT_COUNT) { null },
        ),
    )
    val uiState: StateFlow<LauncherHomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getFavoriteAppsUseCase().collect { slots ->
                _uiState.update { it.copy(favoriteSlots = slots) }
            }
        }
    }

    fun onSlotTap(slotIndex: Int) {
        val app = _uiState.value.favoriteSlots.getOrNull(slotIndex)
        if (app != null) {
            launchAppUseCase(app.packageName)
        } else {
            viewModelScope.launch {
                val apps = getInstalledAppsUseCase()
                _uiState.update { it.copy(picker = AppPickerUiState(slotIndex = slotIndex, allApps = apps)) }
            }
        }
    }

    fun onSlotLongPress(slotIndex: Int) {
        viewModelScope.launch {
            setFavoriteAppUseCase(slotIndex, null)
        }
    }

    fun onPickerQueryChange(query: String) {
        _uiState.update { it.copy(picker = it.picker?.copy(query = query)) }
    }

    fun onPickerSelect(packageName: String) {
        val slotIndex = _uiState.value.picker?.slotIndex ?: return
        viewModelScope.launch {
            setFavoriteAppUseCase(slotIndex, packageName)
            _uiState.update { it.copy(picker = null) }
        }
    }

    fun onPickerDismiss() {
        _uiState.update { it.copy(picker = null) }
    }
}
