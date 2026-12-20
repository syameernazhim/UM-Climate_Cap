package com.example.umclimatecap.gamification;

public class PointsRules {
    public static final int LESSON_COMPLETED = 10;

    public static final int QUIZ_COMPLETED_BASE = 10;
    public static final int QUIZ_PERFECT_BONUS = 10;

    public static final int DRILL_FIRST_COMPLETION = 30;
    public static final int DRILL_REPEAT = 10;

    public static final int AI_QUESTION = 2;
    public static final int AI_QUESTION_DAILY_CAP = 5;

    public static final int SURVEY_COMPLETED = 15;

    public static final int DAILY_ACTIVITY_BONUS = 5;

    public static int quizPercent(int correct, int total) {
        if (total <= 0) return 0;
        int c = Math.max(0, Math.min(correct, total));
        return c * 100 / total;
    }

    public static boolean isPerfect(int correct, int total) {
        return total > 0 && correct >= total;
    }

    public static int quizPoints(int correct, int total) {
        int points = QUIZ_COMPLETED_BASE + quizPercent(correct, total) / 10;
        if (isPerfect(correct, total)) points += QUIZ_PERFECT_BONUS;
        return points;
    }

}
