package com.example.umclimatecap.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

    public class DatabaseHelper extends SQLiteOpenHelper {

        private static final String DATABASE_NAME = "climate_cap.db";
        private static final int DATABASE_VERSION = 1;

        // Table Names
        public static final String TABLE_USER = "user_profile";
        public static final String TABLE_QUIZ_SCORES = "quiz_scores";
        public static final String TABLE_BADGES = "badges";
        public static final String TABLE_SURVEY = "survey_responses";

        // User Table Columns
        public static final String COLUMN_USER_ID = "id";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_POINTS = "total_points";
        public static final String COLUMN_STREAK = "current_streak";
        public static final String COLUMN_LAST_ACTIVE = "last_active_date";

        // Quiz Scores Table Columns
        public static final String COLUMN_QUIZ_ID = "quiz_id";
        public static final String COLUMN_MODULE_ID = "module_id";
        public static final String COLUMN_SCORE = "score";
        public static final String COLUMN_TIMESTAMP = "timestamp";

        // Badges Table Columns
        public static final String COLUMN_BADGE_ID = "badge_id";
        public static final String COLUMN_BADGE_NAME = "badge_name";
        public static final String COLUMN_UNLOCKED_DATE = "unlocked_date";

        public DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            // Create User Profile Table
            String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + "("
                    + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_USERNAME + " TEXT, "
                    + COLUMN_POINTS + " INTEGER DEFAULT 0, "
                    + COLUMN_STREAK + " INTEGER DEFAULT 0, "
                    + COLUMN_LAST_ACTIVE + " TEXT" + ")";
            db.execSQL(CREATE_USER_TABLE);

            // Create Quiz Scores Table (Module 1 integration)
            String CREATE_QUIZ_TABLE = "CREATE TABLE " + TABLE_QUIZ_SCORES + "("
                    + COLUMN_QUIZ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_USER_ID + " INTEGER, "
                    + COLUMN_MODULE_ID + " TEXT, "
                    + COLUMN_SCORE + " INTEGER, "
                    + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";
            db.execSQL(CREATE_QUIZ_TABLE);

            // Create Badges Table (Module 3 integration)
            String CREATE_BADGES_TABLE = "CREATE TABLE " + TABLE_BADGES + "("
                    + COLUMN_BADGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_USER_ID + " INTEGER, "
                    + COLUMN_BADGE_NAME + " TEXT, "
                    + COLUMN_UNLOCKED_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";
            db.execSQL(CREATE_BADGES_TABLE);

            // Create KAP Survey Table (Module 5 analytics)
            String CREATE_SURVEY_TABLE = "CREATE TABLE " + TABLE_SURVEY + "("
                    + "survey_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "knowledge_score INTEGER, "
                    + "attitude_score INTEGER, "
                    + "practice_score INTEGER, "
                    + COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";
            db.execSQL(CREATE_SURVEY_TABLE);

            // Insert a default UM student user record upon creation
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, "UM Student");
            values.put(COLUMN_POINTS, 50);
            values.put(COLUMN_STREAK, 3);
            values.put(COLUMN_LAST_ACTIVE, "2026-11-14");
            db.insert(TABLE_USER, null, values);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZ_SCORES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_BADGES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SURVEY);
            onCreate(db);
        }

        // ==========================================
        // REUSABLE HELPER METHODS FOR OTHER MODULES
        // ==========================================

        // 1. Add Points (Called by Module 3 Gamification / Module 1 Quizzes)
        public boolean addPoints(int pointsToAdd) {
            SQLiteDatabase db = this.getWritableDatabase();
            Cursor cursor = db.rawQuery("SELECT " + COLUMN_POINTS + " FROM " + TABLE_USER + " WHERE " + COLUMN_USER_ID + "=1", null);
            int currentPoints = 0;
            if (cursor.moveToFirst()) {
                currentPoints = cursor.getInt(0);
            }
            cursor.close();

            int newTotal = currentPoints + pointsToAdd;
            ContentValues values = new ContentValues();
            values.put(COLUMN_POINTS, newTotal);

            int rows = db.update(TABLE_USER, values, COLUMN_USER_ID + " = ?", new String[]{"1"});
            db.close();
            return rows > 0;
        }

        // 2. Save Quiz Score (Called by Module 1 Micro-learning)
        public boolean saveQuizScore(String moduleId, int score) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, 1);
            values.put(COLUMN_MODULE_ID, moduleId);
            values.put(COLUMN_SCORE, score);

            long result = db.insert(TABLE_QUIZ_SCORES, null, values);
            db.close();
            return result != -1;
        }

        // 3. Unlock Badge (Called by Module 3 Gamification)
        public boolean unlockBadge(String badgeName) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, 1);
            values.put(COLUMN_BADGE_NAME, badgeName);

            long result = db.insert(TABLE_BADGES, null, values);
            db.close();
            return result != -1;
        }

        // 4. Get User Stats (Called by Daus for Profile & Dashboard UI)
        public Cursor getUserStats() {
            SQLiteDatabase db = this.getReadableDatabase();
            return db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_USER_ID + "=1", null);
        }

        // 5. Save KAP Survey Response (Module 5 Analytics)
        public boolean saveSurveyResponse(int knowledge, int attitude, int practice) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("knowledge_score", knowledge);
            values.put("attitude_score", attitude);
            values.put("practice_score", practice);

            long result = db.insert(TABLE_SURVEY, null, values);
            db.close();
            return result != -1;
        }
    }

