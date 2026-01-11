package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class StoryScreen implements Screen
{

    private final MazeRunnerGame game;
    private final Stage stage;
    private Texture backgroundTexture;

    public StoryScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        this.backgroundTexture = new Texture(Gdx.files.internal("textures/story-screen.png"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label titleLabel = new Label("SIGNAL ACQUIRED... ", game.getSkin());
        Label titleLabel2 = new Label("Welcome back to the classic chase.", game.getSkin());
        Label titleLabel3= new Label("You've watched them for years, but now the roles have changed.",game.getSkin());
        Label titleLabel4= new Label("You are no longer just a viewer; you are the runner.",game.getSkin());
        Label titleLabel5= new Label("Welcome to Tom and Jerry: The Lost Levels.", game.getSkin());
        table.add(titleLabel).padBottom(40).row();
        table.add(titleLabel2).padBottom(40).row();
        table.add(titleLabel3).padBottom(40).row();
        table.add(titleLabel4).padBottom(40).row();
        table.add(titleLabel5).padBottom(40).row();
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.setColor(Color.GOLD);
        table.add(backButton).width(200).height(50).padTop(20).row();
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });

    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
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
