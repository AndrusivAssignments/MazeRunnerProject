package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class EndlessSurvivalScreen extends BaseScreen {

    public EndlessSurvivalScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        Label title = new Label("Endless Survival Mode", game.getSkin());
        table.add(title).padBottom(80).row();

        // Play Button - generates procedural map with random seed
        TextButton playButton = new TextButton("Play", game.getSkin());
        table.add(playButton).width(300).row();
        playButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Generate random seed
                long seed = System.currentTimeMillis();
                int startDifficulty = 1;
                Gdx.app.log("EndlessSurvivalScreen", "Starting endless mode with seed: " + seed);
                game.goToEndlessGame(seed, startDifficulty);
            }
        });

        // Leaderboard Button
        TextButton leaderboardButton = new TextButton("Leaderboard", game.getSkin());
        table.add(leaderboardButton).width(300).padTop(20).row();
        leaderboardButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLeaderboard();
            }
        });

        // Settings Button
        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        table.add(settingsButton).width(300).padTop(20).row();
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });

        // Back Button (to return to main menu, good practice to add)
        TextButton backButton = new TextButton("Back", game.getSkin());
        table.add(backButton).width(300).padTop(20).row();
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }
}
