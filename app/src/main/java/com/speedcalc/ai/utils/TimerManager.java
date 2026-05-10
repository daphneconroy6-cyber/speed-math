package com.speedcalc.ai.utils;

import android.os.Handler;
import android.os.Looper;

/**
 * Lightweight tick-once-per-second timer for the practice screen.
 * Does not rely on CountDownTimer so it can count up indefinitely.
 */
public class TimerManager {

    public interface TickListener {
        void onTick(long elapsedMillis);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long startMillis;
    private long elapsedBeforePause;
    private boolean running;
    private TickListener listener;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (!running) return;
            if (listener != null) listener.onTick(getElapsed());
            handler.postDelayed(this, 1000L);
        }
    };

    public void setListener(TickListener listener) { this.listener = listener; }

    public void start() {
        if (running) return;
        startMillis = System.currentTimeMillis();
        running = true;
        handler.post(ticker);
    }

    public void pause() {
        if (!running) return;
        elapsedBeforePause += System.currentTimeMillis() - startMillis;
        running = false;
        handler.removeCallbacks(ticker);
    }

    public void stop() {
        pause();
        elapsedBeforePause = 0L;
    }

    public long getElapsed() {
        if (running) return elapsedBeforePause + (System.currentTimeMillis() - startMillis);
        return elapsedBeforePause;
    }

    public static String formatElapsed(long millis) {
        long totalSec = millis / 1000L;
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format("%02d:%02d", min, sec);
    }
}
