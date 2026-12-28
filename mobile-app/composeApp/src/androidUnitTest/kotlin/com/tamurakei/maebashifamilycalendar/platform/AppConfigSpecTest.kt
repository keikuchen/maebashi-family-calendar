package com.tamurakei.maebashifamilycalendar.platform

import android.content.Context
import android.content.res.Configuration
import com.tamurakei.maebashifamilycalendar.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

/**
 * ストア公開向けのアプリ名ローカライズ（Android / iOS）および公開用 ID 統一の整合性テスト。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppConfigSpecTest {

    private fun resolveIosAppRoot(): File {
        val candidates = listOf(
            File("../iosApp"),
            File("iosApp"),
            File("mobile-app/iosApp"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("iosApp directory not found from user.dir=${System.getProperty("user.dir")}")
    }

    @Test
    fun androidApplicationIdAndLocalizedDisplayNamesMatchSpec() {
        val appContext: Context = RuntimeEnvironment.getApplication()
        assertEquals("com.tamurakei.maebashifamilycalendar", appContext.packageName)
        assertEquals(R.string.app_name, appContext.applicationInfo.labelRes)

        val enConfig = Configuration(appContext.resources.configuration).apply {
            setLocale(Locale.ENGLISH)
        }
        val enContext = appContext.createConfigurationContext(enConfig)
        assertEquals("FamilyCal", enContext.getString(R.string.app_name))

        val jaConfig = Configuration(appContext.resources.configuration).apply {
            setLocale(Locale.JAPANESE)
        }
        val jaContext = appContext.createConfigurationContext(jaConfig)
        assertEquals("おでかけカレンダー", jaContext.getString(R.string.app_name))
    }

    @Test
    fun iosLocalizedInfoPlistStringsAndBundleIdMatchSpec() {
        val iosRoot = resolveIosAppRoot()

        val jaStrings = File(iosRoot, "iosApp/ja.lproj/InfoPlist.strings")
        val enStrings = File(iosRoot, "iosApp/en.lproj/InfoPlist.strings")
        assertTrue("Missing ja.lproj/InfoPlist.strings", jaStrings.isFile)
        assertTrue("Missing en.lproj/InfoPlist.strings", enStrings.isFile)

        val jaContent = jaStrings.readText()
        assertTrue(jaContent.contains("CFBundleDisplayName = \"おでかけカレンダー\";"))
        assertTrue(jaContent.contains("CFBundleName = \"まえばしおでかけカレンダー\";"))
        assertTrue(jaContent.contains("NSCalendarsWriteOnlyAccessUsageDescription = \"選択したイベントをカレンダーに登録するために使用します\";"))
        assertTrue(jaContent.contains("NSCalendarsUsageDescription = \"選択したイベントをカレンダーに登録するために使用します\";"))
        assertTrue(jaContent.contains("NSUserNotificationUsageDescription = \"前日にイベントの通知を送信します\";"))

        val enContent = enStrings.readText()
        assertTrue(enContent.contains("CFBundleDisplayName = \"FamilyCal\";"))
        assertTrue(enContent.contains("CFBundleName = \"Maebashi Family Calendar\";"))
        assertTrue(enContent.contains("NSCalendarsWriteOnlyAccessUsageDescription = \"Used to add selected events to your calendar.\";"))

        val infoPlist = File(iosRoot, "iosApp/Info.plist").readText()
        assertTrue(infoPlist.contains("<string>選択したイベントをカレンダーに登録するために使用します</string>"))
        assertTrue(infoPlist.contains("<string>前日にイベントの通知を送信します</string>"))
        assertTrue(!infoPlist.contains("子育てイベント"))

        val pbxproj = File(iosRoot, "iosApp.xcodeproj/project.pbxproj").readText()
        val bundleIdMatches = Regex("""PRODUCT_BUNDLE_IDENTIFIER = com\.tamurakei\.maebashifamilycalendar;""")
            .findAll(pbxproj)
            .count()
        assertEquals("Both Debug and Release iOS target configs must use unified Bundle ID", 2, bundleIdMatches)
        assertTrue("Legacy jp.maebashi.kosodate Bundle ID must be removed", !pbxproj.contains("jp.maebashi.kosodate"))
    }
}
