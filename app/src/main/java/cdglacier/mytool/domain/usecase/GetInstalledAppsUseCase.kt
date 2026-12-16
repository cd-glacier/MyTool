package cdglacier.mytool.domain.usecase

import cdglacier.mytool.data.repository.AppRepository
import cdglacier.mytool.data.repository.LauncherAppInfo
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val appRepository: AppRepository,
) {
    suspend operator fun invoke(): List<LauncherAppInfo> = appRepository.getInstalledApps()
}
