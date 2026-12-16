package cdglacier.mytool.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_prefs")

interface LauncherPreferencesRepository {
    companion object {
        const val FAVORITE_SLOT_COUNT = 20
    }

    val favoriteSlots: Flow<List<String?>>
    suspend fun setFavorite(slotIndex: Int, packageName: String?)
}

@Singleton
class LauncherPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : LauncherPreferencesRepository {

    private val FAVORITES_KEY = stringPreferencesKey("favorite_packages")

    override val favoriteSlots: Flow<List<String?>> =
        context.launcherDataStore.data.map { prefs ->
            decode(prefs[FAVORITES_KEY])
        }

    override suspend fun setFavorite(slotIndex: Int, packageName: String?) {
        if (slotIndex !in 0 until LauncherPreferencesRepository.FAVORITE_SLOT_COUNT) return
        context.launcherDataStore.edit { prefs ->
            val slots = decode(prefs[FAVORITES_KEY]).toMutableList()
            slots[slotIndex] = packageName
            prefs[FAVORITES_KEY] = encode(slots)
        }
    }

    private fun decode(stored: String?): List<String?> {
        val base = MutableList<String?>(LauncherPreferencesRepository.FAVORITE_SLOT_COUNT) { null }
        if (stored.isNullOrEmpty()) return base
        stored.split("\n").forEachIndexed { index, value ->
            if (index >= base.size) return@forEachIndexed
            base[index] = value.takeIf { it.isNotEmpty() }
        }
        return base
    }

    private fun encode(slots: List<String?>): String =
        slots.joinToString("\n") { it.orEmpty() }
}
