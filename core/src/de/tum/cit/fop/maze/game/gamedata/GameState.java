package de.tum.cit.fop.maze.game.gamedata;

public class GameState {
    public String mapPath;
    public float playerPositionX;
    public float playerPositionY;
    public int playerLives;
    public boolean playerHasKey;
    public float elapsedTimer;
    public int cheeseCount;
    public int score;

    // Default constructor for JSON deserialization
    public GameState() {}
}
