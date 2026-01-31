package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

/**
 * Screen for Story Mode selection - allows player to start a new game or
 * continue.
 */
public class StoryModeScreen extends BaseScreen {
    private TextButton continueButton;
    private Label noProgressLabel;
    private Dialog warningDialog;

    public StoryModeScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        // Title
        Label title = new Label("Way Home", game.getSkin());
        title.setFontScale(1.5f);
        table.add(title).padBottom(60).row();

        // New Game Button
        TextButton newGameButton = new TextButton("New Game", game.getSkin());
        addHoverEffect(newGameButton);
        table.add(newGameButton).width(300).padBottom(20).row();
        newGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showNewGameWarning();
            }
        });

        // Continue Button
        continueButton = new TextButton("Continue", game.getSkin());
        addHoverEffect(continueButton);
        table.add(continueButton).width(300).padBottom(20).row();
        continueButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!continueButton.isDisabled()) {
                    game.goToMenu();
                }
            }
        });

        // No progress label
        noProgressLabel = new Label("No saved progress found", game.getSkin());
        noProgressLabel.setColor(Color.GRAY);
        noProgressLabel.setVisible(false);
        table.add(noProgressLabel).padBottom(40).row();

        // Create warning dialog
        createWarningDialog();
    }

    private void createWarningDialog() {
        warningDialog = new Dialog("Warning", game.getSkin()) {
            @Override
            protected void result(Object object) {
                if ((Boolean) object) {
                    // User confirmed - start new game
                    startNewGame();
                }
                // Otherwise just close dialog
            }
        };

        // Make the "Warning" title red
        warningDialog.getTitleLabel().setColor(Color.RED);

        // Dialog content
        Table contentTable = warningDialog.getContentTable();
        contentTable.pad(20);

        Label warningIcon = new Label("⚠", game.getSkin());
        warningIcon.setFontScale(2f);
        warningIcon.setColor(Color.ORANGE);
        contentTable.add(warningIcon).padRight(15);

        Label warningText = new Label(
                "Starting a new game will erase\nall your current progress!\n\nAre you sure you want to continue?",
                game.getSkin());
        warningText.setAlignment(Align.center);
        contentTable.add(warningText).row();

        // Buttons
        warningDialog.button("Cancel", false);
        warningDialog.button("Start New Game", true);

        warningDialog.setModal(true);
        warningDialog.setMovable(false);
    }

    private void showNewGameWarning() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");

        // If no save exists, start new game directly
        if (!prefs.contains("gameState")) {
            startNewGame();
            return;
        }

        // Otherwise show warning
        warningDialog.show(stage);
    }

    private void startNewGame() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        prefs.remove("gameState");
        prefs.flush();
        Gdx.app.log("Game", "Previous save file deleted.");
        game.setEndlessMode(false);
        game.goToMenu();
    }

    @Override
    public void show() {
        super.show();
        updateContinueButton();
    }

    private void updateContinueButton() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        boolean hasSave = prefs.contains("gameState");

        continueButton.setDisabled(!hasSave);
        noProgressLabel.setVisible(!hasSave);

        if (hasSave) {
            continueButton.getLabel().setColor(Color.WHITE);
        } else {
            continueButton.getLabel().setColor(Color.GRAY);
        }
    }
}
