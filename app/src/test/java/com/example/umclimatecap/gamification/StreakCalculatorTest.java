package com.example.umclimatecap.gamification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StreakCalculatorTest {

    @Test
    public void epochDay_knownValues() {
        assertEquals(0L, StreakCalculator.toEpochDay("1970-01-01"));
        assertEquals(1L, StreakCalculator.toEpochDay("1970-01-02"));
        assertEquals(19723L, StreakCalculator.toEpochDay("2024-01-01"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void epochDay_invalidThrows() {
        StreakCalculator.toEpochDay("2026-02-30");
    }

    @Test
    public void firstEverActivity_startsStreakAtOne() {
        StreakCalculator.Result r = StreakCalculator.onActivity(null, 0, "2026-11-26");
        assertEquals(1, r.streak);
        assertTrue(r.newDay);
    }

    @Test
    public void sameDay_doesNotChangeStreak() {
        StreakCalculator.Result r = StreakCalculator.onActivity("2026-11-26", 4, "2026-11-26");
        assertEquals(4, r.streak);
        assertFalse(r.newDay);
    }

    @Test
    public void nextDay_incrementsStreak() {
        StreakCalculator.Result r = StreakCalculator.onActivity("2026-11-25", 4, "2026-11-26");
        assertEquals(5, r.streak);
        assertTrue(r.newDay);
    }

    @Test
    public void missedDay_resetsToOne() {
        StreakCalculator.Result r = StreakCalculator.onActivity("2026-11-24", 9, "2026-11-26");
        assertEquals(1, r.streak);
        assertTrue(r.newDay);
    }

    @Test
    public void crossesMonthAndYearBoundaries() {
        assertEquals(6, StreakCalculator.onActivity("2026-12-31", 5, "2027-01-01").streak);
        assertEquals(3, StreakCalculator.onActivity("2028-02-28", 2, "2028-02-29").streak);
        assertEquals(4, StreakCalculator.onActivity("2028-02-29", 3, "2028-03-01").streak);
    }

    @Test
    public void clockMovedBackwards_keepsStreakAndIsNotNewDay() {
        StreakCalculator.Result r = StreakCalculator.onActivity("2026-11-30", 6, "2026-11-26");
        assertEquals(6, r.streak);
        assertFalse(r.newDay);
    }

    @Test
    public void garbageStoredDate_treatedAsFirstActivity() {
        StreakCalculator.Result r = StreakCalculator.onActivity("", 3, "2026-11-26");
        assertEquals(1, r.streak);
        assertTrue(r.newDay);
    }

    @Test
    public void effectiveStreak_showsZeroWhenStale() {
        assertEquals(3, StreakCalculator.effectiveStreak("2026-11-26", 3, "2026-11-26"));
        assertEquals(3, StreakCalculator.effectiveStreak("2026-11-25", 3, "2026-11-26"));
        assertEquals(0, StreakCalculator.effectiveStreak("2026-11-24", 3, "2026-11-26"));
        assertEquals(0, StreakCalculator.effectiveStreak(null, 3, "2026-11-26"));
    }

    @Test
    public void todayString_hasExpectedFormat() {
        String s = StreakCalculator.todayString();
        assertEquals(10, s.length());
        StreakCalculator.toEpochDay(s);
    }
}