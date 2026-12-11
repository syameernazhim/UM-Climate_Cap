package com.example.umclimatecap.gamification;

/**
 * Tier of a badge in the "UM Sustainability Ambassador" system.
 * Bronze = first steps, Silver = consistent effort, Gold = top achievement.
 */
public enum BadgeTier {
    BRONZE("Bronze"),
    SILVER("Silver"),
    GOLD("Gold");

    private final String label;

    BadgeTier(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}