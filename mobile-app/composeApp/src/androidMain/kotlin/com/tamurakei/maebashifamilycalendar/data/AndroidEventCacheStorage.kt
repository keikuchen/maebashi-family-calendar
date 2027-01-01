package com.tamurakei.maebashifamilycalendar.data

import android.content.Context
import com.tamurakei.maebashifamilycalendar.domain.model.EventDataSourceMode
import java.io.File

/**
 * Android 向けイベントローカルキャッシュ実装（自動バックアップ対象外の `cacheDir` 配下へアトミックに全件保存）
 */
class AndroidEventCacheStorage(
    context: Context,
) : EventCacheStorage {

    private val appCacheDir: File = context.applicationContext.cacheDir
    private val legacyFilesDir: File = context.applicationContext.filesDir

    override fun load(mode: EventDataSourceMode): CachedEventsSnapshot? {
        val fileName = EventCacheCodec.fileNameFor(mode) ?: return null
        val target = File(appCacheDir, fileName)
        if (!target.exists() || !target.isFile) return null
        val raw = runCatching { target.readText(Charsets.UTF_8) }.getOrNull() ?: return null
        return EventCacheCodec.decode(raw)
    }

    override fun save(mode: EventDataSourceMode, snapshot: CachedEventsSnapshot) {
        val fileName = EventCacheCodec.fileNameFor(mode) ?: return
        runCatching {
            if (!appCacheDir.exists()) {
                appCacheDir.mkdirs()
            }
            val encoded = EventCacheCodec.encode(snapshot)
            val tmpFile = File(appCacheDir, "$fileName.tmp")
            val targetFile = File(appCacheDir, fileName)
            tmpFile.writeText(encoded, Charsets.UTF_8)
            if (!tmpFile.renameTo(targetFile)) {
                targetFile.writeText(encoded, Charsets.UTF_8)
                tmpFile.delete()
            }
            // 旧バージョンで filesDir（自動バックアップ対象）に残ったキャッシュがあれば掃除する
            val legacyFile = File(legacyFilesDir, fileName)
            if (legacyFile.exists()) {
                legacyFile.delete()
            }
        }
    }
}
