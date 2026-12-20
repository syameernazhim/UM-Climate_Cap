package com.example.umclimatecap.emergency;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.umclimatecap.R;

public class EmergencyListFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_emergency_list,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        NavController nav =
                NavHostFragment.findNavController(this);

        // Fire Guide
        view.findViewById(R.id.btnFireDrill)
                .setOnClickListener(v ->
                        nav.navigate(R.id.action_emergencyListFragment_to_fireGuideFragment));

        // Flood Guide
        view.findViewById(R.id.btnFloodDrill)
                .setOnClickListener(v ->
                        nav.navigate(R.id.action_emergencyListFragment_to_floodGuideFragment));

        // Earthquake Guide
        view.findViewById(R.id.btnEarthquakeDrill)
                .setOnClickListener(v ->
                        nav.navigate(R.id.action_emergencyListFragment_to_earthquakeGuideFragment));
    }
}
