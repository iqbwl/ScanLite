package com.iqbwl.scanlite.tile

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.iqbwl.scanlite.MainActivity
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.util.LanguageManager

/**
 * Quick Settings Tile that lets users launch the ScanLite QR/Barcode scanner
 * directly from the Android Quick Settings panel (status bar toolbar).
 */
class ScanLiteTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        QuickSettingsTileTracker.setTileAdded(this, true)
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        QuickSettingsTileTracker.setTileAdded(this, false)
    }

    override fun onStartListening() {
        super.onStartListening()
        QuickSettingsTileTracker.setTileAdded(this, true)
        val tile = qsTile ?: return
        val localizedContext = LanguageManager.createLocalizedContext(this)
        tile.label = localizedContext.getString(R.string.qs_tile_label)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = localizedContext.getString(R.string.qs_tile_subtitle)
        }
        tile.state = Tile.STATE_INACTIVE
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_SCANNER
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                TILE_REQUEST_CODE,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(launchIntent)
        }
    }

    companion object {
        const val ACTION_OPEN_SCANNER = "com.iqbwl.scanlite.ACTION_OPEN_SCANNER"
        private const val TILE_REQUEST_CODE = 1001
    }
}
