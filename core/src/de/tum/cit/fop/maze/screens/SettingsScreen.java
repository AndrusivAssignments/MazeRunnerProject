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
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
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
        this.keyBindings = game.getKeyBindings();
        stage = new Stage(new ScreenViewport());
        rebuildUI();
    }

    private void rebuildUI() {
        stage.clear();
        Table container = new Table();
        container.setFillParent(true);
        stage.addActor(container);

        container.center();

        Table table = new Table();
        final ScrollPane scroll = new ScrollPane(table, game.getSkin());
        scroll.setFadeScrollBars(false);

        container.add(new Label("Settings", game.getSkin())).padBottom(20).row();
        container.add(scroll).expand().fill().padBottom(20);
        container.row();

        TextButton musicButton = new TextButton(game.isMusicEnabled() ? "Mute Music" : "Unmute Music", game.getSkin());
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
        container.add(musicButton).padTop(20).row();

        for (KeyBindings.Action action : KeyBindings.Action.values()) {
            String keyString = (waitingForInput == action) ? "Press any key..." : Input.Keys.toString(keyBindings.get(action));
            TextButton keyButton = new TextButton(keyString, game.getSkin());
            keyButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    waitingForInput = action;
                    rebuildUI();
                }
            });
            table.add(new Label(action.name(), game.getSkin())).padRight(20);
            table.add(keyButton).width(200).row();
        }

        TextButton resetButton = new TextButton("Reset to Defaults", game.getSkin());
        resetButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                keyBindings.setDefaults();
                keyBindings.save();
                rebuildUI();
            }
        });
        container.add(resetButton).padTop(20).row();

        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        container.add(backButton).padTop(20).row();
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
                    keyBindings.save();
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

