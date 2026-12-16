package cdglacier.mytool.domain.usecase

import android.content.Context
import cdglacier.mytool.data.repository.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LaunchAppUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appRepository: AppRepository,
) {
    operator fun invoke(packageName: String): Boolean {
        val intent = appRepository.buildLaunchIntent(packageName) ?: return false
        context.startActivity(intent)
        return true
    }
}
