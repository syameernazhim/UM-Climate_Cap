package com.example.umclimatecap;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.data.DatabaseHelper;

public class ProfileFragment extends Fragment {

    private TextView tvProfileUsername;
    private TextView tvProfilePoints;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_profile,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        tvProfileUsername = view.findViewById(R.id.tv_profile_name);

        tvProfilePoints = view.findViewById(R.id.tv_stat_points);

        loadUserProfile();

        view.findViewById(R.id.btn_reset_progress).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Reset all progress?")
                        .setMessage("This deletes your points, badges and quiz scores.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Reset", (d, w) -> {
                            android.content.Context ctx = requireContext();
                            DatabaseHelper.getInstance(ctx).resetAllData();
                            String[] prefs = {"um_climate_user", "um_climate_gamification",
                                    "um_climate_progress", "UMClimateCapChatHistory"};
                            for (String name : prefs) {
                                ctx.getSharedPreferences(name, android.content.Context.MODE_PRIVATE)
                                        .edit().clear().apply();
                            }
                            android.widget.Toast.makeText(ctx, "Progress reset",
                                    android.widget.Toast.LENGTH_SHORT).show();
                            requireActivity().recreate();
                        })
                        .show());
    }

    private void loadUserProfile() {

        DatabaseHelper databaseHelper =
                DatabaseHelper.getInstance(requireContext());

        Cursor cursor = databaseHelper.getUserStats();

        if (cursor != null) {

            try {

                if (cursor.moveToFirst()) {

                    int usernameIndex =
                            cursor.getColumnIndex("username");

                    int pointsIndex =
                            cursor.getColumnIndex("total_points");

                    if (usernameIndex != -1 && pointsIndex != -1) {

                        String username =
                                cursor.getString(usernameIndex);

                        int totalPoints =
                                cursor.getInt(pointsIndex);

                        tvProfileUsername.setText(username);

                        tvProfilePoints.setText(
                                totalPoints + " Points"
                        );
                    }
                }

            } finally {
                cursor.close();
            }
        }

        // Do not close the helper: it is a shared singleton used by the whole app.
    }
}
