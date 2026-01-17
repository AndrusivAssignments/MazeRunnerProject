package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.game.gamedata.GameState;
import de.tum.cit.fop.maze.screens.*;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {
    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    private de.tum.cit.fop.maze.screens.PauseMenuScreen pauseMenuScreen;
    private de.tum.cit.fop.maze.screens.LevelScreen levelScreen;
    private de.tum.cit.fop.maze.screens.SettingsScreen settingsScreen;


    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;

    // UI Skin
    private Skin skin;

    // Character animation downwards
    private Animation<TextureRegion> characterDownAnimation;

    private Music backgroundMusic;

    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
    }

    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch(); // Create SpriteBatch
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json")); // Load UI skin
        this.loadCharacterAnimation(); // Load character animation

        // Play some background music
        // Background sound
         backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music/entry.mp3"));
        //commenting out music for now its so annoying
        backgroundMusic.setLooping(true);
        backgroundMusic.play();


        goToMenu(); // Navigate to the menu screen
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        if (menuScreen == null) {
            menuScreen = new MenuScreen(this);
        }
        this.setScreen(menuScreen); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }
    public void goToStoryScreen()
    {
        setScreen(new StoryScreen(this));
    }
    public void goToRuleScreen()
    {
        setScreen(new RulesScreen(this));
    }

    /**
     * Switches to the settings screen.
     */
    public void goToSettings() {
        if (settingsScreen == null) {
            settingsScreen = new de.tum.cit.fop.maze.screens.SettingsScreen(this);
        }
        this.setScreen(settingsScreen);
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }
    }


    /**
     * Switches to the game screen.
     */
    public void goToGame() {
        goToGame("maps/level-1.properties"); // Default level
    }

    public void goToGame(String mapPath) {
        // Delete old save file when starting a new game
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        prefs.remove("gameState");
        prefs.flush();
        Gdx.app.log("Game", "Previous save file deleted.");

        this.gameScreen = new GameScreen(this, mapPath, null);
        this.setScreen(this.gameScreen);
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
        if (levelScreen != null) {
            levelScreen.dispose();
            levelScreen = null;
        }
    }

    public void goToGame(GameState state) {
        this.gameScreen = new GameScreen(this, state.mapPath, state);
        this.setScreen(this.gameScreen);
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }
        if (levelScreen != null) {
            levelScreen.dispose();
            levelScreen = null;
        }
    }


    public void goToLevelScreen() {
        this.setScreen(new de.tum.cit.fop.maze.screens.LevelScreen(this));
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }
    }

    public void goToPauseMenu() {
        if (this.gameScreen != null) {
            this.gameScreen.pause();
        }
        this.setScreen(new de.tum.cit.fop.maze.screens.PauseMenuScreen(this));
    }

    public void resumeGame() {
        if (this.gameScreen != null) {
            this.setScreen(this.gameScreen);
            this.gameScreen.resume();
        } else {
            goToGame();
        }
    }

    public void saveGame() {
        if (gameScreen != null) {
            GameState state = new GameState();
            state.mapPath = gameScreen.getMapPath();
            state.playerPositionX = gameScreen.getPlayer().getPosition().x;
            state.playerPositionY = gameScreen.getPlayer().getPosition().y;
            state.playerLives = gameScreen.getPlayer().getLives();
            state.playerHasKey = gameScreen.getPlayer().hasKey();
            state.elapsedTimer=gameScreen.getGameTimer();
            state.cheeseCount=gameScreen.getCheeseCount();
            state.score = gameScreen.getScore();

            Json json = new Json();
            String gameStateJson = json.toJson(state);

            Gdx.app.log("Game", "Saving game state: " + gameStateJson);

            Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
            prefs.putString("gameState", gameStateJson);
            prefs.flush();
            Gdx.app.log("Game", "Game saved!");
        }
    }

    public void loadGame() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        String gameStateJson = prefs.getString("gameState", null);

        if (gameStateJson != null) {
            Gdx.app.log("Game", "Loading game state: " + gameStateJson);
            Json json = new Json();
            GameState state = json.fromJson(GameState.class, gameStateJson);
            goToGame(state);
            Gdx.app.log("Game", "Game loaded!");
        } else {
            Gdx.app.log("Game", "No save file found.");
        }
    }
     //Victory and Game over

    public void showVictory(int score)
    {
        setScreen(new VictoryScreen(this,score));
    }
    public void showGameOver()
    {
        setScreen(new GameOverScreen(this));
    }
    /**
     * Loads the character animation from the character.png file.
     */
    private void loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("textures/character.png"));

        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;

        // libGDX internal Array instead of ArrayList because of performance
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);

        // Add all frames to the animation
        for (int col = 0; col < animationFrames; col++) {
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }

        characterDownAnimation = new Animation<>(0.1f, walkFrames);
    }
    //Music playing
    public void stopMenuMusic()
    {
        if(backgroundMusic.isPlaying())
        {
            backgroundMusic.stop();
        }
    }
    public void playMenuMusic()
    {
        if(!backgroundMusic.isPlaying())
        {
            backgroundMusic.play();
        }
    }

    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        spriteBatch.dispose(); // Dispose the spriteBatch
        skin.dispose(); // Dispose the skin
        if(backgroundMusic!=null)
        {
            backgroundMusic.dispose();
        }
    }

    // Getter methods
    public Skin getSkin() {
        return skin;
    }

    public Animation<TextureRegion> getCharacterDownAnimation() {
        return characterDownAnimation;
    }

    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }
}
