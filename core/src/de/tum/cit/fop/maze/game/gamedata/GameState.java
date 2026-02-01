package de.tum.cit.fop.maze.game.gamedata;

public class GameState {
    public String mapPath;
    public float playerPositionX;
    public float playerPositionY;
    public int playerStress;
    public boolean playerHasKey;
    public int enemiesKilled;
    public int keysCollected;

    // Default constructor for JSON deserialization
    public GameState() {}
}
