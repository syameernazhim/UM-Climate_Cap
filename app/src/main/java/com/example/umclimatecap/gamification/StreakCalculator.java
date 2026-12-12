package com.example.umclimatecap.gamification;

import java.util.Calendar;
import java.util.Locale;

public class StreakCalculator {
    public static class Result {
        public final int streak;
        public final boolean newDay;

        Result(int streak, boolean newDay) {
            this.streak = streak;
            this.newDay = newDay;
        }
    }

    public static Result onActivity(String lastActiveDate, int currentStreak, String today) {
        long todayDay = toEpochDay(today);
        Long lastDay = parseOrNull(lastActiveDate);
        int current = Math.max(currentStreak, 0);

        if (lastDay == null) return new Result(1, true);

        long diff = todayDay - lastDay;
        if (diff == 0) return new Result(Math.max(current, 1), false);
        if (diff == 1) return new Result(current + 1, true);
        if (diff > 1) return new Result(1, true);
        return new Result(Math.max(current, 1), false);
    }

    public static int effectiveStreak(String lastActiveDate, int storedStreak, String today) {
        Long lastDay = parseOrNull(lastActiveDate);
        if (lastDay == null) return 0;
        long diff = toEpochDay(today) - lastDay;
        if (diff > 1) return 0;
        return Math.max(storedStreak, 0);
    }

    public static String todayString() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static long toEpochDay(String date) {
        Long v = parseOrNull(date);
        if (v == null) throw new IllegalArgumentException("Invalid date: " + date);
        return v;
    }

    private static Long parseOrNull(String s) {
        if (s == null || s.length() != 10 || s.charAt(4) != '-' || s.charAt(7) != '-') return null;
        for (int i = 0; i < 10; i++) {
            if (i == 4 || i == 7) continue;
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') return null;
        }
        int y = Integer.parseInt(s.substring(0, 4));
        int m = Integer.parseInt(s.substring(5, 7));
        int d = Integer.parseInt(s.substring(8, 10));
        if (m < 1 || m > 12 || d < 1 || d > daysInMonth(y, m)) return null;
        return daysFromCivil(y, m, d);
    }

    private static int daysInMonth(int y, int m) {
        switch (m) {
            case 2:
                boolean leap = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
                return leap ? 29 : 28;
            case 4: case 6: case 9: case 11:
                return 30;
            default:
                return 31;
        }
    }

    private static long daysFromCivil(int y, int m, int d) {
        long yy = m <= 2 ? y - 1 : y;
        long era = (yy >= 0 ? yy : yy - 399) / 400;
        long yoe = yy - era * 400;
        long doy = (153L * (m + (m > 2 ? -3 : 9)) + 2) / 5 + d - 1;
        long doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
        return era * 146097 + doe - 719468;
    }


}
