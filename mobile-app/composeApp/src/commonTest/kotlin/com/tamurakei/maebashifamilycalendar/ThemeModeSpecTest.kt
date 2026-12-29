package com.tamurakei.maebashifamilycalendar

import com.tamurakei.maebashifamilycalendar.data.KosodateRepositoryImpl
import com.tamurakei.maebashifamilycalendar.data.PersistedUserState
import com.tamurakei.maebashifamilycalendar.data.UserStateStorage
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode
import com.tamurakei.maebashifamilycalendar.domain.model.UserSettings
import com.tamurakei.maebashifamilycalendar.domain.repository.ExternalUrlLauncher
import com.tamurakei.maebashifamilycalendar.ui.theme.resolveIsDarkTheme
import com.tamurakei.maebashifamilycalendar.ui.viewmodel.KosodateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeModeSpecTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun resolveIsDarkTheme_handlesAllSixCombinations() {
        assertFalse(resolveIsDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = false))
        assertTrue(resolveIsDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = true))

        assertFalse(resolveIsDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = false))
        assertFalse(resolveIsDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = true))

        assertTrue(resolveIsDarkTheme(ThemeMode.DARK, systemInDarkTheme = false))
        assertTrue(resolveIsDarkTheme(ThemeMode.DARK, systemInDarkTheme = true))
    }

    @Test
    fun userSettingsSerialization_isBackwardCompatibleWithLegacyJson() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val legacyJson = """{"includeAmbiguousAge":false,"pushEnabled":true,"notifyHour":18,"notifyMinute":30}"""
        val decoded = json.decodeFromString<UserSettings>(legacyJson)
        assertEquals(ThemeMode.SYSTEM, decoded.themeMode)
        assertFalse(decoded.includeAmbiguousAge)

        val darkSettings = decoded.copy(themeMode = ThemeMode.DARK)
        val roundTripped = json.decodeFromString<UserSettings>(json.encodeToString(UserSettings.serializer(), darkSettings))
        assertEquals(ThemeMode.DARK, roundTripped.themeMode)
    }

    @Test
    fun viewModel_setThemeMode_updatesSettingsAndPersistsToStorage() = runTest(testDispatcher) {
        var savedState: PersistedUserState? = null
        val userStateStorage = object : UserStateStorage {
            override fun load(): PersistedUserState? = savedState
            override fun save(state: PersistedUserState) {
                savedState = state
            }
        }
        val repo = KosodateRepositoryImpl(
            notificationScheduler = RecordingNotificationScheduler(),
            remoteDataSource = null,
            userStateStorage = userStateStorage,
        )
        val noOpLauncher = object : ExternalUrlLauncher {
            override fun openUrl(url: String) = Unit
        }
        val viewModel = KosodateViewModel(
            repository = repo,
            urlLauncher = noOpLauncher,
            todayProvider = { LocalDate(2026, 12, 14) },
        )
        val collectorJob = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(ThemeMode.SYSTEM, viewModel.uiState.value.settings.themeMode)

        viewModel.setThemeMode(ThemeMode.DARK)
        advanceUntilIdle()
        assertEquals(ThemeMode.DARK, viewModel.uiState.value.settings.themeMode)
        assertEquals(ThemeMode.DARK, repo.settingsFlow.first().themeMode)
        assertEquals(ThemeMode.DARK, savedState?.settings?.themeMode)

        viewModel.setThemeMode(ThemeMode.LIGHT)
        advanceUntilIdle()
        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.settings.themeMode)
        assertEquals(ThemeMode.LIGHT, repo.settingsFlow.first().themeMode)
        assertEquals(ThemeMode.LIGHT, savedState?.settings?.themeMode)

        collectorJob.cancel()
    }
}
