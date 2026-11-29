package com.example.umclimatecap.gamification;

public class LevelCalculator {
    private static final int[] FLOORS = {0, 100, 250, 500, 1000};
    private static final String[] NAMES = {
            "Seedling", "Sprout", "Sapling", "Tree", "Forest Guardian"
    };

    public static class LevelInfo {
        public final int level;
        public final String name;
        public final int floor;
        public final int nextFloor;
        public final int progressPercent;
        public final int pointsToNext;

        LevelInfo(int level, String name, int floor, int nextFloor,
                  int progressPercent, int pointsToNext) {
            this.level = level;
            this.name = name;
            this.floor = floor;
            this.nextFloor = nextFloor;
            this.progressPercent = progressPercent;
            this.pointsToNext = pointsToNext;
        }

        public boolean isMaxLevel() {
            return nextFloor < 0;
        }

        public String nextName() {
            return isMaxLevel() ? null : NAMES[level];
        }
    }

    public static LevelInfo forPoints(int points) {
        int p = Math.max(points, 0);
        int idx = 0;
        for (int i = 0; i < FLOORS.length; i++) {
            if (p >= FLOORS[i]) idx = i;
        }
        if (idx == FLOORS.length - 1) {
            return new LevelInfo(idx + 1, NAMES[idx], FLOORS[idx], -1, 100, 0);
        }
        int floor = FLOORS[idx];
        int next = FLOORS[idx + 1];
        int progress = (p - floor) * 100 / (next - floor);
        return new LevelInfo(idx + 1, NAMES[idx], floor, next, progress, next - p);
    }
}
