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
import de.tum.cit.fop.maze.entities.Enemy; // import Enemy so we don't need the full path everywhere
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.MapLoader;

import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;

    private MapLoader.MapData mapData;
    private Player player;

    public GameScreen(MazeRunnerGame game) {
        this.game = game;

        // Camera setup
        camera = new OrthographicCamera();
        camera.setToOrtho(false); // y-axis points up
        camera.zoom = 0.5f;       // zoom in (smaller -> closer)

        font = game.getSkin().getFont("font");
    }

    @Override
    public void show() {
        // 1) Load map data (walls, enemies, exit, traps, entry point, etc.)
        mapData = MapLoader.loadMap("maps/level-1.properties");

        // 2) Create player at the map's entry point
        player = new Player(mapData.entryPoint.x, mapData.entryPoint.y);

        // Player should collide with walls (only walls, not exits/traps unless you want that too)
        player.setWalls(mapData.walls);

        // 3) Build a list of obstacles ENEMIES should not walk through
        // (You can add/remove object types depending on your game rules)
        List<GameObject> enemyObstacles = new ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
        enemyObstacles.addAll(mapData.traps);

        // 4) IMPORTANT: connect each enemy to:
        //    - the obstacle list (for collision)
        //    - the SAME player instance (so they can chase)
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                Enemy enemy = (Enemy) obj;

                enemy.setWalls(enemyObstacles);

                // Without this, enemies have no target to chase.
                enemy.setPlayer(player);
            }
        }

        if (mapData.enemies != null) {
            for (GameObject obj : mapData.enemies) {
                if (obj instanceof Enemy) {
                    Enemy enemy = (Enemy) obj;
                    enemy.setWalls(enemyObstacles);
                    enemy.setPlayer(player);
                }
            }
        }

        Gdx.app.log("GameScreen", "Map loaded. Player at: " + player.getPosition());
        Gdx.app.log("GameScreen", "Enemies: " + (mapData.enemies != null ? mapData.enemies.size() : 0));
    }

    @Override
    public void render(float delta) {

        // ESC -> menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
            return;
        }

        // Update player logic (movement + collision)
        if (player != null) {
            player.update(delta);

            // Camera follows player
            camera.position.set(player.getPosition().x, player.getPosition().y, 0);

            // Clamp camera so we don't see outside the map
            // NOTE: This assumes tile size = 16. Change if your tiles are different.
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

        // Update enemies here (NOT inside the draw loop)
        // This keeps logic independent from rendering and avoids weird bugs.
        if (mapData != null && mapData.enemies != null) {
            for (GameObject enemy : mapData.enemies) {
                enemy.update(delta);
            }
        }

        // Update traps (so their animation stateTime advances)
        if (mapData != null && mapData.traps != null) {
            for (GameObject trap : mapData.traps) {
                trap.update(delta);
            }
        }


        camera.update();

        ScreenUtils.clear(0, 0, 0, 1);

        SpriteBatch batch = game.getSpriteBatch();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        // Draw map objects (walls, traps, exits, etc.)
        // IMPORTANT: do NOT call update() here anymore.
        if (mapData != null) {
            for (GameObject obj : mapData.getAllObjects()) {
                obj.draw(batch);
            }
        }


        if (mapData != null && mapData.traps != null) {
            for (GameObject trap : mapData.traps) {
                trap.draw(batch);
            }
        }

        if (mapData != null && mapData.enemies != null) {
            for (GameObject enemy : mapData.enemies) {
                enemy.draw(batch);
            }
        }

        // Draw player on top
        if (player != null) {
            player.draw(batch);
        }

        // Example HUD (optional)
        // font.draw(batch, "Lives: " + player.getLives(), camera.position.x - 100, camera.position.y + 100);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        // If you manage textures elsewhere, leave this empty.
        // Don't dispose shared textures here if they're used in other screens.
    }
}
