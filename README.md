# まえばしおでかけカレンダー（Maebashi Family Calendar）

前橋市内の子ども・親子向けおでかけイベント情報（前橋市公式HP、前橋市社会福祉協議会、まえばしigoo、前橋市児童館 等）を収集・整理し、子どもの年齢に合わせてカレンダー表示および前日通知を行うサービスです。

## ディレクトリ構成

```text
.
├── crawler/      # Python製 データ収集・対象年齢正規化・5タグ分類・名寄せパイプライン
├── docs/         # GitHub Pages 向け公開ページ（サポート・免責事項・プライバシーポリシー）
└── mobile-app/   # Compose Multiplatform (Android / iOS) ネイティブアプリ
```

## 主な機能

- **カレンダー表示＆詳細リンク**: 日付ごとのイベント一覧・概要表示と、主催者ページへの外部URL遷移
- **参加ステータス管理**: イベントごとに「行く・興味あり・行かない」をチェック可能
- **複数子ども対応（年齢フィルタ）**: 兄弟姉妹を登録（最大6文字ラベル・デフォルト「第一子」「第二子」…、生年月日ベースでイベント開催日時点の月齢を自動判定）
- **対象年齢不明確イベントの切り替え**: 対象年齢が不明確なイベントを表示するかどうかを設定可能
- **5つの単一単語タグ**: `動く` / `作る` / `聴く` / `見る` / `話す` による自動分類とフィルタリング
- **前日ローカル通知**: 「行く」「興味あり」にチェックしたイベントのみ開催前日に通知（未設定・行かないは非通知）

## ブランチ運用とデータ配信

ソースコードと自動更新されるイベント JSON を分離して管理しています。

- **`main`**: 本番ソースコード（GitHub Actions の定期実行・`main` 向け手動実行で `data` ブランチおよび本番用 Cloudflare R2 へ出力）
- **`develop`**: 開発用ソースコード（非 `main` ブランチ向け手動実行時は `data-dev` ブランチへ出力）
- **`data`**: 本番イベント JSON の履歴・正本データ専用ブランチ（`events.json` のみ。本番アプリは Cloudflare R2 カスタムドメイン `https://maebashi-family-calendar.tamurakei.com/events.json` から取得）
- **`data-dev`**: 開発・実機検証用データ専用ブランチ（Debug ビルドの開発者メニューから切替可能）

## 開発・テスト

### 1. クローラー＆名寄せパイプライン (`crawler/`)

Python 3 標準ライブラリのみで動作します。

```bash
# テスト実行
python3 -m unittest discover -s crawler/tests -v

# パイプライン動作確認
PYTHONPATH=crawler python3 -m src.pipeline
```

### 2. ネイティブアプリ (`mobile-app/`)

Compose Multiplatform（Kotlin Multiplatform）プロジェクトです。

- **Android**: Android Studio で `mobile-app/` を開いて実行、または `./mobile-app/gradlew -p mobile-app :composeApp:assembleDebug`
- **iOS**: Xcode で `mobile-app/iosApp/iosApp.xcodeproj` を開いて実行
- **iOS OSS ライセンス一覧の同期・検証**:
  - 依存ライブラリを追加・更新した場合は以下を実行して `Settings.bundle/Acknowledgements.plist` を再生成します（PR CI の `:composeApp:checkIosAcknowledgements` で差分を自動検知します）。
  ```bash
  ./mobile-app/gradlew -p mobile-app :composeApp:syncIosAcknowledgements
  ```

> [!NOTE]
> ローカル環境固有の設定（`local.properties`、`.env`、署名鍵、Firebase設定ファイル等）は `.gitignore` で除外されています。
