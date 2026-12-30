package com.tamurakei.maebashifamilycalendar.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSBundle

private const val FALLBACK_VERSION_NAME = "1.0.0"

@Composable
actual fun rememberAppVersionName(): String = remember {
    val version = NSBundle.mainBundle
        .objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
    version?.takeIf { it.isNotBlank() } ?: FALLBACK_VERSION_NAME
}
