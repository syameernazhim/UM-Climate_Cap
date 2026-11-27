package com.example.umclimatecap;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.umclimatecap.emergency.EmergencyGuideActivity;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(
                R.layout.fragment_home,
                container,
                false
        );

        NavController nav =
                NavHostFragment.findNavController(this);

        // Continue Learning
        v.findViewById(R.id.card_continue)
                .setOnClickListener(x ->
                        nav.navigate(R.id.learnFragment));

        // Learn
        v.findViewById(R.id.card_learn)
                .setOnClickListener(x ->
                        nav.navigate(R.id.learnFragment));

        // AI Tutor
        v.findViewById(R.id.card_tutor)
                .setOnClickListener(x ->
                        nav.navigate(R.id.aiTutorFragment));

        // Emergency Drills
        v.findViewById(R.id.card_emergency)
                .setOnClickListener(x -> {

                    Intent intent = new Intent(
                            requireContext(),
                            EmergencyGuideActivity.class
                    );

                    startActivity(intent);
                });

        return v;
    }
}
