package com.tamurakei.maebashifamilycalendar.platform

import androidx.compose.runtime.Composable
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode

/**
 * アプリ全体の表示テーマ（端末設定 / ライト / ダーク）および解決済みダーク状態に合わせて、
 * OS 側のステータスバー・ナビゲーションバー文字色・ネイティブ画面（ライセンス画面や iOS ウィンドウ）を同期する。
 */
@Composable
expect fun PlatformSyncAppTheme(
    themeMode: ThemeMode,
    isDark: Boolean,
)

/**
 * ModalBottomSheet や AlertDialog などの別ウィンドウ（Dialog Window）表示時に、
 * 現在のアプリテーマ（ライト／ダーク）に合わせてステータスバー・ナビゲーションバーの
 * アイコン色を正しく維持するプラットフォームフック。
 */
@Composable
expect fun PlatformSystemBarsForModal()
