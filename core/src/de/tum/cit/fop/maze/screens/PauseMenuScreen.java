package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

import com.badlogic.gdx.graphics.Texture;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.*;

public class PauseMenuScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;
    private Texture backgroundTexture;
    private Label saveNotification;

    public PauseMenuScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        this.backgroundTexture = new Texture(Gdx.files.internal("textures/story-screen.png"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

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

        TextButton levelSelectButton = new TextButton("Select Level", game.getSkin());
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

    @Override
    public void show()
    {
        Gdx.input.setInputProcessor(stage);
        game.playMenuMusic();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0.2f, 1);
        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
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
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }
}
