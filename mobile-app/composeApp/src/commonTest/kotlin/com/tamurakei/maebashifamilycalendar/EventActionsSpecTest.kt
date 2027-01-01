package com.tamurakei.maebashifamilycalendar

import com.tamurakei.maebashifamilycalendar.data.CachedEventsSnapshot
import com.tamurakei.maebashifamilycalendar.data.EventCacheStorage
import com.tamurakei.maebashifamilycalendar.data.EventRemoteDataSource
import com.tamurakei.maebashifamilycalendar.data.EventsFeedResponse
import com.tamurakei.maebashifamilycalendar.data.KosodateRepositoryImpl
import com.tamurakei.maebashifamilycalendar.data.MaebashiSeedDataSource
import com.tamurakei.maebashifamilycalendar.data.PersistedUserState
import com.tamurakei.maebashifamilycalendar.data.UserStateCodec
import com.tamurakei.maebashifamilycalendar.data.UserStateStorage
import com.tamurakei.maebashifamilycalendar.domain.model.ChildEvent
import com.tamurakei.maebashifamilycalendar.domain.model.ChildProfile
import com.tamurakei.maebashifamilycalendar.domain.model.EventDataSourceMode
import com.tamurakei.maebashifamilycalendar.domain.model.EventSyncState
import com.tamurakei.maebashifamilycalendar.domain.model.EventTag
import com.tamurakei.maebashifamilycalendar.domain.model.ParticipationStatus
import com.tamurakei.maebashifamilycalendar.domain.model.UserSettings
import com.tamurakei.maebashifamilycalendar.domain.repository.LocalNotificationScheduler
import com.tamurakei.maebashifamilycalendar.domain.usecase.AgeFilterEngine
import com.tamurakei.maebashifamilycalendar.domain.usecase.NotificationPlanner
import com.tamurakei.maebashifamilycalendar.platform.buildCalendarExportPayload
import com.tamurakei.maebashifamilycalendar.platform.normalizeSafeWebUrl
import com.tamurakei.maebashifamilycalendar.ui.calendar.buildEventExternalLinks
import com.tamurakei.maebashifamilycalendar.ui.calendar.buildEventWebSearchQuery
import com.tamurakei.maebashifamilycalendar.ui.calendar.buildEventWebSearchUrl
import com.tamurakei.maebashifamilycalendar.ui.calendar.buildVenueMapQuery
import com.tamurakei.maebashifamilycalendar.ui.settings.AppLegalInfo
import com.tamurakei.maebashifamilycalendar.ui.viewmodel.KosodateViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue


/**
 * OSカレンダー連携ペイロードおよびイベント詳細モーダル外部リンク・ウェブ検索URL生成の単体テスト
 */
class EventActionsSpecTest {
    private val testToday = LocalDate(2026, 11, 15)
    private val testTomorrow = LocalDate(2026, 11, 16)
    // 2026-11-15 10:00 JST (= 2026-11-15T01:00:00Z): 19:00 前日通知時刻より前の安定したテスト基準時刻
    private val testTodayMorningJst = Instant.parse("2026-11-15T01:00:00Z")

    // =========================================================================
    // 仕様⑩: OS標準カレンダー登録ペイロード生成（時刻指定あり・開始のみ・終日）
    // =========================================================================

    @Test
    fun spec10_calendarExportPayloadHandlesTimedSingleStartAndAllDayEvents() {
        // 1. 開始・終了時刻あり（JST 10:30〜11:30）
        val timedEvent = ChildEvent(
            id = "cal_timed",
            dedupKey = "k:cal_timed",
            title = "ベビーマッサージ",
            summary = "親子でふれあい遊びを楽しみます。",
            eventDate = LocalDate(2026, 12, 22),
            startTime = LocalTime(10, 30),
            endTime = LocalTime(11, 30),
            venueName = "前橋市子育てひろば",
            address = "前橋市本町二丁目12番1号",
            tags = listOf(EventTag.MOVE),
            primarySourceUrl = "https://kosodate-hiroba.jp/events/test/",
        )
        val timedPayload = buildCalendarExportPayload(timedEvent)
        assertFalse(timedPayload.isAllDay)
        assertEquals("ベビーマッサージ", timedPayload.title)
        assertEquals("前橋市子育てひろば（前橋市本町二丁目12番1号）", timedPayload.location)
        assertTrue(timedPayload.notes.contains("親子でふれあい遊び"))
        assertTrue(timedPayload.notes.contains("https://kosodate-hiroba.jp/events/test/"))
        assertEquals(
            Instant.parse("2026-12-22T01:30:00Z").toEpochMilliseconds(),
            timedPayload.startEpochMillis,
        )
        assertEquals(
            Instant.parse("2026-12-22T02:30:00Z").toEpochMilliseconds(),
            timedPayload.endEpochMillis,
        )

        // 2. 開始時刻のみ（終了未指定 → 開始＋1時間を自動設定）
        val startOnlyEvent = timedEvent.copy(
            id = "cal_start_only",
            startTime = LocalTime(14, 0),
            endTime = null,
        )
        val startOnlyPayload = buildCalendarExportPayload(startOnlyEvent)
        assertFalse(startOnlyPayload.isAllDay)
        assertEquals(
            startOnlyPayload.startEpochMillis + 60L * 60L * 1000L,
            startOnlyPayload.endEpochMillis,
        )

        // 3. 時刻未指定（終日イベント → Android CalendarContract 準拠で UTC 00:00 〜 翌日 00:00）
        val allDayEvent = timedEvent.copy(
            id = "cal_all_day",
            startTime = null,
            endTime = null,
        )
        val allDayPayload = buildCalendarExportPayload(allDayEvent)
        assertTrue(allDayPayload.isAllDay)
        assertEquals(
            Instant.parse("2026-12-22T00:00:00Z").toEpochMilliseconds(),
            allDayPayload.startEpochMillis,
        )
        assertEquals(
            Instant.parse("2026-12-23T00:00:00Z").toEpochMilliseconds(),
            allDayPayload.endEpochMillis,
        )
    }



    @Test
    fun eventDetailSheet_externalLinksOrderAndWebSearchUrl() {
        // 通常イベントは primarySourceUrl を先頭に、重複除外して並べる
        val normalLinks = buildEventExternalLinks(
            primarySourceUrl = "https://kosodate-hiroba.jp/events/sample-1/",
            subSourceUrls = listOf(
                "https://www.igoo.info/events/event/7770/",
                "https://www.instagram.com/maebashi_jidoubunka_/",
                "https://kosodate-hiroba.jp/events/sample-1/",
            ),
        )
        assertEquals(3, normalLinks.size)
        assertEquals("前橋市子育てひろばページ", normalLinks[0].label)
        assertEquals("igooイベントページ", normalLinks[1].label)
        assertEquals("Instagramアカウント", normalLinks[2].label)

        // 社協ページ出典で主催者SNS等がある場合は、最新情報を得やすい主催者側リンクを先に並べる
        val salonLinks = buildEventExternalLinks(
            primarySourceUrl = "https://www.mae-shakyo.or.jp/kodomo/folder108/kosodate_salon.html",
            subSourceUrls = listOf(
                "https://www.instagram.com/simokawafuchi_kosodatesalon/",
            ),
        )
        assertEquals(2, salonLinks.size)
        assertEquals("Instagramアカウント", salonLinks[0].label)
        assertEquals("前橋市社会福祉協議会ページ", salonLinks[1].label)

        // 同種別リンク（igoo 2件）の間に Instagram が挟まっていても、種別優先順で連番がまとまって並ぶ
        val groupedIgooLinks = buildEventExternalLinks(
            primarySourceUrl = "https://www.igoo.info/events/event/1001/",
            subSourceUrls = listOf(
                "https://www.instagram.com/organizer_account/",
                "https://www.igoo.info/events/event/1002/",
            ),
        )
        assertEquals(
            listOf(
                "igooイベントページ（1）" to "https://www.igoo.info/events/event/1001/",
                "igooイベントページ（2）" to "https://www.igoo.info/events/event/1002/",
                "Instagramアカウント" to "https://www.instagram.com/organizer_account/",
            ),
            groupedIgooLinks.map { it.label to it.url },
        )

        // 全種別が混在していても固定優先順（公的→ポータル/その他→SNS→社協）で並ぶ
        val allCategoryLinks = buildEventExternalLinks(
            primarySourceUrl = "https://www.mae-shakyo.or.jp/kodomo/folder108/kosodate_salon.html",
            subSourceUrls = listOf(
                "https://www.facebook.com/example/",
                "https://www.instagram.com/p/abc123/",
                "https://www.instagram.com/example_account/",
                "https://example.org/organizer/",
                "https://www.igoo.info/events/event/2001/",
                "https://kosodate-hiroba.jp/events/sample-2/",
                "https://www.city.maebashi.gunma.jp/kosodate/sample.html",
            ),
        )
        assertEquals(
            listOf(
                "前橋市公式ページ",
                "前橋市子育てひろばページ",
                "igooイベントページ",
                "関連情報ページ",
                "Instagramアカウント",
                "Instagram投稿ページ",
                "Facebookページ",
                "前橋市社会福祉協議会ページ",
            ),
            allCategoryLinks.map { it.label },
        )

        // ウェブ検索クエリは「前橋」・会場名を重複なく補完し、UTF-8 パーセントエンコードされた Google 検索 URL を返す
        val salonEvent = ChildEvent(
            id = "evt_salon",
            dedupKey = "k:salon",
            title = "下川淵地区子育てサロン",
            eventDate = testToday,
            venueName = "下川淵公民館",
            isAgeAmbiguous = false,
            tags = listOf(EventTag.TALK),
            primarySourceUrl = "https://www.mae-shakyo.or.jp/kodomo/folder108/kosodate_salon.html",
        )
        assertEquals("前橋 下川淵地区子育てサロン 下川淵公民館", buildEventWebSearchQuery(salonEvent))
        val searchUrl = buildEventWebSearchUrl(salonEvent)
        assertTrue(searchUrl.startsWith("https://www.google.com/search?q="))
        assertTrue("+" in searchUrl)
        assertFalse(" " in searchUrl)

        // タイトルにすでに「まえばし」や会場名が含まれる場合は重複追加しない
        val maebashiEvent = salonEvent.copy(
            title = "まえばしこどもフェス2026",
            venueName = "前橋中央イベント広場",
        )
        assertEquals("まえばしこどもフェス2026 前橋中央イベント広場", buildEventWebSearchQuery(maebashiEvent))
    }

    @Test
    fun eventDetailSheet_venueMapQueryResolutionAndAbstractExclusion() {
        // 1. 住所＋会場名あり（住所の括弧補足は除いて検索精度を高める）
        val hiyoshiEvent = ChildEvent(
            id = "evt_hiyoshi",
            dedupKey = "k:hiyoshi",
            title = "親子体操教室",
            eventDate = testToday,
            venueName = "日吉児童館",
            address = "前橋市日吉町二丁目17-10（総合福祉会館内）",
            tags = listOf(EventTag.MOVE),
            primarySourceUrl = "https://www.city.maebashi.gunma.jp/material/files/group/187/hiyoshi91.pdf",
        )
        assertEquals("前橋市日吉町二丁目17-10 日吉児童館", buildVenueMapQuery(hiyoshiEvent))

        // 2. 住所なし・市名なし会場 → 「群馬県前橋市 」を補完
        val noAddressEvent = hiyoshiEvent.copy(
            venueName = "下川淵公民館",
            address = null,
        )
        assertEquals("群馬県前橋市 下川淵公民館", buildVenueMapQuery(noAddressEvent))

        // 3. 住所なし・会場名に「前橋」を含む → 重複補完しない
        val maebashiNamedEvent = hiyoshiEvent.copy(
            venueName = "前橋市児童文化センター",
            address = null,
        )
        assertEquals("前橋市児童文化センター", buildVenueMapQuery(maebashiNamedEvent))

        // 4. オンライン・未定・前橋市内などの抽象会場は null（タップ不可）
        listOf("オンライン", "Zoom開催", "未定", "前橋市内", "市内各所", "").forEach { abstractVenue ->
            assertNull(
                buildVenueMapQuery(hiyoshiEvent.copy(venueName = abstractVenue, address = null)),
                "Expected null map query for venue='$abstractVenue'",
            )
        }
    }

    @Test
    fun safeWebUrl_acceptsOnlyValidHttpAndHttpsAndFiltersExternalLinks() {
        assertEquals(
            "https://www.city.maebashi.gunma.jp/kosodate/sample.html?a=1#top",
            normalizeSafeWebUrl("  https://www.city.maebashi.gunma.jp/kosodate/sample.html?a=1#top  "),
        )
        assertEquals(
            "http://example.org/events",
            normalizeSafeWebUrl("http://example.org/events"),
        )
        assertEquals(
            "https://EXAMPLE.ORG/path",
            normalizeSafeWebUrl("HTTPS://EXAMPLE.ORG/path"),
        )
        assertEquals(
            "https://example.org:8443/events",
            normalizeSafeWebUrl("https://example.org:8443/events"),
        )

        // 危険スキーム・不正形式・資格情報付き・バックスラッシュ・不正ポートはすべて拒否する
        val blockedUrls = listOf(
            "",
            "   ",
            "javascript:alert(1)",
            "tel:09012345678",
            "sms:09012345678",
            "mailto:apps@tamurakei.com",
            "file:///etc/passwd",
            "content://com.android.contacts/data/1",
            "intent://scan/#Intent;scheme=zxing;end",
            "https://city.maebashi.gunma.jp@evil.example/phish",
            "https://trusted.jp\\@evil.example/",
            "https://\\evil.example/",
            "https://example.org:abc/path",
            "https://example.org:70000/path",
            "https://example.org:/path",
            "https://example.org/path with space",
            "https://example.org/a\nb",
            "https://",
            "https:///no-host",
            "https://.invalid.example/",
        )
        blockedUrls.forEach { bad ->
            assertNull(normalizeSafeWebUrl(bad), "Expected null for unsafe URL: $bad")
        }

        // カレンダー追加ペイロード生成時にも不正スキームURLを除外する
        val unsafeUrlPayload = buildCalendarExportPayload(
            ChildEvent(
                id = "evt_unsafe_url",
                dedupKey = "k:unsafe",
                title = "テストイベント",
                summary = "概要",
                eventDate = testToday,
                venueName = "前橋市子育てひろば",
                tags = listOf(EventTag.MOVE),
                primarySourceUrl = "javascript:alert(1)",
            ),
        )
        assertNull(unsafeUrlPayload.url)
        assertFalse(unsafeUrlPayload.notes.contains("javascript:"))

        // buildEventExternalLinks も不正スキームをボタン一覧から除外する
        val filteredLinks = buildEventExternalLinks(
            primarySourceUrl = "https://www.city.maebashi.gunma.jp/",
            subSourceUrls = listOf(
                "javascript:alert(1)",
                "tel:027-000-0000",
                "intent://evil",
                "https://www.igoo.info/events/event/1/",
            ),
        )
        assertEquals(
            listOf(
                "https://www.city.maebashi.gunma.jp/",
                "https://www.igoo.info/events/event/1/",
            ),
            filteredLinks.map { it.url },
        )

        // アプリ情報・免責事項で参照する全公開URLが安全なHTTPS URLであること
        assertEquals(AppLegalInfo.PRIVACY_POLICY_URL, normalizeSafeWebUrl(AppLegalInfo.PRIVACY_POLICY_URL))
        assertEquals(AppLegalInfo.SUPPORT_PAGE_URL, normalizeSafeWebUrl(AppLegalInfo.SUPPORT_PAGE_URL))
        assertTrue(AppLegalInfo.OFFICIAL_INFO_SOURCES.isNotEmpty())
        AppLegalInfo.OFFICIAL_INFO_SOURCES.forEach { source ->
            assertEquals(source.url, normalizeSafeWebUrl(source.url))
            assertTrue(source.url.startsWith("https://"))
        }
    }
}
