package com.example.switchappbyai;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;

public class NormalPagerAdapter extends FragmentStateAdapter {

    private final List<List<AppItem>> pages;

    public NormalPagerAdapter(@NonNull FragmentActivity fa,
                              List<List<AppItem>> pages) {
        super(fa);
        this.pages = pages;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return NormalPageFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        return pages.size();
    }

    public List<AppItem> getAppsForPage(int index) {
        return pages.get(index);
    }
}
