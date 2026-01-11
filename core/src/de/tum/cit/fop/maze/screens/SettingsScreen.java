package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class SettingsScreen implements Screen {

    private final Stage stage;
    private final MazeRunnerGame game;

    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        var camera = new OrthographicCamera();
        camera.zoom = 1.0f;

        Viewport viewport = new ScreenViewport(camera);
        stage = new Stage(viewport, game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("Settings", game.getSkin());
        table.add(title).padBottom(50).row();

        // Keybindings explanation
        table.add(new Label("--- Key Bindings ---", game.getSkin())).row();
        table.add(new Label("Move Up: W / Up Arrow", game.getSkin())).row();
        table.add(new Label("Move Down: S / Down Arrow", game.getSkin())).row();
        table.add(new Label("Move Left: A / Left Arrow", game.getSkin())).row();
        table.add(new Label("Move Right: D / Right Arrow", game.getSkin())).padBottom(30).row();
        table.add(new Label("Interact: Space", game.getSkin())).row();
        table.add(new Label("Zoom In: I", game.getSkin())).row();
        table.add(new Label("Zoom Out: O", game.getSkin())).row();

        table.add(new Label("Pause Game: Escape", game.getSkin())).padBottom(50).row();



        // Custom Key Binding Button
        TextButton customKeyButton = new TextButton("Custom Key Binding", game.getSkin());
        table.add(customKeyButton).width(350).padBottom(20).row();
        // No functionality for now as requested
        customKeyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.log("SettingsScreen", "Custom Key Binding button pressed (no functionality yet)");
            }
        });

        // Return to Menu Button
        TextButton menuButton = new TextButton("Return to Menu", game.getSkin());
        table.add(menuButton).width(350).row();
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }
}
