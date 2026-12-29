package com.tamurakei.maebashifamilycalendar.platform

import android.app.Activity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.WindowInsetsControllerCompat
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * ライト／ダーク切替時の Android システムバー（ステータスバー・ナビゲーションバー）アイコン色、
 * AppCompat ナイトモード（OSS ライセンス画面用）、および iOS Info.plist のダーク対応設定を検証する。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidThemeSystemBarsSpecTest {

    @Test
    fun applySystemBarsForTheme_switchesLightAndDarkAppearanceFlags() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val window = activity.window
        val decorView = window.decorView

        applySystemBarsForTheme(window, decorView, isDark = false)
        val controller = WindowInsetsControllerCompat(window, decorView)
        assertTrue("Light theme must use dark status bar icons", controller.isAppearanceLightStatusBars)
        assertTrue("Light theme must use dark nav bar icons", controller.isAppearanceLightNavigationBars)

        applySystemBarsForTheme(window, decorView, isDark = true)
        assertFalse("Dark theme must use light status bar icons", controller.isAppearanceLightStatusBars)
        assertFalse("Dark theme must use light nav bar icons", controller.isAppearanceLightNavigationBars)
    }

    @Test
    fun applyAppCompatNightMode_mapsAllThemeModes() {
        AndroidAppThemeBridge.applyAppCompatNightMode(ThemeMode.LIGHT)
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.getDefaultNightMode())

        AndroidAppThemeBridge.applyAppCompatNightMode(ThemeMode.DARK)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode())

        AndroidAppThemeBridge.applyAppCompatNightMode(ThemeMode.SYSTEM)
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.getDefaultNightMode())
    }

    @Test
    fun ossLicensesHeaderColor_matchesAppSurfaceInLightAndDark() {
        assertEquals(0xFFFFFFFF.toInt(), ossLicensesHeaderSurfaceColor(isDark = false))
        assertEquals(0xFF1B211E.toInt(), ossLicensesHeaderSurfaceColor(isDark = true))
    }

    @Test
    fun iosInfoPlist_doesNotForceLightUserInterfaceStyle() {
        val candidates = listOf(
            File("../iosApp/iosApp/Info.plist"),
            File("iosApp/iosApp/Info.plist"),
            File("mobile-app/iosApp/iosApp/Info.plist"),
        )
        val plist = candidates.firstOrNull { it.isFile }
            ?: error("Info.plist not found from user.dir=${System.getProperty("user.dir")}")
        val content = plist.readText()
        assertFalse(
            "Info.plist must not hardcode UIUserInterfaceStyle=Light now that dark mode is supported",
            content.contains("<key>UIUserInterfaceStyle</key>"),
        )
    }
}
