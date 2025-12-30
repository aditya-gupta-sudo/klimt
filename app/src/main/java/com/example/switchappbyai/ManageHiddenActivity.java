package com.example.switchappbyai;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ManageHiddenActivity extends BaseActivity {

    Spinner modeSpinner;
    ListView listView;
    TextView emptyText;
    Button refreshBtn;

    String mode = "normal";
    List<String> hiddenIds = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_manage_hidden);

        modeSpinner = findViewById(R.id.modeSpinner);
        listView = findViewById(R.id.hiddenList);
        emptyText = findViewById(R.id.emptyText);
        refreshBtn = findViewById(R.id.refreshBtn);

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                        new String[]{"normal", "stealth"});
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(spinnerAdapter);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listView.setAdapter(adapter);

        modeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                mode = (String) parent.getItemAtPosition(position);
                loadHidden();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            promptUnhide(position, view);
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Vibrator vb = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vb != null) {
                try { vb.vibrate(50); } catch (Exception ignored) {}
            }
            promptUnhide(position, view);
            return true;
        });

        refreshBtn.setOnClickListener(v -> loadHidden());

        loadHidden();
    }

    private void loadHidden() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        Set<String> hidden = prefs.getStringSet("hidden_" + mode, new HashSet<>());
        if (hidden == null) hidden = new HashSet<>();

        hiddenIds.clear();
        hiddenIds.addAll(hidden);

        adapter.clear();
        adapter.addAll(hiddenIds);
        adapter.notifyDataSetChanged();

        emptyText.setVisibility(hiddenIds.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void promptUnhide(int position, View v) {
        String id = hiddenIds.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Unhide")
                .setMessage("Unhide this app for " + mode + " profile?")
                .setPositiveButton("Unhide", (dialog, which) -> performUnhide(position, v))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performUnhide(int position, View v) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        Set<String> hidden = new HashSet<>(prefs.getStringSet("hidden_" + mode, new HashSet<>()));

        String id = hiddenIds.get(position);
        hidden.remove(id);

        prefs.edit().putStringSet("hidden_" + mode, hidden).apply();

        AlphaAnimation anim = new AlphaAnimation(1f, 0f);
        anim.setDuration(200);

        v.startAnimation(anim);
        v.postDelayed(() -> {
            hiddenIds.remove(position);
            adapter.clear();
            adapter.addAll(hiddenIds);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "App Unhidden", Toast.LENGTH_SHORT).show();
        }, 200);
    }
}
