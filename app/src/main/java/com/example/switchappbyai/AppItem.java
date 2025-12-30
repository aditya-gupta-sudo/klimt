package com.example.switchappbyai;

public class AppItem {

    public String label;          // App name
    public int icon;              // Drawable resource ID
    public String packageName;    // Package name for external apps

    public AppItem(String label, int icon, String packageName) {
        this.label = label;
        this.icon = icon;
        this.packageName = packageName;
    }
}
