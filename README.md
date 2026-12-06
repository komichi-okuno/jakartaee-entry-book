# Jakarta EE 実践入門：配布サンプルコード

## 概要説明

このリポジトリは、書籍「エンタープライズ領域における Jakarta EE 実践入門」シリーズ（全 5 巻）で使用したサンプルコードをまとめたものです。

巻ごとにフォルダを分けています。各巻のサンプルは、その巻の刊行にあわせて追加します。

This repository contains the sample code for the book series "Jakarta EE in Practice for Enterprise Development" (Japanese, 5 volumes). Samples are organized in one folder per volume.

## フォルダ構成

| フォルダ | 巻 | 内容 |
|---|---|---|
| 第3巻 | Jakarta EE コア技術 (1) | 第7章 JSF、第8章 CDI、第9章 EJB のサンプル |
| 第4巻 | Jakarta EE コア技術 (2) | 刊行にあわせて追加します |
| 第5巻 | エンタープライズ開発の実践観点 | 刊行にあわせて追加します |

各巻のフォルダの中には、章ごとの Maven プロジェクトが入っています。

## 第3巻のサンプルの概要

### ch01-hello-faces（第7章）

Jakarta Faces（JSF）の最小構成で、画面と Java（CDI Bean）を連携させて動かすサンプルです。7.2〜7.6 に対応しています。

A minimal Jakarta Faces application that connects a page to a CDI bean.

### ch01-faces-template（第7章）

Facelets のテンプレートで画面の共通部分をまとめ、入力値の検証を行うサンプルです。7.7〜7.8 に対応しています。

Facelets templates for shared page layouts, and input validation.

### ch02-cdi（第8章）

CDI の依存性注入、スコープ（Request / Session / Application / Conversation）、インターセプタ、デコレータ、イベントを確認するサンプルです。

Dependency injection, scopes, interceptors, decorators and events in CDI.

### ch03-ejb（第9章）

Stateless / Stateful / Singleton の Session Bean、トランザクション属性、タイマサービスを確認するサンプルです。データベースは使いません。

Session beans, transaction attributes and the timer service in EJB.

## 実行環境

サンプルは、次の環境で動作を確認しています。

| 項目 | バージョン |
|---|---|
| Java | 21（Eclipse Temurin 21） |
| Jakarta EE | 10 |
| アプリケーションサーバー | WildFly 39.0.0.Final |
| ビルドツール | Maven |
| 開発環境 | Eclipse 2025-12 |

Eclipse / WildFly の環境で実行していますが、適宜お好きな環境にアレンジください。

These samples were developed and tested with Eclipse and WildFly. They can be adapted to other Jakarta EE environments.

## ビルドと実行

各プロジェクトのフォルダで、次を実行するとビルドとテストが行われます。

```
mvn -B -ntp verify
```

`target/` の下に WAR ファイルが作られます。WildFly にデプロイして動作を確認してください。

詳しい手順は、各プロジェクトの `README.md` と、書籍の本文を参照してください。

各プロジェクトの `verify/` には、デプロイ後の動作を確認するシェルスクリプトが入っています。

## 補足

- 書籍の訂正や補足があった場合は、このリポジトリで更新します。
- 動作に関するご質問や誤りのご指摘は、Issues でお知らせください。
