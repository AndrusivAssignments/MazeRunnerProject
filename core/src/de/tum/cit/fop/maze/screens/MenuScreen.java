package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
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

/**
 * The MenuScreen class is responsible for displaying the main menu of the game.
 * It extends the LibGDX Screen class and sets up the UI components for the menu.
 */
import com.badlogic.gdx.graphics.Texture;

public class MenuScreen implements Screen {

    private final Stage stage;
    private final MazeRunnerGame game;
    private Texture backgroundTexture;
    private TextButton loadGameButton; // Declare as member
    private Label noSaveLabel;
    private Music entryMusic;
    /**
     * Constructor for MenuScreen. Sets up the camera, viewport, stage, and UI elements.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public MenuScreen(MazeRunnerGame game) {
        this.game = game;
        var camera = new OrthographicCamera();
        camera.zoom = 1.0f; // Set camera zoom for a closer view

        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements
        backgroundTexture = new Texture(Gdx.files.internal("textures/home-screen.png"));
        entryMusic=Gdx.audio.newMusic(Gdx.files.internal("music/entry.mp3"));
        entryMusic.setLooping(true);
        entryMusic.setVolume(0.4f);

        Table table = new Table(); // Create a table for layout
        table.setFillParent(true);// Make the table fill the stage
        table.center();//Ensures content is centered within the table
        table.padBottom(50);
        stage.addActor(table); // Add the table to the stage

        // Add a label as a title
        Label title = new Label("Maze Runner", game.getSkin());
        title.setColor(Color.GOLD);
        table.add(title).padTop(15).row();





        //3.Story Button
        TextButton storyButton = new TextButton("Story",game.getSkin());
        table.add(storyButton).width(225).height(60).padTop(15).row();
        storyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToStoryScreen();
            }
        });
        //4.Rules Button
        TextButton rulesButton = new TextButton("Rules",game.getSkin());
        table.add(rulesButton).width(225).height(60).padTop(5).row();
        rulesButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToRuleScreen();
            }
        });



        // Create and add a button to go to the level selection screen
        TextButton newGameButton = new TextButton("New Game", game.getSkin());
        table.add(newGameButton).width(225).height(60).padTop(5).row();
        newGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelScreen(); // Change to the level selection screen when button is pressed
            }
        });

        TextButton settingsButton = new TextButton("Settings", game.getSkin());
        table.add(settingsButton).width(225).height(60).padTop(5).row();
        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings(); // Change to the settings screen when button is pressed
            }
        });


        loadGameButton = new TextButton("Load Game", game.getSkin());
        table.add(loadGameButton).width(225).height(60).padTop(5).row();
        loadGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!loadGameButton.isDisabled()) {
                    game.loadGame();
                }
            }
        });
        TextButton achievementButton = new TextButton("Achievements", game.getSkin());
        table.add(achievementButton).width(245).height(60).padTop(5).row();
        achievementButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new AchievementScreen(game));
            }
        });

        TextButton exitButton = new TextButton("Exit", game.getSkin());
        table.add(exitButton).width(225).height(60).padTop(5).row();
        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit(); // Exit the application when button is pressed
            }
        });
        noSaveLabel = new Label("No saved progress found", game.getSkin(), "dim");
        table.add(noSaveLabel).padTop(10).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f)); // Update the stage
        stage.draw(); // Draw the stage

    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true); // Update the stage viewport on resize
    }

    @Override
    public void dispose() {
        // Dispose of the stage when screen is disposed
        stage.dispose();
        backgroundTexture.dispose();

        if(entryMusic!=null)
        {
            entryMusic.dispose();
        }
    }

    @Override
    public void show() {
        // Set the input processor so the stage can receive input events
        Gdx.input.setInputProcessor(stage);
        // Check if a save game exists and enable/disable the button accordingly
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        if (prefs.contains("gameState")) {
            loadGameButton.setDisabled(false);
            noSaveLabel.setVisible(false);
        } else {
            loadGameButton.setDisabled(true);
            noSaveLabel.setVisible(true);
        }
        //Entry music
       game.playMenuMusic();
    }

    // The following methods are part of the Screen interface but are not used in this screen.
    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide()
    {
        if(entryMusic!=null)
        {
            entryMusic.pause();
        }
    }
}
