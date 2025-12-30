package com.example.switchappbyai;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppAdapter extends RecyclerView.Adapter<AppAdapter.VH> {

    private final List<AppItem> items;
    private final LayoutInflater inflater;
    private final Context ctx;
    private final PackageManager pm;
    private final String mode;

    public AppAdapter(Context ctx, List<AppItem> items, String mode) {
        this.items = items;
        this.ctx = ctx;
        this.inflater = LayoutInflater.from(ctx);
        this.pm = ctx.getPackageManager();
        this.mode = mode;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_app, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        AppItem m = items.get(position);

        // Set icon
        if (m.icon != 0) {
            holder.icon.setImageResource(m.icon);
        } else if (m.packageName != null) {
            try {
                Drawable d = pm.getApplicationIcon(m.packageName);
                holder.icon.setImageDrawable(d);
            } catch (PackageManager.NameNotFoundException e) {
                holder.icon.setImageResource(R.mipmap.ic_launcher);
            }
        }

        // Set label
        holder.label.setText(m.label);

        // CLICK LISTENER (normal tap)
        holder.itemView.setOnClickListener(v -> {
            AppLockManager.unlock();   // SAFE, does NOT harm your lock system

            if ("settings_internal".equals(m.packageName)) {
                AppLockManager.unlock();

                Intent i = new Intent(ctx, SettingsActivity.class);
                i.putExtra("mode", mode);
                ctx.startActivity(i);
                return;
            }

            if (m.packageName != null) {
                Intent launchIntent = pm.getLaunchIntentForPackage(m.packageName);
                if (launchIntent != null) {
                    ctx.startActivity(launchIntent);
                    return;
                }
            }

            ctx.startActivity(new Intent(ctx, DemoAppActivity.class));
        });

        // LONG-PRESS LISTENER (menu)
        holder.itemView.setOnLongClickListener(v -> {
            AppLockManager.unlock();  // REQUIRED for proper menu behavior
            showLongPressMenu(m, holder);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ---------------------------------------------------------------------
    // LONG PRESS MENU
    // ---------------------------------------------------------------------
    private void showLongPressMenu(AppItem app, VH holder) {

        PopupMenu popup = new PopupMenu(ctx, holder.itemView);
        popup.getMenu().add("Hide App");
        popup.getMenu().add("App Info");
        popup.getMenu().add("Uninstall");
        popup.getMenu().add("Cancel");

        popup.setOnMenuItemClickListener(item -> {

            String title = item.getTitle().toString();

            if (title.equals("Hide App")) {
                hideApp(app);
            }

            else if (title.equals("App Info")) {
                if (app.packageName == null) {
                    Toast.makeText(ctx, "No info available", Toast.LENGTH_SHORT).show();
                    return true;
                }
                try {
                    Intent infoIntent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    infoIntent.setData(Uri.parse("package:" + app.packageName));
                    ctx.startActivity(infoIntent);
                } catch (Exception e) {
                    Toast.makeText(ctx, "Cannot open info", Toast.LENGTH_SHORT).show();
                }
            }

            else if (title.equals("Uninstall")) {
                if (app.packageName == null) {
                    Toast.makeText(ctx, "Cannot uninstall internal item", Toast.LENGTH_SHORT).show();
                    return true;
                }
                try {
                    Intent uninstallIntent = new Intent(Intent.ACTION_DELETE);
                    uninstallIntent.setData(Uri.parse("package:" + app.packageName));
                    ctx.startActivity(uninstallIntent);
                } catch (Exception e) {
                    Toast.makeText(ctx, "Cannot uninstall", Toast.LENGTH_SHORT).show();
                }
            }

            return true;
        });

        popup.show();
    }

    // ---------------------------------------------------------------------
    // HIDE APP FUNCTION
    // ---------------------------------------------------------------------
    private void hideApp(AppItem app) {

        if (app.packageName == null) {
            Toast.makeText(ctx, "Cannot hide internal item", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = ctx.getSharedPreferences("hidden_prefs", Context.MODE_PRIVATE);
        Set<String> hidden = prefs.getStringSet("hidden_apps", new HashSet<>());
        hidden = new HashSet<>(hidden);

        hidden.add(app.packageName);

        prefs.edit().putStringSet("hidden_apps", hidden).apply();

        Toast.makeText(ctx, "App hidden", Toast.LENGTH_SHORT).show();
    }

    // ---------------------------------------------------------------------

    static class VH extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView label;

        VH(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.appIcon);
            label = itemView.findViewById(R.id.appLabel);
        }
    }
}
