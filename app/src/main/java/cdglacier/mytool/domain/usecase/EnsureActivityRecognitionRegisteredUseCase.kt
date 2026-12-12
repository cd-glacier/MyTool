package cdglacier.mytool.domain.usecase

import cdglacier.mytool.tracking.LocationTrackingManager
import javax.inject.Inject

class EnsureActivityRecognitionRegisteredUseCase @Inject constructor(
    private val manager: LocationTrackingManager,
) {
    suspend operator fun invoke() {
        manager.ensureActivityRecognitionRegistered()
    }
}
