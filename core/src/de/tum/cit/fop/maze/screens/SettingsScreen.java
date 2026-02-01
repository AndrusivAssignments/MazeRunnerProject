package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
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
    private Texture backgroundTexture;
    private final boolean returnToPause;

    private KeyBindings.Action waitingForInput = null;

    public SettingsScreen(MazeRunnerGame game, boolean returnToPause) {
        this.game = game;
        this.keyBindings = game.getKeyBindings();
        this.returnToPause = returnToPause;
        stage = new Stage(new ScreenViewport());
        backgroundTexture = new Texture(Gdx.files.internal("textures/settings.jpg"));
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

        // Volume Slider
        Label volumeLabel = new Label("Music Volume", game.getSkin());
        container.add(volumeLabel).padTop(10).row();

        final Slider volumeSlider = new Slider(0f, 1f, 0.01f, false, game.getSkin());
        volumeSlider.setValue(game.getMusicVolume());
        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setMusicVolume(volumeSlider.getValue());
            }
        });
        container.add(volumeSlider).width(300).padTop(5).row();

        // Brightness Slider
        Label brightnessLabel = new Label("Brightness", game.getSkin());
        container.add(brightnessLabel).padTop(10).row();

        final Slider brightnessSlider = new Slider(0.2f, 1f, 0.01f, false, game.getSkin());
        brightnessSlider.setValue(game.getBrightness());
        brightnessSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setBrightness(brightnessSlider.getValue());
            }
        });
        container.add(brightnessSlider).width(300).padTop(5).row();

        for (KeyBindings.Action action : KeyBindings.Action.values()) {
            String keyString = (waitingForInput == action) ? "Press any key..."
                    : Input.Keys.toString(keyBindings.get(action));
            TextButton keyButton = new TextButton(keyString, game.getSkin());
            keyButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    waitingForInput = action;
                    rebuildUI();
                }
            });
            table.add(new Label(action.name(), game.getSkin())).padRight(20);
            table.add(keyButton).width(300).row();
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

        // Clear Progress button - resets all game data
        TextButton clearProgressButton = new TextButton("Clear All Progress", game.getSkin());
        clearProgressButton.setColor(1f, 0.3f, 0.3f, 1f); // Red tint to indicate danger
        clearProgressButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showClearProgressConfirmation();
            }
        });
        container.add(clearProgressButton).padTop(10).row();

        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (returnToPause) {
                    game.goToPauseMenu();
                } else {
                    game.goToMenu();
                }
            }
        });
        container.add(backButton).padTop(20).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();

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
        backgroundTexture.dispose();
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    private void showClearProgressConfirmation() {
        // Create a dialog for confirmation
        com.badlogic.gdx.scenes.scene2d.ui.Dialog dialog = new com.badlogic.gdx.scenes.scene2d.ui.Dialog("Confirm",
                game.getSkin()) {
            @Override
            protected void result(Object object) {
                if ((Boolean) object) {
                    // User confirmed - clear all progress
                    com.badlogic.gdx.Preferences levelPrefs = Gdx.app.getPreferences("MazeRunnerProgress");
                    levelPrefs.clear();
                    levelPrefs.flush();

                    if (game.getSkillManager() != null) {
                        game.getSkillManager().reset();
                    }

                    if (game.getLeaderboardManager() != null) {
                        game.getLeaderboardManager().clearScores();
                    }

                    if (game.getAchievementManager() != null) {
                        game.getAchievementManager().reset();
                    }

                    com.badlogic.gdx.Preferences savePrefs = Gdx.app.getPreferences("MazeRunnerSave");
                    savePrefs.clear();
                    savePrefs.flush();

                    Gdx.app.log("SettingsScreen", "All progress cleared!");
                }
                rebuildUI();
            }
        };

        dialog.text("Are you sure you want to delete\nALL game progress?\n\nThis cannot be undone!");
        dialog.button("Yes", true);
        dialog.button("No", false);
        dialog.key(com.badlogic.gdx.Input.Keys.Y, true);
        dialog.key(com.badlogic.gdx.Input.Keys.N, false);
        dialog.key(com.badlogic.gdx.Input.Keys.ESCAPE, false);
        dialog.show(stage);
    }
}
