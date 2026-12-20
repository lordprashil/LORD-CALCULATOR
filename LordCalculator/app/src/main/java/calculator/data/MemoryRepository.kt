package calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.memoryStore: DataStore<Preferences> by preferencesDataStore(name = "lord_calculator_memory")

/**
 * Persists the calculator memory register in DataStore so it survives
 * app restarts and process death. Each change is one atomic edit transaction.
 */
class MemoryRepository(private val context: Context) {

    private val key = doublePreferencesKey("memory_value")

    val memory: Flow<Double> = context.memoryStore.data.map { it[key] ?: 0.0 }

    suspend fun add(delta: Double) {
        context.memoryStore.edit { prefs -> prefs[key] = (prefs[key] ?: 0.0) + delta }
    }

    suspend fun clear() {
        context.memoryStore.edit { prefs -> prefs.remove(key) }
    }
}
