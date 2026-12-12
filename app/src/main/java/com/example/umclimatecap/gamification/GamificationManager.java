package com.example.umclimatecap.gamification;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;

import com.example.umclimatecap.data.DatabaseHelper;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Module 3: the one place other modules call when the user does something.
 *
 * Points, the daily streak and unlocked badges are saved in Afifi's SQLite
 * database (user_profile and badges tables, via DatabaseHelper).
 * Extra counters that the database has no column for (drills, lessons, AI
 * questions, perfect quizzes, quiz streak, longest streak) are kept in
 * SharedPreferences, so the database schema does not need to change.
 *
 * Every public method returns an Outcome so the screen can show what changed.
 */
public final class GamificationManager {

    private static final String PREFS = "um_climate_gamification";
    private static final String KEY_LONGEST_STREAK = "longest_streak";
    private static final String KEY_PERFECT_QUIZZES = "perfect_quizzes";
    private static final String KEY_QUIZ_STREAK = "quiz_streak";
    private static final String KEY_LAST_QUIZ_DATE = "last_quiz_date";
    private static final String KEY_LONGEST_QUIZ_STREAK = "longest_quiz_streak";
    private static final String KEY_LESSONS_READ = "lessons_read";
    private static final String KEY_DRILL_PREFIX = "drill_";
    private static final String KEY_AI_QUESTIONS = "ai_questions";
    private static final String KEY_AI_REWARD_DATE = "ai_reward_date";
    private static final String KEY_AI_REWARDS_TODAY = "ai_rewards_today";

    private GamificationManager() {
    }

    /** What happened after an action: points, streak and newly unlocked badges. */
    public static class Outcome {
        public int pointsEarned;
        public int streak;
        public boolean newStreakDay;
        public final List<Badge> newBadges = new ArrayList<>();

        void merge(Outcome other) {
            pointsEarned += other.pointsEarned;
            streak = Math.max(streak, other.streak);
            newStreakDay |= other.newStreakDay;
            newBadges.addAll(other.newBadges);
        }
    }

    // ==========================================
    // EVENTS (call these from other modules)
    // ==========================================

    /** Daily login streak. Call when the app opens (MainActivity). */
    public static Outcome recordDailyActivity(Context ctx) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        Outcome out = new Outcome();

        int storedStreak = 0;
        String lastActive = null;
        Cursor c = db.getUserStats();
        try {
            if (c.moveToFirst()) {
                storedStreak = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STREAK));
                int i = c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_ACTIVE);
                lastActive = c.isNull(i) ? null : c.getString(i);
            }
        } finally {
            c.close();
        }

        StreakCalculator.Result r = StreakCalculator.onActivity(
                lastActive, storedStreak, StreakCalculator.todayString());
        out.streak = r.streak;

        if (r.newDay) {
            // DatabaseHelper.updateStreak() applies the same rule and saves it.
            out.streak = db.updateStreak();
            out.newStreakDay = true;
            db.addPoints(PointsRules.DAILY_ACTIVITY_BONUS);
            out.pointsEarned += PointsRules.DAILY_ACTIVITY_BONUS;
        }

        SharedPreferences prefs = prefs(ctx);
        if (out.streak > prefs.getInt(KEY_LONGEST_STREAK, 0)) {
            prefs.edit().putInt(KEY_LONGEST_STREAK, out.streak).apply();
        }

        out.newBadges.addAll(checkBadges(ctx));
        return out;
    }

    /**
     * Call after a quiz score is saved (QuizFragment). Quiz points are already
     * added by Module 1, so this only handles the quiz streak, counters and badges.
     */
    public static Outcome onQuizCompleted(Context ctx, int correct, int total) {
        SharedPreferences prefs = prefs(ctx);
        SharedPreferences.Editor e = prefs.edit();

        if (PointsRules.isPerfect(correct, total)) {
            e.putInt(KEY_PERFECT_QUIZZES, prefs.getInt(KEY_PERFECT_QUIZZES, 0) + 1);
        }

        StreakCalculator.Result quiz = StreakCalculator.onActivity(
                prefs.getString(KEY_LAST_QUIZ_DATE, null),
                prefs.getInt(KEY_QUIZ_STREAK, 0),
                StreakCalculator.todayString());
        if (quiz.newDay) {
            e.putInt(KEY_QUIZ_STREAK, quiz.streak);
            e.putString(KEY_LAST_QUIZ_DATE, StreakCalculator.todayString());
            if (quiz.streak > prefs.getInt(KEY_LONGEST_QUIZ_STREAK, 0)) {
                e.putInt(KEY_LONGEST_QUIZ_STREAK, quiz.streak);
            }
        }
        e.apply();

        return recordDailyActivity(ctx);
    }

    /** Call when the user opens a micro-lesson's quiz. Points only the first time. */
    public static Outcome onLessonCompleted(Context ctx, String lessonId) {
        SharedPreferences prefs = prefs(ctx);
        Set<String> read = new HashSet<>(prefs.getStringSet(KEY_LESSONS_READ, new HashSet<>()));
        Outcome out = new Outcome();

        if (read.add(lessonId)) {
            prefs.edit().putStringSet(KEY_LESSONS_READ, read).apply();
            DatabaseHelper.getInstance(ctx).addPoints(PointsRules.LESSON_COMPLETED);
            out.pointsEarned = PointsRules.LESSON_COMPLETED;
        }

        out.merge(recordDailyActivity(ctx));
        return out;
    }

    /** Call when the user finishes an emergency drill guide. */
    public static Outcome onDrillCompleted(Context ctx, DrillType type) {
        SharedPreferences prefs = prefs(ctx);
        String key = KEY_DRILL_PREFIX + type.name();
        int count = prefs.getInt(key, 0);
        prefs.edit().putInt(key, count + 1).apply();

        int points = count == 0 ? PointsRules.DRILL_FIRST_COMPLETION : PointsRules.DRILL_REPEAT;
        DatabaseHelper.getInstance(ctx).addPoints(points);

        Outcome out = new Outcome();
        out.pointsEarned = points;
        out.merge(recordDailyActivity(ctx));
        return out;
    }

    /** Call when a question is sent to the AI Tutor. Points are capped per day. */
    public static Outcome onAiQuestionAsked(Context ctx) {
        SharedPreferences prefs = prefs(ctx);
        String today = StreakCalculator.todayString();
        int rewardsToday = today.equals(prefs.getString(KEY_AI_REWARD_DATE, null))
                ? prefs.getInt(KEY_AI_REWARDS_TODAY, 0) : 0;

        Outcome out = new Outcome();
        SharedPreferences.Editor e = prefs.edit()
                .putInt(KEY_AI_QUESTIONS, prefs.getInt(KEY_AI_QUESTIONS, 0) + 1);
        if (rewardsToday < PointsRules.AI_QUESTION_DAILY_CAP) {
            e.putString(KEY_AI_REWARD_DATE, today).putInt(KEY_AI_REWARDS_TODAY, rewardsToday + 1);
            DatabaseHelper.getInstance(ctx).addPoints(PointsRules.AI_QUESTION);
            out.pointsEarned = PointsRules.AI_QUESTION;
        }
        e.apply();

        out.merge(recordDailyActivity(ctx));
        return out;
    }

    // ==========================================
    // READS (for the achievement dashboard)
    // ==========================================

    /** Builds the user's full progress from the database and preferences. */
    public static UserProgress loadProgress(Context ctx) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        SharedPreferences prefs = prefs(ctx);
        UserProgress p = new UserProgress();

        Cursor c = db.getUserStats();
        try {
            if (c.moveToFirst()) {
                p.totalPoints = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_POINTS));
                int stored = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STREAK));
                int i = c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_ACTIVE);
                p.lastActiveDate = c.isNull(i) ? null : c.getString(i);
                p.currentStreak = StreakCalculator.effectiveStreak(
                        p.lastActiveDate, stored, StreakCalculator.todayString());
            }
        } finally {
            c.close();
        }

        p.longestStreak = prefs.getInt(KEY_LONGEST_STREAK, 0);
        p.quizzesCompleted = db.getQuizCount();
        p.perfectQuizzes = prefs.getInt(KEY_PERFECT_QUIZZES, 0);
        p.lessonsCompleted = prefs.getStringSet(KEY_LESSONS_READ, new HashSet<>()).size();
        p.aiQuestionsAsked = prefs.getInt(KEY_AI_QUESTIONS, 0);
        for (DrillType t : DrillType.values()) {
            p.setDrillCount(t, prefs.getInt(KEY_DRILL_PREFIX + t.name(), 0));
        }

        Cursor s = db.getSurveyHistory();
        try {
            p.surveysCompleted = s.getCount();
        } finally {
            s.close();
        }
        return p;
    }

    /** Current quiz streak (0 if the user missed a day). */
    public static int getQuizStreak(Context ctx) {
        SharedPreferences prefs = prefs(ctx);
        return StreakCalculator.effectiveStreak(
                prefs.getString(KEY_LAST_QUIZ_DATE, null),
                prefs.getInt(KEY_QUIZ_STREAK, 0),
                StreakCalculator.todayString());
    }

    public static int getLongestQuizStreak(Context ctx) {
        return prefs(ctx).getInt(KEY_LONGEST_QUIZ_STREAK, 0);
    }

    /** Badges already saved in the badges table. */
    public static EnumSet<Badge> getUnlockedBadges(Context ctx) {
        EnumSet<Badge> unlocked = EnumSet.noneOf(Badge.class);
        Cursor c = DatabaseHelper.getInstance(ctx).getBadges();
        try {
            int i = c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BADGE_NAME);
            while (c.moveToNext()) {
                Badge b = Badge.fromName(c.getString(i));
                if (b != null) unlocked.add(b);
            }
        } finally {
            c.close();
        }
        return unlocked;
    }

    /**
     * Runs the badge rules and saves any badge earned. Returns only the badges
     * that are new, so each one is announced once.
     */
    public static List<Badge> checkBadges(Context ctx) {
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        List<Badge> newlyUnlocked = new ArrayList<>();
        for (Badge b : BadgeEvaluator.evaluate(loadProgress(ctx))) {
            if (db.unlockBadge(b.getDisplayName())) newlyUnlocked.add(b);
        }
        return newlyUnlocked;
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}