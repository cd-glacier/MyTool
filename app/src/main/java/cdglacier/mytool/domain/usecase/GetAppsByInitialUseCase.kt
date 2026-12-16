package cdglacier.mytool.domain.usecase

import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.data.repository.LauncherAppInfo
import javax.inject.Inject

data class InitialSection(
    val bucket: String,
    val apps: List<LauncherAppInfo>,
)

class GetAppsByInitialUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    suspend operator fun invoke(): List<InitialSection> {
        val grouped = appRepository.getInstalledApps().groupBy { InitialBucket.of(it.label) }
        return InitialBucket.ALL.mapNotNull { bucket ->
            grouped[bucket]?.let { InitialSection(bucket, it.sortedBy { app -> app.label.lowercase() }) }
        }
    }
}
