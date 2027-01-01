package com.tamurakei.maebashifamilycalendar.data

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import com.tamurakei.maebashifamilycalendar.domain.model.ChildEvent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal const val HTTP_CONNECT_TIMEOUT_MILLIS = 15_000L
internal const val HTTP_SOCKET_TIMEOUT_MILLIS = 15_000L
internal const val HTTP_REQUEST_TIMEOUT_MILLIS = 20_000L

/**
 * プラットフォーム共通の Ktor HttpClient タイムアウト設定を適用する（通信ハング防止）
 */
internal fun HttpClientConfig<*>.configureDefaultHttpClient() {
    install(HttpTimeout) {
        connectTimeoutMillis = HTTP_CONNECT_TIMEOUT_MILLIS
        socketTimeoutMillis = HTTP_SOCKET_TIMEOUT_MILLIS
        requestTimeoutMillis = HTTP_REQUEST_TIMEOUT_MILLIS
    }
}

/**
 * プラットフォーム固有の Ktor HttpClient（Android: OkHttp / iOS: Darwin）を生成する
 */
expect fun createPlatformHttpClient(): HttpClient

/**
 * GitHub Actions クローラーが出力する `data/events.json` のスキーマ
 */
@Serializable
data class EventsFeedResponse(
    val schemaVersion: Int = 1,
    val generatedAt: String? = null,
    val windowStart: String? = null,
    val windowEnd: String? = null,
    val events: List<ChildEvent> = emptyList(),
)

/**
 * 実イベントデータをネットワークから取得するデータソース抽象インターフェース
 */
interface EventRemoteDataSource {
    suspend fun fetchEvents(): Result<EventsFeedResponse>
}

/**
 * Cloudflare R2（本番）および GitHub `data-dev` ブランチ（開発・検証）から
 * 定期配信される `events.json` を Ktor で取得するデータソース
 */
class KtorEventRemoteDataSource(
    private val feedUrl: String = DEFAULT_EVENTS_FEED_URL,
    private val httpClient: HttpClient = createPlatformHttpClient(),
) : EventRemoteDataSource {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun fetchEvents(): Result<EventsFeedResponse> = runCatching {
        val response = httpClient.get(feedUrl)
        if (!response.status.isSuccess()) {
            error("イベント情報の取得に失敗しました (HTTP ${response.status.value})")
        }
        val rawBody = response.bodyAsText()
        json.decodeFromString(EventsFeedResponse.serializer(), rawBody)
    }

    companion object {
        const val PRODUCTION_EVENTS_FEED_URL =
            "https://maebashi-family-calendar.tamurakei.com/events.json"
        const val DEV_EVENTS_FEED_URL =
            "https://raw.githubusercontent.com/keikuchen/maebashi-family-calendar/data-dev/events.json"
        const val DEFAULT_EVENTS_FEED_URL = PRODUCTION_EVENTS_FEED_URL
    }
}
