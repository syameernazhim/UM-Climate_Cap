package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;

public class QuizListFragment extends Fragment {

    public QuizListFragment() {
        super(R.layout.fragment_quiz_list);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btnStartQuiz)
                .setOnClickListener(v -> {

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(
                                    R.id.fragment_container,
                                    new LessonDetailFragment()
                            )
                            .addToBackStack(null)
                            .commit();
                });
    }
}
