# WebShop

Spring Bootを使って制作しているWebショッピングサイトです。

学校のJavaの授業で学んだ内容をもとに、商品一覧や商品詳細、カート、注文などのECサイトに必要な機能を実装しています。

現在も制作途中で、機能やデザインは少しずつ追加・修正しています。

## 使用技術

* Java 21
* Spring Boot
* Thymeleaf
* HTML
* CSS
* MySQL
* Gradle
* Git / GitHub
* Eclipse

## 実装している機能

現在は主に以下の機能を実装しています。

* 商品一覧の表示
* 商品詳細の表示
* 商品をカートに追加
* カート内容の表示
* 商品の注文
* 注文履歴の表示

画面ごとにデザインが大きく変わらないように、色やボタンなどもできるだけ統一しています。

ドーナツショップをイメージしているため、クリーム色、ピンク、茶色を中心にデザインしています。

## 今後追加したい機能

現在まだ制作途中なので、今後以下のような機能を追加していく予定です。

* [ ] 商品検索
* [ ] 商品カテゴリ
* [ ] カートの商品数量変更
* [ ] カートの商品削除
* [ ] 合計金額の計算
* [ ] 注文確認画面
* [ ] ログイン機能
* [ ] ユーザー登録
* [ ] お気に入り機能
* [ ] 商品レビュー
* [ ] 管理者用の商品管理
* [ ] スマートフォン表示への対応
* [ ] デザインの改善

開発を進めながら、必要だと思った機能は追加していく予定です。

## 実行方法

リポジトリをクローンします。

```bash
git clone https://github.com/ユーザー名/リポジトリ名.git
```

フォルダに移動します。

```bash
cd リポジトリ名
```

MySQLを起動し、使用するデータベースを作成します。

```sql
CREATE DATABASE webshop_db;
```

`src/main/resources/application.properties` のデータベース設定を自分の環境に合わせて変更します。

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/webshop_db
spring.datasource.username=ユーザー名
spring.datasource.password=パスワード
```

その後、Spring Bootを起動します。

Macの場合

```bash
./gradlew bootRun
```

Windowsの場合

```bash
gradlew.bat bootRun
```

EclipseからSpring Boot Applicationとして実行することもできます。

起動後、ブラウザから以下にアクセスします。

```text
http://localhost:8080/
```

## ディレクトリ構成

```text
webshop
├── src
│   ├── main
│   │   ├── java
│   │   └── resources
│   │       ├── static
│   │       ├── templates
│   │       └── application.properties
│   └── test
├── build.gradle
├── settings.gradle
└── README.md
```

## 制作目的

Spring Bootを使ったWebアプリケーションの作り方を学ぶために制作しています。

特に、Controllerから画面を表示する流れや、Thymeleafの使い方、MySQLとの連携、カートや注文などの処理について理解することを目的にしています。

また、機能だけではなく、実際に使うときに見やすい画面になるようにCSSも少しずつ修正しています。

## 開発状況

現在も開発中です。

今後も機能追加やデザイン修正、コードの整理などを行っていく予定です。
