package de.tum.cit.fop.maze.game;

public class ScoreManager {
    private int enemiesKilled;
    private int keysCollected;
    private int extraScore = 0;

    private static final int ENEMY_POINTS = 100;
    private static final int KEY_POINTS = 200;

    public void enemyKilled() {
        enemiesKilled++;
    }

    public void keyCollected() {
        keysCollected++;
    }

    public void reset() {
        enemiesKilled = 0;
        keysCollected = 0;
        extraScore = 0;
    }

    public float getBaseScore() {
        return enemiesKilled * ENEMY_POINTS + keysCollected * KEY_POINTS + extraScore;
    }

    public int calculateBonus(float timeTaken) {
        int initialBonus = 1000;
        int decayPerInterval = 50;
        int interval = 45;

        int intervalsPassed = (int) (timeTaken / interval);
        int bonus = initialBonus - (intervalsPassed * decayPerInterval);

        return Math.max(0, bonus);
    }

    public int calculateFinalScore(float timeTaken) {
        // Base score from kills and keys
        int base = (int) getBaseScore();
        // Time bonus (decays over time for standard mode)
        int timeBonus = calculateBonus(timeTaken);
        // Survival bonus (rewards for longer survival, 10 points per second)
        int survivalBonus = (int) (timeTaken * 10);
        return base + timeBonus + survivalBonus;
    }

    // Getters
    public int getEnemiesKilled() {
        return enemiesKilled;
    }

    public int getKeysCollected() {
        return keysCollected;
    }

    // Setters for loading game
    public void setEnemiesKilled(int enemiesKilled) {
        this.enemiesKilled = enemiesKilled;
    }

    public void setKeysCollected(int keysCollected) {
        this.keysCollected = keysCollected;
    }

    public void addScore(int value) {
        this.extraScore += value;
    }

    public void setScore(int targetScore, float timeTaken) {
        // Calculate current score without extraScore
        int currentScore = (int) (enemiesKilled * ENEMY_POINTS + keysCollected * KEY_POINTS)
                + calculateBonus(timeTaken);
        // Adjust extraScore so that total equals targetScore
        this.extraScore = targetScore - currentScore;
    }
}
