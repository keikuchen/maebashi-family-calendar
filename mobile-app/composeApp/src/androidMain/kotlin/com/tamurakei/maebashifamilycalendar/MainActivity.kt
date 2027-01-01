package com.tamurakei.maebashifamilycalendar

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tamurakei.maebashifamilycalendar.data.AndroidEventCacheStorage
import com.tamurakei.maebashifamilycalendar.data.AndroidUserStateStorage
import com.tamurakei.maebashifamilycalendar.data.KosodateRepositoryImpl
import com.tamurakei.maebashifamilycalendar.data.KtorEventRemoteDataSource
import com.tamurakei.maebashifamilycalendar.platform.AndroidExternalUrlLauncher
import com.tamurakei.maebashifamilycalendar.platform.AndroidLocalNotificationScheduler
import com.tamurakei.maebashifamilycalendar.platform.provideAndroidDebugSeedProvider
import com.tamurakei.maebashifamilycalendar.platform.provideAndroidDevRemoteDataSource
import com.tamurakei.maebashifamilycalendar.ui.MaebashiFamilyCalendarApp

/**
 * Android エントリポイント Activity
 */
class MainActivity : ComponentActivity() {
    private var pendingNotificationEventId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // 初期フレームから OS 設定に合わせた透過システムバーを適用し、直後に PlatformSyncAppTheme でアプリ内設定へ同期する
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        pendingNotificationEventId = extractNotificationEventId(intent)

        val appContext = applicationContext
        setContent {
            val notificationScheduler = remember {
                AndroidLocalNotificationScheduler(appContext)
            }
            val urlLauncher = remember {
                AndroidExternalUrlLauncher(appContext)
            }
            val repository = remember {
                KosodateRepositoryImpl(
                    notificationScheduler = notificationScheduler,
                    remoteDataSource = KtorEventRemoteDataSource(),
                    devRemoteDataSource = provideAndroidDevRemoteDataSource(),
                    debugSeedProvider = provideAndroidDebugSeedProvider(),
                    cacheStorage = AndroidEventCacheStorage(appContext),
                    userStateStorage = AndroidUserStateStorage(appContext),
                )
            }

            MaebashiFamilyCalendarApp(
                repository = repository,
                urlLauncher = urlLauncher,
                pendingNotificationEventId = pendingNotificationEventId,
                onConsumeNotificationEvent = { pendingNotificationEventId = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationEventId(intent)?.let { eventId ->
            pendingNotificationEventId = eventId
        }
    }

    private fun extractNotificationEventId(intent: Intent?): String? =
        intent?.getStringExtra(AndroidLocalNotificationScheduler.EXTRA_EVENT_ID)
            ?.takeIf { it.isNotBlank() }
}
