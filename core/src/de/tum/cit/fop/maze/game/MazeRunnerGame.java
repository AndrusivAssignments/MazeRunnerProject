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
import de.tum.cit.fop.maze.game.leaderboard.LeaderboardManager;
import de.tum.cit.fop.maze.screens.*;
import de.tum.cit.fop.maze.utils.KeyBindings;
import de.tum.cit.fop.maze.game.achievements.AchievementManager;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;
import de.tum.cit.fop.maze.game.dialog.TutorialManager;

/**
 * The main game class that manages the screen transitions, global assets, and game state.
 * Inherits from {@link Game}.
 */
public class MazeRunnerGame extends Game {
    private ScreenManager screenManager;
    private KeyBindings keyBindings;
    private Screen previousScreen;
    private AchievementManager achievementManager;
    private ScoreManager scoreManager;
    private LeaderboardManager leaderboardManager;
    private SkillManager skillManager;
    private TutorialManager tutorialManager;

    private SpriteBatch spriteBatch;
    private Skin skin;
    private Animation<TextureRegion> characterDownAnimation;
    private Texture walkSheet;

    private Music menuMusic;
    private Music gameMusic;
    private Music heartbeatMusic;

    // Sound Effects
    private com.badlogic.gdx.audio.Sound pickupSound;
    private com.badlogic.gdx.audio.Sound gameOverSound;
    private com.badlogic.gdx.audio.Sound victorySound;

    private boolean isEndlessMode = false;

    // Current game screen reference for inventory saving
    private de.tum.cit.fop.maze.screens.GameScreen currentGameScreen;

    // Console
    private DebugConsole debugConsole;

    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the platform.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
    }

    /**
     * Called when the game is created. Initializes assets, managers, and sets the initial screen.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch();
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        this.loadCharacterAnimation();
        keyBindings = new KeyBindings();
        screenManager = new ScreenManager(this);
        achievementManager = new AchievementManager();
        scoreManager = new ScoreManager();
        leaderboardManager = new LeaderboardManager();
        skillManager = new SkillManager();
        tutorialManager = new TutorialManager();

        // Initialize music
        menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music/mainmusic.mp3"));
        menuMusic.setLooping(true);

        gameMusic = Gdx.audio.newMusic(Gdx.files.internal("music/Spring.mp3"));
        gameMusic.setLooping(true);

        heartbeatMusic = Gdx.audio.newMusic(Gdx.files.internal("music/heartbeats.org.mp3"));
        heartbeatMusic = Gdx.audio.newMusic(Gdx.files.internal("music/heartbeats.org.mp3"));
        heartbeatMusic.setLooping(true);

        // Initialize Sound Effects
        pickupSound = Gdx.audio.newSound(Gdx.files.internal("music/pickup.mp3"));
        gameOverSound = Gdx.audio.newSound(Gdx.files.internal("music/game_over.mp3"));
        victorySound = Gdx.audio.newSound(Gdx.files.internal("music/victory.mp3"));

        updateMusic();

        // Initialize Console
        debugConsole = new DebugConsole(spriteBatch, skin, this);

        // screenManager.showMenuScreen();
        setScreen(new EntryScreen(this));
    }

    /**
     * Called every frame to render the game. Updates music and console.
     */
    @Override
    public void render() {
        super.render(); // Render current screen
        updateMusic();
        if (debugConsole != null) {
            debugConsole.render();
        }
    }

    /**
     * Updates the music playback based on the current screen and game state.
     */
    private void updateMusic() {
        if (!isMusicEnabled()) {
            if (menuMusic.isPlaying())
                menuMusic.stop();
            if (gameMusic.isPlaying())
                gameMusic.stop();
            if (heartbeatMusic.isPlaying())
                heartbeatMusic.stop();
            return;
        }

        float volume = getMusicVolume();
        menuMusic.setVolume(volume);
        gameMusic.setVolume(volume);
        heartbeatMusic.setVolume(volume);

        Screen currentScreen = getScreen();
        boolean isGameScreen = currentScreen instanceof GameScreen || currentScreen instanceof PauseMenuScreen
                || currentScreen instanceof GameOverScreen;
        boolean lowHealth = false;

        if (isGameScreen) {
            GameScreen gs = null;
            if (currentScreen instanceof GameScreen) {
                gs = (GameScreen) currentScreen;
            } else if (currentScreen instanceof PauseMenuScreen) {
                if (previousScreen instanceof GameScreen) {
                    gs = (GameScreen) previousScreen;
                }
            }

            if (gs != null && gs.getPlayer() != null) {
                // High stress (> 50%)
                if (gs.getPlayer().getStress() > 50) {
                    lowHealth = true; // reusing variable name 'lowHealth' for 'highStress' scenario to avoid renaming
                                      // everything
                }
            }
        }

        if (isGameScreen) {
            if (menuMusic.isPlaying())
                menuMusic.stop();

            if (!gameMusic.isPlaying())
                gameMusic.play();

            if (lowHealth) {
                if (!heartbeatMusic.isPlaying())
                    heartbeatMusic.play();
            } else {
                if (heartbeatMusic.isPlaying())
                    heartbeatMusic.stop();
            }
        } else {
            if (gameMusic.isPlaying())
                gameMusic.stop();
            if (heartbeatMusic.isPlaying())
                heartbeatMusic.stop();

            if (!menuMusic.isPlaying())
                menuMusic.play();
        }
    }

    /**
     * Called when the window is resized.
     *
     * @param width  The new width.
     * @param height The new height.
     */
    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (debugConsole != null) {
            debugConsole.resize(width, height);
        }
    }

    /**
     * Gets the score manager.
     *
     * @return The score manager.
     */
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /**
     * Checks if music is enabled.
     *
     * @return True if music is enabled, false otherwise.
     */
    public boolean isMusicEnabled() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        return prefs.getBoolean("music.enabled", true);
    }

    /**
     * Sets whether music is enabled.
     *
     * @param enabled True to enable music, false to disable.
     */
    public void setMusicEnabled(boolean enabled) {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        prefs.putBoolean("music.enabled", enabled);
        prefs.flush();
        updateMusic();
    }

    /**
     * Gets the music volume.
     *
     * @return The music volume (0.0 to 1.0).
     */
    public float getMusicVolume() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        return prefs.getFloat("music.volume", 0.5f);
    }

    /**
     * Sets the music volume.
     *
     * @param volume The volume (0.0 to 1.0).
     */
    public void setMusicVolume(float volume) {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        prefs.putFloat("music.volume", volume);
        prefs.flush();
        updateMusic();
    }

    /**
     * Gets the brightness setting.
     *
     * @return The brightness level.
     */
    public float getBrightness() {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        return prefs.getFloat("brightness", 1.0f);
    }

    /**
     * Sets the brightness setting.
     *
     * @param brightness The brightness level.
     */
    public void setBrightness(float brightness) {
        Preferences prefs = Gdx.app.getPreferences("MazeRunnerSettings");
        prefs.putFloat("brightness", brightness);
        prefs.flush();
    }

    /**
     * Gets the key bindings.
     *
     * @return The key bindings.
     */
    public KeyBindings getKeyBindings() {
        return keyBindings;
    }

    /**
     * Gets the previously active screen.
     *
     * @return The previous screen.
     */
    public Screen getPreviousScreen() {
        return previousScreen;
    }

    /**
     * Navigates to the main menu.
     */
    public void goToMenu() {
        screenManager.showMenuScreen();
    }

    /**
     * Navigates to the achievements screen.
     */
    public void goToAchievements() {
        // screenManager.showAchievementsScreen(); // TODO: Implement in ScreenManager
        setScreen(new de.tum.cit.fop.maze.screens.AchievementsScreen(this));
    }

    /**
     * Navigates to the skill tree screen.
     */
    public void goToSkillTree() {
        setScreen(new de.tum.cit.fop.maze.screens.SkillTreeScreen(this));
    }

    /**
     * Navigates to the inventory screen.
     */
    public void goToInventory() {
        setScreen(new de.tum.cit.fop.maze.screens.InventoryScreen(this));
    }

    /**
     * Placeholder for navigating to the story screen.
     */
    public void goToStoryScreen()

    {

        // setScreen(new StoryScreen(this));

    }

    /**
     * Placeholder for navigating to the rule screen.
     */
    public void goToRuleScreen()

    {

        // setScreen(new RulesScreen(this));

    }

    /**
     * Navigates to the settings screen.
     */
    public void goToSettings() {
        boolean fromPause = getScreen() instanceof PauseMenuScreen;
        screenManager.showSettingsScreen(fromPause);
    }

    /**
     * Navigates to the endless survival screen (mode selection).
     */
    public void goToEndlessSurvival() {
        screenManager.showEndlessSurvivalScreen();
    }

    /**
     * Starts an endless game with the specified seed and difficulty.
     *
     * @param seed       The random seed.
     * @param difficulty The difficulty level.
     */
    public void goToEndlessGame(long seed, int difficulty) {
        isEndlessMode = true;
        screenManager.showEndlessGameScreen(seed, difficulty);
    }

    /**
     * Navigates to the debug screen.
     */
    public void goToDebug() {
        screenManager.showDebugScreen();
    }

    /**
     * Navigates to the level selection screen (or default game start).
     */
    public void goToGame() {
        screenManager.showLevelScreen();
    }

    /**
     * Starts the game with a specific map.
     *
     * @param mapPath The path to the map file.
     */
    public void goToGame(String mapPath) {
        screenManager.showGameScreen(mapPath, null);
    }

    /**
     * Starts the game with a saved state.
     *
     * @param state The game state to load.
     */
    public void goToGame(GameState state) {
        screenManager.showGameScreen(state.mapPath, state);
    }

    /**
     * Navigates to the story mode screen (intro).
     */
    public void goToStoryMode() {
        setScreen(new StoryModeScreen(this));
    }

    /**
     * Navigates to the level selection screen.
     */
    public void goToLevelScreen() {
        screenManager.showLevelScreen();
    }

    /**
     * Gets the current game screen.
     *
     * @return The active GameScreen, or null if not active.
     */
    public de.tum.cit.fop.maze.screens.GameScreen getGameScreen() {
        return currentGameScreen;
    }

    /**
     * Sets the reference to the current game screen.
     *
     * @param gs The GameScreen instance.
     */
    public void setGameScreen(de.tum.cit.fop.maze.screens.GameScreen gs) {
        this.currentGameScreen = gs;
    }

    /**
     * Pauses the game and shows the pause menu.
     */
    public void goToPauseMenu() {
        if (getScreen() instanceof GameScreen) {
            previousScreen = getScreen();
            ((GameScreen) getScreen()).pause();
        }
        setScreen(new PauseMenuScreen(this));
    }

    /**
     * Resumes the game from the pause menu.
     */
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

    /**
     * Saves the current game state to preferences.
     */
    public void saveGame() {
        GameScreen gameScreen = null;
        if (getScreen() instanceof GameScreen) {
            gameScreen = (GameScreen) getScreen();
        } else if (getScreen() instanceof PauseMenuScreen && previousScreen instanceof GameScreen) {
            gameScreen = (GameScreen) previousScreen;
        } else if (currentGameScreen != null) {
            gameScreen = currentGameScreen;
        }

        if (gameScreen != null) {
            GameState state = new GameState();
            state.mapPath = gameScreen.getMapPath();
            state.playerPositionX = gameScreen.getPlayer().getPosition().x;
            state.playerPositionY = gameScreen.getPlayer().getPosition().y;
            state.playerStress = gameScreen.getPlayer().getStress();
            state.playerHasKey = gameScreen.getPlayer().hasKey();
            state.enemiesKilled = scoreManager.getEnemiesKilled();

            Json json = new Json();
            String gameStateJson = json.toJson(state);

            Gdx.app.log("Game", "Saving game state: " + gameStateJson);
            Gdx.app.log("Game", "Player position: (" + state.playerPositionX + ", " + state.playerPositionY + ")");
            Gdx.app.log("Game", "Player stress: " + state.playerStress);
            Gdx.app.log("Game", "Player has key: " + state.playerHasKey);

            Preferences prefs = Gdx.app.getPreferences("MazeRunnerSave");
            prefs.putString("gameState", gameStateJson);
            prefs.flush();
            Gdx.app.log("Game", "Game saved!");
        } else {
            Gdx.app.log("Game", "Unable to save game: GameScreen not found.");
        }
    }

    /**
     * Loads the game state from preferences.
     */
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
                Gdx.app.log("Game",
                        "Loaded player position: (" + state.playerPositionX + ", " + state.playerPositionY + ")");
                Gdx.app.log("Game", "Loaded player stress: " + state.playerStress);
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

    /**
     * Shows the victory screen.
     *
     * @param mapPath   The path of the completed map.
     * @param score     The final score.
     * @param timeTaken The time taken to complete the level.
     */
    public void showVictory(String mapPath, int score, float timeTaken) {
        playVictorySound();
        screenManager.showVictoryScreen(mapPath, score, timeTaken);
    }

    /**
     * Shows the game over screen.
     *
     * @param mapPath The path of the map where game over occurred.
     */
    public void showGameOver(String mapPath) {
        showGameOver(mapPath, 0);
    }

    /**
     * Shows the game over screen (with time taken, for endless mode).
     *
     * @param mapPath   The path of the map.
     * @param timeTaken The time survived.
     */
    public void showGameOver(String mapPath, float timeTaken) {
        playGameOverSound();
        if (isEndlessMode) {
            // Trigger endless mode achievements (Survivor, Endurance)
            int survivalSeconds = (int) timeTaken;
            achievementManager.notifyEvent(
                    de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.ENDLESS_GAME_OVER,
                    survivalSeconds);
            Gdx.app.postRunnable(() -> screenManager.showEndlessGameOverScreen(survivalSeconds));
        } else {
            screenManager.showGameOverScreen(mapPath);
        }
    }

    /**
     * Loads the character animation frames.
     */
    private void loadCharacterAnimation() {
        walkSheet = new Texture(Gdx.files.internal("textures/redlittlehood/Haley.png"));
        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        for (int col = 0; col < animationFrames; col++) {
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        characterDownAnimation = new Animation<>(0.1f, walkFrames);
    }

    /**
     * Stops the menu music.
     */
    public void stopMenuMusic() {
        updateMusic();
    }

    /**
     * Plays the menu music.
     */
    public void playMenuMusic() {
        updateMusic();
    }

    /**
     * Disposes of the game assets.
     */
    @Override
    public void dispose() {
        getScreen().hide();
        getScreen().dispose();
        spriteBatch.dispose();
        skin.dispose();
        if (debugConsole != null) {
            debugConsole.dispose();
        }
        if (menuMusic != null) {
            menuMusic.dispose();
        }
        if (gameMusic != null) {
            gameMusic.dispose();
        }
        if (heartbeatMusic != null) {
            heartbeatMusic.dispose();
        }
        if (pickupSound != null) pickupSound.dispose();
        if (gameOverSound != null) gameOverSound.dispose();
        if (victorySound != null) victorySound.dispose();
        if (walkSheet != null) {
            walkSheet.dispose();
        }
    }

    /**
     * Gets the UI skin.
     *
     * @return The skin.
     */
    public Skin getSkin() {
        return skin;
    }

    /**
     * Gets the character down animation.
     *
     * @return The animation.
     */
    public Animation<TextureRegion> getCharacterDownAnimation() {
        return characterDownAnimation;
    }

    /**
     * Gets the sprite batch.
     *
     * @return The sprite batch.
     */
    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }

    /**
     * Gets the achievement manager.
     *
     * @return The achievement manager.
     */
    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    /**
     * Gets the leaderboard manager.
     *
     * @return The leaderboard manager.
     */
    public LeaderboardManager getLeaderboardManager() {
        return leaderboardManager;
    }

    /**
     * Gets the skill manager.
     *
     * @return The skill manager.
     */
    public SkillManager getSkillManager() {
        return skillManager;
    }

    /**
     * Gets the tutorial manager.
     *
     * @return The tutorial manager.
     */
    public TutorialManager getTutorialManager() {
        return tutorialManager;
    }

    /**
     * Navigates to the leaderboard screen.
     */
    public void goToLeaderboard() {
        setScreen(new LeaderboardScreen(this));
    }

    /**
     * Gets the debug console.
     *
     * @return The debug console.
     */
    public DebugConsole getDebugConsole() {
        return debugConsole;
    }

    /**
     * Checks if the game is in endless mode.
     *
     * @return True if in endless mode.
     */
    public boolean isEndlessMode() {
        return isEndlessMode;
    }

    /**
     * Sets the endless mode flag.
     *
     * @param endlessMode True to enable endless mode.
     */
    public void setEndlessMode(boolean endlessMode) {
        isEndlessMode = endlessMode;
    }

    // --- Global Inventory Persistence ---
    private static final String INVENTORY_PREFS = "MazeRunnerInventory";

    /**
     * Save player's current inventory to global persistent storage.
     * Called when level is completed successfully.
     * 
     * @param player The player whose inventory to save.
     */
    public void savePlayerInventoryToGlobal(de.tum.cit.fop.maze.entities.Player player) {
        if (player == null) return;
        
        Preferences prefs = Gdx.app.getPreferences(INVENTORY_PREFS);
        
        // Add current inventory to global totals
        int apples = prefs.getInteger("apples", 0) + player.getItemCount(de.tum.cit.fop.maze.entities.Collectible.Type.APPLE);
        int teddies = prefs.getInteger("teddies", 0) + player.getItemCount(de.tum.cit.fop.maze.entities.Collectible.Type.TEDDY);
        int letters = prefs.getInteger("letters", 0) + player.getItemCount(de.tum.cit.fop.maze.entities.Collectible.Type.LETTER);
        int codes = prefs.getInteger("codes", 0) + player.getItemCount(de.tum.cit.fop.maze.entities.Collectible.Type.CODE);
        
        prefs.putInteger("apples", apples);
        prefs.putInteger("teddies", teddies);
        prefs.putInteger("letters", letters);
        prefs.putInteger("codes", codes);
        prefs.flush();
        
        Gdx.app.log("Game", "Saved inventory to global: Apples=" + apples + ", Teddies=" + teddies);
    }

    /**
     * Get global inventory counts.
     * @return int array: [apples, teddies, letters, codes]
     */
    public int[] getGlobalInventory() {
        Preferences prefs = Gdx.app.getPreferences(INVENTORY_PREFS);
        return new int[] {
            prefs.getInteger("apples", 0),
            prefs.getInteger("teddies", 0),
            prefs.getInteger("letters", 0),
            prefs.getInteger("codes", 0)
        };
    }

    /**
     * Sell items from global inventory for XP.
     * @param type Collectible type to sell
     * @param amount Number to sell
     * @return XP gained
     */
    public int sellGlobalItem(de.tum.cit.fop.maze.entities.Collectible.Type type, int amount) {
        Preferences prefs = Gdx.app.getPreferences(INVENTORY_PREFS);
        String key = switch (type) {
            case APPLE -> "apples";
            case TEDDY -> "teddies";
            case LETTER -> "letters";
            case CODE -> "codes";
            default -> null;
        };
        
        if (key == null) return 0;
        
        int current = prefs.getInteger(key, 0);
        int toSell = Math.min(current, amount);
        if (toSell <= 0) return 0;
        
        prefs.putInteger(key, current - toSell);
        prefs.flush();
        
        // XP values per item type
        int xpPerItem = switch (type) {
            case APPLE -> 1000;
            case TEDDY -> 5000;
            case LETTER -> 3000;
            case CODE -> 4000;
            default -> 500;
        };
        
        int xpGained = toSell * xpPerItem;
        skillManager.addXP(xpGained);
        Gdx.app.log("Game", "Sold " + toSell + " " + type + " for " + xpGained + " XP");
        return xpGained;
    }

    /**
     * Plays the pickup sound effect.
     */
    public void playPickupSound() {
        if (isMusicEnabled()) {
            pickupSound.play(getMusicVolume());
        }
    }

    /**
     * Plays the game over sound effect.
     */
    public void playGameOverSound() {
        if (isMusicEnabled()) {
            gameOverSound.play(getMusicVolume());
        }
    }

    /**
     * Plays the victory sound effect.
     */
    public void playVictorySound() {
        if (isMusicEnabled()) {
            victorySound.play(getMusicVolume());
        }
    }
}