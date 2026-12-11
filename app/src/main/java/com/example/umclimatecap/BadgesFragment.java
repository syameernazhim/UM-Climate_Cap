package com.example.umclimatecap;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.gamification.Badge;
import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.LevelCalculator;
import com.example.umclimatecap.gamification.UserProgress;

import java.util.EnumSet;

/**
 * Module 3 (Adif): personal achievement summary dashboard.
 * Shows level, points progress, login and quiz streaks, and every badge
 * (unlocked in colour, locked greyed out). Lives inside ProfileFragment.
 */
public class BadgesFragment extends Fragment {

    private TextView tvLevelLabel;
    private TextView tvLevelName;
    private TextView tvLevelNext;
    private ProgressBar progressLevel;
    private TextView tvLoginStreak;
    private TextView tvQuizStreak;
    private TextView tvBestStreak;
    private TextView tvBadgeCount;
    private LinearLayout badgesList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_badges, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvLevelLabel = view.findViewById(R.id.tv_level_label);
        tvLevelName = view.findViewById(R.id.tv_level_name);
        tvLevelNext = view.findViewById(R.id.tv_level_next);
        progressLevel = view.findViewById(R.id.progress_level);
        tvLoginStreak = view.findViewById(R.id.tv_login_streak);
        tvQuizStreak = view.findViewById(R.id.tv_quiz_streak);
        tvBestStreak = view.findViewById(R.id.tv_best_streak);
        tvBadgeCount = view.findViewById(R.id.tv_badge_count);
        badgesList = view.findViewById(R.id.badges_list);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh every time the Profile tab is shown, so new points and badges appear.
        refresh();
    }

    private void refresh() {
        Context ctx = requireContext();

        // Catch any badge earned since the last check (e.g. a KAP survey).
        GamificationManager.checkBadges(ctx);

        UserProgress progress = GamificationManager.loadProgress(ctx);
        EnumSet<Badge> unlocked = GamificationManager.getUnlockedBadges(ctx);

        // Level
        LevelCalculator.LevelInfo level = LevelCalculator.forPoints(progress.totalPoints);
        tvLevelLabel.setText("LEVEL " + level.level + "  ·  " + progress.totalPoints + " POINTS");
        tvLevelName.setText(level.name);
        progressLevel.setProgress(level.progressPercent);
        tvLevelNext.setText(level.isMaxLevel()
                ? "Top level reached. Well done, Ambassador!"
                : level.pointsToNext + " points to " + level.nextName());

        // Streaks
        tvLoginStreak.setText("🔥 " + progress.currentStreak);
        tvQuizStreak.setText("📚 " + GamificationManager.getQuizStreak(ctx));
        tvBestStreak.setText("🏆 " + progress.bestStreak());

        // Badges
        tvBadgeCount.setText(unlocked.size() + " of " + Badge.values().length + " badges unlocked");
        badgesList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        for (Badge badge : Badge.values()) {
            View row = inflater.inflate(R.layout.item_badge, badgesList, false);
            boolean isUnlocked = unlocked.contains(badge);

            ((TextView) row.findViewById(R.id.tv_badge_icon))
                    .setText(isUnlocked ? badge.getIcon() : "🔒");
            ((TextView) row.findViewById(R.id.tv_badge_name)).setText(badge.getDisplayName());
            ((TextView) row.findViewById(R.id.tv_badge_description)).setText(badge.getDescription());
            ((TextView) row.findViewById(R.id.tv_badge_tier)).setText(badge.getTier().getLabel());

            row.setAlpha(isUnlocked ? 1f : 0.45f);
            badgesList.addView(row);
        }
    }
}