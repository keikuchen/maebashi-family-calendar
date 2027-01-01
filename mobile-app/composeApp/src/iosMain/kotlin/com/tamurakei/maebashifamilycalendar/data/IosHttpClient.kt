package com.tamurakei.maebashifamilycalendar.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createPlatformHttpClient(): HttpClient = HttpClient(Darwin) {
    configureDefaultHttpClient()
}
