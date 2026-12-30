package com.tamurakei.maebashifamilycalendar.platform

/**
 * 外部ブラウザやカレンダーURL欄に渡す URL を検証し、スキームを小文字正規化した安全な `http://` / `https://` URL のみを返す。
 * `javascript:` / `tel:` / `file:` / `intent:` / `content:` 等の任意スキームや
 * 制御文字・空白・資格情報（`@` 入り authority）・バックスラッシュ・不正ポートを含む URL を拒否する。
 */
fun normalizeSafeWebUrl(rawUrl: String): String? {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return null
    if (trimmed.any { it.isWhitespace() || it.code < 0x20 || it.code == 0x7F }) return null

    val schemeEnd = trimmed.indexOf("://")
    if (schemeEnd <= 0) return null

    val scheme = trimmed.substring(0, schemeEnd).lowercase()
    if (scheme != "http" && scheme != "https") return null

    val afterScheme = trimmed.substring(schemeEnd + 3)
    val authorityEnd = afterScheme.indexOfAny(charArrayOf('/', '?', '#')).let { idx ->
        if (idx == -1) afterScheme.length else idx
    }
    val authority = afterScheme.substring(0, authorityEnd)
    if (authority.isEmpty() || '@' in authority || '\\' in authority) return null

    val host: String
    val portPart: String?
    if (authority.startsWith("[")) {
        val closeIdx = authority.indexOf(']')
        if (closeIdx <= 1) return null
        host = authority.substring(1, closeIdx)
        val remainder = authority.substring(closeIdx + 1)
        portPart = when {
            remainder.isEmpty() -> null
            remainder.startsWith(":") -> remainder.substring(1)
            else -> return null
        }
    } else {
        val colonIdx = authority.indexOf(':')
        if (colonIdx >= 0) {
            host = authority.substring(0, colonIdx)
            portPart = authority.substring(colonIdx + 1)
        } else {
            host = authority
            portPart = null
        }
    }
    if (host.isEmpty() || host.startsWith(".") || host.endsWith(".")) return null
    if (portPart != null) {
        val portNum = portPart.toIntOrNull()
        if (portPart.isEmpty() || !portPart.all { it.isDigit() } || portNum == null || portNum !in 1..65535) {
            return null
        }
    }

    return "$scheme://$afterScheme"
}
