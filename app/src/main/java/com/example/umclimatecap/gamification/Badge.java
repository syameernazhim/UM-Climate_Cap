package com.example.umclimatecap.gamification;

/**
 * Every badge in the "UM Sustainability Ambassador" system.
 * The display name is what gets saved in the badges table, so do not rename
 * a badge after release (users would lose it).
 */
public enum Badge {
    // Learning (Module 1)
    NOVICE_RECYCLER("Novice Recycler", "Complete your first waste quiz.", BadgeTier.BRONZE, "♻️"),
    FAST_LEARNER("Fast Learner", "Read 2 different micro-lessons.", BadgeTier.BRONZE, "📖"),
    QUIZ_ACE("Quiz Ace", "Score 100% on a quiz.", BadgeTier.SILVER, "🎯"),
    KNOWLEDGE_SEEKER("Knowledge Seeker", "Complete 5 quizzes.", BadgeTier.SILVER, "🧠"),

    // Emergency drills (Module 2)
    FLOOD_READY("Flood Ready", "Complete the flood emergency drill.", BadgeTier.BRONZE, "🌊"),
    FIRE_SAFE("Fire Safe", "Complete the fire emergency drill.", BadgeTier.BRONZE, "🔥"),
    QUAKE_READY("Quake Ready", "Complete the earthquake emergency drill.", BadgeTier.BRONZE, "🏚️"),
    PREPARED_CITIZEN("Prepared Citizen", "Complete every emergency drill.", BadgeTier.SILVER, "🛡️"),

    // AI tutor (Module 4) and KAP survey (Module 5)
    CURIOUS_MIND("Curious Mind", "Ask the AI Tutor 10 questions.", BadgeTier.BRONZE, "💬"),
    KAP_REPORTER("Campus Voice", "Complete a KAP survey.", BadgeTier.BRONZE, "📝"),

    // Streaks
    STREAK_3("3-Day Streak", "Be active 3 days in a row.", BadgeTier.BRONZE, "📅"),
    STREAK_7("Week Warrior", "Be active 7 days in a row.", BadgeTier.SILVER, "⚡"),
    STREAK_14("Fortnight Hero", "Be active 14 days in a row.", BadgeTier.GOLD, "🌟"),

    // Points
    POINTS_100("Green Starter", "Earn 100 points.", BadgeTier.BRONZE, "🌱"),
    POINTS_500("Climate Champion", "Earn 500 points.", BadgeTier.GOLD, "🏆"),

    // Top badge: earned by collecting other badges
    ECO_AMBASSADOR("UM Sustainability Ambassador",
            "Unlock " + BadgeEvaluator.AMBASSADOR_BADGES_NEEDED + " other badges.",
            BadgeTier.PLATINUM, "🌏");

    private final String displayName;
    private final String description;
    private final BadgeTier tier;
    private final String icon;

    Badge(String displayName, String description, BadgeTier tier, String icon) {
        this.displayName = displayName;
        this.description = description;
        this.tier = tier;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public BadgeTier getTier() {
        return tier;
    }

    public String getIcon() {
        return icon;
    }

    public static Badge fromName(String name) {
        if (name == null) return null;
        for (Badge b : values()) {
            if (b.displayName.equals(name)) return b;
        }
        return null;
    }
}