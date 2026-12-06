package com.example;

import jakarta.annotation.Resource;
import jakarta.ejb.Singleton;
import jakarta.ejb.Timeout;
import jakarta.ejb.Timer;
import jakarta.ejb.TimerConfig;
import jakarta.ejb.TimerService;
import java.util.logging.Logger;

// 9.4: 永続タイマと非永続タイマの違いを、サーバーの再起動で確かめる
@Singleton
public class RestartCheckTimer {
    private static final Logger LOGGER = Logger.getLogger(RestartCheckTimer.class.getName());

    @Resource
    TimerService timerService;

    // 1 分後に 1 回だけ実行するタイマを、永続・非永続の 2 つ登録する
    public void register() {
        timerService.createSingleActionTimer(60_000, new TimerConfig("persistent", true));
        timerService.createSingleActionTimer(60_000, new TimerConfig("nonpersistent", false));
        LOGGER.info("registered");
    }

    @Timeout
    void timeout(Timer timer) {
        LOGGER.info("timeout: " + timer.getInfo());
    }
}
