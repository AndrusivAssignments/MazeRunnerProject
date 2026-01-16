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

        // Play Button
        TextButton playButton = new TextButton("Play", game.getSkin());
        table.add(playButton).width(300).row();
        playButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // TODO: Implement specific endless mode logic
                // For now, let's just start the game with the first level as a placeholder
                game.goToGame("maps/level-1.properties");
            }
        });

        // Load Game Button
        TextButton loadGameButton = new TextButton("Load Game", game.getSkin());
        table.add(loadGameButton).width(300).padTop(20).row();
        loadGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.loadGame();
            }
        });

        // Leaderboard Button
        TextButton leaderboardButton = new TextButton("Leaderboard", game.getSkin());
        table.add(leaderboardButton).width(300).padTop(20).row();
        leaderboardButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // TODO: Implement Leaderboard Screen
                Gdx.app.log("EndlessSurvivalScreen", "Leaderboard button clicked - Not implemented yet");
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
