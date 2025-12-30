package com.example.switchappbyai;

import android.app.Service;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.IBinder;
import android.os.Vibrator;

import androidx.annotation.Nullable;

public class PanicFlipService extends Service implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor gravitySensor;

    private long faceDownStart = 0;
    private boolean triggered = false;

    private boolean enabled;
    private int sensitivity;
    private int downTime;
    private int panicAction;

    @Override
    public void onCreate() {
        super.onCreate();

        loadPrefs();
        if (!enabled) {
            stopSelf();
            return;
        }

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager == null) {
            stopSelf();
            return;
        }

        gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (gravitySensor != null) {
            sensorManager.registerListener(this, gravitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Sensor accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel != null) {
                sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }
    }

    private void loadPrefs() {
        SharedPreferences prefs = getSharedPreferences("panic_prefs", MODE_PRIVATE);
        enabled = prefs.getBoolean("panic_enabled", true);
        sensitivity = prefs.getInt("movement_sensitivity", 2);
        downTime = prefs.getInt("face_down_time", 800);
        panicAction = prefs.getInt("panic_action", 1);
    }

    @Override
    public void onDestroy() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!enabled || triggered) return;

        float z = event.values[2];
        float threshold = -6.5f - (sensitivity * 0.2f);

        if (z < threshold) {
            if (faceDownStart == 0) {
                faceDownStart = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - faceDownStart >= downTime) {
                triggerPanic();
            }
        } else {
            faceDownStart = 0;
        }
    }

    private void triggerPanic() {
        triggered = true;

        try {
            Vibrator vb = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vb != null) vb.vibrate(80);
        } catch (Exception ignored) {}

        loadPrefs();

        if (panicAction == 2) {
            DevicePolicyManager dpm =
                    (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName admin = new ComponentName(this, LockAdminReceiver.class);
            if (dpm != null && dpm.isAdminActive(admin)) {
                dpm.lockNow();
                stopSelf();
                return;
            }
        }

        if (panicAction == 1) {
            Intent i = new Intent(this, ProfileActivity.class);
            i.putExtra("mode", "normal");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        }

        stopSelf();
    }
}
