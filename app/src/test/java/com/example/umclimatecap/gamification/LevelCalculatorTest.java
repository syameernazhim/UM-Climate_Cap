package com.example.umclimatecap.gamification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LevelCalculatorTest {

    @Test
    public void zeroPoints_isSeedling() {
        LevelCalculator.LevelInfo l = LevelCalculator.forPoints(0);
        assertEquals(1, l.level);
        assertEquals("Seedling", l.name);
        assertEquals(0, l.progressPercent);
        assertEquals(100, l.pointsToNext);
        assertEquals("Sprout", l.nextName());
    }

    @Test
    public void negativePoints_treatedAsZero() {
        assertEquals(1, LevelCalculator.forPoints(-20).level);
    }

    @Test
    public void boundaries() {
        assertEquals(1, LevelCalculator.forPoints(99).level);
        assertEquals(2, LevelCalculator.forPoints(100).level);
        assertEquals(2, LevelCalculator.forPoints(249).level);
        assertEquals(3, LevelCalculator.forPoints(250).level);
        assertEquals(4, LevelCalculator.forPoints(500).level);
        assertEquals(5, LevelCalculator.forPoints(1000).level);
    }

    @Test
    public void progressInsideLevel() {
        LevelCalculator.LevelInfo l = LevelCalculator.forPoints(175);
        assertEquals("Sprout", l.name);
        assertEquals(50, l.progressPercent);
        assertEquals(75, l.pointsToNext);
    }

    @Test
    public void maxLevel() {
        LevelCalculator.LevelInfo l = LevelCalculator.forPoints(5000);
        assertEquals("Forest Guardian", l.name);
        assertTrue(l.isMaxLevel());
        assertEquals(100, l.progressPercent);
        assertEquals(0, l.pointsToNext);
        assertFalse(l.nextName() != null);
    }
}