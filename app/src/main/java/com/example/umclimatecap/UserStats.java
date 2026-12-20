package com.example.umclimatecap;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.umclimatecap.data.DatabaseHelper;

public class UserStats {

    public final String username;
    public final int points;
    public final int streak;
    public final int completedQuizzes;

    private UserStats(String username, int points, int streak, int completedQuizzes) {
        this.username = username;
        this.points = points;
        this.streak = streak;
        this.completedQuizzes = completedQuizzes;
    }

    public static UserStats load(Context ctx) {
        DatabaseHelper helper = DatabaseHelper.getInstance(ctx);
        Cursor c = null;
        Cursor q = null;
        try {
            String name = "UM Student";
            int points = 0;
            int streak = 0;
            int quizzes = 0;

            c = helper.getUserStats();
            if (c != null && c.moveToFirst()) {
                name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
                points = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_POINTS));
                streak = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STREAK));
            }

            // Different quizzes finished (retaking one does not count twice)
            SQLiteDatabase db = helper.getReadableDatabase();
            q = db.rawQuery(
                    "SELECT COUNT(DISTINCT " + DatabaseHelper.COLUMN_MODULE_ID + ") FROM "
                            + DatabaseHelper.TABLE_QUIZ_SCORES
                            + " WHERE " + DatabaseHelper.COLUMN_USER_ID + " = 1", null);
            if (q.moveToFirst()) {
                quizzes = q.getInt(0);
            }
            return new UserStats(name, points, streak, quizzes);
        } finally {
            if (c != null) c.close();
            if (q != null) q.close();
            // don't close the helper: it's shared with the rest of the app
        }
    }
}