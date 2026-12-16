package cdglacier.mytool.ui.screen.launcher.initial

import cdglacier.mytool.domain.usecase.InitialSection

data class InitialSearchUiState(
    val isLoading: Boolean = true,
    val sections: List<InitialSection> = emptyList(),
)
