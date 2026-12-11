package cdglacier.mytool.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackingModeChangeHistoryTest {

    @Test
    fun encodeDecode_roundTrips() {
        val changes = listOf(
            TrackingModeChange(
                timestamp = 1_700_000_000_000L,
                mode = TrackingMode.MOVING,
                reason = TrackingModeChangeReason.ACTIVITY_RECOGNITION,
                activityType = 7,
            ),
            TrackingModeChange(
                timestamp = 1_700_000_060_000L,
                mode = null,
                reason = TrackingModeChangeReason.MANUAL_STOP,
            ),
        )
        assertEquals(changes, decodeModeChangeHistory(encodeModeChangeHistory(changes)))
    }

    @Test
    fun encode_keepsOnlyLatestEntries() {
        val changes = (1..MAX_MODE_CHANGE_HISTORY + 10).map { i ->
            TrackingModeChange(
                timestamp = i.toLong(),
                mode = TrackingMode.STATIONARY,
                reason = TrackingModeChangeReason.STATIONARY_TIMEOUT,
            )
        }
        val decoded = decodeModeChangeHistory(encodeModeChangeHistory(changes))
        assertEquals(MAX_MODE_CHANGE_HISTORY, decoded.size)
        assertEquals(11L, decoded.first().timestamp)
    }

    @Test
    fun encodeDecode_roundTripsDetailAndSanitizes() {
        val changes = listOf(
            TrackingModeChange(
                timestamp = 1_700_000_000_000L,
                mode = TrackingMode.STATIONARY,
                reason = TrackingModeChangeReason.AR_REGISTER_FAILED,
                detail = "ApiException: 7|bad\nline",
            ),
        )
        val decoded = decodeModeChangeHistory(encodeModeChangeHistory(changes))
        assertEquals("ApiException: 7 bad line", decoded.single().detail)
    }

    @Test
    fun decode_readsLegacyLinesWithoutDetail() {
        val decoded = decodeModeChangeHistory("1700000000000|MOVING|DISTANCE|")
        assertEquals(null, decoded.single().detail)
    }

    @Test
    fun decode_ignoresBrokenLines() {
        val encoded = "broken\n1700000000000|MOVING|DISTANCE|"
        val decoded = decodeModeChangeHistory(encoded)
        assertEquals(1, decoded.size)
        assertTrue(decodeModeChangeHistory(null).isEmpty())
        assertTrue(decodeModeChangeHistory("").isEmpty())
    }
}
