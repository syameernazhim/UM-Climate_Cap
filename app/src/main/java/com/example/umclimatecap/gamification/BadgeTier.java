package com.example.umclimatecap.gamification;

/**
 * Tier of a badge in the "UM Sustainability Ambassador" system.
 * Bronze = first steps, Silver = consistent effort, Gold = top achievement,
 * Platinum = the single highest badge (UM Sustainability Ambassador).
 *
 * Colours (ARGB):
 * - highlight / base / shadow paint the shiny round medal
 * - tileTop / tileBottom light up the badge tile once it is unlocked
 */
public enum BadgeTier {
    BRONZE("Bronze", 0xFFF3C79B, 0xFFCD7F32, 0xFF8C5320, 0xFF4A2E14, 0xFF24170B),
    SILVER("Silver", 0xFFFFFFFF, 0xFFC0C0C0, 0xFF7D7D7D, 0xFF4A4A4E, 0xFF232326),
    GOLD("Gold", 0xFFFFF4B0, 0xFFFFD700, 0xFFB8860B, 0xFF4D4200, 0xFF262000),
    PLATINUM("Platinum", 0xFFFFFFFF, 0xFFB4E4F0, 0xFF5E9BB0, 0xFF1F4A55, 0xFF0F2429);

    private final String label;
    private final int highlightColor;
    private final int color;
    private final int shadowColor;
    private final int tileTopColor;
    private final int tileBottomColor;

    BadgeTier(String label, int highlightColor, int color, int shadowColor,
              int tileTopColor, int tileBottomColor) {
        this.label = label;
        this.highlightColor = highlightColor;
        this.color = color;
        this.shadowColor = shadowColor;
        this.tileTopColor = tileTopColor;
        this.tileBottomColor = tileBottomColor;
    }

    public String getLabel() {
        return label;
    }

    /** Main tier colour: section dot, medal body and unlocked tile outline. */
    public int getColor() {
        return color;
    }

    public int getHighlightColor() {
        return highlightColor;
    }

    public int getShadowColor() {
        return shadowColor;
    }

    public int getTileTopColor() {
        return tileTopColor;
    }

    public int getTileBottomColor() {
        return tileBottomColor;
    }
}