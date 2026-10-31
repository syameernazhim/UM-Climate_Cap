package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.umclimatecap.R;

public class QuizFragment extends Fragment {
    private static final String ARG_QUIZ_ID = "quiz_id";

    public QuizFragment() { super(R.layout.fragment_quiz); }

    public static QuizFragment newInstance(String quizId) {
        QuizFragment f = new QuizFragment();
        Bundle args = new Bundle();
        args.putString(ARG_QUIZ_ID, quizId);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String quizId = requireArguments().getString(ARG_QUIZ_ID);
        ((TextView) view.findViewById(R.id.tvQuizTitle)).setText("Quiz: " + quizId);

        view.findViewById(R.id.btnFinish).setOnClickListener(v ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new QuizResultFragment())
                        .commit());
    }
}