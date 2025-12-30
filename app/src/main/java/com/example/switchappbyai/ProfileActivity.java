package com.example.switchappbyai;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends BaseActivity {

    String mode;

    TextView modeName;
    TextView timeText;
    TextView batteryText;
    FrameLayout rootFrame;

    ImageView stealthMenuBtn;

    // 🔹 Stealth confirm sidebar
    FrameLayout confirmSidebar;
    Button confirmSwitchBtn, cancelSwitchBtn;

    // 🔹 Normal mode pager
    ViewPager2 normalPager;
    NormalPagerAdapter pagerAdapter;
    List<List<AppItem>> normalPages = new ArrayList<>();

    private final Handler timeHandler = new Handler();

    private void applyWindowMode() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;

        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller == null) return;

        if ("normal".equals(mode)) {
            // ================= NORMAL MODE =================
            // Fully exit immersive mode (like WhatsApp / Gallery)

            getWindow().setDecorFitsSystemWindows(true);

            controller.show(WindowInsets.Type.navigationBars());
            controller.show(WindowInsets.Type.statusBars());

            // 🔴 THIS IS CRITICAL
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_DEFAULT
            );

        } else {
            // ================= STEALTH / LOGIN MODE =================
            // True immersive fullscreen

            getWindow().setDecorFitsSystemWindows(false);

            controller.hide(WindowInsets.Type.systemBars());
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }
    }


    @Override
    protected void onResume() {
        super.onResume();

        applyWindowMode(); // ✅ ADD THIS LINE (CRITICAL)

        // Panic Flip lifecycle — UNCHANGED
        Intent svc = new Intent(this, PanicFlipService.class);
        if ("stealth".equals(mode)) {
            startService(svc);
        } else {
            stopService(svc);
        }
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "normal";

        applyWindowMode();   // ✅ navigation bar locked ON for normal

        getSharedPreferences("app_state", MODE_PRIVATE)
                .edit()
                .putString("last_mode", mode)
                .apply();

        bindViews();
        setupStealthExitFlow();
        setupUi();


        if ("normal".equals(mode)) {
            setupNormalPager();
        } else {
            setupStealthGrid();
        }

    }




    @Override
    public void onBackPressed() {
        // home screen behavior (unchanged)
    }

    // ===================== VIEW BINDING =====================

    private void bindViews() {
        rootFrame = findViewById(R.id.rootFrame);
        modeName = findViewById(R.id.modeName);

        stealthMenuBtn = findViewById(R.id.stealthMenuBtn);

        confirmSidebar = findViewById(R.id.confirmSidebar);
        confirmSwitchBtn = findViewById(R.id.confirmSwitchBtn);
        cancelSwitchBtn = findViewById(R.id.cancelSwitchBtn);

        normalPager = findViewById(R.id.normalPager);
    }

    // ===================== UI SETUP =====================

    private void setupUi() {
        modeName.setText(mode.equals("stealth") ? "STEALTH" : "PERSONAL");

        if (mode.equals("stealth")) {
            rootFrame.setBackgroundResource(R.drawable.wallpaper_stealth);
            stealthMenuBtn.setVisibility(View.VISIBLE);

            findViewById(R.id.appGrid).setVisibility(View.VISIBLE);
            normalPager.setVisibility(View.GONE);

        } else {
            rootFrame.setBackgroundResource(R.drawable.wallpaper_personal);
            stealthMenuBtn.setVisibility(View.GONE);

            normalPager.setVisibility(View.VISIBLE);
            findViewById(R.id.appGrid).setVisibility(View.GONE);
        }
    }

    // ===================== STEALTH EXIT FLOW (NEW) =====================

    private void setupStealthExitFlow() {

        // 🔹 Open sidebar
        stealthMenuBtn.setOnClickListener(v -> {
            if (!"stealth".equals(mode)) return;

            confirmSidebar.setVisibility(View.VISIBLE);
            confirmSidebar.setTranslationX(confirmSidebar.getWidth());
            confirmSidebar.animate()
                    .translationX(0)
                    .setDuration(250)
                    .start();
        });

        // 🔹 Cancel → close sidebar
        cancelSwitchBtn.setOnClickListener(v -> {
            confirmSidebar.animate()
                    .translationX(confirmSidebar.getWidth())
                    .setDuration(200)
                    .withEndAction(() ->
                            confirmSidebar.setVisibility(View.GONE))
                    .start();
        });

        // 🔹 Confirm → switch to normal
        confirmSwitchBtn.setOnClickListener(v -> {

            // REQUIRED: unlock before switching
            AppLockManager.unlock();

            Intent i = new Intent(ProfileActivity.this, ProfileActivity.class);
            i.putExtra("mode", "normal");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    // ===================== NORMAL MODE =====================

    private void setupNormalPager() {
        List<AppItem> allApps = loadRealApps();

        int total = allApps.size();
        int perPage = (int) Math.ceil(total / 3.0);

        normalPages.clear();
        for (int i = 0; i < total; i += perPage) {
            normalPages.add(
                    new ArrayList<>(allApps.subList(i, Math.min(i + perPage, total)))
            );
        }

        while (normalPages.size() < 3) {
            normalPages.add(new ArrayList<>());
        }

        pagerAdapter = new NormalPagerAdapter(this, normalPages);
        normalPager.setAdapter(pagerAdapter);

    }

    public List<AppItem> getSelectedHomeApps() {
        List<AppItem> all = loadRealApps();
        List<AppItem> selected = new ArrayList<>();

        for (int i = 0; i < Math.min(4, all.size()); i++) {
            selected.add(all.get(i));
        }
        return selected;
    }

    public List<AppItem> getNormalAppsForPage(int page) {
        return normalPages.get(page);
    }

    // ===================== STEALTH MODE =====================

    private void setupStealthGrid() {
        RecyclerView grid = findViewById(R.id.appGrid);
        grid.setLayoutManager(new GridLayoutManager(this, 4));
        grid.setAdapter(new AppAdapter(this, loadStealthApps(), "stealth"));
    }

    // ===================== UTILITIES =====================

    private void updateTime() {
        SimpleDateFormat tf = new SimpleDateFormat("h:mm", Locale.getDefault());
        timeText.setText(tf.format(new Date()));
    }


    private void goFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        }
    }

    private List<AppItem> loadRealApps() {
        List<AppItem> list = new ArrayList<>();
        PackageManager pm = getPackageManager();

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        for (ResolveInfo r : pm.queryIntentActivities(intent, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            list.add(new AppItem(r.loadLabel(pm).toString(), 0, pkg));
        }
        return list;
    }

    private List<AppItem> loadStealthApps() {
        List<AppItem> list = new ArrayList<>();
        list.add(new AppItem("Settings", R.drawable.settings, "settings_internal"));
        list.add(new AppItem("Secure Notes", R.drawable.ic_secure_notes, null));
        list.add(new AppItem("Hidden Photos", R.drawable.ic_hidden_photos, null));
        list.add(new AppItem("Vault", R.drawable.ic_vault, null));
        return list;
    }
}
