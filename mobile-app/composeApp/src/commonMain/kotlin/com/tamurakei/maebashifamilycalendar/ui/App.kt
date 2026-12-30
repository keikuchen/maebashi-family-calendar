package com.tamurakei.maebashifamilycalendar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.tamurakei.maebashifamilycalendar.domain.repository.ExternalUrlLauncher
import com.tamurakei.maebashifamilycalendar.domain.repository.KosodateRepository
import com.tamurakei.maebashifamilycalendar.platform.PlatformForegroundObserver
import com.tamurakei.maebashifamilycalendar.platform.PlatformSwipeBackContainer
import com.tamurakei.maebashifamilycalendar.platform.PlatformSyncAppTheme
import com.tamurakei.maebashifamilycalendar.ui.calendar.CalendarScreen
import com.tamurakei.maebashifamilycalendar.ui.calendar.EventDetailSheet
import com.tamurakei.maebashifamilycalendar.ui.settings.ChildAndSettingsScreen
import com.tamurakei.maebashifamilycalendar.ui.theme.KosodateColors
import com.tamurakei.maebashifamilycalendar.ui.theme.KosodateTheme
import com.tamurakei.maebashifamilycalendar.ui.theme.LocalIsDarkTheme
import com.tamurakei.maebashifamilycalendar.ui.viewmodel.KosodateViewModel

private enum class AppDestination {
    CALENDAR,
    SETTINGS,
}

/**
 * まえばしおでかけカレンダー ルート Composable（ViewModel渡し）
 */
@Composable
fun MaebashiFamilyCalendarApp(
    viewModel: KosodateViewModel,
    modifier: Modifier = Modifier,
    pendingNotificationEventId: String? = null,
    onConsumeNotificationEvent: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentDestination by remember { mutableStateOf(AppDestination.CALENDAR) }

    PlatformForegroundObserver(onForeground = viewModel::onAppForegrounded)

    LaunchedEffect(pendingNotificationEventId) {
        if (!pendingNotificationEventId.isNullOrBlank()) {
            currentDestination = AppDestination.CALENDAR
            viewModel.openEventById(pendingNotificationEventId)
            onConsumeNotificationEvent()
        }
    }

    KosodateTheme(themeMode = uiState.settings.themeMode) {
        PlatformSyncAppTheme(
            themeMode = uiState.settings.themeMode,
            isDark = LocalIsDarkTheme.current,
        )
        Surface(
            modifier = modifier.fillMaxSize(),
            color = KosodateColors.Background,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                CalendarScreen(
                    uiState = uiState,
                    onMonthChanged = viewModel::selectMonth,
                    onSelectDate = viewModel::selectDate,
                    onSelectTag = viewModel::selectTag,
                    onEventClick = viewModel::openEventDetail,
                    onRefreshEvents = viewModel::refreshEvents,
                    onOpenSettings = {
                        viewModel.clearValidationMessage()
                        currentDestination = AppDestination.SETTINGS
                    },
                )

                if (currentDestination == AppDestination.CALENDAR) {
                    uiState.selectedEventForSheet?.let { detailItem ->
                        EventDetailSheet(
                            item = detailItem,
                            onDismiss = viewModel::closeEventDetail,
                            onToggleStatus = viewModel::toggleEventStatus,
                            onOpenUrl = viewModel::openEventUrl,
                            onOpenMap = viewModel::openEventMap,
                        )
                    }
                }

                val backToCalendar: () -> Unit = {
                    viewModel.clearValidationMessage()
                    currentDestination = AppDestination.CALENDAR
                }
                PlatformSwipeBackContainer(
                    visible = currentDestination == AppDestination.SETTINGS,
                    onBack = backToCalendar,
                ) {
                    ChildAndSettingsScreen(
                        uiState = uiState,
                        onBackToCalendar = backToCalendar,
                        onSaveChild = viewModel::saveChildProfile,
                        onDeleteChild = viewModel::deleteChildProfile,
                        onClearValidationMessage = viewModel::clearValidationMessage,
                        onToggleIncludeAmbiguousAge = viewModel::setIncludeAmbiguousAge,
                        onTogglePushEnabled = viewModel::setPushEnabled,
                        onUpdateNotificationTime = viewModel::updateNotificationTime,
                        onSelectThemeMode = viewModel::setThemeMode,
                        onSelectDataSourceMode = viewModel::setDataSourceMode,
                        onForceRefreshEvents = viewModel::refreshEvents,
                        onOpenUrl = viewModel::openEventUrl,
                    )
                }
            }
        }
    }
}

/**
 * リポジトリとURLランチャーから直接起動するオーバーロード
 */
@Composable
fun MaebashiFamilyCalendarApp(
    repository: KosodateRepository,
    urlLauncher: ExternalUrlLauncher,
    modifier: Modifier = Modifier,
    pendingNotificationEventId: String? = null,
    onConsumeNotificationEvent: () -> Unit = {},
) {
    val viewModel = remember(repository, urlLauncher) {
        KosodateViewModel(
            repository = repository,
            urlLauncher = urlLauncher,
        )
    }
    MaebashiFamilyCalendarApp(
        viewModel = viewModel,
        modifier = modifier,
        pendingNotificationEventId = pendingNotificationEventId,
        onConsumeNotificationEvent = onConsumeNotificationEvent,
    )
}
