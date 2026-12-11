package com.example.umclimatecap.gamification;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;
import com.google.android.material.button.MaterialButton;

/** Small UI helpers so other modules can show Module 3 feedback with one line. */
public final class GamificationUi {

    private GamificationUi() {
    }

    /**
     * Shows a short message for points, a new streak day and new badges.
     * Shows nothing if nothing changed.
     */
    public static void showOutcome(Context ctx, GamificationManager.Outcome out) {
        if (ctx == null || out == null) return;
        StringBuilder msg = new StringBuilder();

        if (out.pointsEarned > 0) {
            msg.append("+").append(out.pointsEarned).append(" points");
        }
        if (out.newStreakDay) {
            if (msg.length() > 0) msg.append("  ·  ");
            msg.append("🔥 ").append(out.streak).append("-day streak");
        }
        for (Badge b : out.newBadges) {
            if (msg.length() > 0) msg.append("\n");
            msg.append("🏅 Badge unlocked: ").append(b.getIcon()).append(" ")
                    .append(b.getDisplayName());
        }

        if (msg.length() > 0) {
            Toast.makeText(ctx.getApplicationContext(), msg.toString(),
                    out.newBadges.isEmpty() ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Adds a "Mark drill as completed" button at the bottom of a drill guide.
     * Call from the guide fragment's onViewCreated: the guide layouts stay unchanged.
     */
    public static void addDrillCompleteButton(Fragment fragment, View root, DrillType type) {
        ViewGroup content = root instanceof ScrollView && ((ScrollView) root).getChildCount() > 0
                ? (ViewGroup) ((ScrollView) root).getChildAt(0)
                : (root instanceof ViewGroup ? (ViewGroup) root : null);
        if (content == null) return;

        Context ctx = fragment.requireContext();
        MaterialButton button = new MaterialButton(ctx);
        button.setAllCaps(false);
        button.setTextSize(16);
        button.setBackgroundTintList(ContextCompat.getColorStateList(ctx, R.color.um_green));
        button.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
        button.setCornerRadius(dp(ctx, 16));
        button.setText(GamificationManager.loadProgress(ctx).getDrillCount(type) > 0
                ? "✅ Practise again (+" + PointsRules.DRILL_REPEAT + " points)"
                : "✅ Mark drill as completed (+" + PointsRules.DRILL_FIRST_COMPLETION + " points)");

        button.setOnClickListener(v -> {
            button.setEnabled(false);
            button.setText("✅ Drill completed!");
            showOutcome(ctx, GamificationManager.onDrillCompleted(ctx, type));
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, 20);
        content.addView(button, lp);
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}