package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;

public class SmartWasteLessonDetailFragment extends Fragment {

    public SmartWasteLessonDetailFragment() {
        super(R.layout.fragment_smart_waste_lesson_detail);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btnStartLessonQuiz)
                .setOnClickListener(v -> {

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
