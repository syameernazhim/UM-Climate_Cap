package com.example.umclimatecap.emergency;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.umclimatecap.R;
import com.example.umclimatecap.gamification.DrillType;
import com.example.umclimatecap.gamification.GamificationUi;

public class EarthquakeGuideFragment extends Fragment {

    public EarthquakeGuideFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_earthquake_guide,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button btnBack = view.findViewById(R.id.btnBackToEmergencyList);

        btnBack.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            navController.navigateUp();
        });

        // Module 3: "Mark drill as completed" button at the bottom of the guide
        GamificationUi.addDrillCompleteButton(this, view, DrillType.EARTHQUAKE);
    }
}