package com.tamurakei.maebashifamilycalendar.platform

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import com.tamurakei.maebashifamilycalendar.R
import com.tamurakei.maebashifamilycalendar.data.AndroidEventCacheStorage
import com.tamurakei.maebashifamilycalendar.data.CachedEventsSnapshot
import com.tamurakei.maebashifamilycalendar.data.EventCacheCodec
import com.tamurakei.maebashifamilycalendar.data.EventsFeedResponse
import com.tamurakei.maebashifamilycalendar.data.HTTP_CONNECT_TIMEOUT_MILLIS
import com.tamurakei.maebashifamilycalendar.data.HTTP_REQUEST_TIMEOUT_MILLIS
import com.tamurakei.maebashifamilycalendar.data.HTTP_SOCKET_TIMEOUT_MILLIS
import com.tamurakei.maebashifamilycalendar.data.KtorEventRemoteDataSource
import com.tamurakei.maebashifamilycalendar.data.createPlatformHttpClient
import com.tamurakei.maebashifamilycalendar.domain.model.EventDataSourceMode
import com.tamurakei.maebashifamilycalendar.ui.settings.AppLegalInfo
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.pluginOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertTrue(
            "Android targetSdk must be >= 36 to satisfy Google Play submission policy",
            appContext.applicationInfo.targetSdkVersion >= 36,
        )
        assertEquals(R.string.app_name, appContext.applicationInfo.labelRes)
        assertEquals(
            "AndroidManifest must explicitly disable cleartext HTTP traffic for API 26+",
            0,
            appContext.applicationInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC,
        )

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
        assertFalse(
            "Non-standard NSUserNotificationUsageDescription must be removed from ja InfoPlist.strings",
            jaContent.contains("NSUserNotificationUsageDescription"),
        )

        val enContent = enStrings.readText()
        assertTrue(enContent.contains("CFBundleDisplayName = \"FamilyCal\";"))
        assertTrue(enContent.contains("CFBundleName = \"Maebashi Family Calendar\";"))
        assertTrue(enContent.contains("NSCalendarsWriteOnlyAccessUsageDescription = \"Used to add selected events to your calendar.\";"))
        assertFalse(
            "Non-standard NSUserNotificationUsageDescription must be removed from en InfoPlist.strings",
            enContent.contains("NSUserNotificationUsageDescription"),
        )

        val infoPlist = File(iosRoot, "iosApp/Info.plist").readText()
        assertTrue(infoPlist.contains("<string>選択したイベントをカレンダーに登録するために使用します</string>"))
        assertTrue(infoPlist.contains("<key>ITSAppUsesNonExemptEncryption</key>"))
        assertTrue(infoPlist.contains("<key>UISupportedInterfaceOrientations</key>"))
        assertTrue(infoPlist.contains("<string>UIInterfaceOrientationPortrait</string>"))
        assertFalse(
            "Non-standard NSUserNotificationUsageDescription must be removed from Info.plist",
            infoPlist.contains("NSUserNotificationUsageDescription"),
        )
        assertTrue(!infoPlist.contains("子育てイベント"))

        val privacyManifest = File(iosRoot, "iosApp/PrivacyInfo.xcprivacy")
        assertTrue("Missing iosApp/PrivacyInfo.xcprivacy", privacyManifest.isFile)
        val privacyManifestText = privacyManifest.readText()
        assertTrue(privacyManifestText.contains("<key>NSPrivacyTracking</key>"))
        assertTrue(privacyManifestText.contains("<false/>"))
        assertTrue(privacyManifestText.contains("<key>NSPrivacyCollectedDataTypes</key>"))
        assertTrue(privacyManifestText.contains("<string>NSPrivacyAccessedAPICategoryFileTimestamp</string>"))
        assertTrue(privacyManifestText.contains("<string>C617.1</string>"))
        assertTrue(privacyManifestText.contains("<string>NSPrivacyAccessedAPICategorySystemBootTime</string>"))
        assertTrue(privacyManifestText.contains("<string>35F9.1</string>"))

        val pbxproj = File(iosRoot, "iosApp.xcodeproj/project.pbxproj").readText()
        assertTrue(
            "PrivacyInfo.xcprivacy must be bundled in Xcode Resources phase",
            pbxproj.contains("PrivacyInfo.xcprivacy in Resources"),
        )
        val bundleIdMatches = Regex("""PRODUCT_BUNDLE_IDENTIFIER = com\.tamurakei\.maebashifamilycalendar;""")
            .findAll(pbxproj)
            .count()
        assertEquals("Both Debug and Release iOS target configs must use unified Bundle ID", 2, bundleIdMatches)
        val deviceFamilyMatches = Regex("""TARGETED_DEVICE_FAMILY = "?1"?;""")
            .findAll(pbxproj)
            .count()
        assertEquals("Both Debug and Release iOS target configs must target iPhone only", 2, deviceFamilyMatches)
        assertTrue("Legacy jp.maebashi.kosodate Bundle ID must be removed", !pbxproj.contains("jp.maebashi.kosodate"))
    }

    @Test
    fun androidHttpClientHasTimeoutsAndEventCacheUsesCacheDirOnly() {
        val httpClient = createPlatformHttpClient()
        try {
            val timeoutPlugin = httpClient.pluginOrNull(HttpTimeout)
            assertTrue("HttpTimeout plugin must be installed on platform HttpClient", timeoutPlugin != null)
            assertEquals(15_000L, HTTP_CONNECT_TIMEOUT_MILLIS)
            assertEquals(15_000L, HTTP_SOCKET_TIMEOUT_MILLIS)
            assertEquals(20_000L, HTTP_REQUEST_TIMEOUT_MILLIS)
        } finally {
            httpClient.close()
        }

        val appContext: Context = RuntimeEnvironment.getApplication()
        val prodFileName = EventCacheCodec.fileNameFor(EventDataSourceMode.PRODUCTION)!!
        val legacyFile = File(appContext.filesDir, prodFileName).apply {
            parentFile?.mkdirs()
            writeText("legacy")
        }
        val cacheStorage = AndroidEventCacheStorage(appContext)
        val snapshot = CachedEventsSnapshot(
            feed = EventsFeedResponse(generatedAt = "2027-01-01T08:00:00+09:00", events = emptyList()),
            savedAtEpochMillis = 1_767_222_000_000L,
        )

        cacheStorage.save(EventDataSourceMode.PRODUCTION, snapshot)

        val cachedFile = File(appContext.cacheDir, prodFileName)
        assertTrue("Event cache must be saved under cacheDir (excluded from Auto Backup)", cachedFile.isFile)
        assertFalse("Legacy event cache in filesDir must be cleaned up on save", legacyFile.exists())
        assertEquals(snapshot, cacheStorage.load(EventDataSourceMode.PRODUCTION))
    }

    @Test
    fun publicLegalDocsMeetSecurityAndStoreComplianceInvariants() {
        val repoRoot = resolveIosAppRoot().canonicalFile.parentFile.parentFile
        val docsDir = File(repoRoot, "docs")
        val privacyHtml = File(docsDir, "privacy-policy.html")
        val supportHtml = File(docsDir, "index.html")
        assertTrue("Missing docs/privacy-policy.html", privacyHtml.isFile)
        assertTrue("Missing docs/index.html", supportHtml.isFile)

        val privacyText = privacyHtml.readText()
        val supportText = supportHtml.readText()

        listOf(privacyText, supportText).forEach { html ->
            assertFalse("Static legal HTML must not include script tags", html.contains("<script", ignoreCase = true))
            assertTrue("Support email must be present", html.contains(AppLegalInfo.SUPPORT_EMAIL))
            val blankLinkTags = Regex("""<a\b[^>]*target="_blank"[^>]*>""").findAll(html).toList()
            blankLinkTags.forEach { match ->
                assertTrue(
                    "External target=_blank link must include rel=noopener noreferrer: ${match.value}",
                    match.value.contains("""rel="noopener noreferrer""""),
                )
            }
        }

        // プライバシーポリシー必須要素
        assertTrue(privacyText.contains("端末内"))
        assertTrue(privacyText.contains("保護者"))
        assertTrue(privacyText.contains("バックアップ"))
        assertTrue(
            "Privacy policy must reference Cloudflare as the production JSON CDN provider",
            privacyText.contains("Cloudflare（Cloudflare, Inc.）"),
        )
        assertFalse(
            "Privacy policy must no longer reference GitHub as the production JSON delivery host",
            privacyText.contains("GitHub（GitHub, Inc.）"),
        )

        // 本番イベント JSON 配信 URL（Cloudflare R2 カスタムドメイン）整合性
        assertEquals(
            "https://maebashi-family-calendar.tamurakei.com/events.json",
            KtorEventRemoteDataSource.PRODUCTION_EVENTS_FEED_URL,
        )
        assertEquals(
            KtorEventRemoteDataSource.PRODUCTION_EVENTS_FEED_URL,
            KtorEventRemoteDataSource.DEFAULT_EVENTS_FEED_URL,
        )
        assertFalse(
            "Production feed URL must not point to raw.githubusercontent.com",
            KtorEventRemoteDataSource.PRODUCTION_EVENTS_FEED_URL.contains("raw.githubusercontent.com"),
        )

        // サポート・免責事項ページ必須要素（Google Play 政府機関アプリポリシー対応）
        assertTrue(supportText.contains("非公式アプリ"))
        assertTrue(supportText.contains("privacy-policy.html"))
        AppLegalInfo.OFFICIAL_INFO_SOURCES.forEach { source ->
            assertTrue(
                "Support page must list official source URL: ${source.url}",
                supportText.contains(source.url),
            )
        }
    }
}
