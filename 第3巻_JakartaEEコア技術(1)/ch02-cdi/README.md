# ch02-cdi（第8章 CDI）

DI、スコープ、ConversationScoped、インターセプタ、イベント、8.5.5 の悪い例を確認するサンプルです。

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

`target/v3-ch02-cdi.war` が作られます。WildFly を起動した状態で、本文の「ビルド＆デプロイ」の手順（基底ディレクトリーはこのプロジェクトに変更します）か、WAR を WildFly の `standalone/deployments` にコピーする方法でデプロイします。

デプロイ後、動作確認スクリプトを実行できます。

```
BASE_URL=http://localhost:8080/v3-ch02-cdi bash verify/verify-cdi.sh
```

スクリプトには bash と curl が必要です。Linux 環境で確認したもので、macOS・Windows の実機での実行は確認していません。

`pom.xml` の `jbossHome`（★WildFlyのパスを指定★）は、wildfly-maven-plugin のゴールを実行するときに、お使いの WildFly の場所に書き換えます。`mvn verify` だけなら書き換えは不要です。

## 確認できるもの
| 節 | アクセス先（`/v3-ch02-cdi` の後ろに続けます） |
|---|---|
| 8.1.1 DI | `/di`（`UserBean` はコンパイルのみで、画面はありません） |
| 8.2.1 スコープ | `/counter?scope=request`（`session`、`application` も指定できます） |
| 8.2.2 ConversationScoped | `/faces/conversation/input.xhtml`、`/conversation-error`（会話を開始せずに終了する異常系の確認用で、409 になります） |
| 8.3.1 インターセプタ | `/interceptor?quantity=3`（`0` を指定すると例外になります） |
| 8.3.2 デコレータ | `/decorator?quantity=10` |
| 8.3.3 イベント | `/event?item=book` |
| 8.5.5 悪い例 | `/scope-mix?name=Alice` の後、別のセッション（別のブラウザなど）で `/scope-mix` |

インターセプタとイベントの動きは、画面に返る本文で確認できます。

`conversation/input-original.xhtml` は、本文で「動作しない例」として紹介している画面です。

## テストについて
`mvn verify` のテストは CDI コンテナを起動しません。スコープの寿命やイベントの伝達などの実際の動きは、デプロイ後に `verify/verify-cdi.sh` で確認します。
