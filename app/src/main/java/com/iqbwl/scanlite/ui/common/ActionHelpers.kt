package com.iqbwl.scanlite.ui.common

import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.tile.QuickSettingsTileTracker
import com.iqbwl.scanlite.tile.ScanLiteTileService
import com.iqbwl.scanlite.util.UrlValidator

enum class TileAddResult {
    ADDED,
    ALREADY_ADDED,
    MANUAL_REQUIRED,
    CANCELLED
}

object ActionHelpers {

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = ContextCompat.getSystemService(context, ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("ScanLite Result", text))
    }

    fun openUrlInBrowser(context: Context, rawUrl: String): Boolean {
        return try {
            val normalized = UrlValidator.normalizeUrl(rawUrl)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun shareCsvFile(context: Context, localizedContext: Context, csvUri: Uri) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, csvUri)
            putExtra(Intent.EXTRA_SUBJECT, localizedContext.getString(R.string.share_csv_subject))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserTitle = localizedContext.getString(R.string.share_csv_chooser)
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    }

    fun shareQrImage(context: Context, localizedContext: Context, pngUri: Uri) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, pngUri)
            putExtra(Intent.EXTRA_SUBJECT, localizedContext.getString(R.string.share_qr_subject))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserTitle = localizedContext.getString(R.string.share_qr_chooser)
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    }

    fun requestAddQuickSettingsTile(
        context: Context,
        localizedContext: Context,
        onResult: (TileAddResult) -> Unit
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onResult(TileAddResult.MANUAL_REQUIRED)
            return
        }

        val statusBarManager = context.getSystemService(StatusBarManager::class.java)
        if (statusBarManager == null) {
            onResult(TileAddResult.MANUAL_REQUIRED)
            return
        }

        statusBarManager.requestAddTileService(
            ComponentName(context, ScanLiteTileService::class.java),
            localizedContext.getString(R.string.qs_tile_label),
            Icon.createWithResource(context, R.drawable.ic_qs_scanlite),
            ContextCompat.getMainExecutor(context)
        ) { resultCode ->
            when (resultCode) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> {
                    QuickSettingsTileTracker.setTileAdded(context, true)
                    onResult(TileAddResult.ADDED)
                }

                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> {
                    QuickSettingsTileTracker.setTileAdded(context, true)
                    onResult(TileAddResult.ALREADY_ADDED)
                }

                else -> {
                    onResult(TileAddResult.CANCELLED)
                }
            }
        }
    }
}
