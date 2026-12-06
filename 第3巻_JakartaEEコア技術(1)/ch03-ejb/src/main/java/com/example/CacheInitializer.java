package com.example;

import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

@Singleton
@Startup
public class CacheInitializer {
    // アプリ起動時に 1 度だけ実行したい初期化処理など
}
