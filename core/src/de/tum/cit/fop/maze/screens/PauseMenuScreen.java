package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.*;

public class PauseMenuScreen extends BaseScreen {

    private Label saveNotification;

    public PauseMenuScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        table.top().padTop(360);
        Label titleLabel = new Label("Paused", game.getSkin());
        table.add(titleLabel).padBottom(40).row();

        TextButton resumeButton = new TextButton("Resume", game.getSkin());
        table.add(resumeButton).width(250).height(50).padBottom(20).row();
        resumeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.resumeGame();
            }
        });

        TextButton levelSelectButton = new TextButton("Select Day", game.getSkin());
        table.add(levelSelectButton).width(250).height(50).padBottom(20).row();
        levelSelectButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelScreen();
            }
        });

        TextButton saveButton = new TextButton("Save Game", game.getSkin());
        table.add(saveButton).width(250).height(50).padBottom(20).row();
        saveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.saveGame();
                saveNotification.setVisible(true);
                saveNotification.addAction(sequence(alpha(1), delay(2f), fadeOut(0.5f), run(() -> saveNotification.setVisible(false))));
            }
        });

        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        table.add(settingsButton).width(250).height(50).padBottom(20).row();
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });

        TextButton musicButton = new TextButton(game.isMusicEnabled() ? "Mute Music" : "Unmute Music", game.getSkin());
        table.add(musicButton).width(250).height(50).padBottom(20).row();
        musicButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean isMusicEnabled = !game.isMusicEnabled();
                game.setMusicEnabled(isMusicEnabled);
                if (isMusicEnabled) {
                    game.playMenuMusic();
                    musicButton.setText("Mute Music");
                } else {
                    game.stopMenuMusic();
                    musicButton.setText("Unmute Music");
                }
            }
        });

        TextButton menuButton = new TextButton("Menu", game.getSkin());
        table.add(menuButton).width(250).height(50).padBottom(20).row();
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });

        saveNotification = new Label("Game Saved!", game.getSkin());
        saveNotification.setVisible(false);
        table.add(saveNotification).padTop(20).row();
    }
}
