package com.tamurakei.maebashifamilycalendar.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tamurakei.maebashifamilycalendar.domain.model.EventDataSourceMode
import com.tamurakei.maebashifamilycalendar.domain.model.ThemeMode
import com.tamurakei.maebashifamilycalendar.platform.PlatformSystemBarsForModal
import com.tamurakei.maebashifamilycalendar.platform.rememberAppVersionName
import com.tamurakei.maebashifamilycalendar.platform.rememberOpenOssLicensesAction
import com.tamurakei.maebashifamilycalendar.ui.theme.KosodateColors
import com.tamurakei.maebashifamilycalendar.ui.viewmodel.KosodateUiState

@Composable
internal fun ThemeModeSectionCard(
    selectedMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KosodateColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DarkMode,
                    contentDescription = null,
                    tint = KosodateColors.Primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "表示テーマ",
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KosodateColors.TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "アプリの外観を端末設定・ライト・ダークから選択できます",
                fontSize = 12.sp,
                color = KosodateColors.TextSecondary,
                lineHeight = 17.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    val isSelected = selectedMode == mode
                    Surface(
                        color = if (isSelected) KosodateColors.PrimaryContainer else KosodateColors.Background,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) KosodateColors.Primary else KosodateColors.Divider,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectThemeMode(mode) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = mode.label,
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) KosodateColors.OnPrimaryContainer else KosodateColors.TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AppInfoSectionCard(
    onOpenUrl: (String) -> Unit,
) {
    val openOssLicenses = rememberOpenOssLicensesAction()
    val appVersionName = rememberAppVersionName()
    var showDisclaimerDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KosodateColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "アプリ情報",
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = KosodateColors.TextSecondary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
            )

            AppInfoActionRow(
                icon = Icons.Outlined.Info,
                title = "免責事項・このアプリについて",
                subtitle = "非公式アプリである旨・情報源・自動収集データのご注意",
                trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                onClick = { showDisclaimerDialog = true },
            )
            HorizontalDivider(
                color = KosodateColors.Divider,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            AppInfoActionRow(
                icon = Icons.Outlined.PrivacyTip,
                title = "プライバシーポリシー",
                subtitle = "情報の取り扱いについて（外部ページ）",
                trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                onClick = { onOpenUrl(AppLegalInfo.PRIVACY_POLICY_URL) },
            )
            HorizontalDivider(
                color = KosodateColors.Divider,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            AppInfoActionRow(
                icon = Icons.Outlined.SupportAgent,
                title = "サポート・お問い合わせ",
                subtitle = "よくある質問・掲載修正のご依頼（外部ページ）",
                trailingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                onClick = { onOpenUrl(AppLegalInfo.SUPPORT_PAGE_URL) },
            )
            HorizontalDivider(
                color = KosodateColors.Divider,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            AppInfoActionRow(
                icon = Icons.Outlined.Description,
                title = "オープンソースライセンス",
                subtitle = "本アプリで使用しているオープンソースソフトウェア一覧",
                trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                onClick = openOssLicenses,
            )
            HorizontalDivider(
                color = KosodateColors.Divider,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "バージョン",
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = KosodateColors.TextSecondary,
                )
                Text(
                    text = "v$appVersionName",
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KosodateColors.TextPrimary,
                )
            }
        }
    }

    if (showDisclaimerDialog) {
        DisclaimerDialog(
            onDismiss = { showDisclaimerDialog = false },
            onOpenUrl = onOpenUrl,
        )
    }
}

@Composable
private fun AppInfoActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingIcon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KosodateColors.Primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = title,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KosodateColors.TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = KosodateColors.TextSecondary,
                lineHeight = 16.sp,
            )
        }
        Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = KosodateColors.TextSecondary,
            modifier = Modifier
                .padding(start = 8.dp)
                .size(18.dp),
        )
    }
}

@Composable
internal fun DisclaimerDialog(
    onDismiss: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KosodateColors.Surface,
        titleContentColor = KosodateColors.TextPrimary,
        textContentColor = KosodateColors.TextPrimary,
        title = {
            Text(
                text = "免責事項・このアプリについて",
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = KosodateColors.TextPrimary,
            )
        },
        text = {
            PlatformSystemBarsForModal()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    color = KosodateColors.SecondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "個人開発の非公式アプリです",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = KosodateColors.OnSecondaryContainer,
                        )
                        Text(
                            text = "「${AppLegalInfo.APP_DISPLAY_NAME}」は個人開発による非公式アプリであり、前橋市、前橋市社会福祉協議会、各施設・団体を代表するものではなく、公認・提携関係にはありません。",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = KosodateColors.OnSecondaryContainer,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "自動収集データに関するご注意",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = KosodateColors.TextPrimary,
                    )
                    Text(
                        text = "掲載イベントは公開ページ・PDF・RSS等から自動収集・整理しているため、正確性・完全性・最新性を保証するものではありません。日程変更・中止・予約状況・参加費等は、お出かけ前に必ず主催者公式ページ等でご確認ください。",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = KosodateColors.TextSecondary,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "主な公式・公開情報源",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = KosodateColors.TextPrimary,
                    )
                    AppLegalInfo.OFFICIAL_INFO_SOURCES.forEach { source ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onOpenUrl(source.url) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = source.name,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = KosodateColors.Primary,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = KosodateColors.Primary,
                                modifier = Modifier
                                    .padding(start = 6.dp)
                                    .size(14.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "お問い合わせ・掲載修正のご依頼",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = KosodateColors.TextPrimary,
                    )
                    Text(
                        text = "各イベント情報の権利はそれぞれの自治体・主催者に帰属します。誤記の報告や掲載取り下げのご依頼は ${AppLegalInfo.SUPPORT_EMAIL} までご連絡ください。",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = KosodateColors.TextSecondary,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "閉じる",
                    color = KosodateColors.Primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}

@Composable
internal fun DeveloperMenuSectionCard(
    uiState: KosodateUiState,
    onSelectDataSourceMode: (EventDataSourceMode) -> Unit,
    onForceRefreshEvents: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = KosodateColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Code,
                    contentDescription = null,
                    tint = KosodateColors.Secondary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "開発者メニュー（Debug限定）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KosodateColors.TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "データ取得先を切り替えられます（本番リリースビルドでは表示されません）。",
                fontSize = 12.sp,
                color = KosodateColors.TextSecondary,
                lineHeight = 17.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))

            val options = listOf(
                Triple(
                    EventDataSourceMode.DEV_BRANCH,
                    "検証データ（data-dev）",
                    "開発ブランチで更新した実データ（Debug既定）",
                ),
                Triple(
                    EventDataSourceMode.PRODUCTION,
                    "本番データ（data）",
                    "通常運用の実データ",
                ),
                Triple(
                    EventDataSourceMode.SEED,
                    "テスト用シード",
                    "端末の今日・明日基準のテスト用データ",
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { (mode, title, subtitle) ->
                    val selected = uiState.dataSourceMode == mode
                    Surface(
                        color = if (selected) KosodateColors.PrimaryContainer else KosodateColors.Background,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDataSourceMode(mode) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectDataSourceMode(mode) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = KosodateColors.Primary,
                                    unselectedColor = KosodateColors.TextSecondary,
                                ),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KosodateColors.TextPrimary,
                                )
                                Text(
                                    text = subtitle,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = KosodateColors.TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onForceRefreshEvents,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = KosodateColors.Primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (uiState.isLoading) "取得中..." else "選択中のソースから今すぐ再取得",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KosodateColors.Primary,
                )
            }
        }
    }
}
