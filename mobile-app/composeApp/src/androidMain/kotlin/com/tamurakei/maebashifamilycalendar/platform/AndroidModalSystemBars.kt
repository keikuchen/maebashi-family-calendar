package com.tamurakei.maebashifamilycalendar.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowInsetsControllerCompat
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode
import com.tamurakei.maebashifamilycalendar.ui.theme.LocalIsDarkTheme

/**
 * Compose 側で解決されたテーマ設定を、別 Activity（OSS ライセンス画面等）へ共有するためのブリッジ
 */
internal object AndroidAppThemeBridge {
    @Volatile
    var themeMode: ThemeMode = ThemeMode.SYSTEM

    @Volatile
    var isDarkTheme: Boolean = false

    fun applyAppCompatNightMode(mode: ThemeMode) {
        val target = when (mode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        }
        if (AppCompatDelegate.getDefaultNightMode() != target) {
            AppCompatDelegate.setDefaultNightMode(target)
        }
    }
}

@Composable
actual fun PlatformSyncAppTheme(
    themeMode: ThemeMode,
    isDark: Boolean,
) {
    val context = LocalContext.current
    val view = LocalView.current
    SideEffect {
        AndroidAppThemeBridge.themeMode = themeMode
        AndroidAppThemeBridge.isDarkTheme = isDark
        AndroidAppThemeBridge.applyAppCompatNightMode(themeMode)

        val activity = context.findActivity() ?: return@SideEffect
        val barStyle = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            )
        }
        if (activity is ComponentActivity) {
            activity.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle,
            )
        }
        applySystemBarsForTheme(activity.window, view, isDark = isDark)
        activity.window.decorView.setBackgroundColor(
            if (isDark) 0xFF121614.toInt() else 0xFFFAF9F6.toInt(),
        )
    }
}

/**
 * Android の Compose ModalBottomSheet / AlertDialog は Activity とは別の Dialog Window を生成するため、
 * アプリの現在テーマ（ライト／ダーク）に合わせてステータスバー・ナビゲーションバーのアイコン色を同期する。
 */
@Composable
actual fun PlatformSystemBarsForModal() {
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        applySystemBarsForTheme(window, view, isDark = isDark)
        // Material 3 の内部初期化が同一フレーム後段で上書きするケースにも備えてポスト実行
        view.post {
            applySystemBarsForTheme(window, view, isDark = isDark)
        }
    }
}

internal fun applySystemBarsForTheme(window: Window, view: View, isDark: Boolean) {
    WindowInsetsControllerCompat(window, view).apply {
        isAppearanceLightStatusBars = !isDark
        isAppearanceLightNavigationBars = !isDark
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isNavigationBarContrastEnforced = false
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
