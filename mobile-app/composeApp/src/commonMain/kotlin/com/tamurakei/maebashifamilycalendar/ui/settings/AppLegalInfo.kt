package com.tamurakei.maebashifamilycalendar.ui.settings

internal data class OfficialInfoSource(
    val name: String,
    val url: String,
)

/**
 * プライバシーポリシー・サポートページ・免責事項で参照する公開メタデータ定義。
 */
internal object AppLegalInfo {
    const val APP_DISPLAY_NAME = "まえばしおでかけカレンダー"
    const val PRIVACY_POLICY_URL =
        "https://keikuchen.github.io/maebashi-family-calendar/privacy-policy.html"
    const val SUPPORT_PAGE_URL =
        "https://keikuchen.github.io/maebashi-family-calendar/"
    const val SUPPORT_EMAIL = "apps@tamurakei.com"

    val OFFICIAL_INFO_SOURCES: List<OfficialInfoSource> = listOf(
        OfficialInfoSource(
            name = "前橋市公式ホームページ（イベントカレンダー）",
            url = "https://www.city.maebashi.gunma.jp/",
        ),
        OfficialInfoSource(
            name = "前橋市公式ホームページ（子育て・教育）",
            url = "https://www.city.maebashi.gunma.jp/kosodate_kyoiku/index.html",
        ),
        OfficialInfoSource(
            name = "前橋市公式ホームページ（前橋市児童館）",
            url = "https://www.city.maebashi.gunma.jp/soshiki/kodomomiraibu/kodomoshisetsu/gyomu/3/2/3803.html",
        ),
        OfficialInfoSource(
            name = "前橋市子育てひろば（元気21・親子元気ルーム）",
            url = "https://kosodate-hiroba.jp/",
        ),
        OfficialInfoSource(
            name = "前橋市社会福祉協議会（子育てサロン一覧）",
            url = "https://www.mae-shakyo.or.jp/kodomo/folder108/kosodate_salon.html",
        ),
        OfficialInfoSource(
            name = "まえばし igoo（イベント情報ポータル）",
            url = "https://www.igoo.info/",
        ),
    )
}
