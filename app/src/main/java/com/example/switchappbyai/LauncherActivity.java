package com.example.switchappbyai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

public class LauncherActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences("app_state", MODE_PRIVATE);

        // Default to normal if nothing saved
        String lastMode = prefs.getString("last_mode", "normal");

        // If locked → go to gateway
        if (AppLockManager.shouldLock()) {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }

        // Otherwise → restore last active profile
        Intent i = new Intent(this, ProfileActivity.class);
        i.putExtra("mode", lastMode);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
