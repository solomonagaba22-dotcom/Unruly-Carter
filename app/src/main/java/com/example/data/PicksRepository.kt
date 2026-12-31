package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.MatchPick
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.picksDataStore: DataStore<Preferences> by preferencesDataStore(name = "pitchiq_picks")

class PicksRepository(private val context: Context) {

  val userPicksFlow: Flow<Map<String, MatchPick>> =
    context.picksDataStore.data.map { prefs ->
      buildMap {
        prefs.asMap().forEach { (key, value) ->
          val rawPick = value as? String ?: return@forEach
          val parsed = runCatching { MatchPick.valueOf(rawPick) }.getOrNull() ?: return@forEach
          put(key.name, parsed)
        }
      }
    }

  suspend fun togglePick(fixtureId: String, pick: MatchPick) {
    val prefKey = stringPreferencesKey(fixtureId)
    context.picksDataStore.edit { prefs ->
      val current = prefs[prefKey]
      if (current == pick.name) {
        prefs.remove(prefKey)
      } else {
        prefs[prefKey] = pick.name
      }
    }
  }

  suspend fun removePick(fixtureId: String) {
    val prefKey = stringPreferencesKey(fixtureId)
    context.picksDataStore.edit { prefs -> prefs.remove(prefKey) }
  }

  suspend fun clearAllPicks() {
    context.picksDataStore.edit { prefs -> prefs.clear() }
  }
}
