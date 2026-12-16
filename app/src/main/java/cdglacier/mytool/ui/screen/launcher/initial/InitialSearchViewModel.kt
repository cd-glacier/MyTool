package cdglacier.mytool.ui.screen.launcher.initial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cdglacier.mytool.domain.usecase.GetAppsByInitialUseCase
import cdglacier.mytool.domain.usecase.LaunchAppUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InitialSearchViewModel @Inject constructor(
    private val getAppsByInitialUseCase: GetAppsByInitialUseCase,
    private val launchAppUseCase: LaunchAppUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InitialSearchUiState())
    val uiState: StateFlow<InitialSearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val sections = getAppsByInitialUseCase()
            _uiState.update { it.copy(isLoading = false, sections = sections) }
        }
    }

    fun onAppClick(packageName: String) {
        launchAppUseCase(packageName)
    }
}
