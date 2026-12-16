package cdglacier.mytool.domain.usecase

import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.data.repository.AppUsageRepository
import cdglacier.mytool.data.repository.LauncherAppInfo
import javax.inject.Inject

data class RecentApp(
    val info: LauncherAppInfo,
    val lastUsed: Long,
)

class GetRecentAppsUseCase @Inject constructor(
    private val appRepository: AppRepository,
    private val appUsageRepository: AppUsageRepository,
) {
    suspend operator fun invoke(): List<RecentApp> {
        val lastUsed = appUsageRepository.getLastUsedTimes()
        return appRepository.getInstalledApps()
            .mapNotNull { info ->
                val time = lastUsed[info.packageName] ?: return@mapNotNull null
                RecentApp(info, time)
            }
            .sortedByDescending { it.lastUsed }
    }
}
