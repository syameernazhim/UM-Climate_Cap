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

public class SmartWasteLessonDetailFragment extends Fragment {

    public SmartWasteLessonDetailFragment() {
        super(R.layout.fragment_smart_waste_lesson_detail);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Remember this lesson for Home's "Continue Learning" card
        ProgressManager.setLastLearning(
                requireContext(), "smart_waste", "Smart Waste Management", "Lesson");

        view.findViewById(R.id.btnStartLessonQuiz)
                .setOnClickListener(v -> {

                    // The user reached the end of the lesson: count it for the progress bar
                    ProgressManager.markCompleted(requireContext(), "lesson_smart_waste");
                    // Module 3: lesson read (points first time only)
                    GamificationUi.showOutcome(requireContext(),
                            GamificationManager.onLessonCompleted(requireContext(), "smart_waste"));

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(
                                    R.id.fragment_container,
                                    QuizFragment.newInstance("smart_waste")
                            )
                            .addToBackStack(null)
                            .commit();
                });
    }
}