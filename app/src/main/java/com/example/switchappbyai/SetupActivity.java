package com.example.switchappbyai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class SetupActivity extends BaseActivity {

    EditText normalPass, stealthPass;
    Button saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);



        normalPass = findViewById(R.id.normalPass);
        stealthPass = findViewById(R.id.stealthPass);
        saveBtn = findViewById(R.id.saveBtn);

        saveBtn.setOnClickListener(v -> {
            String n = normalPass.getText().toString().trim();
            String s = stealthPass.getText().toString().trim();

            if (n.isEmpty() || s.isEmpty()) {
                Toast.makeText(this, "Enter both passwords", Toast.LENGTH_SHORT).show();
                return;
            }

            if (n.equals(s)) {
                Toast.makeText(this, "Passwords must be different", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

            prefs.edit()
                    .putString("normal_password", n)
                    .putString("stealth_password", s)
                    .putBoolean("isSetupDone", true)
                    .apply();


            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
