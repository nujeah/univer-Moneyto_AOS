package com.univer.catchit.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class Clock {
    private static Timer timer;

    public static String getCurrentTime() {
        Calendar currentTime = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("hh:mm", Locale.getDefault());
        return dateFormat.format(currentTime.getTime());
    }

    public static void startClockUpdate(final ClockUpdateListener listener) {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                listener.onTimeUpdate(getCurrentTime());
            }
        }, 0, 1000); // 1초마다 업데이트
    }

    public static void stopClockUpdate() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    public interface ClockUpdateListener {
        void onTimeUpdate(String currentTime);
    }
}