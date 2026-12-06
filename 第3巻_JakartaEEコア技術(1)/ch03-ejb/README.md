# ch03-ejb（第9章 EJB）

Stateless / Stateful / Singleton、トランザクション属性、タイマサービスを確認するサンプルです。データベースは使いません。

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

`target/v3-ch03-ejb.war` が作られます。WildFly を起動した状態で、本文の「ビルド＆デプロイ」の手順（基底ディレクトリーはこのプロジェクトに変更します）か、WAR を WildFly の `standalone/deployments` にコピーする方法でデプロイします。

デプロイ後、動作確認スクリプトを実行できます（タイマの確認のため約 15 秒かかります）。

```
BASE_URL=http://localhost:8080/v3-ch03-ejb bash verify/verify-ejb.sh
```

スクリプトには bash と curl が必要です。Linux 環境で確認したもので、macOS・Windows の実機での実行は確認していません。

`pom.xml` の `jbossHome`（★WildFlyのパスを指定★）は、wildfly-maven-plugin のゴールを実行するときに、お使いの WildFly の場所に書き換えます。`mvn verify` だけなら書き換えは不要です。

## 確認できるもの
| 節 | アクセス先（`/v3-ch03-ejb` の後ろに続けます） |
|---|---|
| 9.2.1 Stateless | `/payment` |
| 9.2.2 Stateful | `/cart?add=pen` |
| 9.2.3 Singleton | `/singleton`、`/singleton?inc=1` |
| 9.3 トランザクション属性 | `/tx?case=in-tx`、`/tx?case=no-tx` |
| 9.4 タイマ | `/timer` |

`ShortTimer` は、タイマの動きを短い時間で確認するためのクラスで、本文には掲載していません。

`standalone.xml` で起動した WildFly 39.0.0.Final を想定しています。永続タイマと非永続タイマの違いは、`/timer?register=1` でタイマを登録して WildFly を停止し、1 分以上たってから起動して `server.log` を見ると確認できます。

## テストについて
`mvn verify` のテストは EJB コンテナを起動しません。トランザクションやタイマの実際の動きは、デプロイ後に `verify/verify-ejb.sh` で確認します。
