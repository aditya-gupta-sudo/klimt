package com.example.switchappbyai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    ImageView blurBg;
    TextView passwordDisplay;
    TextView loginTime, loginDate;
    View keypadContainer;

    String passwordRaw = "";
    String normalPass, stealthPass;

    private final Handler timeHandler = new Handler();
    private final Handler transitionHandler = new Handler();

    private final Runnable timeRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            timeHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        goFullscreen();

        blurBg = findViewById(R.id.blurBg);
        passwordDisplay = findViewById(R.id.passwordDisplay);
        keypadContainer = findViewById(R.id.keypadContainer);
        loginTime = findViewById(R.id.loginTime);
        loginDate = findViewById(R.id.loginDate);

        // Static blurred image
        blurBg.setImageResource(R.drawable.blur_transition);
        blurBg.setVisibility(View.GONE);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        normalPass = prefs.getString("normal_password", "1234");
        stealthPass = prefs.getString("stealth_password", "5555");

        setupKeypad();
        timeHandler.post(timeRunnable);
    }

    private void updateClock() {
        SimpleDateFormat tf = new SimpleDateFormat("h:mm", Locale.getDefault());
        SimpleDateFormat df = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());

        loginTime.setText(tf.format(new Date()));
        loginDate.setText(df.format(new Date()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timeHandler.removeCallbacks(timeRunnable);
        transitionHandler.removeCallbacksAndMessages(null);
    }

    private void goFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) goFullscreen();
    }

    private void setupKeypad() {

        int[] nums = {
                R.id.key0, R.id.key1, R.id.key2, R.id.key3, R.id.key4,
                R.id.key5, R.id.key6, R.id.key7, R.id.key8, R.id.key9
        };

        View.OnClickListener numberListener = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            passwordRaw += ((TextView) v).getText().toString();
            updateDots();
        };

        for (int id : nums) {
            findViewById(id).setOnClickListener(numberListener);
        }

        findViewById(R.id.keyBack).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (passwordRaw.length() > 0) {
                passwordRaw = passwordRaw.substring(0, passwordRaw.length() - 1);
                updateDots();
            }
        });

        findViewById(R.id.keyEnter).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);

            if (passwordRaw.equals(normalPass)) {
                AppLockManager.unlock();
                startNormalTransition();
            }
            else if (passwordRaw.equals(stealthPass)) {
                AppLockManager.unlock();
                startStealthTransition();
            }
            else {
                Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
                passwordRaw = "";
                updateDots();
            }
        });
    }

    private void updateDots() {
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < passwordRaw.length(); i++) {
            dots.append("• ");
        }
        passwordDisplay.setText(dots.toString());
    }

    // ----------------------------------------------------
    // NORMAL PASSWORD → NORMAL PROFILE PAGE
    // ----------------------------------------------------
    private void startNormalTransition() {

        showBlurOnce();

        transitionHandler.postDelayed(() -> {
            Intent i = new Intent(LoginActivity.this, ProfileActivity.class);
            i.putExtra("mode", "normal");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        }, 20);
    }

    // ----------------------------------------------------
    // STEALTH PASSWORD → STEALTH PROFILE PAGE
    // ----------------------------------------------------
    private void startStealthTransition() {

        showBlurOnce();

        transitionHandler.postDelayed(() -> {
            Intent i = new Intent(LoginActivity.this, ProfileActivity.class);
            i.putExtra("mode", "stealth");
            startActivity(i);
            finish();
        }, 20);
    }

    private void showBlurOnce() {
        blurBg.setAlpha(0f);
        blurBg.setVisibility(View.VISIBLE);
        blurBg.animate().alpha(1f).setDuration(60).start();
    }
}
