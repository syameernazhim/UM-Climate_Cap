package com.example.umclimatecap.emergency;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;

public class EmergencyListFragment extends Fragment {

    public EmergencyListFragment() {
        // Required empty public constructor
    }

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

        // Fire Emergency button
        view.findViewById(R.id.btnFireDrill)
                .setOnClickListener(v -> openGuide(new FireGuideFragment()));

        // Flood Emergency button
        view.findViewById(R.id.btnFloodDrill)
                .setOnClickListener(v -> openGuide(new FloodGuideFragment()));

        // Earthquake Emergency button
        view.findViewById(R.id.btnEarthquakeDrill)
                .setOnClickListener(v -> openGuide(new EarthquakeGuideFragment()));
    }

    private void openGuide(Fragment fragment) {

        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
