package com.example.umclimatecap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class HomeFragment extends Fragment {

    // Placeholder: total quizzes + drills in the app. Get the real number from Kimie.
    private static final int TOTAL_QUIZZES = 5;

    private TextView tvPercent, tvLabel, tvHint;
    private LinearProgressIndicator progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        // Progress bar views (from profile-ui)
        tvPercent = v.findViewById(R.id.tv_progress_percent);
        tvLabel = v.findViewById(R.id.tv_progress_label);
        tvHint = v.findViewById(R.id.tv_progress_hint);
        progressBar = v.findViewById(R.id.progress_bar);

        NavController nav = NavHostFragment.findNavController(this);

        // Continue Learning
        v.findViewById(R.id.card_continue).setOnClickListener(x -> nav.navigate(R.id.learnFragment));

        // Learn
        v.findViewById(R.id.card_learn).setOnClickListener(x -> nav.navigate(R.id.learnFragment));

        // AI Tutor
        v.findViewById(R.id.card_tutor).setOnClickListener(x -> nav.navigate(R.id.aiTutorFragment));

        // Emergency Drills (from main)
        v.findViewById(R.id.card_emergency).setOnClickListener(x -> nav.navigate(R.id.emergencyListFragment));

        return v;
    }
        

    @Override
    public void onResume() {
        super.onResume();
        updateProgress();   // runs every time Home is shown again
    }

    private void updateProgress() {
        int done = Math.min(UserStats.load(requireContext()).completedQuizzes, TOTAL_QUIZZES);
        int percent = done * 100 / TOTAL_QUIZZES;

        tvPercent.setText(percent + "%");
        progressBar.setProgressCompat(percent, true);

        if (done == 0) {
            tvLabel.setText("Just getting started");
            tvHint.setText("Complete a quiz to get started");
        } else if (percent < 70) {
            tvLabel.setText("Good progress");
            tvHint.setText(done + " of " + TOTAL_QUIZZES + " completed. Keep going!");
        } else if (percent < 100) {
            tvLabel.setText("Almost there");
            tvHint.setText(done + " of " + TOTAL_QUIZZES + " completed. Nearly done!");
        } else {
            tvLabel.setText("Completed");
            tvHint.setText("Congrats! You've completed your learning.");
        }
    }
}
