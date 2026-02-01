package de.tum.cit.fop.maze.game.leaderboard;

public class HighScore implements Comparable<HighScore> {
    private String name;
    private int score;
    private float survivalTime; // in seconds

    // Default constructor for JSON serialization
    public HighScore() {}

    public HighScore(String name, int score, float survivalTime) {
        this.name = name;
        this.score = score;
        this.survivalTime = survivalTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public float getSurvivalTime() {
        return survivalTime;
    }

    public void setSurvivalTime(float survivalTime) {
        this.survivalTime = survivalTime;
    }

    @Override
    public int compareTo(HighScore other) {
        // Sort by score descending
        if (this.score != other.score) {
            return Integer.compare(other.score, this.score);
        }
        // If score is equal, sort by survival time descending (longer survival is better?)
        // Or ascending? "Survival Duration" usually implies longer is better in survival mode.
        // Assuming "points" are the main metric, and survival time is secondary.
        return Float.compare(other.survivalTime, this.survivalTime);
    }
}
