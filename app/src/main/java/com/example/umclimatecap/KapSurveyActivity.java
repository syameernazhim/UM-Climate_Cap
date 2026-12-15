package com.example.umclimatecap;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.umclimatecap.data.DatabaseHelper;

public class KapSurveyActivity extends AppCompatActivity {

    private RadioButton rbBaseline;
    private SeekBar sbKnowledge, sbAttitude, sbPractice;
    private TextView tvKnowledgeLabel, tvAttitudeLabel, tvPracticeLabel;
    private TextView tvBaselineSummary, tvFollowupSummary, tvGrowthSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kap_survey);

        rbBaseline = findViewById(R.id.rbBaseline);
        sbKnowledge = findViewById(R.id.sbKnowledge);
        sbAttitude = findViewById(R.id.sbAttitude);
        sbPractice = findViewById(R.id.sbPractice);

        tvKnowledgeLabel = findViewById(R.id.tvKnowledgeLabel);
        tvAttitudeLabel = findViewById(R.id.tvAttitudeLabel);
        tvPracticeLabel = findViewById(R.id.tvPracticeLabel);

        tvBaselineSummary = findViewById(R.id.tvBaselineSummary);
        tvFollowupSummary = findViewById(R.id.tvFollowupSummary);
        tvGrowthSummary = findViewById(R.id.tvGrowthSummary);
        Button btnSubmitKap = findViewById(R.id.btnSubmitKap);

        setupSeekBarListeners();
        loadKapAnalytics();

        btnSubmitKap.setOnClickListener(v -> saveSurvey());
    }

    private void setupSeekBarListeners() {
        sbKnowledge.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int score = progress + 1;
                tvKnowledgeLabel.setText("Knowledge (" + score + "/5): How well do you know UM's Carbon-Neutral 2030 & campus flood/haze protocols?");
            }
        });

        sbAttitude.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int score = progress + 1;
                tvAttitudeLabel.setText("Attitude (" + score + "/5): How important is taking daily climate action & disaster readiness on campus?");
            }
        });

        sbPractice.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int score = progress + 1;
                tvPracticeLabel.setText("Practice (" + score + "/5): How consistently do you recycle, save energy & check campus weather alerts?");
            }
        });
    }

    private void saveSurvey() {
        // Convert 1-5 slider scale to percentage (20, 40, 60, 80, 100)
        int kPercent = (sbKnowledge.getProgress() + 1) * 20;
        int aPercent = (sbAttitude.getProgress() + 1) * 20;
        int pPercent = (sbPractice.getProgress() + 1) * 20;

        String surveyType = rbBaseline.isChecked() ? "baseline" : "followup";

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        boolean success = db.saveSurveyResponse(kPercent, aPercent, pPercent, surveyType);

        if (success) {
            Toast.makeText(this, "Saved " + surveyType + " KAP response!", Toast.LENGTH_SHORT).show();
            loadKapAnalytics();
        } else {
            Toast.makeText(this, "Failed to save survey.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadKapAnalytics() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        Cursor cursor = db.getSurveyHistory();

        int baseK = -1, baseA = -1, baseP = -1;
        int followK = -1, followA = -1, followP = -1;

        while (cursor.moveToNext()) {
            int k = cursor.getInt(cursor.getColumnIndexOrThrow("knowledge_score"));
            int a = cursor.getInt(cursor.getColumnIndexOrThrow("attitude_score"));
            int p = cursor.getInt(cursor.getColumnIndexOrThrow("practice_score"));
            String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SURVEY_TYPE));

            if ("baseline".equalsIgnoreCase(type)) {
                baseK = k;
                baseA = a;
                baseP = p;
            } else if ("followup".equalsIgnoreCase(type)) {
                followK = k;
                followA = a;
                followP = p;
            }
        }
        cursor.close();

        if (baseK != -1) {
            tvBaselineSummary.setText("Baseline (Pre): K=" + baseK + "% | A=" + baseA + "% | P=" + baseP + "%");
        }
        if (followK != -1) {
            tvFollowupSummary.setText("Follow-Up (Post): K=" + followK + "% | A=" + followA + "% | P=" + followP + "%");
        }
        if (baseK != -1 && followK != -1) {
            int baseAvg = (baseK + baseA + baseP) / 3;
            int followAvg = (followK + followA + followP) / 3;
            int diff = followAvg - baseAvg;
            String sign = diff >= 0 ? "+" : "";
            tvGrowthSummary.setText("Overall KAP Change: " + sign + diff + "% (" + baseAvg + "% -> " + followAvg + "%)");
        }
    }

    private abstract static class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {}

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {}
    }
}