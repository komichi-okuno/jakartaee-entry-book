# ch01-faces-template（第7章 7.7〜7.8）

テンプレート、バリデーション、Converter のサンプルです。

## 前提
- Java 21（Eclipse Temurin 21）
- Jakarta EE 10
- WildFly 39.0.0.Final
- Maven

## 実行方法
このフォルダで次を実行すると、ビルドとテストが行われます。

```
mvn -B -ntp verify
```

`target/v3-ch01-faces-template.war` が作られます。WildFly を起動した状態で、本文の「ビルド＆デプロイ」の手順（基底ディレクトリーはこのプロジェクトに変更します）か、WAR を WildFly の `standalone/deployments` にコピーする方法でデプロイします。

デプロイ後、動作確認スクリプトを実行できます。

```
BASE_URL=http://localhost:8080/v3-ch01-faces-template bash verify/verify-faces-template.sh
```

スクリプトには bash と curl が必要です。Linux 環境で確認したもので、macOS・Windows の実機での実行は確認していません。

`pom.xml` の `jbossHome`（★WildFlyのパスを指定★）は、wildfly-maven-plugin のゴールを実行するときに、お使いの WildFly の場所に書き換えます。`mvn verify` だけなら書き換えは不要です。

## 画面
- `/v3-ch01-faces-template/faces/user.xhtml`

## 主なファイル
- `templates/{base,header,footer}.xhtml` と `user.xhtml`
- `UserBean`（`@NotNull`、`@Size(max = 20)`）、`DateConverter`（`yyyy-MM-dd` 形式）
- `web.xml` の設定により、空欄は null として扱われます
