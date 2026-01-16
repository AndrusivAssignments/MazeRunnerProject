package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.gamedata.GameState;
import de.tum.cit.fop.maze.screens.*;
import de.tum.cit.fop.maze.utils.KeyBindings;
import de.tum.cit.fop.maze.game.achievements.AchievementManager;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

public class MazeRunnerGame extends Game {
    private ScreenManager screenManager;
    private KeyBindings keyBindings;
    private Screen previousScreen;
    private AchievementManager achievementManager;
    private ScoreManager scoreManager;

    private SpriteBatch spriteBatch;
    private Skin skin;
    private Animation<TextureRegion> characterDownAnimation;
    private Texture walkSheet;

    private Music backgroundMusic;

    // Console
    private Stage consoleStage;
    private TextField consoleInput;
    private boolean isConsoleOpen = false;
    private InputProcessor lastInputProcessor;

    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
    }

    @Override
    public void create() {
        spriteBatch = new SpriteBatch();
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        this.loadCharacterAnimation();
        keyBindings = new KeyBindings();
        screenManager = new ScreenManager(this);
        achievementManager = new AchievementManager();
        scoreManager = new ScoreManager();
        //music/Menu_Dusk_in_Mondstadt_spotdown.org.mp3
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music/Menu_Dusk_in_Mondstadt_spotdown.org.mp3"));
        backgroundMusic.setLooping(true);
        if (isMusicEnabled()) {
            backgroundMusic.play();
        }

        // Initialize Console
        consoleStage = new Stage(new ScreenViewport(), spriteBatch);
        consoleInput = new TextField("", skin);
        consoleInput.setMessageText("Enter command...");
        consoleInput.setWidth(Gdx.graphics.getWidth());
        consoleInput.setPosition(0, Gdx.graphics.getHeight() - 30); // Top of screen
        consoleStage.addActor(consoleInput);

        // screenManager.showMenuScreen();
        setScreen(new EntryScreen(this));
    }

    @Override
    public void render() {
        super.render(); // Render current screen

        // Toggle Console
        if (Gdx.input.isKeyJustPressed(Input.Keys.C) && (Gdx.input.isKeyPressed(Input.Keys.SYM) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT))) {
            toggleConsole();
        }

        if (isConsoleOpen) {
            consoleStage.act(Gdx.graphics.getDeltaTime());
            consoleStage.draw();
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (consoleStage != null) {
            consoleStage.getViewport().update(width, height, true);
            consoleInput.setWidth(width);
            consoleInput.setPosition(0, height - consoleInput.getHeight());
        }
    }

    private void toggleConsole() {
        isConsoleOpen = !isConsoleOpen;
        if (isConsoleOpen) {
            lastInputProcessor = Gdx.input.getInputProcessor();
            Gdx.input.setInputProcessor(consoleStage);
            consoleStage.setKeyboardFocus(consoleInput);
        } else {
            Gdx.input.setInputProcessor(lastInputProcessor);
            consoleInput.setText(""); // Clear input on close
        }
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public boolean isMusicEnabled() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        return prefs.getBoolean("music.enabled", true);
    }

    public void setMusicEnabled(boolean enabled) {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        prefs.putBoolean("music.enabled", enabled);
        prefs.flush();
    }


    public KeyBindings getKeyBindings() {
        return keyBindings;
    }

    public Screen getPreviousScreen() {
        return previousScreen;
    }

    public void goToMenu() {
        screenManager.showMenuScreen();
    }

    public void goToAchievements() {
        // screenManager.showAchievementsScreen(); // TODO: Implement in ScreenManager
        setScreen(new de.tum.cit.fop.maze.screens.AchievementsScreen(this));
    }

        public void goToStoryScreen()

        {

            // setScreen(new StoryScreen(this));

        }

        public void goToRuleScreen()

        {

            // setScreen(new RulesScreen(this));

        }

    public void goToSettings() {
        screenManager.showSettingsScreen();
    }

    public void goToEndlessSurvival() {
        screenManager.showEndlessSurvivalScreen();
    }

    public void goToDebug() {
        screenManager.showDebugScreen();
    }

    public void goToGame() {
        screenManager.showLevelScreen();
    }

    public void goToGame(String mapPath) {
        screenManager.showGameScreen(mapPath, null);
    }

    public void goToGame(GameState state) {
        screenManager.showGameScreen(state.mapPath, state);
    }

    public void goToLevelScreen() {
        screenManager.showLevelScreen();
    }

    public void goToPauseMenu() {
        if (getScreen() instanceof GameScreen) {
            previousScreen = getScreen();
            ((GameScreen) getScreen()).pause();
        }
        setScreen(new PauseMenuScreen(this));
    }

    public void resumeGame() {
        if (previousScreen != null) {
            Screen oldScreen = getScreen();
            setScreen(previousScreen);
            if (oldScreen != null) {
                oldScreen.dispose();
            }
            previousScreen = null;
        } else {
            screenManager.showGameScreen("maps/level-1.properties", null);
        }
    }

    public void saveGame() {
        GameScreen gameScreen = null;
        if (getScreen() instanceof GameScreen) {
            gameScreen = (GameScreen) getScreen();
        } else if (getScreen() instanceof PauseMenuScreen && previousScreen instanceof GameScreen) {
            gameScreen = (GameScreen) previousScreen;
        }

        if (gameScreen != null) {
            GameState state = new GameState();
            state.mapPath = gameScreen.getMapPath();
            state.playerPositionX = gameScreen.getPlayer().getPosition().x;
            state.playerPositionY = gameScreen.getPlayer().getPosition().y;
            state.playerLives = gameScreen.getPlayer().getLives();
            state.playerHasKey = gameScreen.getPlayer().hasKey();
            state.enemiesKilled = scoreManager.getEnemiesKilled();
            state.keysCollected = scoreManager.getKeysCollected();

            Json json = new Json();
            String gameStateJson = json.toJson(state);

            Gdx.app.log("Game", "Saving game state: " + gameStateJson);
            Gdx.app.log("Game", "Player position: (" + state.playerPositionX + ", " + state.playerPositionY + ")");
            Gdx.app.log("Game", "Player lives: " + state.playerLives);
            Gdx.app.log("Game", "Player has key: " + state.playerHasKey);

            Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
            prefs.putString("gameState", gameStateJson);
            prefs.flush();
            Gdx.app.log("Game", "Game saved!");
        } else {
            Gdx.app.log("Game", "Unable to save game: GameScreen not found.");
        }
    }

    public void loadGame() {
        Gdx.app.log("Game", "Attempting to load game...");
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        String gameStateJson = prefs.getString("gameState", null);

        if (gameStateJson != null) {
            Gdx.app.log("Game", "Found save file. Contents: " + gameStateJson);
            Json json = new Json();
            GameState state = null;
            try {
                state = json.fromJson(GameState.class, gameStateJson);
                Gdx.app.log("Game", "Successfully deserialized game state.");
            } catch (Exception e) {
                Gdx.app.log("Game", "Error deserializing game state: " + e.getMessage());
                return;
            }

            if (state != null) {
                Gdx.app.log("Game", "Loaded player position: (" + state.playerPositionX + ", " + state.playerPositionY + ")");
                Gdx.app.log("Game", "Loaded player lives: " + state.playerLives);
                Gdx.app.log("Game", "Loaded player has key: " + state.playerHasKey);
                Gdx.app.log("Game", "Loaded map path: " + state.mapPath);

                goToGame(state);
                Gdx.app.log("Game", "Game loaded!");
            } else {
                Gdx.app.log("Game", "Deserialized game state is null.");
            }
        } else {
            Gdx.app.log("Game", "No save file found.");
        }
    }

    public void showVictory(String mapPath, int score, float timeTaken) {
        screenManager.showVictoryScreen(mapPath, score, timeTaken);
    }

    public void showGameOver(String mapPath) {
        screenManager.showGameOverScreen(mapPath);
    }

    private void loadCharacterAnimation() {
        walkSheet = new Texture(Gdx.files.internal("textures/character.png"));
        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        for (int col = 0; col < animationFrames; col++) {
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        characterDownAnimation = new Animation<>(0.1f, walkFrames);
    }

    public void stopMenuMusic() {
        if (backgroundMusic.isPlaying()) {
            backgroundMusic.stop();
        }
    }

    public void playMenuMusic() {
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    @Override
    public void dispose() {
        getScreen().hide();
        getScreen().dispose();
        spriteBatch.dispose();
        skin.dispose();
        if (consoleStage != null) {
            consoleStage.dispose();
        }
        if (backgroundMusic != null) {
            backgroundMusic.dispose();
        }
        if (walkSheet != null) {
            walkSheet.dispose();
        }
    }

    public Skin getSkin() {
        return skin;
    }

    public Animation<TextureRegion> getCharacterDownAnimation() {
        return characterDownAnimation;
    }

    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }

    public AchievementManager getAchievementManager() {
        return achievementManager;
    }
}

