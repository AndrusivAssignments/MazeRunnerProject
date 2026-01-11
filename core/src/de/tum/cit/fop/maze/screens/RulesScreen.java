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
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class RulesScreen implements Screen
{
    private final MazeRunnerGame game;
    private final Stage stage;
    private Texture backgroundTexture;


    public RulesScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        this.backgroundTexture = new Texture(Gdx.files.internal("textures/story-screen.png"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // 1. Title
        Label titleLabel = new Label("How to Play", game.getSkin());
        table.add(titleLabel).padBottom(30).row();

        // 2. Rules List (Vertical alignment)
        Table rulesTable = new Table();
        rulesTable.add(new Label("- Use WASD or ARROW KEYS to move", game.getSkin())).center().padBottom(10).row();
        rulesTable.add(new Label("- Collect KEYS to open locked doors", game.getSkin())).center().padBottom(10).row();
        rulesTable.add(new Label("- Avoid the ENEMIES at all costs!", game.getSkin())).center().padBottom(10).row();
        rulesTable.add(new Label("- Reach the EXIT to win!", game.getSkin())).center().padBottom(10).row();

        table.add(rulesTable).row();

        // 3. Back Button
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.setColor(Color.GOLD);
        table.add(backButton).width(200).height(50).padTop(40).row();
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
