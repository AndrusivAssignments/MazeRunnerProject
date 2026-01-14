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

    public void showSettingsScreen() {
        setScreen(new SettingsScreen(game));
    }

    public void resumeGame() {
        if (game.getScreen() instanceof GameScreen) {
            ((GameScreen) game.getScreen()).resume();
        } else if (game.getScreen() instanceof PauseMenuScreen) {
            game.setScreen(game.getPreviousScreen());
        }
    }


    private void setScreen(Screen screen) {
        Screen oldScreen = game.getScreen();
        game.setScreen(screen);
        if (oldScreen != null) {
            oldScreen.dispose();
        }
    }
}
