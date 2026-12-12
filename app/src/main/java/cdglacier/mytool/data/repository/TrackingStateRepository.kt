package cdglacier.mytool.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.trackingDataStore: DataStore<Preferences> by preferencesDataStore(name = "tracking_prefs")

enum class TrackingMode { STATIONARY, MOVING }

enum class TrackingModeChangeReason {
    ACTIVITY_RECOGNITION,
    DISTANCE,
    STATIONARY_TIMEOUT,
    MANUAL_START,
    MANUAL_STOP,
    BOOT,
    AR_EVENT,
    AR_REGISTERED,
    AR_REGISTER_FAILED,
}

data class TrackingModeChange(
    val timestamp: Long,
    val mode: TrackingMode?,
    val reason: TrackingModeChangeReason,
    val activityType: Int? = null,
    val detail: String? = null,
)

internal const val MAX_MODE_CHANGE_HISTORY = 50
private const val MAX_DETAIL_LENGTH = 80

internal fun encodeModeChangeHistory(changes: List<TrackingModeChange>): String =
    changes.takeLast(MAX_MODE_CHANGE_HISTORY).joinToString("\n") { change ->
        listOf(
            change.timestamp.toString(),
            change.mode?.name ?: "",
            change.reason.name,
            change.activityType?.toString() ?: "",
            change.detail?.replace(Regex("[|\\r\\n]"), " ")?.take(MAX_DETAIL_LENGTH) ?: "",
        ).joinToString("|")
    }

internal fun decodeModeChangeHistory(encoded: String?): List<TrackingModeChange> {
    if (encoded.isNullOrEmpty()) return emptyList()
    return encoded.lines().mapNotNull { line ->
        runCatching {
            val parts = line.split("|")
            TrackingModeChange(
                timestamp = parts[0].toLong(),
                mode = parts[1].takeIf { it.isNotEmpty() }?.let { TrackingMode.valueOf(it) },
                reason = TrackingModeChangeReason.valueOf(parts[2]),
                activityType = parts.getOrNull(3)?.takeIf { it.isNotEmpty() }?.toInt(),
                detail = parts.getOrNull(4)?.takeIf { it.isNotEmpty() },
            )
        }.getOrNull()
    }.takeLast(MAX_MODE_CHANGE_HISTORY)
}

interface TrackingStateRepository {
    val trackingEnabled: Flow<Boolean>
    val mode: Flow<TrackingMode>
    val modeChangeHistory: Flow<List<TrackingModeChange>>
    suspend fun setTrackingEnabled(enabled: Boolean)
    suspend fun setMode(mode: TrackingMode)
    suspend fun recordModeChange(change: TrackingModeChange)
    suspend fun getLastSignificantMoveAt(): Long
    suspend fun setLastSignificantMoveAt(epochMillis: Long)
}

@Singleton
class TrackingStateRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : TrackingStateRepository {

    private val ENABLED_KEY = booleanPreferencesKey("tracking_enabled")
    private val MODE_KEY = stringPreferencesKey("tracking_mode")
    private val LAST_MOVE_KEY = longPreferencesKey("last_significant_move_at")
    private val MODE_CHANGE_HISTORY_KEY = stringPreferencesKey("mode_change_history")

    override val trackingEnabled: Flow<Boolean> =
        context.trackingDataStore.data.map { it[ENABLED_KEY] ?: false }

    override val mode: Flow<TrackingMode> =
        context.trackingDataStore.data.map {
            runCatching { TrackingMode.valueOf(it[MODE_KEY] ?: TrackingMode.STATIONARY.name) }
                .getOrDefault(TrackingMode.STATIONARY)
        }

    override suspend fun setTrackingEnabled(enabled: Boolean) {
        context.trackingDataStore.edit { it[ENABLED_KEY] = enabled }
    }

    override val modeChangeHistory: Flow<List<TrackingModeChange>> =
        context.trackingDataStore.data.map { decodeModeChangeHistory(it[MODE_CHANGE_HISTORY_KEY]) }

    override suspend fun setMode(mode: TrackingMode) {
        context.trackingDataStore.edit { it[MODE_KEY] = mode.name }
    }

    override suspend fun recordModeChange(change: TrackingModeChange) {
        context.trackingDataStore.edit { prefs ->
            val history = decodeModeChangeHistory(prefs[MODE_CHANGE_HISTORY_KEY]) + change
            prefs[MODE_CHANGE_HISTORY_KEY] = encodeModeChangeHistory(history)
        }
    }

    override suspend fun getLastSignificantMoveAt(): Long =
        context.trackingDataStore.data.map { it[LAST_MOVE_KEY] ?: 0L }.first()

    override suspend fun setLastSignificantMoveAt(epochMillis: Long) {
        context.trackingDataStore.edit { it[LAST_MOVE_KEY] = epochMillis }
    }
}
