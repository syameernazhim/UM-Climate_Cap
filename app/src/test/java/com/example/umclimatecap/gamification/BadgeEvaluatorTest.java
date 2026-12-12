package com.example.umclimatecap.gamification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.EnumSet;
import java.util.HashSet;

public class BadgeEvaluatorTest {

    @Test
    public void newUser_earnsNothing() {
        assertTrue(BadgeEvaluator.evaluate(new UserProgress()).isEmpty());
    }

    @Test
    public void firstQuiz_andPerfectQuiz() {
        UserProgress p = new UserProgress();
        p.quizzesCompleted = 1;
        EnumSet<Badge> s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.NOVICE_RECYCLER));
        assertFalse(s.contains(Badge.QUIZ_ACE));

        p.perfectQuizzes = 1;
        assertTrue(BadgeEvaluator.evaluate(p).contains(Badge.QUIZ_ACE));
    }

    @Test
    public void knowledgeSeeker_needsFiveQuizzes() {
        UserProgress p = new UserProgress();
        p.quizzesCompleted = 4;
        assertFalse(BadgeEvaluator.evaluate(p).contains(Badge.KNOWLEDGE_SEEKER));
        p.quizzesCompleted = 5;
        assertTrue(BadgeEvaluator.evaluate(p).contains(Badge.KNOWLEDGE_SEEKER));
    }

    @Test
    public void drillBadges() {
        UserProgress p = new UserProgress();
        p.setDrillCount(DrillType.FLOOD, 1);
        EnumSet<Badge> s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.FLOOD_READY));
        assertFalse(s.contains(Badge.FIRE_SAFE));
        assertFalse(s.contains(Badge.PREPARED_CITIZEN));

        p.setDrillCount(DrillType.FIRE, 2);
        s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.FIRE_SAFE));
        assertFalse(s.contains(Badge.QUAKE_READY));
        assertFalse(s.contains(Badge.PREPARED_CITIZEN));

        p.setDrillCount(DrillType.EARTHQUAKE, 1);
        s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.QUAKE_READY));
        assertTrue(s.contains(Badge.PREPARED_CITIZEN));
    }

    @Test
    public void streakBadges_useBestStreakEvenIfCurrentDropped() {
        UserProgress p = new UserProgress();
        p.currentStreak = 1;
        p.longestStreak = 7;
        EnumSet<Badge> s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.STREAK_3));
        assertTrue(s.contains(Badge.STREAK_7));
        assertFalse(s.contains(Badge.STREAK_14));
    }

    @Test
    public void pointsBadges() {
        UserProgress p = new UserProgress();
        p.totalPoints = 99;
        assertFalse(BadgeEvaluator.evaluate(p).contains(Badge.POINTS_100));
        p.totalPoints = 100;
        assertTrue(BadgeEvaluator.evaluate(p).contains(Badge.POINTS_100));
        assertFalse(BadgeEvaluator.evaluate(p).contains(Badge.POINTS_500));
        p.totalPoints = 500;
        assertTrue(BadgeEvaluator.evaluate(p).contains(Badge.POINTS_500));
    }

    @Test
    public void engagementBadges() {
        UserProgress p = new UserProgress();
        p.aiQuestionsAsked = 9;
        p.lessonsCompleted = 1;
        p.surveysCompleted = 0;
        EnumSet<Badge> s = BadgeEvaluator.evaluate(p);
        assertFalse(s.contains(Badge.CURIOUS_MIND));
        assertFalse(s.contains(Badge.FAST_LEARNER));
        assertFalse(s.contains(Badge.KAP_REPORTER));

        p.aiQuestionsAsked = 10;
        p.lessonsCompleted = 2;
        p.surveysCompleted = 1;
        s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.CURIOUS_MIND));
        assertTrue(s.contains(Badge.FAST_LEARNER));
        assertTrue(s.contains(Badge.KAP_REPORTER));
    }

    @Test
    public void badgeNames_areUniqueAndLookupWorks() {
        HashSet<String> names = new HashSet<>();
        for (Badge b : Badge.values()) {
            assertTrue("duplicate name " + b.getDisplayName(), names.add(b.getDisplayName()));
            assertEquals(b, Badge.fromName(b.getDisplayName()));
        }
        assertEquals(null, Badge.fromName("Not a badge"));
        assertEquals(null, Badge.fromName(null));
    }

    @Test
    public void ambassador_needsTenOtherBadges() {
        UserProgress p = new UserProgress();
        // 9 badges: novice, ace, seeker, fast learner, 3 drills, prepared, curious
        p.quizzesCompleted = 5;
        p.perfectQuizzes = 1;
        p.lessonsCompleted = 2;
        for (DrillType t : DrillType.values()) p.setDrillCount(t, 1);
        p.aiQuestionsAsked = 10;
        EnumSet<Badge> s = BadgeEvaluator.evaluate(p);
        assertEquals(BadgeEvaluator.AMBASSADOR_BADGES_NEEDED - 1, s.size());
        assertFalse(s.contains(Badge.ECO_AMBASSADOR));

        p.totalPoints = 100; // 10th badge: Green Starter
        s = BadgeEvaluator.evaluate(p);
        assertTrue(s.contains(Badge.ECO_AMBASSADOR));
    }

    @Test
    public void everyBadge_hasTierAndIcon() {
        for (Badge b : Badge.values()) {
            assertTrue(b.getTier() != null);
            assertFalse(b.getIcon().isEmpty());
            assertFalse(b.getDescription().isEmpty());
        }
    }
}