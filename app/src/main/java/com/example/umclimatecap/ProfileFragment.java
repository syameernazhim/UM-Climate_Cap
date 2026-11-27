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

        tvProfileUsername =
                view.findViewById(R.id.tvProfileUsername);

        tvProfilePoints =
                view.findViewById(R.id.tvProfilePoints);

        loadUserProfile();
    }

    private void loadUserProfile() {

        DatabaseHelper databaseHelper =
                new DatabaseHelper(requireContext());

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

        databaseHelper.close();
    }
}
