package com.example;

import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;

@Singleton
public class BatchJob {
    @Schedule(hour = "2", minute = "0", persistent = true)
    public void executeBatch() {
        // 日次バッチの起動など
    }
}
