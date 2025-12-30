package com.example.switchappbyai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NormalPageFragment extends Fragment {

    private static final String ARG_PAGE = "page_index";

    public static NormalPageFragment newInstance(int page) {
        Bundle b = new Bundle();
        b.putInt(ARG_PAGE, page);
        NormalPageFragment f = new NormalPageFragment();
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        int page = getArguments() != null ? getArguments().getInt(ARG_PAGE) : 0;

        // ================= PAGE 0 (HOME) =================
        if (page == 0) {

            View v = inflater.inflate(R.layout.fragment_normal_home, container, false);

            // ---- TIME & DATE ----
            TextView time = v.findViewById(R.id.homeTime);
            TextView date = v.findViewById(R.id.homeDate);

            time.setText(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()));
            date.setText(new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(new Date()));

            ProfileActivity act = (ProfileActivity) requireActivity();

            // ---- LOAD APPS ONCE ----
            List<AppItem> allApps = act.getNormalAppsForPage(0);

            // ---- SPLIT INTO 2 LAYERS (4 + 4) ----
            List<AppItem> extraApps = new ArrayList<>();
            List<AppItem> mainApps  = new ArrayList<>();

            for (int i = 0; i < allApps.size(); i++) {
                if (extraApps.size() < 4) {
                    extraApps.add(allApps.get(i));
                } else if (mainApps.size() < 4) {
                    mainApps.add(allApps.get(i));
                }
            }

            // ---- EXTRA APPS (TOP LAYER) ----
            RecyclerView extraRv = v.findViewById(R.id.homeExtraApps);
            extraRv.setLayoutManager(new GridLayoutManager(requireContext(), 4));
            extraRv.setAdapter(new AppAdapter(requireContext(), extraApps, "normal"));

            // ---- MAIN APPS (BOTTOM LAYER) ----
            RecyclerView mainRv = v.findViewById(R.id.homeAppGrid);
            mainRv.setLayoutManager(new GridLayoutManager(requireContext(), 4));
            mainRv.setAdapter(new AppAdapter(requireContext(), mainApps, "normal"));

            // ---- DOTS (STATIC 3 DOTS FOR NOW) ----
            LinearLayout dots = v.findViewById(R.id.pageDotsHome);
            dots.removeAllViews();

            for (int i = 0; i < 3; i++) {
                View dot = new View(requireContext());
                dot.setBackgroundResource(i == 0
                        ? R.drawable.dot_active
                        : R.drawable.dot_inactive);

                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(16, 16);
                lp.setMargins(6, 0, 6, 0);
                dot.setLayoutParams(lp);
                dots.addView(dot);
            }

            return v;
        }

        // ================= OTHER PAGES =================
        RecyclerView rv = new RecyclerView(requireContext());
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 4));

        ProfileActivity act = (ProfileActivity) requireActivity();
        rv.setAdapter(new AppAdapter(
                requireContext(),
                act.getNormalAppsForPage(page),
                "normal"
        ));

        return rv;
    }
}
