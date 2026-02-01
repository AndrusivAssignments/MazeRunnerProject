package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Manages the player's skill progression system.
 * Tracks XP and skill levels for Vision, Speed, and Invincibility.
 * All data is persisted across game sessions.
 */
public class SkillManager {

    private static final String PREFS_NAME = "SkillProgress";
    private static final int MAX_LEVEL = 3;
    private static final int BASE_COST = 5000;
    private static final float COST_MULTIPLIER = 1.5f;

    public enum SkillType {
        VISION,
        SPEED,
        INVINCIBILITY
    }

    private int totalXP;
    private int visionLevel;
    private int speedLevel;
    private int invincibilityLevel;

    private final Preferences prefs;

    public SkillManager() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        load();
    }

    /**
     * Load skill data from preferences.
     */
    private void load() {
        totalXP = prefs.getInteger("totalXP", 0);
        visionLevel = prefs.getInteger("visionLevel", 0);
        speedLevel = prefs.getInteger("speedLevel", 0);
        invincibilityLevel = prefs.getInteger("invincibilityLevel", 0);
    }

    /**
     * Save skill data to preferences.
     */
    public void save() {
        prefs.putInteger("totalXP", totalXP);
        prefs.putInteger("visionLevel", visionLevel);
        prefs.putInteger("speedLevel", speedLevel);
        prefs.putInteger("invincibilityLevel", invincibilityLevel);
        prefs.flush();
    }

    /**
     * Add XP to the player's total. Automatically saves.
     */
    public void addXP(int amount) {
        if (amount > 0) {
            totalXP += amount;
            save();
        }
    }

    /**
     * Get the current total XP.
     */
    public int getTotalXP() {
        return totalXP;
    }

    /**
     * Get the level of a specific skill (0-3).
     */
    public int getSkillLevel(SkillType type) {
        return switch (type) {
            case VISION -> visionLevel;
            case SPEED -> speedLevel;
            case INVINCIBILITY -> invincibilityLevel;
        };
    }

    /**
     * Calculate the cost to upgrade a skill to the next level.
     * Level 1 = 5000, Level 2 = 10000, Level 3 = 15000
     */
    public int getUpgradeCost(SkillType type) {
        int currentLevel = getSkillLevel(type);
        if (currentLevel >= MAX_LEVEL) {
            return -1; // Max level reached
        }
        // Fixed cost per level: 5000, 10000, 15000
        return (currentLevel + 1) * 5000;
    }

    /**
     * Check if the player can afford to upgrade a skill.
     */
    public boolean canAffordSkill(SkillType type) {
        int cost = getUpgradeCost(type);
        return cost > 0 && totalXP >= cost;
    }

    /**
     * Check if a skill is at max level.
     */
    public boolean isMaxLevel(SkillType type) {
        return getSkillLevel(type) >= MAX_LEVEL;
    }

    /**
     * Purchase a skill upgrade. Returns true if successful.
     */
    public boolean purchaseSkill(SkillType type) {
        if (!canAffordSkill(type)) {
            return false;
        }

        int cost = getUpgradeCost(type);
        totalXP -= cost;

        switch (type) {
            case VISION -> visionLevel++;
            case SPEED -> speedLevel++;
            case INVINCIBILITY -> invincibilityLevel++;
        }

        save();
        return true;
    }

    // ---- Skill Effect Getters ----

    /**
     * Get the extra fog radius based on Vision level.
     * Level 0: 0, Level 1: 30, Level 2: 60, Level 3: 100
     */
    public float getVisionBonus() {
        return switch (visionLevel) {
            case 1 -> 30f;
            case 2 -> 60f;
            case 3 -> 100f;
            default -> 0f;
        };
    }

    /**
     * Get the speed multiplier based on Speed level.
     * Level 0: 1.0, Level 1: 1.7, Level 2: 1.9, Level 3: 2.0
     */
    public float getSpeedMultiplier() {
        return switch (speedLevel) {
            case 1 -> 1.7f;
            case 2 -> 1.9f;
            case 3 -> 2.0f;
            default -> 1.0f;
        };
    }

    /**
     * Get the invincibility duration based on Invincibility level.
     * Level 0: 0 (disabled), Level 1: 3s, Level 2: 4s, Level 3: 5s
     */
    public float getInvincibilityDuration() {
        return switch (invincibilityLevel) {
            case 1 -> 3f;
            case 2 -> 4f;
            case 3 -> 5f;
            default -> 0f;
        };
    }

    /**
     * Check if the invincibility ability is unlocked.
     */
    public boolean isInvincibilityUnlocked() {
        return invincibilityLevel > 0;
    }

    /**
     * Reset all progress (for testing purposes).
     */
    public void reset() {
        totalXP = 0;
        visionLevel = 0;
        speedLevel = 0;
        invincibilityLevel = 0;
        save();
    }
}
