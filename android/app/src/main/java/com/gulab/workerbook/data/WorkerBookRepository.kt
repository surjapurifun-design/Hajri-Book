package com.gulab.workerbook.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.workerBookDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gulab_worker_book_store"
)

class WorkerBookRepository(private val context: Context) {

    private val gson = Gson()
    private val dataKey = stringPreferencesKey("worker_book_json_v1")

    val dataFlow: Flow<WorkerBookData> = context.workerBookDataStore.data.map { prefs ->
        val json = prefs[dataKey]
        if (json.isNullOrBlank()) {
            WorkerBookData.initialSeed()
        } else {
            try {
                gson.fromJson(json, WorkerBookData::class.java) ?: WorkerBookData.initialSeed()
            } catch (_: Exception) {
                WorkerBookData.initialSeed()
            }
        }
    }

    suspend fun save(data: WorkerBookData) {
        val json = gson.toJson(data)
        context.workerBookDataStore.edit { prefs ->
            prefs[dataKey] = json
        }
    }
}
