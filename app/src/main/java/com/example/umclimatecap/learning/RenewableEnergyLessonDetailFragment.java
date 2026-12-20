package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.ProgressManager;
import com.example.umclimatecap.R;
import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.GamificationUi;

public class RenewableEnergyLessonDetailFragment extends Fragment {

    public RenewableEnergyLessonDetailFragment() {
        super(R.layout.fragment_renewable_energy_lesson_detail);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Remember this lesson for Home's Continue Learning card
        ProgressManager.setLastLearning(
                requireContext(),
                "renewable_energy",
                "Renewable Energy and Energy Conservation",
                "Lesson"
        );

        view.findViewById(R.id.btnStartLessonQuiz)
                .setOnClickListener(v -> {

                    // Mark lesson as completed
                    ProgressManager.markCompleted(
                            requireContext(),
                            "lesson_renewable_energy"
                    );

                    // Award lesson completion points
                    GamificationUi.showOutcome(
                            requireContext(),
                            GamificationManager.onLessonCompleted(
                                    requireContext(),
                                    "renewable_energy"
                            )
                    );

                    // Open Renewable Energy quiz
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(
                                    R.id.fragment_container,
                                    QuizFragment.newInstance("renewable_energy")
                            )
                            .addToBackStack(null)
                            .commit();
                });
    }
}
