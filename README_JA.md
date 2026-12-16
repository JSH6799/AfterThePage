# After the Page

[한국어 README](README.md)

**After the Page** は、本の読書記録を管理し、読書の過程や感想を共有できる読書記録 Web アプリケーションです。

書籍検索から個人ライブラリの管理、読書記録の作成、読書カレンダー、読書目標の設定まで、読書に関する機能を一つのサービスで利用できます。

---

## 1. プロジェクト概要

| 項目 | 内容 |
|---|---|
| プロジェクト名 | After the Page |
| 開発期間 | 2026.12.01 ～ 2026.12.14 |
| 開発人数 | 1名 |
| 開発形態 | 個人開発 |
| サービス形態 | 読書記録 Web アプリケーション |

## 2. 主な機能

### 会員機能
- 会員登録およびログイン
- プロフィール管理
- プロフィール画像の変更
- 会員退会

### 書籍機能
- 書籍一覧および検索
- 書籍詳細情報の確認
- 著者・タグによる検索
- 書籍の登録申請
- 書籍申請履歴の確認

### 個人ライブラリ
- 書籍を個人ライブラリに追加
- 読書状態の管理
- 未読・読書中・読了・中断の状態管理

### 読書記録
- 読書セッションの作成・管理
- 読書メモの作成・編集・削除
- 印象に残った文章の登録
- 読書記録への画像添付
- 読書記録の公開設定
- 公開読書記録の閲覧
- 絵文字リアクション機能

### 読書カレンダー
- 月別カレンダー表示
- 読書期間の表示
- 読書開始日・終了日の表示
- 読書記録がある日の表示
- 日付ごとの読書活動の確認

### 読書目標
- 読書目標の設定
- 目標達成状況の確認
- 目標達成率の表示

### タグ提案
- 新しいタグの提案
- タグ提案履歴の確認
- 管理者による承認・却下

### お問い合わせ・お知らせ
- お問い合わせの登録
- お問い合わせ履歴の確認
- 管理者からの回答確認
- お知らせ一覧および詳細表示

### 管理者機能
- 管理者ダッシュボード
- 会員管理
- 会員詳細情報の確認
- 書籍管理
- 書籍申請管理
- タグ管理
- タグ提案管理
- お問い合わせ管理
- お知らせ管理

## 3. 技術スタック

### Backend
- Java 21
- Spring Boot 4.0.10
- Spring Security
- MyBatis
- Gradle

### Frontend
- HTML5
- CSS3
- JavaScript
- Thymeleaf
- Bootstrap 5.3.8
- Bootstrap Icons

### Database
- MySQL

### その他
- Lombok
- Jakarta Validation
- Git / GitHub
- IntelliJ IDEA

## 4. 開発環境

| 項目 | 内容 |
|---|---|
| IDE | IntelliJ IDEA |
| JDK | Java 21 |
| Framework | Spring Boot 4.0.10 |
| Build Tool | Gradle |
| Database | MySQL |
| Port | 8084 |

## 5. プロジェクト構成

```text
AfterThePage/
├── src/
│   ├── main/
│   │   ├── java/com/afterthepage/
│   │   │   ├── config/       # 設定
│   │   │   ├── controller/   # コントローラー
│   │   │   ├── dto/          # DTO
│   │   │   ├── mapper/       # MyBatis Mapper
│   │   │   ├── security/     # 認証・認可
│   │   │   └── service/      # サービス
│   │   └── resources/
│   │       ├── mapper/       # MyBatis XML
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── images/
│   │       │   └── js/
│   │       ├── templates/    # Thymeleaf
│   │       ├── messages.properties
│   │       ├── messages_ko.properties
│   │       └── messages_ja.properties
│   └── test/
├── build.gradle
├── settings.gradle
├── README.md
└── README_JA.md
```

## 6. データベース設計

- データベース名：`afterThePage`
- テーブル数：25
- MySQL を使用
- MyBatis XML Mapper による SQL 管理

ERD およびテーブル設計書は韓国語・日本語の両方で作成しています。

## 7. 主な実装内容

- Spring Security による認証・認可
- MyBatis XML Mapper を利用したデータベースアクセス
- Thymeleaf によるサーバーサイドレンダリング
- Cookie を利用した韓国語・日本語の切り替え
- ファイルアップロード機能
- 会員権限に応じたアクセス制御
- 読書記録の公開・非公開管理
- 絵文字リアクションの登録・取り消し
- 管理者向け管理画面
- 読書カレンダーと読書目標の管理

## 8. 実行方法

### 1) リポジトリのクローン

```bash
git clone https://github.com/JSH6799/AfterThePage.git
```

### 2) データベースの準備

MySQL に `afterThePage` データベースを作成し、必要なテーブルを準備します。

### 3) アプリケーション設定

`src/main/resources/application-example.properties` を参考に、ローカル環境用の `application.properties` を設定してください。

データベース接続情報などの環境依存設定は、各自の環境に合わせて変更してください。

### 4) アプリケーションの起動

Windows の場合：

```bash
gradlew.bat bootRun
```

### 5) ブラウザでアクセス

```text
http://localhost:8084
```

## 9. 今後の改善予定

- AWS を利用したデプロイ
- テストコードの拡充
- UI/UX の継続的な改善
- レスポンシブ対応の改善

## 10. ドキュメント

- [한국어 README](README.md)
- [日本語版 README](README_JA.md)

---

**After the Page**  
*読書のあとにも、自分だけの記録は続いていく。*