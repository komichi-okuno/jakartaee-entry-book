package com.example;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

/** 9.2.3 の動作確認用。初期化が 1 回だけであること、@Lock による並行制御を確かめる。 */
@Singleton
@Startup
public class SharedCounter {
    private int initCount;
    private int count; // あえて同期化していない。@Lock(WRITE) だけで守られる

    @PostConstruct
    void init() {
        initCount++;
    }

    @Lock(LockType.READ)
    public int getInitCount() {
        return initCount;
    }

    @Lock(LockType.READ)
    public int getCount() {
        return count;
    }

    @Lock(LockType.WRITE)
    public int increment() {
        int v = count;
        Thread.yield();
        count = v + 1;
        return count;
    }
}
