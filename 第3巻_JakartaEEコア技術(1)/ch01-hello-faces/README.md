# ch01-hello-faces（第7章 7.2〜7.6）

入力欄とボタンだけの最小の Jakarta Faces アプリケーションです。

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

`target/v3-ch01-hello-faces.war` が作られます。WildFly を起動した状態で、本文の「ビルド＆デプロイ」の手順（基底ディレクトリーはこのプロジェクトに変更します）か、WAR を WildFly の `standalone/deployments` にコピーする方法でデプロイします。

デプロイ後、動作確認スクリプトを実行できます。

```
BASE_URL=http://localhost:8080/v3-ch01-hello-faces bash verify/verify-hello-faces.sh
```

スクリプトには bash と curl が必要です。Linux 環境で確認したもので、macOS・Windows の実機での実行は確認していません。

`pom.xml` の `jbossHome`（★WildFlyのパスを指定★）は、wildfly-maven-plugin のゴールを実行するときに、お使いの WildFly の場所に書き換えます。`mvn verify` だけなら書き換えは不要です。

## 画面
- `/v3-ch01-hello-faces/` : 7.5.4 の最終形
- `/v3-ch01-hello-faces/faces/steps/step1-index.xhtml` : 7.5.2 の時点の内容
