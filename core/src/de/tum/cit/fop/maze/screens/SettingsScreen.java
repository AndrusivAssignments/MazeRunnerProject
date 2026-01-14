package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.KeyBindings;

public class SettingsScreen implements Screen {

    private final Stage stage;
    private final MazeRunnerGame game;
    private final KeyBindings keyBindings;

    private KeyBindings.Action waitingForInput = null;

    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        this.keyBindings = new KeyBindings();
        stage = new Stage(new ScreenViewport());
        rebuildUI();
    }

    private void rebuildUI() {
        stage.clear();
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("Settings", game.getSkin())).padBottom(50).row();

        for (KeyBindings.Action action : KeyBindings.Action.values()) {
            TextButton keyButton = new TextButton(Input.Keys.toString(keyBindings.get(action)), game.getSkin());
            keyButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    waitingForInput = action;
                    keyButton.setText("...");
                }
            });
            table.add(new Label(action.name(), game.getSkin())).padRight(20);
            table.add(keyButton).width(200).row();
        }

        TextButton saveButton = new TextButton("Save", game.getSkin());
        saveButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                keyBindings.save();
                game.goToMenu();
            }
        });
        table.add(saveButton).padTop(50).row();

        TextButton resetButton = new TextButton("Reset to Defaults", game.getSkin());
        resetButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                keyBindings.setDefaults();
                keyBindings.save();
                rebuildUI();
            }
        });
        table.add(resetButton).padTop(20).row();

        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backButton).padTop(20).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stage);
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (waitingForInput != null) {
                    keyBindings.set(waitingForInput, keycode);
                    waitingForInput = null;
                    rebuildUI();
                    return true;
                }
                return false;
            }
        });
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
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
}

