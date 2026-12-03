package com.example.umclimatecap.gamification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PointsRulesTest {

    @Test
    public void quizPercent_handlesEdgeCases() {
        assertEquals(100, PointsRules.quizPercent(5, 5));
        assertEquals(60, PointsRules.quizPercent(3, 5));
        assertEquals(0, PointsRules.quizPercent(0, 5));
        assertEquals(0, PointsRules.quizPercent(3, 0));
        assertEquals(100, PointsRules.quizPercent(9, 5));
        assertEquals(0, PointsRules.quizPercent(-2, 5));
    }

    @Test
    public void quizPoints() {
        assertEquals(30, PointsRules.quizPoints(5, 5));
        assertEquals(16, PointsRules.quizPoints(3, 5));
        assertEquals(10, PointsRules.quizPoints(0, 5));
    }

    @Test
    public void perfect_requiresQuestions() {
        assertTrue(PointsRules.isPerfect(5, 5));
        assertFalse(PointsRules.isPerfect(4, 5));
        assertFalse(PointsRules.isPerfect(0, 0));
    }
}
