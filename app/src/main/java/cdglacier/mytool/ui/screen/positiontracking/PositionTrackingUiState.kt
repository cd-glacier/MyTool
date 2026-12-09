package cdglacier.mytool.ui.screen.positiontracking

import android.net.Uri
import cdglacier.mytool.data.repository.TrackingMode
import cdglacier.mytool.ui.component.LocationPointUiModel
import java.time.LocalDate

data class PositionTrackingUiState(
    val date: LocalDate = LocalDate.now(),
    val points: List<LocationPointUiModel> = emptyList(),
    val trackingEnabled: Boolean = false,
    val trackingMode: TrackingMode = TrackingMode.STATIONARY,
    val foregroundLocationGranted: Boolean = false,
    val backgroundLocationGranted: Boolean = false,
    val journalDirUri: Uri? = null,
    val filenameFormat: String = "yyyy-MM-dd",
    val isExporting: Boolean = false,
    val lastExportedAt: Long? = null,
    val snackbarMessage: String? = null,
    val modeChanges: List<ModeChangeUiModel> = emptyList(),
) {
    val permissionsReady: Boolean
        get() = foregroundLocationGranted && backgroundLocationGranted

    val precisionLabel: String
        get() = when {
            !trackingEnabled -> "OFF"
            trackingMode == TrackingMode.MOVING -> "HIGH"
            else -> "BALANCED"
        }

    val precisionDetail: String
        get() = when {
            !trackingEnabled -> "記録は停止しています"
            trackingMode == TrackingMode.MOVING -> "GPS高精度 / 60秒間隔 (FG)"
            else -> "省電力 / 60秒間隔"
        }
}

data class ModeChangeUiModel(
    val timeLabel: String,
    val modeLabel: String,
    val reasonLabel: String,
)
