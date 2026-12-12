package com.example.umclimatecap.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.Cursor;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Instrumented tests for DatabaseHelper (run on an emulator or device).
 * NOTE: these tests reset the app's local database, so progress stored in the app
 * on that emulator is cleared each time they run.
 */
@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {

    private DatabaseHelper helper;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        helper = DatabaseHelper.getInstance(context);
        // Reset to a clean state: no scores, badges or surveys; user at 0 points / 0 streak.
        helper.getWritableDatabase().execSQL("DELETE FROM " + DatabaseHelper.TABLE_QUIZ_SCORES);
        helper.getWritableDatabase().execSQL("DELETE FROM " + DatabaseHelper.TABLE_BADGES);
        helper.getWritableDatabase().execSQL("DELETE FROM " + DatabaseHelper.TABLE_SURVEY);
        helper.getWritableDatabase().execSQL("UPDATE " + DatabaseHelper.TABLE_USER
                + " SET " + DatabaseHelper.COLUMN_POINTS + " = 0, "
                + DatabaseHelper.COLUMN_STREAK + " = 0, "
                + DatabaseHelper.COLUMN_LAST_ACTIVE + " = NULL WHERE "
                + DatabaseHelper.COLUMN_USER_ID + " = 1");
    }

    // ---------- helpers ----------

    private int readInt(String column) {
        Cursor c = helper.getUserStats();
        try {
            assertTrue("User row should exist", c.moveToFirst());
            return c.getInt(c.getColumnIndexOrThrow(column));
        } finally {
            c.close();
        }
    }

    private String dateDaysAgo(int daysAgo) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return f.format(cal.getTime());
    }

    private void setStreakState(int streak, String lastActiveDate) {
        helper.getWritableDatabase().execSQL("UPDATE " + DatabaseHelper.TABLE_USER
                        + " SET " + DatabaseHelper.COLUMN_STREAK + " = ?, "
                        + DatabaseHelper.COLUMN_LAST_ACTIVE + " = ? WHERE "
                        + DatabaseHelper.COLUMN_USER_ID + " = 1",
                new Object[]{streak, lastActiveDate});
    }

    private int count(Cursor c) {
        try {
            return c.getCount();
        } finally {
            c.close();
        }
    }

    // ---------- tests ----------

    @Test
    public void newUser_startsWithZeroPointsAndStreak() {
        assertEquals(0, readInt(DatabaseHelper.COLUMN_POINTS));
        assertEquals(0, readInt(DatabaseHelper.COLUMN_STREAK));
    }

    @Test
    public void addPoints_accumulatesAcrossCalls() {
        assertTrue(helper.addPoints(10));
        assertTrue(helper.addPoints(5));
        assertEquals(15, readInt(DatabaseHelper.COLUMN_POINTS));
    }

    @Test
    public void unlockBadge_onlyUnlocksOnce() {
        assertTrue("First unlock should succeed", helper.unlockBadge("Novice Recycler"));
        assertFalse("Second unlock of the same badge should be ignored",
                helper.unlockBadge("Novice Recycler"));
        assertEquals(1, count(helper.getBadges()));
    }

    @Test
    public void unlockBadge_differentBadgesAreBothStored() {
        assertTrue(helper.unlockBadge("Novice Recycler"));
        assertTrue(helper.unlockBadge("Flood Ready"));
        assertEquals(2, count(helper.getBadges()));
    }

    @Test
    public void saveQuizScore_savesRowAndCountIncreases() {
        assertEquals(0, helper.getQuizCount());
        assertTrue(helper.saveQuizScore("plastic_free", 8));
        assertEquals(1, helper.getQuizCount());
        assertTrue(helper.saveQuizScore("flood_safety", 6));
        assertEquals(2, helper.getQuizCount());
    }

    @Test
    public void updateStreak_firstUseIsOne_andSameDayDoesNotChange() {
        assertEquals(1, helper.updateStreak());
        assertEquals(1, helper.updateStreak());
        assertEquals(1, readInt(DatabaseHelper.COLUMN_STREAK));
    }

    @Test
    public void updateStreak_consecutiveDayIncrements() {
        setStreakState(3, dateDaysAgo(1));
        assertEquals(4, helper.updateStreak());
    }

    @Test
    public void updateStreak_missedDayResetsToOne() {
        setStreakState(5, dateDaysAgo(3));
        assertEquals(1, helper.updateStreak());
    }

    @Test
    public void saveSurveyResponse_storesTypeAndKeepsOrder() {
        assertTrue(helper.saveSurveyResponse(3, 4, 5, "baseline"));
        assertTrue(helper.saveSurveyResponse(4, 4, 5, "followup"));

        Cursor c = helper.getSurveyHistory();
        try {
            assertEquals(2, c.getCount());
            int typeCol = c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SURVEY_TYPE);
            assertTrue(c.moveToFirst());
            assertEquals("baseline", c.getString(typeCol));
            assertTrue(c.moveToNext());
            assertEquals("followup", c.getString(typeCol));
        } finally {
            c.close();
        }
    }

    @Test
    public void saveSurveyResponse_oldThreeArgumentMethodIsBaseline() {
        assertTrue(helper.saveSurveyResponse(2, 3, 4));
        Cursor c = helper.getSurveyHistory();
        try {
            assertTrue(c.moveToFirst());
            assertEquals("baseline",
                    c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SURVEY_TYPE)));
        } finally {
            c.close();
        }
    }
}
