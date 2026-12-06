package com.example;

import jakarta.annotation.Resource;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.Timer;
import jakarta.ejb.TimerService;
import java.util.ArrayList;
import java.util.List;

/**
 * 9.4 の動作確認用（原稿には載せない）。5 秒間隔で実行して回数を数える。
 * persistent=false と persistent=true の両方を用意し、standalone.xml での動作を比べる。
 */
@Singleton
@Startup
public class ShortTimer {
    @Resource
    TimerService timerService;

    private int memoryCount;
    private int persistentCount;

    @Schedule(second = "*/5", minute = "*", hour = "*", persistent = false)
    public void tickMemory() {
        memoryCount++;
    }

    @Schedule(second = "*/5", minute = "*", hour = "*", persistent = true)
    public void tickPersistent() {
        persistentCount++;
    }

    @Lock(LockType.READ)
    public int getMemoryCount() {
        return memoryCount;
    }

    @Lock(LockType.READ)
    public int getPersistentCount() {
        return persistentCount;
    }

    /** モジュール内の全タイマ（BatchJob の @Schedule を含む）を "hour:minute persistent=..." で返す。 */
    @Lock(LockType.READ)
    public List<String> describeTimers() {
        List<String> out = new ArrayList<>();
        for (Timer t : timerService.getAllTimers()) {
            if (t.isCalendarTimer()) {
                out.add(t.getSchedule().getHour() + ":" + t.getSchedule().getMinute()
                    + " second=" + t.getSchedule().getSecond() + " persistent=" + t.isPersistent());
            }
        }
        return out;
    }
}
