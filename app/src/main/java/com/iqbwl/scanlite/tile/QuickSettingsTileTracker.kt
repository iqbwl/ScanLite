package com.iqbwl.scanlite.tile

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks whether the ScanLite Quick Settings tile is currently pinned
 * to the Android Quick Settings panel using TileService lifecycle callbacks
 * and Android 13+ StatusBarManager add results.
 */
object QuickSettingsTileTracker {

    private const val PREFS_NAME = "scanlite_preferences"
    private const val KEY_TILE_ADDED = "qs_tile_added"

    private val _isTileAdded = MutableStateFlow(false)
    val isTileAdded: StateFlow<Boolean> = _isTileAdded.asStateFlow()

    @Volatile
    private var initialized = false

    fun ensureInitialized(context: Context) {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    val prefs = context.applicationContext.getSharedPreferences(
                        PREFS_NAME,
                        Context.MODE_PRIVATE
                    )
                    _isTileAdded.value = prefs.getBoolean(KEY_TILE_ADDED, false)
                    initialized = true
                }
            }
        }
    }

    fun refresh(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )
        val added = prefs.getBoolean(KEY_TILE_ADDED, false)
        _isTileAdded.value = added
        initialized = true
        return added
    }

    fun setTileAdded(context: Context, added: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )
        prefs.edit().putBoolean(KEY_TILE_ADDED, added).apply()
        _isTileAdded.value = added
        initialized = true
    }
}
