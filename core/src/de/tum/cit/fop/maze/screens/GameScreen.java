package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

import de.tum.cit.fop.maze.entities.GameObject;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.components.CharacterAnimator;
import de.tum.cit.fop.maze.game.HUD;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.KeyBindings;
import de.tum.cit.fop.maze.utils.MapLoader;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


import de.tum.cit.fop.maze.components.DamageVisualEffect;
import de.tum.cit.fop.maze.components.FloatingText; // Import FloatingText
import de.tum.cit.fop.maze.components.ScreenShake; // Import ScreenShake

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private final KeyBindings keyBindings;

    private HUD hud;

    private MapLoader.MapData mapData;
    private Player player;
    private boolean isPaused = false;
    private int initialEnemyCount;

    private String mapPath;

    private ShapeRenderer debugRenderer = new ShapeRenderer();
    
    private List<FloatingText> floatingTexts = new ArrayList<>();
    private ScreenShake screenShake;



    public GameScreen(MazeRunnerGame game, String mapPath, de.tum.cit.fop.maze.game.gamedata.GameState state) {
        this.game = game;
        this.keyBindings = game.getKeyBindings();


        // Camera setup
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.35f;
        
        // Initialize ScreenShake
        screenShake = new ScreenShake();

        font = game.getSkin().getFont("font");

        // Load map
        if (state != null) {
            this.mapPath = state.mapPath;
        } else {
            this.mapPath = mapPath;
        }
        mapData = MapLoader.loadMap(this.mapPath);

        // Create player
        if (state == null) {
            player = new Player(mapData.entryPoint.x, mapData.entryPoint.y);
        } else {
            player = new Player(state.playerPositionX, state.playerPositionY);
            player.setStress(state.playerStress);
            player.setHasKey(state.playerHasKey);
        }
        player.setKeyBindings(keyBindings);
        player.setWalls(mapData.walls);
        player.setEnemies(mapData.enemies);
        player.setKeys(mapData.keys);
        player.setTraps(mapData.traps);
        player.setExits(mapData.exits);
        player.setGame(game);
        
        this.initialEnemyCount = mapData.enemies.size();

        // Enemy obstacles
        List<GameObject> enemyObstacles = new ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
//        enemyObstacles.addAll(mapData.traps);
        enemyObstacles.addAll(mapData.entries);

// Build enemyList (all Enemy objects) so enemies can avoid each other
        List<Enemy> enemyList = new ArrayList<>();
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                enemyList.add((Enemy) obj);
            }
        }

// Connect enemies to obstacles + player + enemy list
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                Enemy enemy = (Enemy) obj;
                enemy.setWalls(enemyObstacles);
                enemy.setPlayer(player);
                enemy.setEnemies(enemyList);
            }
        }

        hud = new HUD(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), font);
        
        // Initialize score
        if (state == null) {
            game.getScoreManager().reset();
        } else {
            game.getScoreManager().setEnemiesKilled(state.enemiesKilled);
            game.getScoreManager().setKeysCollected(state.keysCollected);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public String getMapPath() {
        return mapPath;
    }

    @Override
    public void show() {
        isPaused = false;
    }

    @Override
    public void render(float delta) {
        // Zoom in/out with I/O keys
        if (Gdx.input.isKeyPressed(Input.Keys.I)) {
            camera.zoom -= 0.01f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.O)) {
            camera.zoom += 0.01f;
        }
        camera.zoom = MathUtils.clamp(camera.zoom, 0.2f, 1.0f);

        // ESC -> pause menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToPauseMenu();
            return;
        }

        if (!isPaused && Gdx.input.isKeyJustPressed(keyBindings.get(KeyBindings.Action.ATTACK))) {
            Gdx.app.log("GameScreen", "Attack key pressed");
            if (player != null) player.attack();
        }

        if (!isPaused) {
            // Update player
            if (player != null) {
                player.update(delta);

                if (player.getStress() >= player.getMaxStress()) {
                    game.showGameOver(mapPath, hud.getElapsedTime());
                    return;
                }
                if (player.isFinished()) {
                    int currentEnemies = mapData.enemies.size();
                    int enemiesDefeated = initialEnemyCount - currentEnemies;
                    
                    int virtualLives = Math.max(0, (100 - player.getStress()) / 20);
                    de.tum.cit.fop.maze.game.achievements.AchievementManager.LevelCompletionData data = 
                        new de.tum.cit.fop.maze.game.achievements.AchievementManager.LevelCompletionData(
                            hud.getElapsedTime(),
                            virtualLives, 
                            5, // Max lives (virtual)
                            enemiesDefeated,
                            initialEnemyCount,
                            player.hasRunOutOfStamina()
                        );
                        
                    game.getAchievementManager().notifyEvent(
                        de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.LEVEL_COMPLETED, 
                        data
                    );
                    
                    Gdx.app.log("GameScreen", "Player finished level. Calling showVictory with mapPath: " + mapPath);
                    int score = game.getScoreManager().calculateFinalScore(hud.getElapsedTime());
                    game.showVictory(mapPath, score, hud.getElapsedTime());
                    return;
                }


                // ✅ Round camera position for pixel-art stability
                camera.position.set(
                        (float) Math.floor(player.getPosition().x),
                        (float) Math.floor(player.getPosition().y),
                        0
                );

                // Clamp camera to map boundaries - DISABLED to keep player centered at all times
                /*
                float tileSize = 16f;

                float halfViewW = camera.viewportWidth * camera.zoom / 2f;
                float halfViewH = camera.viewportHeight * camera.zoom / 2f;

                float minX = halfViewW;
                float minY = halfViewH;
                float maxX = (mapData.gridWidth * tileSize) - halfViewW;
                float maxY = (mapData.gridHeight * tileSize) - halfViewH;

                if (maxX > minX) camera.position.x = MathUtils.clamp(camera.position.x, minX, maxX);
                if (maxY > minY) camera.position.y = MathUtils.clamp(camera.position.y, minY, maxY);
                */
            }

            // Update enemies
            if (mapData != null && mapData.enemies != null) {
                for (GameObject enemy : mapData.enemies) {
                    enemy.update(delta);
                }
            }

            // Update traps (animation)
            if (mapData != null && mapData.traps != null) {
                for (GameObject trap : mapData.traps) {
                    trap.update(delta);
                }
            }
            
            // Update floating texts
            Iterator<FloatingText> it = floatingTexts.iterator();
            while (it.hasNext()) {
                FloatingText text = it.next();
                if (text.update(delta)) {
                    it.remove();
                }
            }
        }

        camera.update();
        camera.position.x = (int) camera.position.x;
        camera.position.y = (int) camera.position.y;

        // Apply screen shake
        screenShake.update(delta, camera);

        // --- Render ---
        ScreenUtils.clear(0, 0, 0, 1);

        SpriteBatch batch = game.getSpriteBatch();

        // Draw world
        // --- Draw WORLD ---
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (mapData != null) {
            for (GameObject obj : mapData.getAllObjects()) {
                obj.draw(batch);
            }
        }
        if (player != null) {
            player.draw(batch);
        }
        
        // Draw floating texts
        // Use a smaller font scale for damage text if needed
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        font.getData().setScale(0.3f);
        for (FloatingText text : floatingTexts) {
            text.draw(batch, font);
        }
        font.getData().setScale(oldScaleX, oldScaleY);

        batch.setColor(1f, 1f, 1f, 1f);

        batch.end();

        // --- Draw HUD ---
        int baseScore = (int) game.getScoreManager().getBaseScore();
        hud.renderUI(batch, player, delta, isPaused, baseScore);

        // --- DEBUG: draw hitboxes for EVERYTHING ---
        debugRenderer.setProjectionMatrix(camera.combined);
        debugRenderer.begin(ShapeRenderer.ShapeType.Line);

// Player
        if (player != null) {
            Rectangle r = player.getBounds();
            debugRenderer.rect(r.x, r.y, r.width, r.height);
        }

// Walls
        if (mapData != null && mapData.walls != null) {
            for (GameObject obj : mapData.walls) {
                Rectangle r = obj.getBounds();
                if (r != null) debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

// Enemies
        if (mapData != null && mapData.enemies != null) {
            for (GameObject obj : mapData.enemies) {
                Rectangle r = obj.getBounds();
                if (r != null) debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

// Traps
        if (mapData != null && mapData.traps != null) {
            for (GameObject obj : mapData.traps) {
                Rectangle r = obj.getBounds();
                if (r != null) debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

// Keys
        if (mapData != null && mapData.keys != null) {
            for (GameObject obj : mapData.keys) {
                Rectangle r = obj.getBounds();
                if (r != null) debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }
        debugRenderer.end();

    }
    public void spawnDamageText(float x, float y, int damage) {
        // Offset y slightly to appear above enemy
        floatingTexts.add(new FloatingText(x, y + 16, "-" + damage + " HP", 1.0f, 20f));
    }

    public void triggerScreenShake(float intensity, float duration) {
        screenShake.shake(intensity, duration);
    }

    public HUD getHUD() {
        return hud;
    }

    public void removeAllEnemies() {
        if (mapData != null && mapData.enemies != null) {
            // Remove from mapData.enemies
            Iterator<GameObject> it = mapData.enemies.iterator();
            while (it.hasNext()) {
                GameObject obj = it.next();
                if (obj instanceof Enemy) {
                    it.remove();
                }
            }
        }
    }

    public int getEnemyCount() {
        if (mapData != null && mapData.enemies != null) {
            int count = 0;
            for (GameObject obj : mapData.enemies) {
                if (obj instanceof Enemy) count++;
            }
            return count;
        }
        return 0;
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        hud.resize(width, height);
    }

    @Override public void pause() { isPaused = true; }
    @Override public void resume() { isPaused = false; }
    @Override public void hide() {}

    @Override
    public void dispose() {
        hud.dispose();
    }
}
