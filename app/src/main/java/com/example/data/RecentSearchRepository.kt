package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.easyStudyDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "easy_study_preferences")

class RecentSearchRepository(private val context: Context) {

  private object Keys {
    val RECENT_SEARCHES_JSON = stringPreferencesKey("recent_searches_json")
    val LAST_BOARD = stringPreferencesKey("last_board")
    val LAST_MEDIUM = stringPreferencesKey("last_medium")
    val LAST_CLASS = stringPreferencesKey("last_class")
    val LAST_YEAR = stringPreferencesKey("last_year")
  }

  val recentSearchesFlow: Flow<List<RecentSearchItem>> =
    context.easyStudyDataStore.data.map { prefs ->
      parseRecentSearches(prefs[Keys.RECENT_SEARCHES_JSON].orEmpty())
    }

  val savedDefaultsFlow: Flow<SavedFormDefaults> =
    context.easyStudyDataStore.data.map { prefs ->
      val board =
        EducationBoard.entries.firstOrNull { it.name == prefs[Keys.LAST_BOARD] }
          ?: EducationBoard.MP_BOARD
      val medium =
        StudyMedium.entries.firstOrNull { it.name == prefs[Keys.LAST_MEDIUM] } ?: StudyMedium.HINDI
      val className =
        prefs[Keys.LAST_CLASS]?.takeIf { it in StudyCatalog.classOptions } ?: "Class 10"
      val year = prefs[Keys.LAST_YEAR]?.takeIf { it in StudyCatalog.yearOptions } ?: "2026"
      SavedFormDefaults(board = board, medium = medium, className = className, year = year)
    }

  suspend fun saveSearch(item: RecentSearchItem) {
    context.easyStudyDataStore.edit { prefs ->
      val current = parseRecentSearches(prefs[Keys.RECENT_SEARCHES_JSON].orEmpty())
      val updated =
        (listOf(item) + current.filterNot { it.query.equals(item.query, ignoreCase = true) })
          .take(MAX_RECENT_ITEMS)
      prefs[Keys.RECENT_SEARCHES_JSON] = serializeRecentSearches(updated)
    }
  }

  suspend fun saveFormSelection(
    board: EducationBoard,
    medium: StudyMedium,
    className: String,
    year: String,
  ) {
    context.easyStudyDataStore.edit { prefs ->
      prefs[Keys.LAST_BOARD] = board.name
      prefs[Keys.LAST_MEDIUM] = medium.name
      prefs[Keys.LAST_CLASS] = className
      prefs[Keys.LAST_YEAR] = year
    }
  }

  suspend fun removeSearch(query: String) {
    context.easyStudyDataStore.edit { prefs ->
      val current = parseRecentSearches(prefs[Keys.RECENT_SEARCHES_JSON].orEmpty())
      val updated = current.filterNot { it.query == query }
      prefs[Keys.RECENT_SEARCHES_JSON] = serializeRecentSearches(updated)
    }
  }

  suspend fun clearHistory() {
    context.easyStudyDataStore.edit { prefs -> prefs.remove(Keys.RECENT_SEARCHES_JSON) }
  }

  private fun parseRecentSearches(json: String): List<RecentSearchItem> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
          for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val query = obj.optString("query")
            if (query.isNotBlank()) {
              add(
                RecentSearchItem(
                  query = query,
                  board = obj.optString("board"),
                  medium = obj.optString("medium"),
                  className = obj.optString("className"),
                  subject = obj.optString("subject"),
                  year = obj.optString("year"),
                  timestampMillis = obj.optLong("timestampMillis"),
                )
              )
            }
          }
        }
      }
      .getOrDefault(emptyList())
  }

  private fun serializeRecentSearches(items: List<RecentSearchItem>): String {
    val array = JSONArray()
    items.forEach { item ->
      array.put(
        JSONObject().apply {
          put("query", item.query)
          put("board", item.board)
          put("medium", item.medium)
          put("className", item.className)
          put("subject", item.subject)
          put("year", item.year)
          put("timestampMillis", item.timestampMillis)
        }
      )
    }
    return array.toString()
  }

  companion object {
    private const val MAX_RECENT_ITEMS = 10
  }
}
