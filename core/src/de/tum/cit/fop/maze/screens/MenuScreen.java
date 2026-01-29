package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

/**
 * The MenuScreen class is responsible for displaying the main menu of the game.
 * It extends the LibGDX Screen class and sets up the UI components for the
 * menu.
 */

public class MenuScreen extends BaseScreen {
    private TextButton loadGameButton;
    private Label noSaveLabel;

    public MenuScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        Label title = new Label("WAY HOME", game.getSkin());
        table.add(title).padBottom(80).row();

        TextButton newGameButton = new TextButton("New Game", game.getSkin());
        table.add(newGameButton).width(300).row();
        newGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
                prefs.remove("gameState");
                prefs.flush();
                Gdx.app.log("Game", "Previous save file deleted.");
                game.setEndlessMode(false);
                game.goToLevelScreen();
            }
        });

        TextButton endlessSurvivalButton = new TextButton("Endless Survival", game.getSkin());
        table.add(endlessSurvivalButton).width(300).padTop(20).row();
        endlessSurvivalButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToEndlessSurvival();
            }
        });

        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        table.add(settingsButton).width(300).padTop(20).row();
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });

        TextButton skillTreeButton = new TextButton("Skill Tree", game.getSkin());
        table.add(skillTreeButton).width(300).padTop(20).row();
        skillTreeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSkillTree();
            }
        });

        TextButton achievementsButton = new TextButton("Achievements", game.getSkin());
        table.add(achievementsButton).width(300).padTop(20).row();
        achievementsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToAchievements();
            }
        });

        loadGameButton = new TextButton("Load Game", game.getSkin());
        table.add(loadGameButton).width(300).padTop(20).row();
        loadGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!loadGameButton.isDisabled()) {
                    game.loadGame();
                }
            }
        });

        noSaveLabel = new Label("No saved progress found", game.getSkin(), "dim");
        noSaveLabel.setVisible(false);
        table.add(noSaveLabel).padTop(10).row();

        TextButton debugButton = new TextButton("Debug Screens", game.getSkin());
        table.add(debugButton).width(300).padTop(20).row();
        debugButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToDebug();
            }
        });

        TextButton exitButton = new TextButton("Exit", game.getSkin());
        table.add(exitButton).width(300).padTop(20);
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
    }

    @Override
    public void show() {
        super.show();
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        if (prefs.contains("gameState")) {
            loadGameButton.setDisabled(false);
            noSaveLabel.setVisible(false);
        } else {
            loadGameButton.setDisabled(true);
            noSaveLabel.setVisible(true);
        }
    }
}
