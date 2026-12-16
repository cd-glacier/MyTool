package cdglacier.mytool.domain.usecase

import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.data.repository.LauncherAppInfo
import cdglacier.mytool.data.repository.LauncherPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetFavoriteAppsUseCase @Inject constructor(
    private val launcherPreferencesRepository: LauncherPreferencesRepository,
    private val appRepository: AppRepository,
) {
    operator fun invoke(): Flow<List<LauncherAppInfo?>> =
        launcherPreferencesRepository.favoriteSlots.map { slots ->
            val installed = appRepository.getInstalledApps().associateBy { it.packageName }
            slots.map { pkg -> pkg?.let { installed[it] } }
        }.flowOn(Dispatchers.IO)
}
