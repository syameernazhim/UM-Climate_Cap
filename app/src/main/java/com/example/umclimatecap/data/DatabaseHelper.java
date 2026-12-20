package com.example.umclimatecap.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Local SQLite database for UM ClimateCap.
 * Use DatabaseHelper.getInstance(context) everywhere. Do NOT call new DatabaseHelper(...)
 * and do NOT call db.close() - SQLiteOpenHelper manages one shared connection.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "climate_cap.db";
    private static final int DATABASE_VERSION = 2;

    // Table names
    public static final String TABLE_USER = "user_profile";
    public static final String TABLE_QUIZ_SCORES = "quiz_scores";
    public static final String TABLE_BADGES = "badges";
    public static final String TABLE_SURVEY = "survey_responses";

    // User table columns
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_POINTS = "total_points";
    public static final String COLUMN_STREAK = "current_streak";
    public static final String COLUMN_LAST_ACTIVE = "last_active_date";

    // Quiz scores table columns
    public static final String COLUMN_QUIZ_ID = "quiz_id";
    public static final String COLUMN_MODULE_ID = "module_id";
    public static final String COLUMN_SCORE = "score";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    // Badges table columns
    public static final String COLUMN_BADGE_ID = "badge_id";
    public static final String COLUMN_BADGE_NAME = "badge_name";
    public static final String COLUMN_UNLOCKED_DATE = "unlocked_date";

    // Survey table columns
    public static final String COLUMN_SURVEY_TYPE = "survey_type"; // "baseline" or "followup"

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USER + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT, "
                + COLUMN_POINTS + " INTEGER DEFAULT 0, "
                + COLUMN_STREAK + " INTEGER DEFAULT 0, "
                + COLUMN_LAST_ACTIVE + " TEXT)");

        // Module 1 integration
        db.execSQL("CREATE TABLE " + TABLE_QUIZ_SCORES + "("
                + COLUMN_QUIZ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_ID + " INTEGER, "
                + COLUMN_MODULE_ID + " TEXT, "
                + COLUMN_SCORE + " INTEGER, "
                + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)");

        // Module 3 integration
        db.execSQL("CREATE TABLE " + TABLE_BADGES + "("
                + COLUMN_BADGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_ID + " INTEGER, "
                + COLUMN_BADGE_NAME + " TEXT, "
                + COLUMN_UNLOCKED_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_badges_unique ON "
                + TABLE_BADGES + "(" + COLUMN_USER_ID + ", " + COLUMN_BADGE_NAME + ")");

        // Module 5 analytics
        db.execSQL("CREATE TABLE " + TABLE_SURVEY + "("
                + "survey_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "knowledge_score INTEGER, "
                + "attitude_score INTEGER, "
                + "practice_score INTEGER, "
                + COLUMN_SURVEY_TYPE + " TEXT DEFAULT 'baseline', "
                + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)");

        // Single local user (id = 1). Starts empty so testers do not see fake progress.
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, "UM Student");
        values.put(COLUMN_POINTS, 0);
        values.put(COLUMN_STREAK, 0);
        values.putNull(COLUMN_LAST_ACTIVE);
        db.insert(TABLE_USER, null, values);
    }

    /**
     * Step-by-step migrations. NEVER drop tables here - that wipes user data.
     * To change the schema: raise DATABASE_VERSION and add an "if (oldVersion < N)" block.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_SURVEY + " ADD COLUMN "
                    + COLUMN_SURVEY_TYPE + " TEXT DEFAULT 'baseline'");
            // Remove any duplicate badges before adding the unique index
            db.execSQL("DELETE FROM " + TABLE_BADGES + " WHERE " + COLUMN_BADGE_ID
                    + " NOT IN (SELECT MIN(" + COLUMN_BADGE_ID + ") FROM " + TABLE_BADGES
                    + " GROUP BY " + COLUMN_USER_ID + ", " + COLUMN_BADGE_NAME + ")");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_badges_unique ON "
                    + TABLE_BADGES + "(" + COLUMN_USER_ID + ", " + COLUMN_BADGE_NAME + ")");
        }
    }

    // ==========================================
    // REUSABLE HELPER METHODS FOR OTHER MODULES
    // ==========================================

    // 1. Add points (Module 1 quizzes / Module 3 gamification). Atomic single UPDATE.
    public boolean addPoints(int pointsToAdd) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_USER + " SET " + COLUMN_POINTS + " = "
                        + COLUMN_POINTS + " + ? WHERE " + COLUMN_USER_ID + " = 1",
                new Object[]{pointsToAdd});
        return true;
    }

    // 2. Save quiz score (Module 1)
    public boolean saveQuizScore(String moduleId, int score) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, 1);
        values.put(COLUMN_MODULE_ID, moduleId);
        values.put(COLUMN_SCORE, score);
        return getWritableDatabase().insert(TABLE_QUIZ_SCORES, null, values) != -1;
    }

    // 3. Unlock badge (Module 3). Returns true only if newly unlocked, false if already owned.
    public boolean unlockBadge(String badgeName) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, 1);
        values.put(COLUMN_BADGE_NAME, badgeName);
        long result = getWritableDatabase().insertWithOnConflict(
                TABLE_BADGES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return result != -1;
    }

    // 4. Get user stats (Profile and Dashboard UI). Caller must close the cursor.
    public Cursor getUserStats() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_USER_ID + " = 1", null);
    }

    // 5. Save KAP survey response (Module 5). surveyType: "baseline" or "followup".
    public boolean saveSurveyResponse(int knowledge, int attitude, int practice, String surveyType) {
        ContentValues values = new ContentValues();
        values.put("knowledge_score", knowledge);
        values.put("attitude_score", attitude);
        values.put("practice_score", practice);
        values.put(COLUMN_SURVEY_TYPE, surveyType);
        return getWritableDatabase().insert(TABLE_SURVEY, null, values) != -1;
    }

    // Kept so old calls still compile; treated as a baseline survey.
    public boolean saveSurveyResponse(int knowledge, int attitude, int practice) {
        return saveSurveyResponse(knowledge, attitude, practice, "baseline");
    }

    // 6. Daily streak (Module 3). Call once when the app opens or a quiz is completed.
    // Same day -> unchanged. Yesterday -> +1. Missed a day (or first use) -> reset to 1.
    public int updateStreak() {
        SQLiteDatabase db = getWritableDatabase();
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = f.format(new Date());
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -1);
        String yesterday = f.format(c.getTime());

        int streak = 0;
        String last = null;
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_STREAK + ", " + COLUMN_LAST_ACTIVE
                + " FROM " + TABLE_USER + " WHERE " + COLUMN_USER_ID + " = 1", null);
        if (cursor.moveToFirst()) {
            streak = cursor.getInt(0);
            last = cursor.isNull(1) ? null : cursor.getString(1);
        }
        cursor.close();

        if (today.equals(last)) return streak;
        streak = yesterday.equals(last) ? streak + 1 : 1;

        ContentValues values = new ContentValues();
        values.put(COLUMN_STREAK, streak);
        values.put(COLUMN_LAST_ACTIVE, today);
        db.update(TABLE_USER, values, COLUMN_USER_ID + " = ?", new String[]{"1"});
        return streak;
    }

    // Wipes all progress and puts the single local user back to a fresh state.
    public void resetAllData() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_QUIZ_SCORES, null, null);
            db.delete(TABLE_BADGES, null, null);
            db.delete(TABLE_SURVEY, null, null);

            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, "UM Student");
            values.put(COLUMN_POINTS, 0);
            values.put(COLUMN_STREAK, 0);
            values.putNull(COLUMN_LAST_ACTIVE);
            db.update(TABLE_USER, values, COLUMN_USER_ID + " = 1", null);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ==========================================
    // READ METHODS (callers must close cursors)
    // ==========================================

    // Quiz history, newest first
    public Cursor getQuizScores() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_QUIZ_SCORES
                + " WHERE " + COLUMN_USER_ID + " = 1 ORDER BY " + COLUMN_QUIZ_ID + " DESC", null);
    }

    // Number of quizzes completed (for badge rules)
    public int getQuizCount() {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_QUIZ_SCORES + " WHERE " + COLUMN_USER_ID + " = 1", null);
        int count = cursor.moveToFirst() ? cursor.getInt(0) : 0;
        cursor.close();
        return count;
    }

    // Unlocked badges, newest first
    public Cursor getBadges() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_BADGES
                + " WHERE " + COLUMN_USER_ID + " = 1 ORDER BY " + COLUMN_BADGE_ID + " DESC", null);
    }

    // All KAP surveys, oldest first (to chart growth over time)
    public Cursor getSurveyHistory() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_SURVEY + " ORDER BY survey_id ASC", null);
    }
}