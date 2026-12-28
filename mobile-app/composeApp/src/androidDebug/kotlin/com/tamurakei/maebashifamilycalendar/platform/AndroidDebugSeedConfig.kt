package com.tamurakei.maebashifamilycalendar.platform

import com.tamurakei.maebashifamilycalendar.data.EventRemoteDataSource
import com.tamurakei.maebashifamilycalendar.data.KtorEventRemoteDataSource
import com.tamurakei.maebashifamilycalendar.data.MaebashiSeedDataSource
import com.tamurakei.maebashifamilycalendar.domain.model.ChildEvent
import kotlinx.datetime.LocalDate

/**
 * Android Debug ビルド専用：開発者メニューから data-dev / テスト用シードデータへ切替可能にする
 */
internal fun provideAndroidDevRemoteDataSource(): EventRemoteDataSource? =
    KtorEventRemoteDataSource(feedUrl = KtorEventRemoteDataSource.DEV_EVENTS_FEED_URL)

internal fun provideAndroidDebugSeedProvider(): ((LocalDate) -> List<ChildEvent>)? = { today ->
    MaebashiSeedDataSource.getSeedEvents(today)
}
