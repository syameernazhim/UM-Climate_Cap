package com.example.umclimatecap.gamification;

import java.util.EnumSet;

/**
 * Pure rules: given the user's progress, which badges have they earned?
 * No Android code here, so it is fully unit-tested (BadgeEvaluatorTest).
 */
public class BadgeEvaluator {

    /** Other badges needed to become a "UM Sustainability Ambassador". */
    public static final int AMBASSADOR_BADGES_NEEDED = 10;

    public static EnumSet<Badge> evaluate(UserProgress p) {
        EnumSet<Badge> earned = EnumSet.noneOf(Badge.class);

        if (p.quizzesCompleted >= 1) earned.add(Badge.NOVICE_RECYCLER);
        if (p.perfectQuizzes >= 1) earned.add(Badge.QUIZ_ACE);
        if (p.quizzesCompleted >= 5) earned.add(Badge.KNOWLEDGE_SEEKER);
        if (p.lessonsCompleted >= 2) earned.add(Badge.FAST_LEARNER);

        if (p.getDrillCount(DrillType.FLOOD) >= 1) earned.add(Badge.FLOOD_READY);
        if (p.getDrillCount(DrillType.FIRE) >= 1) earned.add(Badge.FIRE_SAFE);
        if (p.getDrillCount(DrillType.EARTHQUAKE) >= 1) earned.add(Badge.QUAKE_READY);
        if (p.hasCompletedAllDrills()) earned.add(Badge.PREPARED_CITIZEN);

        if (p.aiQuestionsAsked >= 10) earned.add(Badge.CURIOUS_MIND);
        if (p.surveysCompleted >= 1) earned.add(Badge.KAP_REPORTER);

        int best = p.bestStreak();
        if (best >= 3) earned.add(Badge.STREAK_3);
        if (best >= 7) earned.add(Badge.STREAK_7);
        if (best >= 14) earned.add(Badge.STREAK_14);

        if (p.totalPoints >= 100) earned.add(Badge.POINTS_100);
        if (p.totalPoints >= 500) earned.add(Badge.POINTS_500);

        // Top tier: checked last because it counts the badges above.
        if (earned.size() >= AMBASSADOR_BADGES_NEEDED) earned.add(Badge.ECO_AMBASSADOR);

        return earned;
    }
}