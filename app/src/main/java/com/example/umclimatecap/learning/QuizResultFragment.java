package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;

public class QuizResultFragment extends Fragment {

    private static final String ARG_SCORE = "score";
    private static final String ARG_TOTAL = "total";

    public QuizResultFragment() {
        super(R.layout.fragment_quiz_result);
    }

    public static QuizResultFragment newInstance(int score, int total) {

        QuizResultFragment fragment = new QuizResultFragment();

        Bundle args = new Bundle();
        args.putInt(ARG_SCORE, score);
        args.putInt(ARG_TOTAL, total);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        int score = requireArguments().getInt(ARG_SCORE);
        int total = requireArguments().getInt(ARG_TOTAL);

        int percentage = total > 0
                ? (score * 100) / total
                : 0;

        TextView tvScore = view.findViewById(R.id.tvScore);
        TextView tvPercentage = view.findViewById(R.id.tvPercentage);

        tvScore.setText("Your Score: " + score + "/" + total);
        tvPercentage.setText(percentage + "%");

        view.findViewById(R.id.btnBackToList)
                .setOnClickListener(v -> {

                    getParentFragmentManager().popBackStack(
                            null,
                            androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE
                    );

                });
    }
}
