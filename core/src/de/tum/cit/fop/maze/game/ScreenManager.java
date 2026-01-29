package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Screen;
import de.tum.cit.fop.maze.screens.*;

public class ScreenManager {

    private final MazeRunnerGame game;

    public ScreenManager(MazeRunnerGame game) {
        this.game = game;
    }

    public void showMenuScreen() {
        setScreen(new MenuScreen(game));
    }

    public void showGameScreen(String mapPath, de.tum.cit.fop.maze.game.gamedata.GameState state) {
        setScreen(new GameScreen(game, mapPath, state));
    }

    public void showLevelScreen() {
        setScreen(new LevelScreen(game));
    }

    public void showPauseMenuScreen() {
        setScreen(new PauseMenuScreen(game));
    }

    public void showSettingsScreen(boolean returnToPause) {
        setScreen(new SettingsScreen(game, returnToPause));
    }

    public void showEndlessSurvivalScreen() {
        setScreen(new EndlessSurvivalScreen(game));
    }

    public void showEndlessGameScreen(long seed, int difficulty) {
        setScreen(new GameScreen(game, seed, difficulty));
    }

    public void showDebugScreen() {
        setScreen(new DebugScreen(game));
    }

    public void showVictoryScreen(String mapPath, int score, float timeTaken) {
        setScreen(new VictoryScreen(game, mapPath, score, timeTaken));
    }

    public void showGameOverScreen(String mapPath) {
        setScreen(new GameOverScreen(game, mapPath));
    }

    public void showEndlessGameOverScreen(int survivalTime) {
        setScreen(new EndlessGameOverScreen(game, survivalTime));
    }

    private void setScreen(Screen screen) {
        Screen oldScreen = game.getScreen();
        game.setScreen(screen);
        if (oldScreen != null) {
            oldScreen.dispose();
        }
    }
}
