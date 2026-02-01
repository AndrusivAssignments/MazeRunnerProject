package de.tum.cit.fop.maze.game;

/**
 * Manages the player's score during a game session.
 * Tracks enemies killed, keys collected, and calculates bonuses based on time.
 */
public class ScoreManager {
    private int enemiesKilled;
    private int keysCollected;
    private int extraScore = 0;

    private static final int ENEMY_POINTS = 100;
    private static final int KEY_POINTS = 200;

    /**
     * Increments the count of enemies killed.
     */
    public void enemyKilled() {
        enemiesKilled++;
    }

    /**
     * Increments the count of keys collected.
     */
    public void keyCollected() {
        keysCollected++;
    }

    /**
     * Resets the score stats to zero.
     */
    public void reset() {
        enemiesKilled = 0;
        keysCollected = 0;
        extraScore = 0;
    }

    /**
     * Calculates the base score from kills, keys, and any extra points.
     *
     * @return The base score.
     */
    public float getBaseScore() {
        return enemiesKilled * ENEMY_POINTS + keysCollected * KEY_POINTS + extraScore;
    }

    /**
     * Calculates the time-based bonus score.
     *
     * @param timeTaken The time taken in seconds.
     * @return The calculated bonus.
     */
    public int calculateBonus(float timeTaken) {
        int initialBonus = 1000;
        int decayPerInterval = 50;
        int interval = 45;

        int intervalsPassed = (int) (timeTaken / interval);
        int bonus = initialBonus - (intervalsPassed * decayPerInterval);

        return Math.max(0, bonus);
    }

    /**
     * Calculates the final score including all bonuses.
     *
     * @param timeTaken The total time taken.
     * @return The final total score.
     */
    public int calculateFinalScore(float timeTaken) {
        // Base score from kills and keys
        int base = (int) getBaseScore();
        // Time bonus (decays over time for standard mode)
        int timeBonus = calculateBonus(timeTaken);
        // Survival bonus (rewards for longer survival, 10 points per second)
        int survivalBonus = (int) (timeTaken * 10);
        return base + timeBonus + survivalBonus;
    }

    /**
     * Gets the number of enemies killed.
     *
     * @return The enemy kill count.
     */
    public int getEnemiesKilled() {
        return enemiesKilled;
    }

    /**
     * Gets the number of keys collected.
     *
     * @return The key count.
     */
    public int getKeysCollected() {
        return keysCollected;
    }

    /**
     * Sets the number of enemies killed. Used for loading saved games.
     *
     * @param enemiesKilled The new count.
     */
    public void setEnemiesKilled(int enemiesKilled) {
        this.enemiesKilled = enemiesKilled;
    }

    /**
     * Sets the number of keys collected. Used for loading saved games.
     *
     * @param keysCollected The new count.
     */
    public void setKeysCollected(int keysCollected) {
        this.keysCollected = keysCollected;
    }

    /**
     * Adds extra points to the score.
     *
     * @param value The amount to add.
     */
    public void addScore(int value) {
        this.extraScore += value;
    }

    /**
     * Sets the score to a specific target value, adjusting extraScore as needed.
     *
     * @param targetScore The desired total score.
     * @param timeTaken   The current elapsed time (affects calculation).
     */
    public void setScore(int targetScore, float timeTaken) {
        // Calculate current score without extraScore
        int currentScore = (int) (enemiesKilled * ENEMY_POINTS + keysCollected * KEY_POINTS)
                + calculateBonus(timeTaken);
        // Adjust extraScore so that total equals targetScore
        this.extraScore = targetScore - currentScore;
    }
}