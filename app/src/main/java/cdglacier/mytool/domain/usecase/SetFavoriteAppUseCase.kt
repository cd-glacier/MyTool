package cdglacier.mytool.domain.usecase

import cdglacier.mytool.data.repository.LauncherPreferencesRepository
import javax.inject.Inject

class SetFavoriteAppUseCase @Inject constructor(
    private val launcherPreferencesRepository: LauncherPreferencesRepository,
) {
    suspend operator fun invoke(slotIndex: Int, packageName: String?) {
        launcherPreferencesRepository.setFavorite(slotIndex, packageName)
    }
}
