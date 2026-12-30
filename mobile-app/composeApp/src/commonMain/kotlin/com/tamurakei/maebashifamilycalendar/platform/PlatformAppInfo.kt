package com.tamurakei.maebashifamilycalendar.platform

import androidx.compose.runtime.Composable

/**
 * 現在のアプリバージョン文字列（例: "1.0.0"）を返す。
 * - Android: PackageInfo.versionName
 * - iOS: Info.plist の CFBundleShortVersionString
 */
@Composable
expect fun rememberAppVersionName(): String
