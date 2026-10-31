package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.umclimatecap.R;

public class QuizResultFragment extends Fragment {
    public QuizResultFragment() { super(R.layout.fragment_quiz_result); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.btnBackToList).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());
    }
}