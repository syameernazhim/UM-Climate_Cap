package com.example.umclimatecap;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.umclimatecap.data.DatabaseHelper;
import com.example.umclimatecap.gamification.Badge;
import com.example.umclimatecap.gamification.PointsRules;
import com.google.android.material.appbar.MaterialToolbar;

public class KapSurveyActivity extends AppCompatActivity {

    private RadioGroup rgK1, rgK2, rgK3;
    private RadioGroup rgA1, rgA2, rgA3;
    private RadioGroup rgP1, rgP2, rgP3;

    private TextView tvBaselineSummary, tvFollowupSummary, tvGrowthSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kap_survey);

        // Toolbar & back button
        MaterialToolbar toolbar = findViewById(R.id.toolbarKapSurvey);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Bind the 9 RadioGroups
        rgK1 = findViewById(R.id.rgK1);
        rgK2 = findViewById(R.id.rgK2);
        rgK3 = findViewById(R.id.rgK3);

        rgA1 = findViewById(R.id.rgA1);
        rgA2 = findViewById(R.id.rgA2);
        rgA3 = findViewById(R.id.rgA3);

        rgP1 = findViewById(R.id.rgP1);
        rgP2 = findViewById(R.id.rgP2);
        rgP3 = findViewById(R.id.rgP3);

        tvBaselineSummary = findViewById(R.id.tvBaselineSummary);
        tvFollowupSummary = findViewById(R.id.tvFollowupSummary);
        tvGrowthSummary = findViewById(R.id.tvGrowthSummary);

        Button btnSubmitKap = findViewById(R.id.btnSubmitKap);
        btnSubmitKap.setOnClickListener(v -> saveSurvey());

        loadKapAnalytics();
    }

    private boolean hasBaseline() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        Cursor cursor = db.getSurveyHistory();
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SURVEY_TYPE));
                    if ("baseline".equalsIgnoreCase(type)) {
                        return true;
                    }
                }
            } finally {
                cursor.close();
            }
        }
        return false;
    }

    private int getTagScore(RadioGroup group) {
        int checkedId = group.getCheckedRadioButtonId();
        if (checkedId == -1) return -1;
        View rb = group.findViewById(checkedId);
        Object tag = rb.getTag();
        return tag != null ? Integer.parseInt(tag.toString()) : 1;
    }

    private void saveSurvey() {
        // 1. Validate all 9 questions are answered
        if (rgK1.getCheckedRadioButtonId() == -1 || rgK2.getCheckedRadioButtonId() == -1 || rgK3.getCheckedRadioButtonId() == -1
                || rgA1.getCheckedRadioButtonId() == -1 || rgA2.getCheckedRadioButtonId() == -1 || rgA3.getCheckedRadioButtonId() == -1
                || rgP1.getCheckedRadioButtonId() == -1 || rgP2.getCheckedRadioButtonId() == -1 || rgP3.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.kap_all_questions_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Knowledge quiz score (0, 33, 67, or 100%)
        int correctK = 0;
        if (rgK1.getCheckedRadioButtonId() == R.id.rbK1Correct) correctK++;
        if (rgK2.getCheckedRadioButtonId() == R.id.rbK2Correct) correctK++;
        if (rgK3.getCheckedRadioButtonId() == R.id.rbK3Correct) correctK++;
        int kPercent = Math.round((correctK * 100f) / 3f);

        // 3. Attitude & Practice scores (sum of 1-3 tags, out of 9)
        int aSum = getTagScore(rgA1) + getTagScore(rgA2) + getTagScore(rgA3);
        int pSum = getTagScore(rgP1) + getTagScore(rgP2) + getTagScore(rgP3);
        int aPercent = Math.round((aSum * 100f) / 9f);
        int pPercent = Math.round((pSum * 100f) / 9f);

        // 4. Auto-pick baseline vs followup
        String surveyType = hasBaseline() ? "followup" : "baseline";

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        boolean success = db.saveSurveyResponse(kPercent, aPercent, pPercent, surveyType);

        if (success) {
            // Award 15 points (PointsRules.SURVEY_COMPLETED)
            db.addPoints(PointsRules.SURVEY_COMPLETED);

            // Unlock Campus Voice badge
            db.unlockBadge(Badge.KAP_REPORTER.getDisplayName());

            Toast.makeText(
                    this,
                    getString(R.string.kap_save_success, surveyType, correctK),
                    Toast.LENGTH_LONG
            ).show();
            loadKapAnalytics();
        } else {
            Toast.makeText(this, R.string.kap_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadKapAnalytics() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        Cursor cursor = db.getSurveyHistory();

        int baseK = -1, baseA = -1, baseP = -1;
        int followK = -1, followA = -1, followP = -1;

        if (cursor != null) {
            try {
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
            } finally {
                cursor.close();
            }
        }

        if (baseK != -1) {
            tvBaselineSummary.setText(getString(R.string.kap_baseline_summary, baseK, baseA, baseP));
        }
        if (followK != -1) {
            tvFollowupSummary.setText(getString(R.string.kap_followup_summary, followK, followA, followP));
        }
        if (baseK != -1 && followK != -1) {
            int baseAvg = (baseK + baseA + baseP) / 3;
            int followAvg = (followK + followA + followP) / 3;
            int diff = followAvg - baseAvg;
            String sign = diff >= 0 ? "+" : "";
            tvGrowthSummary.setText(getString(R.string.kap_growth_summary, sign, diff, baseAvg, followAvg));
        }
    }
}