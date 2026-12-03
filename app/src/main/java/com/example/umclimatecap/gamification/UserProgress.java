package com.example.umclimatecap.gamification;

import java.util.EnumMap;

public class UserProgress {
    public int totalPoints;
    public int currentStreak;
    public int longestStreak;
    public String lastActiveDate;

    public int lessonsCompleted;
    public int quizzesCompleted;
    public int perfectQuizzes;
    public int aiQuestionsAsked;
    public int surveysCompleted;

    private final EnumMap<DrillType, Integer> drillCounts = new EnumMap<>(DrillType.class);

    public int getDrillCount(DrillType type) {
        Integer c = drillCounts.get(type);
        return c == null ? 0 : c;
    }

    public void setDrillCount(DrillType type, int count) {
        drillCounts.put(type, count);
    }

    public boolean hasCompletedAllDrills() {
        for (DrillType t : DrillType.values()) {
            if (getDrillCount(t) < 1) return false;
        }
        return true;
    }

    public int bestStreak() {
        return Math.max(currentStreak, longestStreak);
    }
}
