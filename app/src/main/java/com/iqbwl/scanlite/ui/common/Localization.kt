package com.iqbwl.scanlite.ui.common

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.iqbwl.scanlite.util.AppLanguage

val LocalLocalizedContext = staticCompositionLocalOf<Context> {
    error("LocalLocalizedContext must be provided at the root of ScanLiteApp")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

@Composable
@ReadOnlyComposable
fun localizedString(@StringRes resId: Int): String {
    return LocalLocalizedContext.current.getString(resId)
}

@Composable
@ReadOnlyComposable
fun localizedString(@StringRes resId: Int, vararg formatArgs: Any): String {
    return LocalLocalizedContext.current.getString(resId, *formatArgs)
}
