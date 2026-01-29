package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.leaderboard.HighScore;

/**
 * Game Over screen specifically for Endless Mode.
 * Allows player to enter their name and save their score.
 */
public class EndlessGameOverScreen implements Screen {

    private final MazeRunnerGame game;
    private final int survivalTime;
    private final int score;
    private Stage stage;
    private Texture background;
    private Skin skin;

    public EndlessGameOverScreen(MazeRunnerGame game, int survivalTime) {
        this.game = game;
        this.survivalTime = survivalTime;
        this.score = game.getScoreManager().calculateFinalScore(survivalTime);
        this.skin = game.getSkin();
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Load background (same as settings)
        background = new Texture(Gdx.files.internal("textures/settings.jpg"));

        // Create a Window (popup look)
        Window window = new Window("", skin);
        window.getTitleLabel().setAlignment(com.badlogic.gdx.utils.Align.center);
        window.setModal(true);
        window.setMovable(false);
        window.pad(20);

        // Score info
        Label timeLabel = new Label("Survival Time: " + survivalTime + " seconds", skin);
        timeLabel.setFontScale(0.8f);
        window.add(timeLabel).padBottom(15).row();

        Label scoreLabel = new Label("Final Score: " + score, skin);
        scoreLabel.setFontScale(0.8f);
        window.add(scoreLabel).padBottom(25).row();

        // Name input
        Label nameLabel = new Label("Enter Your Name:", skin);
        nameLabel.setFontScale(0.8f);
        window.add(nameLabel).padBottom(10).row();

        final TextField nameField = new TextField("Survivor", skin);
        nameField.setMaxLength(20);
        window.add(nameField).width(300).height(50).padBottom(25).row();

        // Buttons
        Table buttonTable = new Table();

        TextButton saveButton = new TextButton("Save", skin);
        saveButton.getLabel().setFontScale(0.8f);
        saveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                saveScore(nameField.getText());
            }
        });
        buttonTable.add(saveButton).width(150).height(50).padRight(15);

        TextButton cancelButton = new TextButton("Skip", skin);
        cancelButton.getLabel().setFontScale(0.8f);
        cancelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        buttonTable.add(cancelButton).width(150).height(50);

        window.add(buttonTable).padTop(20);

        // Center window on stage
        window.pack();
        // Enforce minimum width/height for "big" feel
        float minWidth = 450;
        float minHeight = 350;
        window.setSize(Math.max(window.getWidth(), minWidth), Math.max(window.getHeight(), minHeight));

        window.setPosition(
                (stage.getWidth() - window.getWidth()) / 2f,
                (stage.getHeight() - window.getHeight()) / 2f);

        stage.addActor(window);
    }

    private void saveScore(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Survivor";
        }

        // Save to leaderboard
        HighScore newScore = new HighScore(playerName, score, survivalTime);
        game.getLeaderboardManager().addScore(newScore);

        // Go to menu (or leaderboard)
        game.goToMenu();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        // Do NOT call dispose() here - ScreenManager handles disposal
    }

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        if (background != null) {
            background.dispose();
            background = null;
        }
    }
}
