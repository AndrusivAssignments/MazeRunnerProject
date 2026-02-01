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

    /**
     * Constructor for MenuScreen.
     *
     * @param game The main game instance.
     */
    public MenuScreen(MazeRunnerGame game) {
        super(game);
        if (backgroundTexture != null) backgroundTexture.dispose();
        backgroundTexture = new com.badlogic.gdx.graphics.Texture(Gdx.files.internal("screens/level_selection_background.jpg"));
    }

    /**
     * Creates the UI elements for the main menu.
     */
    @Override
    protected void createUI() {
        table.top().padTop(320);

        TextButton storyButton = new TextButton("Story Mode", game.getSkin());
        addHoverEffect(storyButton);
        table.add(storyButton).width(300).row();
        storyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
                if (prefs.contains("gameState")) {
                    game.loadGame();
                } else {
                    game.goToLevelScreen(); // Or goToGame("maps/level1/Level_1.tmx")
                }
            }
        });

        TextButton endlessSurvivalButton = new TextButton("Endless Mode", game.getSkin());
        addHoverEffect(endlessSurvivalButton);
        table.add(endlessSurvivalButton).width(300).padTop(20).row();
        endlessSurvivalButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToEndlessSurvival();
            }
        });

        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        addHoverEffect(settingsButton);
        table.add(settingsButton).width(300).padTop(20).row();
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });

        TextButton skillTreeButton = new TextButton("Skills", game.getSkin());
        addHoverEffect(skillTreeButton);
        table.add(skillTreeButton).width(300).padTop(20).row();
        skillTreeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSkillTree();
            }
        });

        TextButton achievementsButton = new TextButton("Achievements", game.getSkin());
        addHoverEffect(achievementsButton);
        table.add(achievementsButton).width(300).padTop(20).row();
        achievementsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToAchievements();
            }
        });

        TextButton inventoryButton = new TextButton("Inventory", game.getSkin());
        addHoverEffect(inventoryButton);
        table.add(inventoryButton).width(300).padTop(20).row();
        inventoryButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToInventory();
            }
        });

        TextButton exitButton = new TextButton("Exit", game.getSkin());
        addHoverEffect(exitButton);
        table.add(exitButton).width(300).padTop(20);
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showExitConfirmation();
            }
        });
    }

    /**
     * Shows a confirmation dialog before exiting the game.
     */
    private void showExitConfirmation() {
        com.badlogic.gdx.scenes.scene2d.ui.Dialog dialog = new com.badlogic.gdx.scenes.scene2d.ui.Dialog("Exit Game", game.getSkin()) {
            @Override
            protected void result(Object object) {
                if (object instanceof Integer) {
                    int choice = (Integer) object;
                    if (choice == 1) { // Save & Exit
                        game.saveGame();
                        Gdx.app.exit();
                    } else if (choice == 2) { // Exit (No Save)
                        Gdx.app.exit();
                    }
                    // Choice 0 (Cancel) does nothing, dialog closes
                }
            }
        };

        dialog.text("Are you sure you want to exit?\nMake sure you have saved your progress.");
        dialog.button("Save & Exit", 1).padBottom(20);
        dialog.button("Exit (No Save)", 2).padBottom(20);
        dialog.button("Cancel", 0).padBottom(20);

        dialog.show(stage);
    }
}