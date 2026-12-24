package com.example.umclimatecap;

import android.content.Intent;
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

import com.example.umclimatecap.learning.MicroLearningActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public class HomeFragment extends Fragment {

    private static final int TOTAL_LESSONS = 3;
    private static final int TOTAL_QUIZZES = 3;

    private TextView tvPercent, tvLabel, tvHint;
    private LinearProgressIndicator progressBar;

    private TextView tvContinueHeading, tvContinueTitle, tvContinueSubtitle;
    private View cardContinue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        tvPercent = v.findViewById(R.id.tv_progress_percent);
        tvLabel = v.findViewById(R.id.tv_progress_label);
        tvHint = v.findViewById(R.id.tv_progress_hint);
        progressBar = v.findViewById(R.id.progress_bar);

        tvContinueHeading = v.findViewById(R.id.tv_continue_heading);
        tvContinueTitle = v.findViewById(R.id.tv_continue_title);
        tvContinueSubtitle = v.findViewById(R.id.tv_continue_subtitle);
        cardContinue = v.findViewById(R.id.card_continue);

        NavController nav = NavHostFragment.findNavController(this);

        // Continue Learning: reopen the last lesson
        cardContinue.setOnClickListener(x -> {
            String lastId = ProgressManager.getLastId(requireContext());
            if (lastId == null) return;
            Intent intent = new Intent(requireContext(), MicroLearningActivity.class);
            intent.putExtra(MicroLearningActivity.EXTRA_OPEN, lastId);
            startActivity(intent);
        });

        // Climate check-in: open KAP Survey
        View cardClimateCheckIn = v.findViewById(R.id.cardClimateCheckIn);
        cardClimateCheckIn.setOnClickListener(x -> {
            Intent intent = new Intent(requireContext(), KapSurveyActivity.class);
            startActivity(intent);
        });

        // Learn
        v.findViewById(R.id.card_learn)
                .setOnClickListener(x -> nav.navigate(R.id.learnFragment));

        // AI Tutor
        v.findViewById(R.id.card_tutor)
                .setOnClickListener(x -> nav.navigate(R.id.aiTutorFragment));

        // Emergency Drills
        v.findViewById(R.id.card_emergency)
                .setOnClickListener(x -> nav.navigate(R.id.emergencyListFragment));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateProgress();           // runs every time Home is shown again
        updateContinueLearning();
    }

    private void updateContinueLearning() {
        boolean has = ProgressManager.hasLastLearning(requireContext());
        int visibility = has ? View.VISIBLE : View.GONE;

        tvContinueHeading.setVisibility(visibility);
        cardContinue.setVisibility(visibility);

        if (has) {
            tvContinueTitle.setText(ProgressManager.getLastTitle(requireContext()));
            tvContinueSubtitle.setText(ProgressManager.getLastType(requireContext()));
        }
    }

    private void updateProgress() {
        int lessonsDone = Math.min(
                ProgressManager.getCompletedCount(requireContext()), TOTAL_LESSONS);
        int quizzesDone = Math.min(
                UserStats.load(requireContext()).completedQuizzes, TOTAL_QUIZZES);

        int total = TOTAL_LESSONS + TOTAL_QUIZZES;
        int done = lessonsDone + quizzesDone;
        int percent = done * 100 / total;

        tvPercent.setText(percent + "%");
        progressBar.setProgressCompat(percent, true);

        if (done == 0) {
            tvLabel.setText("Getting started");
            tvHint.setText("Complete a lesson or quiz to get started");
        } else if (percent < 70) {
            tvLabel.setText("Good progress");
            tvHint.setText(done + " of " + total + " completed. Keep going!");
        } else if (percent < 100) {
            tvLabel.setText("Almost there");
            tvHint.setText(done + " of " + total + " completed. Nearly done!");
        } else {
            tvLabel.setText("Completed ");
            tvHint.setText("Congrats! You've finished everything.");
        }
    }
}