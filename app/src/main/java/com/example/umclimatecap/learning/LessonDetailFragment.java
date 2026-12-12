package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;
import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.GamificationUi;

public class LessonDetailFragment extends Fragment {

    public LessonDetailFragment() {
        super(R.layout.fragment_lesson_detail);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btnStartLessonQuiz)
                .setOnClickListener(v -> {

                    // Module 3: lesson read (points first time only)
                    GamificationUi.showOutcome(requireContext(),
                            GamificationManager.onLessonCompleted(requireContext(), "plastic_free"));

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(
                                    R.id.fragment_container,
                                    QuizFragment.newInstance("plastic_free")
                            )
                            .addToBackStack(null)
                            .commit();
                });
    }
}