package com.example.umclimatecap;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class ProgressManager {

    private static final String PREFS = "um_climate_progress";
    private static final String KEY_DONE = "completed_lessons";
    private static final String KEY_LAST_ID = "last_learning_id";
    private static final String KEY_LAST_TITLE = "last_learning_title";
    private static final String KEY_LAST_TYPE = "last_learning_type";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Call when the user finishes a lesson. lessonId must be unique, e.g. "lesson_plastic_free". */
    public static void markCompleted(Context ctx, String lessonId) {
        Set<String> done = new HashSet<>(prefs(ctx).getStringSet(KEY_DONE, new HashSet<>()));
        done.add(lessonId);
        prefs(ctx).edit().putStringSet(KEY_DONE, done).apply();
    }

    public static int getCompletedCount(Context ctx) {
        return prefs(ctx).getStringSet(KEY_DONE, new HashSet<>()).size();
    }

    /** Call when the user opens a lesson. Remembers it for the Home "Continue Learning" card. */
    public static void setLastLearning(Context ctx, String id, String title, String type) {
        prefs(ctx).edit()
                .putString(KEY_LAST_ID, id)
                .putString(KEY_LAST_TITLE, title)
                .putString(KEY_LAST_TYPE, type)
                .apply();
    }

    public static boolean hasLastLearning(Context ctx) {
        return prefs(ctx).getString(KEY_LAST_ID, null) != null;
    }

    public static String getLastId(Context ctx) {
        return prefs(ctx).getString(KEY_LAST_ID, null);
    }

    public static String getLastTitle(Context ctx) {
        return prefs(ctx).getString(KEY_LAST_TITLE, "");
    }

    public static String getLastType(Context ctx) {
        return prefs(ctx).getString(KEY_LAST_TYPE, "Lesson");
    }
}