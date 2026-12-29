package com.tamurakei.maebashifamilycalendar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.LineHeightStyle
import com.tamurakei.maebashifamilycalendar.domain.model.EventTag
import com.tamurakei.maebashifamilycalendar.domain.model.ParticipationStatus
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode

/**
 * まえばしおでかけカレンダーのライト／ダーク対応カラーパレット定義
 */
@Immutable
data class KosodateColorPalette(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val sundayRed: Color,
    val saturdayBlue: Color,
    val statusGoingDot: Color,
    val statusGoingBg: Color,
    val statusGoingText: Color,
    val statusInterestedDot: Color,
    val statusInterestedBg: Color,
    val statusInterestedText: Color,
    val statusNotGoingBg: Color,
    val statusNotGoingText: Color,
    val childBadgeBg: Color,
    val childBadgeText: Color,
    val ambiguousAgeBadgeBg: Color,
    val ambiguousAgeBadgeText: Color,
    val errorBannerBg: Color,
    val warningBannerBg: Color,
    val warningBannerFg: Color,
    val reservationRequiredBg: Color,
    val reservationRequiredText: Color,
    val reservationNotRequiredBg: Color,
    val reservationNotRequiredText: Color,
)

private val LightKosodatePalette = KosodateColorPalette(
    isDark = false,
    primary = Color(0xFF2E7D5B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8F3E5),
    onPrimaryContainer = Color(0xFF0B3B24),
    secondary = Color(0xFFE67E22),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE8D1),
    onSecondaryContainer = Color(0xFF4A2300),
    background = Color(0xFFFAF9F6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF2EFE9),
    textPrimary = Color(0xFF2C3E50),
    textSecondary = Color(0xFF606F7B),
    divider = Color(0xFFE2DFD7),
    sundayRed = Color(0xFFD9534F),
    saturdayBlue = Color(0xFF337AB7),
    statusGoingDot = Color(0xFF2ECC71),
    statusGoingBg = Color(0xFFE8F8F0),
    statusGoingText = Color(0xFF1E8449),
    statusInterestedDot = Color(0xFFF39C12),
    statusInterestedBg = Color(0xFFFEF5E7),
    statusInterestedText = Color(0xFFB9770E),
    statusNotGoingBg = Color(0xFFF2F4F4),
    statusNotGoingText = Color(0xFF7F8C8D),
    childBadgeBg = Color(0xFFE8F4FD),
    childBadgeText = Color(0xFF1B6CA8),
    ambiguousAgeBadgeBg = Color(0xFFF4ECF7),
    ambiguousAgeBadgeText = Color(0xFF6C3483),
    errorBannerBg = Color(0xFFFDECEC),
    warningBannerBg = Color(0xFFFFF8E1),
    warningBannerFg = Color(0xFF7D5A00),
    reservationRequiredBg = Color(0xFFFDEBD0),
    reservationRequiredText = Color(0xFFB9770E),
    reservationNotRequiredBg = Color(0xFFD5F5E3),
    reservationNotRequiredText = Color(0xFF1E8449),
)

private val DarkKosodatePalette = KosodateColorPalette(
    isDark = true,
    primary = Color(0xFF4DBD8A),
    onPrimary = Color(0xFF072316),
    primaryContainer = Color(0xFF1D3E2F),
    onPrimaryContainer = Color(0xFFBDF2D7),
    secondary = Color(0xFFF59E42),
    onSecondary = Color(0xFF2B1500),
    secondaryContainer = Color(0xFF472C0F),
    onSecondaryContainer = Color(0xFFFFDCB3),
    background = Color(0xFF121614),
    surface = Color(0xFF1B211E),
    surfaceVariant = Color(0xFF252D29),
    textPrimary = Color(0xFFECF1EE),
    textSecondary = Color(0xFF9EA9A3),
    divider = Color(0xFF2E3833),
    sundayRed = Color(0xFFF28480),
    saturdayBlue = Color(0xFF72B7F5),
    statusGoingDot = Color(0xFF4ADE80),
    statusGoingBg = Color(0xFF1A3A29),
    statusGoingText = Color(0xFF7BE3A7),
    statusInterestedDot = Color(0xFFFBBF24),
    statusInterestedBg = Color(0xFF3E2D12),
    statusInterestedText = Color(0xFFFAC564),
    statusNotGoingBg = Color(0xFF262D2A),
    statusNotGoingText = Color(0xFFA0ABA5),
    childBadgeBg = Color(0xFF193247),
    childBadgeText = Color(0xFF84C5F7),
    ambiguousAgeBadgeBg = Color(0xFF32223C),
    ambiguousAgeBadgeText = Color(0xFFD7A8F2),
    errorBannerBg = Color(0xFF3D1D1E),
    warningBannerBg = Color(0xFF3A2F12),
    warningBannerFg = Color(0xFFF7CE68),
    reservationRequiredBg = Color(0xFF422C12),
    reservationRequiredText = Color(0xFFFAC564),
    reservationNotRequiredBg = Color(0xFF1A3A29),
    reservationNotRequiredText = Color(0xFF7BE3A7),
)

val LocalKosodateColorPalette = staticCompositionLocalOf { LightKosodatePalette }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

/**
 * 現在のテーマ（ライト／ダーク）に応じたカラーアクセサ
 */
object KosodateColors {
    val Primary: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.primary
    val OnPrimary: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.onPrimary
    val PrimaryContainer: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.primaryContainer
    val OnPrimaryContainer: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.onPrimaryContainer

    val Secondary: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.secondary
    val OnSecondary: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.onSecondary
    val SecondaryContainer: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.secondaryContainer
    val OnSecondaryContainer: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.onSecondaryContainer

    val Background: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.background
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.surface
    val SurfaceVariant: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.surfaceVariant
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.textSecondary
    val Divider: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.divider

    val SundayRed: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.sundayRed
    val SaturdayBlue: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.saturdayBlue

    val StatusGoingDot: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusGoingDot
    val StatusGoingBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusGoingBg
    val StatusGoingText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusGoingText

    val StatusInterestedDot: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusInterestedDot
    val StatusInterestedBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusInterestedBg
    val StatusInterestedText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusInterestedText

    val StatusNotGoingBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusNotGoingBg
    val StatusNotGoingText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.statusNotGoingText

    val ChildBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.childBadgeBg
    val ChildBadgeText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.childBadgeText
    val AmbiguousAgeBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.ambiguousAgeBadgeBg
    val AmbiguousAgeBadgeText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.ambiguousAgeBadgeText

    val ErrorBannerBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.errorBannerBg
    val WarningBannerBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.warningBannerBg
    val WarningBannerFg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.warningBannerFg

    val ReservationRequiredBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.reservationRequiredBg
    val ReservationRequiredText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.reservationRequiredText
    val ReservationNotRequiredBg: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.reservationNotRequiredBg
    val ReservationNotRequiredText: Color @Composable @ReadOnlyComposable get() = LocalKosodateColorPalette.current.reservationNotRequiredText
}

/**
 * 5つの単一単語タグごとのUIスタイル定義（アクセントカラー・背景色・選択時色・Material Icon）
 */
data class TagVisualStyle(
    val accentColor: Color,
    val containerColor: Color,
    val selectedContainerColor: Color = accentColor,
    val selectedContentColor: Color = Color.White,
    val icon: ImageVector,
)

@Composable
@ReadOnlyComposable
fun EventTag.visualStyle(): TagVisualStyle {
    val isDark = LocalIsDarkTheme.current
    return if (!isDark) {
        when (this) {
            EventTag.MOVE -> TagVisualStyle(
                accentColor = Color(0xFFE65100),
                containerColor = Color(0xFFFFF3E0),
                icon = Icons.AutoMirrored.Rounded.DirectionsRun,
            )
            EventTag.MAKE -> TagVisualStyle(
                accentColor = Color(0xFFAD1457),
                containerColor = Color(0xFFFCE4EC),
                icon = Icons.Rounded.Brush,
            )
            EventTag.LISTEN -> TagVisualStyle(
                accentColor = Color(0xFF1565C0),
                containerColor = Color(0xFFE3F2FD),
                icon = Icons.Rounded.MusicNote,
            )
            EventTag.WATCH -> TagVisualStyle(
                accentColor = Color(0xFF6A1B9A),
                containerColor = Color(0xFFF3E5F5),
                icon = Icons.Rounded.Visibility,
            )
            EventTag.TALK -> TagVisualStyle(
                accentColor = Color(0xFF2E7D32),
                containerColor = Color(0xFFE8F5E9),
                icon = Icons.Rounded.Forum,
            )
        }
    } else {
        when (this) {
            EventTag.MOVE -> TagVisualStyle(
                accentColor = Color(0xFFFFAB66),
                containerColor = Color(0xFF3D2514),
                selectedContainerColor = Color(0xFFD96B1C),
                selectedContentColor = Color.White,
                icon = Icons.AutoMirrored.Rounded.DirectionsRun,
            )
            EventTag.MAKE -> TagVisualStyle(
                accentColor = Color(0xFFF48FB1),
                containerColor = Color(0xFF3C1C29),
                selectedContainerColor = Color(0xFFC22563),
                selectedContentColor = Color.White,
                icon = Icons.Rounded.Brush,
            )
            EventTag.LISTEN -> TagVisualStyle(
                accentColor = Color(0xFF7EC0FA),
                containerColor = Color(0xFF182F47),
                selectedContainerColor = Color(0xFF2575C9),
                selectedContentColor = Color.White,
                icon = Icons.Rounded.MusicNote,
            )
            EventTag.WATCH -> TagVisualStyle(
                accentColor = Color(0xFFD59BF6),
                containerColor = Color(0xFF311F3D),
                selectedContainerColor = Color(0xFF8338B0),
                selectedContentColor = Color.White,
                icon = Icons.Rounded.Visibility,
            )
            EventTag.TALK -> TagVisualStyle(
                accentColor = Color(0xFF7BE3A7),
                containerColor = Color(0xFF193825),
                selectedContainerColor = Color(0xFF2E8B57),
                selectedContentColor = Color.White,
                icon = Icons.Rounded.Forum,
            )
        }
    }
}

/**
 * 参加ステータスごとのUIバッジスタイル定義
 */
data class StatusVisualStyle(
    val label: String,
    val icon: ImageVector?,
    val textColor: Color,
    val backgroundColor: Color,
    val dotColor: Color?,
)

@Composable
@ReadOnlyComposable
fun ParticipationStatus.visualStyle(): StatusVisualStyle = when (this) {
    ParticipationStatus.GOING -> StatusVisualStyle(
        label = "行く",
        icon = Icons.Rounded.CheckCircle,
        textColor = KosodateColors.StatusGoingText,
        backgroundColor = KosodateColors.StatusGoingBg,
        dotColor = KosodateColors.StatusGoingDot,
    )
    ParticipationStatus.INTERESTED -> StatusVisualStyle(
        label = "興味あり",
        icon = Icons.Rounded.Favorite,
        textColor = KosodateColors.StatusInterestedText,
        backgroundColor = KosodateColors.StatusInterestedBg,
        dotColor = KosodateColors.StatusInterestedDot,
    )
    ParticipationStatus.NOT_GOING -> StatusVisualStyle(
        label = "行かない",
        icon = Icons.Rounded.Cancel,
        textColor = KosodateColors.StatusNotGoingText,
        backgroundColor = KosodateColors.StatusNotGoingBg,
        dotColor = null,
    )
    ParticipationStatus.UNSET -> StatusVisualStyle(
        label = "未設定",
        icon = null,
        textColor = KosodateColors.TextSecondary,
        backgroundColor = KosodateColors.SurfaceVariant,
        dotColor = null,
    )
}

fun resolveIsDarkTheme(themeMode: ThemeMode, systemInDarkTheme: Boolean): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> systemInDarkTheme
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

private val LightColorScheme = lightColorScheme(
    primary = LightKosodatePalette.primary,
    onPrimary = LightKosodatePalette.onPrimary,
    primaryContainer = LightKosodatePalette.primaryContainer,
    onPrimaryContainer = LightKosodatePalette.onPrimaryContainer,
    secondary = LightKosodatePalette.secondary,
    onSecondary = LightKosodatePalette.onSecondary,
    secondaryContainer = LightKosodatePalette.secondaryContainer,
    onSecondaryContainer = LightKosodatePalette.onSecondaryContainer,
    background = LightKosodatePalette.background,
    surface = LightKosodatePalette.surface,
    surfaceVariant = LightKosodatePalette.surfaceVariant,
    onBackground = LightKosodatePalette.textPrimary,
    onSurface = LightKosodatePalette.textPrimary,
    onSurfaceVariant = LightKosodatePalette.textSecondary,
    outline = LightKosodatePalette.divider,
    outlineVariant = LightKosodatePalette.divider,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkKosodatePalette.primary,
    onPrimary = DarkKosodatePalette.onPrimary,
    primaryContainer = DarkKosodatePalette.primaryContainer,
    onPrimaryContainer = DarkKosodatePalette.onPrimaryContainer,
    secondary = DarkKosodatePalette.secondary,
    onSecondary = DarkKosodatePalette.onSecondary,
    secondaryContainer = DarkKosodatePalette.secondaryContainer,
    onSecondaryContainer = DarkKosodatePalette.onSecondaryContainer,
    background = DarkKosodatePalette.background,
    surface = DarkKosodatePalette.surface,
    surfaceVariant = DarkKosodatePalette.surfaceVariant,
    surfaceContainerHigh = DarkKosodatePalette.surface,
    surfaceContainerHighest = DarkKosodatePalette.surfaceVariant,
    onBackground = DarkKosodatePalette.textPrimary,
    onSurface = DarkKosodatePalette.textPrimary,
    onSurfaceVariant = DarkKosodatePalette.textSecondary,
    outline = DarkKosodatePalette.divider,
    outlineVariant = DarkKosodatePalette.divider,
)

private val CenteredLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)

private val DefaultTypography = Typography()

private val KosodateTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(lineHeightStyle = CenteredLineHeightStyle),
    displayMedium = DefaultTypography.displayMedium.copy(lineHeightStyle = CenteredLineHeightStyle),
    displaySmall = DefaultTypography.displaySmall.copy(lineHeightStyle = CenteredLineHeightStyle),
    headlineLarge = DefaultTypography.headlineLarge.copy(lineHeightStyle = CenteredLineHeightStyle),
    headlineMedium = DefaultTypography.headlineMedium.copy(lineHeightStyle = CenteredLineHeightStyle),
    headlineSmall = DefaultTypography.headlineSmall.copy(lineHeightStyle = CenteredLineHeightStyle),
    titleLarge = DefaultTypography.titleLarge.copy(lineHeightStyle = CenteredLineHeightStyle),
    titleMedium = DefaultTypography.titleMedium.copy(lineHeightStyle = CenteredLineHeightStyle),
    titleSmall = DefaultTypography.titleSmall.copy(lineHeightStyle = CenteredLineHeightStyle),
    bodyLarge = DefaultTypography.bodyLarge.copy(lineHeightStyle = CenteredLineHeightStyle),
    bodyMedium = DefaultTypography.bodyMedium.copy(lineHeightStyle = CenteredLineHeightStyle),
    bodySmall = DefaultTypography.bodySmall.copy(lineHeightStyle = CenteredLineHeightStyle),
    labelLarge = DefaultTypography.labelLarge.copy(lineHeightStyle = CenteredLineHeightStyle),
    labelMedium = DefaultTypography.labelMedium.copy(lineHeightStyle = CenteredLineHeightStyle),
    labelSmall = DefaultTypography.labelSmall.copy(lineHeightStyle = CenteredLineHeightStyle),
)

@Composable
fun KosodateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkThemeOverride: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val isDark = darkThemeOverride ?: resolveIsDarkTheme(
        themeMode = themeMode,
        systemInDarkTheme = isSystemInDarkTheme(),
    )
    val palette = if (isDark) DarkKosodatePalette else LightKosodatePalette
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalKosodateColorPalette provides palette,
        LocalIsDarkTheme provides isDark,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KosodateTypography,
            content = content,
        )
    }
}
