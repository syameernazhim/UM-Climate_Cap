package com.example.umclimatecap;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.umclimatecap.ai.AITutorActivity;
import com.example.umclimatecap.emergency.EmergencyGuideActivity;
import com.example.umclimatecap.learning.MicroLearningActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnLearning).setOnClickListener(v ->
                startActivity(new Intent(this, MicroLearningActivity.class)));

        findViewById(R.id.btnEmergency).setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyGuideActivity.class)));

        findViewById(R.id.btnAITutor).setOnClickListener(v ->
                startActivity(new Intent(this, AITutorActivity.class)));
    }
}
