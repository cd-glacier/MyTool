package cdglacier.mytool.tracking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import cdglacier.mytool.data.repository.TrackingMode
import cdglacier.mytool.data.repository.TrackingModeChangeReason
import cdglacier.mytool.data.repository.TrackingStateRepository
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionResult
import com.google.android.gms.location.DetectedActivity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ActivityRecognitionReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Deps {
        fun trackingStateRepository(): TrackingStateRepository
        fun trackingManager(): LocationTrackingManager
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_ACTIVITY_TRANSITION) return
        if (!ActivityTransitionResult.hasResult(intent)) return
        val result = ActivityTransitionResult.extractResult(intent) ?: return

        val appContext = context.applicationContext
        val deps = EntryPointAccessors.fromApplication(appContext, Deps::class.java)
        val pending = goAsync()
        scope.launch {
            try {
                val latestTarget = result.transitionEvents
                    .lastOrNull { it.transitionType == ActivityTransition.ACTIVITY_TRANSITION_ENTER }
                if (latestTarget == null) {
                    result.transitionEvents.lastOrNull()?.let {
                        deps.trackingManager().recordActivityRecognitionEvent(it.activityType)
                    }
                    return@launch
                }
                if (!deps.trackingStateRepository().trackingEnabled.first()) {
                    deps.trackingManager()
                        .recordActivityRecognitionEvent(latestTarget.activityType)
                    return@launch
                }
                when (latestTarget.activityType) {
                    DetectedActivity.IN_VEHICLE,
                    DetectedActivity.ON_BICYCLE,
                    DetectedActivity.RUNNING,
                    DetectedActivity.WALKING -> deps.trackingManager().switchMode(
                        TrackingMode.MOVING,
                        TrackingModeChangeReason.ACTIVITY_RECOGNITION,
                        latestTarget.activityType,
                    )
                    DetectedActivity.STILL -> deps.trackingManager().switchMode(
                        TrackingMode.STATIONARY,
                        TrackingModeChangeReason.ACTIVITY_RECOGNITION,
                        latestTarget.activityType,
                    )
                    else -> deps.trackingManager()
                        .recordActivityRecognitionEvent(latestTarget.activityType)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_ACTIVITY_TRANSITION = "cdglacier.mytool.ACTION_ACTIVITY_TRANSITION"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        val MOVING_ACTIVITIES = listOf(
            DetectedActivity.IN_VEHICLE,
            DetectedActivity.ON_BICYCLE,
            DetectedActivity.RUNNING,
            DetectedActivity.WALKING,
        )
    }
}
