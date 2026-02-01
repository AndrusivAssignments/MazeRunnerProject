package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Screen;
import de.tum.cit.fop.maze.screens.*;

/**
 * Manages the screen transitions for the game.
 * It provides methods to switch between different game screens (Menu, Game, Settings, etc.).
 */
public class ScreenManager {

    private final MazeRunnerGame game;

    /**
     * Constructor for ScreenManager.
     *
     * @param game The main game instance.
     */
    public ScreenManager(MazeRunnerGame game) {
        this.game = game;
    }

    /**
     * Shows the main menu screen.
     */
    public void showMenuScreen() {
        setScreen(new MenuScreen(game));
    }

    /**
     * Shows the game screen for a specific map.
     *
     * @param mapPath The path to the map file.
     * @param state   The game state to load, or null for a fresh start.
     */
    public void showGameScreen(String mapPath, de.tum.cit.fop.maze.game.gamedata.GameState state) {
        GameScreen gs = new GameScreen(game, mapPath, state);
        game.setGameScreen(gs);
        setScreen(gs);
    }

    /**
     * Shows the level selection screen.
     */
    public void showLevelScreen() {
        setScreen(new LevelScreen(game));
    }

    /**
     * Shows the pause menu screen.
     */
    public void showPauseMenuScreen() {
        setScreen(new PauseMenuScreen(game));
    }

    /**
     * Shows the settings screen.
     *
     * @param returnToPause True if returning to pause menu, false if returning to main menu.
     */
    public void showSettingsScreen(boolean returnToPause) {
        setScreen(new SettingsScreen(game, returnToPause));
    }

    /**
     * Shows the endless survival mode selection screen.
     */
    public void showEndlessSurvivalScreen() {
        setScreen(new EndlessSurvivalScreen(game));
    }

    /**
     * Shows the endless game screen.
     *
     * @param seed       The random seed for generation.
     * @param difficulty The difficulty level.
     */
    public void showEndlessGameScreen(long seed, int difficulty) {
        GameScreen gs = new GameScreen(game, seed, difficulty);
        game.setGameScreen(gs);
        setScreen(gs);
    }

    /**
     * Shows the debug screen.
     */
    public void showDebugScreen() {
        setScreen(new DebugScreen(game));
    }

    /**
     * Shows the victory screen.
     *
     * @param mapPath   The path of the completed map.
     * @param score     The score achieved.
     * @param timeTaken The time taken to complete.
     */
    public void showVictoryScreen(String mapPath, int score, float timeTaken) {
        setScreen(new VictoryScreen(game, mapPath, score, timeTaken));
    }

    /**
     * Shows the game over screen.
     *
     * @param mapPath The path of the map where the player died.
     */
    public void showGameOverScreen(String mapPath) {
        setScreen(new GameOverScreen(game, mapPath));
    }

    /**
     * Shows the game over screen for endless mode.
     *
     * @param survivalTime The time survived in seconds.
     */
    public void showEndlessGameOverScreen(int survivalTime) {
        setScreen(new EndlessGameOverScreen(game, survivalTime));
    }

    /**
     * Helper method to set the screen on the game instance and dispose the old one.
     *
     * @param screen The new screen to show.
     */
    private void setScreen(Screen screen) {
        Screen oldScreen = game.getScreen();
        game.setScreen(screen);
        if (oldScreen != null) {
            oldScreen.dispose();
        }
    }
}