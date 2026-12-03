package com.example.umclimatecap.gamification;

public enum Badge {
    FIRST_QUIZ("Quiz Starter", "Complete your first quiz."),
    QUIZ_ACE("Quiz Ace", "Score 100% on a quiz."),
    KNOWLEDGE_SEEKER("Knowledge Seeker", "Complete 5 quizzes."),
    FAST_LEARNER("Fast Learner", "Complete 3 different micro-lessons."),
    FLOOD_READY("Flood Ready", "Complete the flood emergency drill."),
    HAZE_READY("Haze Ready", "Complete the haze emergency drill."),
    PREPARED_CITIZEN("Prepared Citizen", "Complete every emergency drill."),
    CURIOUS_MIND("Curious Mind", "Ask the AI Tutor 10 questions."),
    KAP_REPORTER("Campus Voice", "Complete a KAP survey."),
    STREAK_3("3-Day Streak", "Be active 3 days in a row."),
    STREAK_7("Week Warrior", "Be active 7 days in a row."),
    STREAK_14("Fortnight Hero", "Be active 14 days in a row."),
    POINTS_100("Green Starter", "Earn 100 points."),
    POINTS_500("Climate Champion", "Earn 500 points.");

    private final String displayName;
    private final String description;

    Badge(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public static Badge fromName(String name) {
        if (name == null) return null;
        for (Badge b : values()) {
            if (b.displayName.equals(name)) return b;
        }
        return null;
    }
}
