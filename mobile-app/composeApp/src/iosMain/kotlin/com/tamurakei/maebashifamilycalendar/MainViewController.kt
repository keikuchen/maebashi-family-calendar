package com.tamurakei.maebashifamilycalendar

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.tamurakei.maebashifamilycalendar.data.IosEventCacheStorage
import com.tamurakei.maebashifamilycalendar.data.IosUserStateStorage
import com.tamurakei.maebashifamilycalendar.data.KosodateRepositoryImpl
import com.tamurakei.maebashifamilycalendar.data.KtorEventRemoteDataSource
import com.tamurakei.maebashifamilycalendar.data.MaebashiSeedDataSource
import com.tamurakei.maebashifamilycalendar.platform.IosExternalUrlLauncher
import com.tamurakei.maebashifamilycalendar.platform.IosLocalNotificationScheduler
import com.tamurakei.maebashifamilycalendar.platform.IosNotificationBridge
import com.tamurakei.maebashifamilycalendar.ui.MaebashiFamilyCalendarApp
import platform.UIKit.UIViewController

/**
 * iOS エントリポイント UIViewController 生成関数
 * @param enableDebugSeedMenu Swift 側の `#if DEBUG` から渡されるフラグ（Release では常に false）
 */
fun MainViewController(
    enableDebugSeedMenu: Boolean = false,
): UIViewController = ComposeUIViewController {
    IosNotificationBridge.installDelegateIfNeeded()
    val notificationScheduler = remember { IosLocalNotificationScheduler() }
    val urlLauncher = remember { IosExternalUrlLauncher() }
    val repository = remember(enableDebugSeedMenu) {
        KosodateRepositoryImpl(
            notificationScheduler = notificationScheduler,
            remoteDataSource = KtorEventRemoteDataSource(),
            devRemoteDataSource = if (enableDebugSeedMenu) {
                KtorEventRemoteDataSource(feedUrl = KtorEventRemoteDataSource.DEV_EVENTS_FEED_URL)
            } else {
                null
            },
            debugSeedProvider = if (enableDebugSeedMenu) {
                { today -> MaebashiSeedDataSource.getSeedEvents(today) }
            } else {
                null
            },
            cacheStorage = IosEventCacheStorage(),
            userStateStorage = IosUserStateStorage(),
        )
    }
    val pendingNotificationEventId by IosNotificationBridge.tappedEventId.collectAsState()

    MaebashiFamilyCalendarApp(
        repository = repository,
        urlLauncher = urlLauncher,
        pendingNotificationEventId = pendingNotificationEventId,
        onConsumeNotificationEvent = IosNotificationBridge::consumeTappedEventId,
    )
}
