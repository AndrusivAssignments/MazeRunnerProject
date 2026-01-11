package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

import de.tum.cit.fop.maze.entities.GameObject;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.entities.CharacterAnimator;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.MapLoader;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;

    // HUD camera (screen-space)
    private OrthographicCamera hudCamera;

    // HUD hearts
    private Texture hudTexture;
    private TextureRegion fullHeart;
    private TextureRegion emptyHeart;
    private int maxLives = 5;

    private int cheeseCount;

    private MapLoader.MapData mapData;
    private Player player;
    private boolean isPaused = false;

    private String mapPath;

    private Sound collectedSound;

    // --- Attack settings ---
    private float attackCooldown = 0.25f; // seconds between attacks
    private float attackTimer = 0f;

    public GameScreen(MazeRunnerGame game, String mapPath) {
        this(game, mapPath, null);
    }

    public GameScreen(MazeRunnerGame game, String mapPath, de.tum.cit.fop.maze.game.gamedata.GameState state) {
        this.game = game;


        // Camera setup
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.5f;

        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false);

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
            player.setLives(state.playerLives);
            player.setHasKey(state.playerHasKey);
        }
        player.setWalls(mapData.walls);

        // Enemy obstacles
        List<GameObject> enemyObstacles = new ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
        enemyObstacles.addAll(mapData.traps);
        enemyObstacles.addAll(mapData.entries);

        // Connect enemies to obstacles + player
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                Enemy enemy = (Enemy) obj;
                enemy.setWalls(enemyObstacles);
                enemy.setPlayer(player);
            }
        }

        // HUD texture (pixel art)
        hudTexture = new Texture(Gdx.files.internal("textures/objects.png"));
        hudTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        TextureRegion[][] tiles = TextureRegion.split(hudTexture, 16, 16);
        int HEART_ROW = 0;
        int FULL_HEART_COL = 4;
        int EMPTY_HEART_COL = 8;

        fullHeart = tiles[HEART_ROW][FULL_HEART_COL];
        emptyHeart = tiles[HEART_ROW][EMPTY_HEART_COL];

        //Sound
        game.stopMenuMusic();
        collectedSound=Gdx.audio.newSound(Gdx.files.internal("music/key_pickup.mp3"));
    }

    public Player getPlayer() {
        return player;
    }

    public String getMapPath() {
        return mapPath;
    }

    @Override
    public void show() {}

    @Override
    public void render(float delta) {
        // Zoom in/out with I/O keys
        if (Gdx.input.isKeyPressed(Input.Keys.I)) {
            camera.zoom -= 0.01f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.O)) {
            camera.zoom += 0.01f;
        }
        camera.zoom = MathUtils.clamp(camera.zoom, 0.3f, 1.0f);

        // ESC -> pause menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToPauseMenu();
            return;
        }

        // Update attack timer
        attackTimer -= delta;

        // SPACE -> attack (one hit per press + cooldown)
        if (!isPaused && Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && attackTimer <= 0f) {
            if (player != null) player.attack(); // play attack animation
            tryAttack();                         // apply damage to enemy in range
            attackTimer = attackCooldown;
        }

        if (!isPaused) {
            // Update player
            if (player != null) {
                player.update(delta);
                //Chessecount logic
                Iterator<GameObject> cheese = mapData.keys.iterator();
                while(cheese.hasNext())
                {
                    GameObject item = cheese.next();
                    if(player.getBounds().overlaps(item.getBounds()))
                    {
                        cheeseCount++;
                        collectedSound.play(1.0f);
                        cheese.remove();
                    }
                }
                // ✅ Round camera position for pixel-art stability
                camera.position.set(
                        (float) Math.floor(player.getPosition().x),
                        (float) Math.floor(player.getPosition().y),
                        0
                );

                // Clamp camera to map boundaries
                float tileSize = 16f;

                float halfViewW = camera.viewportWidth * camera.zoom / 2f;
                float halfViewH = camera.viewportHeight * camera.zoom / 2f;

                float minX = halfViewW;
                float minY = halfViewH;
                float maxX = (mapData.gridWidth * tileSize) - halfViewW;
                float maxY = (mapData.gridHeight * tileSize) - halfViewH;

                if (maxX > minX) camera.position.x = MathUtils.clamp(camera.position.x, minX, maxX);
                if (maxY > minY) camera.position.y = MathUtils.clamp(camera.position.y, minY, maxY);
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
        }

        camera.update();
        camera.position.x = (int) camera.position.x;
        camera.position.y = (int) camera.position.y;

        // --- Render ---
        ScreenUtils.clear(0, 0, 0, 1);

        SpriteBatch batch = game.getSpriteBatch();

        // Draw world
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (mapData != null) {
            for (GameObject obj : mapData.getAllObjects()) {
                obj.draw(batch);
            }
        }

        // Draw player on top
        if (player != null) {
            player.draw(batch);
        }

        // Draw HUD hearts in screen space
        batch.setProjectionMatrix(hudCamera.combined);

        if (player != null && fullHeart != null) {
            int lives = player.getLives();
            int heartSize = 24;
            int padding = 10;

            int startX = padding;
            int startY = (int) hudCamera.viewportHeight - heartSize - padding;

            for (int i = 0; i < maxLives; i++) {
                TextureRegion icon = (i < lives) ? fullHeart : emptyHeart;
                if (icon != null) {
                    batch.draw(icon, startX + i * (heartSize + 6), startY, heartSize, heartSize);
                }
            }
            font.getData().setScale(1.2f);
            font.setColor(Color.GOLD);
            float cheeseX=hudCamera.viewportWidth/2f-50;
            float cheeseY=hudCamera.viewportHeight-20;
            font.draw(batch, "Cheese: "+cheeseCount,cheeseX,cheeseY);
        }

        batch.end();
    }

    /**
     * Attack logic:
     * - builds a small rectangle in front of the player based on facing
     * - hits the closest enemy inside it
     * - removes enemy when dead (3 hits) using an iterator
     */
    private void tryAttack() {
        if (player == null || mapData == null || mapData.enemies == null) return;

        Rectangle pb = player.getBounds();

        float range = 18f;      // how far the hit reaches
        float thickness = 18f;  // width of the hit area

        Rectangle attackBox = new Rectangle();

        CharacterAnimator.Direction facing = player.getFacing();

        switch (facing) {
            case LEFT:
                attackBox.set(pb.x - range, pb.y - (thickness - pb.height) / 2f, range, thickness);
                break;
            case RIGHT:
                attackBox.set(pb.x + pb.width, pb.y - (thickness - pb.height) / 2f, range, thickness);
                break;
            case UP:
                attackBox.set(pb.x - (thickness - pb.width) / 2f, pb.y + pb.height, thickness, range);
                break;
            case DOWN:
            default:
                attackBox.set(pb.x - (thickness - pb.width) / 2f, pb.y - range, thickness, range);
                break;
        }

        Enemy closest = null;
        float bestDist2 = Float.MAX_VALUE;

        for (GameObject obj : mapData.enemies) {
            if (!(obj instanceof Enemy)) continue;

            Enemy e = (Enemy) obj;
            Rectangle eb = e.getBounds();

            if (attackBox.overlaps(eb)) {
                float ex = eb.x + eb.width / 2f;
                float ey = eb.y + eb.height / 2f;
                float px = pb.x + pb.width / 2f;
                float py = pb.y + pb.height / 2f;

                float dx = ex - px;
                float dy = ey - py;
                float dist2 = dx * dx + dy * dy;

                if (dist2 < bestDist2) {
                    bestDist2 = dist2;
                    closest = e;
                }
            }
        }

        if (closest != null) {
            closest.takeHit();

            if (closest.isDead()) {
                Iterator<GameObject> it = mapData.enemies.iterator();
                while (it.hasNext()) {
                    GameObject obj = it.next();
                    if (obj == closest) {
                        it.remove();
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        hudCamera.setToOrtho(false, width, height);
        hudCamera.update();
    }

    @Override public void pause() { isPaused = true; }
    @Override public void resume() { isPaused = false; }
    @Override public void hide() {}

    @Override
    public void dispose() {
        // Avoid disposing shared textures here if used in other screens.
        if(collectedSound!=null)
        {
            collectedSound.dispose();
        }
    }
}
