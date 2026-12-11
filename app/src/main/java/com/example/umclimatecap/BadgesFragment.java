package com.example.umclimatecap;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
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
import com.example.umclimatecap.gamification.BadgeTier;
import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.LevelCalculator;
import com.example.umclimatecap.gamification.UserProgress;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Module 3 (Adif): personal achievement summary dashboard.
 * Shows level, points progress, login and quiz streaks, and every badge as a
 * medal grouped by tier (Platinum, Gold, Silver, Bronze). Unlocked medals are
 * shiny in the tier colour; locked ones are a dashed circle with a lock.
 * Tap a medal to see how to earn it. Lives inside ProfileFragment.
 */
public class BadgesFragment extends Fragment {

    private static final int COLUMNS = 3;
    private static final BadgeTier[] TIER_ORDER = {
            BadgeTier.PLATINUM, BadgeTier.GOLD, BadgeTier.SILVER, BadgeTier.BRONZE
    };

    private TextView tvLevelLabel;
    private TextView tvLevelName;
    private TextView tvLevelNext;
    private ProgressBar progressLevel;
    private TextView tvLoginStreak;
    private TextView tvQuizStreak;
    private TextView tvBestStreak;
    private TextView tvBadgeCount;
    private LinearLayout badgesSections;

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
        badgesSections = view.findViewById(R.id.badges_sections);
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

        // Badges: one section per tier, highest tier first
        tvBadgeCount.setText(unlocked.size() + " of " + Badge.values().length + " badges unlocked");
        badgesSections.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        for (BadgeTier tier : TIER_ORDER) {
            List<Badge> inTier = new ArrayList<>();
            int unlockedInTier = 0;
            for (Badge b : Badge.values()) {
                if (b.getTier() == tier) {
                    inTier.add(b);
                    if (unlocked.contains(b)) unlockedInTier++;
                }
            }
            if (inTier.isEmpty()) continue;

            addSectionHeader(inflater, tier, unlockedInTier, inTier.size());
            addBadgeGrid(inflater, inTier, unlocked);
        }
    }

    private void addSectionHeader(LayoutInflater inflater, BadgeTier tier, int unlockedCount, int total) {
        View header = inflater.inflate(R.layout.item_badge_section, badgesSections, false);

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(tier.getColor());
        header.findViewById(R.id.view_section_dot).setBackground(dot);

        ((TextView) header.findViewById(R.id.tv_section_name)).setText(tier.getLabel());
        ((TextView) header.findViewById(R.id.tv_section_count)).setText(unlockedCount + " / " + total);
        badgesSections.addView(header);
    }

    private void addBadgeGrid(LayoutInflater inflater, List<Badge> badges, EnumSet<Badge> unlocked) {
        Context ctx = requireContext();
        int gap = dp(10);
        LinearLayout row = null;

        for (int i = 0; i < badges.size(); i++) {
            if (i % COLUMNS == 0) {
                row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) rowLp.topMargin = gap;
                badgesSections.addView(row, rowLp);
            }

            Badge badge = badges.get(i);
            boolean isUnlocked = unlocked.contains(badge);
            View tile = inflater.inflate(R.layout.item_badge_title, row, false);

            TextView medal = tile.findViewById(R.id.tv_medal);
            medal.setText(isUnlocked ? badge.getIcon() : "🔒");
            medal.setTextSize(isUnlocked ? 28 : 20);
            medal.setBackground(isUnlocked ? shinyMedal(badge.getTier()) : lockedMedal());
            medal.setAlpha(isUnlocked ? 1f : 0.6f);

            TextView name = tile.findViewById(R.id.tv_tile_name);
            name.setText(badge.getDisplayName());
            name.setTextColor(isUnlocked ? 0xFFFFFFFF : 0xFF6B6B6B);

            // Unlocked: the whole tile lights up in the tier colour
            if (isUnlocked) {
                BadgeTier tier = badge.getTier();
                ((MaterialCardView) tile).setStrokeColor(tier.getColor());
                ((MaterialCardView) tile).setStrokeWidth(dp(2));
                tile.findViewById(R.id.tile_content).setBackground(litTile(tier));
            }

            tile.setOnClickListener(v -> showBadgeDetails(badge, isUnlocked));

            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tile.getLayoutParams();
            if (i % COLUMNS != 0) lp.setMarginStart(gap);
            row.addView(tile, lp);
        }

        // Fill the last row with empty space so tiles keep the same width.
        int leftover = badges.size() % COLUMNS;
        if (row != null && leftover != 0) {
            for (int i = leftover; i < COLUMNS; i++) {
                View spacer = new View(ctx);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 0, 1f);
                lp.setMarginStart(gap);
                row.addView(spacer, lp);
            }
        }
    }

    /** Shiny round medal: radial gradient in the tier colours with a dark ring. */
    private GradientDrawable shinyMedal(BadgeTier tier) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        d.setColors(new int[]{tier.getHighlightColor(), tier.getColor(), tier.getShadowColor()});
        d.setGradientCenter(0.35f, 0.3f);
        d.setGradientRadius(dp(40));
        d.setStroke(dp(3), 0x66000000);
        return d;
    }

    /** Glowing tile background for an unlocked badge: tier colour fading to dark. */
    private GradientDrawable litTile(BadgeTier tier) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{tier.getTileTopColor(), tier.getTileBottomColor()});
        d.setCornerRadius(dp(16));
        return d;
    }

    /** Empty dashed circle for a badge that is not unlocked yet. */
    private GradientDrawable lockedMedal() {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(0xFF1E1E1E);
        d.setStroke(dp(2), 0xFF3A3A3A, dp(4), dp(3));
        return d;
    }

    private void showBadgeDetails(Badge badge, boolean isUnlocked) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle((isUnlocked ? badge.getIcon() : "🔒") + "  " + badge.getDisplayName())
                .setMessage(badge.getTier().getLabel() + " badge\n\n"
                        + (isUnlocked ? "✅ Unlocked!\n\n" : "How to earn it:\n")
                        + badge.getDescription())
                .setPositiveButton("OK", null)
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}