package com.example.switchappbyai;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Panic settings: enable/disable, choose action, sensitivity and face-down duration,
 * and provide Device Admin activation for screen-off action.
 */
public class SettingsPanicActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_ENABLE_ADMIN = 1571;

    Switch toggle;
    SeekBar sensitivitySeek, durationSeek;
    RadioGroup actionRadio;
    RadioButton actionPersonal, actionScreenOff, actionNone;
    Button activateAdminBtn, saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_panic);

        SharedPreferences prefs = getSharedPreferences("panic_prefs", MODE_PRIVATE);

        toggle = findViewById(R.id.togglePanicFlip);
        sensitivitySeek = findViewById(R.id.sensitivitySeek);
        durationSeek = findViewById(R.id.durationSeek);

        actionRadio = findViewById(R.id.actionRadioGroup);
        actionPersonal = findViewById(R.id.action_personal);
        actionScreenOff = findViewById(R.id.action_screenoff);
        actionNone = findViewById(R.id.action_none);

        activateAdminBtn = findViewById(R.id.activateDeviceAdminBtn);
        saveBtn = findViewById(R.id.saveBtn);

        // Load prefs
        toggle.setChecked(prefs.getBoolean("panic_enabled", true));
        sensitivitySeek.setProgress(prefs.getInt("movement_sensitivity", 2));
        durationSeek.setProgress(prefs.getInt("face_down_time", 800));

        int action = prefs.getInt("panic_action", 1); // 1=personal,2=screenoff,0=none
        if (action == 1) actionPersonal.setChecked(true);
        else if (action == 2) actionScreenOff.setChecked(true);
        else actionNone.setChecked(true);

        // Activate Device Admin button (opens activation screen)
        activateAdminBtn.setOnClickListener(v -> {
            ComponentName admin = new ComponentName(this, LockAdminReceiver.class);
            DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);

            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
            intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Allow app to lock the device for Panic Flip feature.");
            startActivityForResult(intent, REQUEST_CODE_ENABLE_ADMIN);
        });

        saveBtn.setOnClickListener(v -> {
            // Determine selected action
            int selAction = 0;
            int checked = actionRadio.getCheckedRadioButtonId();
            if (checked == R.id.action_personal) selAction = 1;
            else if (checked == R.id.action_screenoff) selAction = 2;
            else selAction = 0;

            // Save
            prefs.edit()
                    .putBoolean("panic_enabled", toggle.isChecked())
                    .putInt("movement_sensitivity", sensitivitySeek.getProgress())
                    .putInt("face_down_time", durationSeek.getProgress())
                    .putInt("panic_action", selAction)
                    .apply();

            // Feedback
            Toast.makeText(this, "Panic settings saved", Toast.LENGTH_SHORT).show();

            // Return — ProfileActivity.onResume() will reapply settings immediately
            finish();
        });
    }
}
