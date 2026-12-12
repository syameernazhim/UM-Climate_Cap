package com.example.umclimatecap;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.GamificationUi;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHost.getNavController();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.homeFragment) {
                navController.popBackStack(R.id.homeFragment, false);
                return true;
            }

            return NavigationUI.onNavDestinationSelected(item, navController);
        });

        // Module 3: daily login streak, daily bonus points and badge check
        if (savedInstanceState == null) {
            GamificationUi.showOutcome(this, GamificationManager.recordDailyActivity(this));
        }
    }
}