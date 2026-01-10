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
import de.tum.cit.fop.maze.entities.Player; // Make sure you created this class!
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.MapLoader;
import java.util.*;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;

    private MapLoader.MapData mapData;
    private Player player; // The main character

    public GameScreen(MazeRunnerGame game) {
        this.game = game;

        // Create and configure the camera
        camera = new OrthographicCamera();
        camera.setToOrtho(false); // y-axis points up
        camera.zoom = 0.5f;       // Zoom in a bit (1.0 is default, lower is closer)

        font = game.getSkin().getFont("font");
    }

    @Override
    public void show() {
        // 1. Load the map
        // demo purposes: hardcoded map path
        mapData = MapLoader.loadMap("maps/level-1.properties");

        // 2. Initialize the player at the Entry Point found in the map
        player = new Player(mapData.entryPoint.x, mapData.entryPoint.y);
        player.setWalls(mapData.walls);

        // 3. Create a "Do Not Touch" list for Enemies

        List<GameObject> enemyObstacles = new ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
        enemyObstacles.addAll(mapData.traps);

        for (GameObject obj : mapData.enemies) {
            // We have to cast GameObject to Enemy to access the setWalls method
            if (obj instanceof de.tum.cit.fop.maze.entities.Enemy) {
                ((de.tum.cit.fop.maze.entities.Enemy) obj).setWalls(enemyObstacles);
            }
        }

        Gdx.app.log("GameScreen", "Map loaded. Player at: " + player.getPosition());
    }

    @Override
    public void render(float delta) {
        // --- 1. UPDATE LOGIC ---

        // Check for Menu (ESC)
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
        }

        // Update Player (Movement input is handled inside the Player class)
        if (player != null) {
            player.update(delta);

            // Camera follows Player
            camera.position.set(player.getPosition().x, player.getPosition().y, 0);

            // Clamp camera to map boundaries so we don't see black void
            // (Assumes 16px tile size, adjust if needed)
            float startX = camera.viewportWidth * camera.zoom / 2;
            float startY = camera.viewportHeight * camera.zoom / 2;
            float endX = (mapData.gridWidth * 16) - startX;
            float endY = (mapData.gridHeight * 16) - startY;

            // Only clamp if the map is bigger than the screen
            if (endX > startX) camera.position.x = MathUtils.clamp(camera.position.x, startX, endX);
            if (endY > startY) camera.position.y = MathUtils.clamp(camera.position.y, startY, endY);
        }

        camera.update();

        // --- 2. RENDER LOGIC ---

        ScreenUtils.clear(0, 0, 0, 1); // Clear screen to black

        SpriteBatch batch = game.getSpriteBatch();
        batch.setProjectionMatrix(camera.combined); // Apply camera view

        batch.begin(); // START DRAWING

        // Draw all Map Objects (Walls, Traps, etc.)
        if (mapData != null) {
            for (GameObject obj : mapData.getAllObjects()) {
                obj.update(delta); // Update animations if any
                obj.draw(batch);
            }
        }

        // Draw Player (on top of floor/walls)
        if (player != null) {
            player.draw(batch);
        }

        // Draw HUD Text (Simple debug example)
        // font.draw(batch, "Lives: 3", camera.position.x - 100, camera.position.y + 100);

        batch.end(); // STOP DRAWING
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        // Dispose of map objects if they have dedicated textures not managed globally
    }
}
