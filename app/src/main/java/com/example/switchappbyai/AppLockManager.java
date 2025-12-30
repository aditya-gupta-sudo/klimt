package com.example.switchappbyai;

import android.app.Application;
import android.media.MediaPlayer;

import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;

public class AppLockManager extends Application {

    private static boolean isLocked = true;

    @Override
    public void onCreate() {
        super.onCreate();
        MediaPlayer unlockSound;

        // Auto-lock any time the app goes to background
        ProcessLifecycleOwner.get().getLifecycle().addObserver(
                (LifecycleEventObserver) (source, event) -> {
                    if (event == Lifecycle.Event.ON_STOP) {
                        isLocked = true;
                    }
                }
        );
    }

    public static void unlock() {
        isLocked = false;
    }

    public static void lock() {
        isLocked = true;
    }

    public static boolean shouldLock() {
        return isLocked;
    }
}
