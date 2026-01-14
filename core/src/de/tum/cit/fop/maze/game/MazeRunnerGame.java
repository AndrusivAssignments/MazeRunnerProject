package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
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
import de.tum.cit.fop.maze.utils.KeyBindings;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

public class MazeRunnerGame extends Game {
    private ScreenManager screenManager;
    private KeyBindings keyBindings;
    private Screen previousScreen;

    private SpriteBatch spriteBatch;
    private Skin skin;
    private Animation<TextureRegion> characterDownAnimation;

    private Music backgroundMusic;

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

        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music/background.mp3"));
        backgroundMusic.setLooping(true);
        //backgroundMusic.play();

        screenManager.showMenuScreen();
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

    public void goToGame() {
        goToGame("maps/level-1.properties");
    }

    public void goToGame(String mapPath) {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
        prefs.remove("gameState");
        prefs.flush();
        Gdx.app.log("Game", "Previous save file deleted.");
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
        screenManager.showPauseMenuScreen();
    }

    public void resumeGame() {
        if (previousScreen != null) {
            setScreen(previousScreen);
            previousScreen = null;
        } else {
            screenManager.showGameScreen("maps/level-1.properties", null);
        }
    }

    public void saveGame() {
        if (getScreen() instanceof GameScreen) {
            GameScreen gameScreen = (GameScreen) getScreen();
            GameState state = new GameState();
            state.mapPath = gameScreen.getMapPath();
            state.playerPositionX = gameScreen.getPlayer().getPosition().x;
            state.playerPositionY = gameScreen.getPlayer().getPosition().y;
            state.playerLives = gameScreen.getPlayer().getLives();
            state.playerHasKey = gameScreen.getPlayer().hasKey();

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

        public void showVictory()

        {

            // setScreen(new VictoryScreen(this));

        }

        public void showGameOver()

        {

            // setScreen(new GameOverScreen(this));

        }

    private void loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("textures/character.png"));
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
        if (backgroundMusic != null) {
            backgroundMusic.dispose();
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
}

