package com.example.umclimatecap.gamification;

import java.util.EnumSet;

public class BadgeEvaluator {
    public static EnumSet<Badge> evaluate(UserProgress p) {
        EnumSet<Badge> earned = EnumSet.noneOf(Badge.class);

        if (p.quizzesCompleted >= 1) earned.add(Badge.FIRST_QUIZ);
        if (p.perfectQuizzes >= 1) earned.add(Badge.QUIZ_ACE);
        if (p.quizzesCompleted >= 5) earned.add(Badge.KNOWLEDGE_SEEKER);
        if (p.lessonsCompleted >= 3) earned.add(Badge.FAST_LEARNER);

        if (p.getDrillCount(DrillType.FLOOD) >= 1) earned.add(Badge.FLOOD_READY);
        if (p.getDrillCount(DrillType.HAZE) >= 1) earned.add(Badge.HAZE_READY);
        if (p.hasCompletedAllDrills()) earned.add(Badge.PREPARED_CITIZEN);

        if (p.aiQuestionsAsked >= 10) earned.add(Badge.CURIOUS_MIND);
        if (p.surveysCompleted >= 1) earned.add(Badge.KAP_REPORTER);

        int best = p.bestStreak();
        if (best >= 3) earned.add(Badge.STREAK_3);
        if (best >= 7) earned.add(Badge.STREAK_7);
        if (best >= 14) earned.add(Badge.STREAK_14);

        if (p.totalPoints >= 100) earned.add(Badge.POINTS_100);
        if (p.totalPoints >= 500) earned.add(Badge.POINTS_500);

        return earned;
    }
}
