package de.tum.cit.fop.maze.game;

public class ScoreManager {
    private int enemiesKilled;
    private int keysCollected;
    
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
    }

    public float getBaseScore() {
        return enemiesKilled * ENEMY_POINTS + keysCollected * KEY_POINTS;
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
        return (int) getBaseScore() + calculateBonus(timeTaken);
    }
    
    // Getters
    public int getEnemiesKilled() { return enemiesKilled; }
    public int getKeysCollected() { return keysCollected; }
    
    // Setters for loading game
    public void setEnemiesKilled(int enemiesKilled) { this.enemiesKilled = enemiesKilled; }
    public void setKeysCollected(int keysCollected) { this.keysCollected = keysCollected; }
}
