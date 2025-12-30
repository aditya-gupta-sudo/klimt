package com.example.switchappbyai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    EditText normalPassInput, stealthPassInput;
    Button saveBtn;
    Button panicSettingsBtn;
    String mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mode = getIntent().getStringExtra("mode");

        if ("normal".equals(mode)) {
            setContentView(R.layout.activity_settings_normal);
            stealthPassInput = null;
        } else {
            setContentView(R.layout.activity_settings_stealth);
            stealthPassInput = findViewById(R.id.stealthPassInput);
        }

        normalPassInput = findViewById(R.id.normalPassInput);
        saveBtn = findViewById(R.id.saveBtn);

        // PANIC SETTINGS BUTTON (added)
        panicSettingsBtn = findViewById(R.id.panicSettingsBtn);
        if (panicSettingsBtn != null) {
            panicSettingsBtn.setOnClickListener(v -> {
                Intent i = new Intent(this, SettingsPanicActivity.class);
                startActivity(i);
            });
        }

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        saveBtn.setOnClickListener(v -> {

            SharedPreferences.Editor editor = prefs.edit();

            String n1 = normalPassInput.getText().toString().trim();
            if (n1.isEmpty()) {
                Toast.makeText(this, "Normal password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            editor.putString("normal_password", n1);

            if (!"normal".equals(mode)) {
                String st = stealthPassInput.getText().toString().trim();
                if (st.isEmpty()) {
                    Toast.makeText(this, "Stealth password cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                editor.putString("stealth_password", st);
            }

            editor.apply();
            Toast.makeText(this, "Passwords updated", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
