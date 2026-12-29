package com.tamurakei.maebashifamilycalendar.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

/**
 * iOS の全 UIWindow へアプリのテーマ設定（端末設定 / ライト / ダーク）を反映し、
 * ステータスバー文字色・ネイティブピッカー・カレンダー登録画面まで一貫して同期する。
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformSyncAppTheme(
    themeMode: ThemeMode,
    isDark: Boolean,
) {
    SideEffect {
        val style = when (themeMode) {
            ThemeMode.SYSTEM -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
            ThemeMode.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
            ThemeMode.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
        }
        val windows = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
        if (windows.isNotEmpty()) {
            windows.forEach { window ->
                window.overrideUserInterfaceStyle = style
            }
        } else {
            UIApplication.sharedApplication.keyWindow?.overrideUserInterfaceStyle = style
        }
    }
}

/**
 * iOS では UIWindow.overrideUserInterfaceStyle がモーダル・シート全体へ自動継承されるため No-op
 */
@Composable
actual fun PlatformSystemBarsForModal() = Unit
