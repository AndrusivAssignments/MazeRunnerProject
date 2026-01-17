package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.MapLoaderForTiledMaps;

//adding the player on the map just to test
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

import de.tum.cit.fop.maze.entities.GameObject;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.utils.KeyBindings;


public class TestGameScreen implements Screen, InputProcessor {

    private final MazeRunnerGame game;

    private OrthographicCamera camera;
    private Viewport viewport;

    private MapLoaderForTiledMaps.TiledMapData mapData;
    private OrthogonalTiledMapRenderer tmxRenderer;

    private ShapeRenderer debugShapes;
    private boolean showCollision = false;

    // Camera controls
    private float camSpeed = 600f;   // pixels/sec (world units)
    private float zoom = 1f;

    private SpriteBatch batch;
    private Player player;

    // Walls as GameObjects (stubs) so Player can collide with them
    private final List<GameObject> wallStubs = new ArrayList<>();


    public TestGameScreen(MazeRunnerGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(1280, 720, camera);
        viewport.apply(true);

        // Load TMX from assets/map/bedroom.tmx  -> internal path: "map/bedroom.tmx"
        // collision layer name: change "Collision" to whatever your object layer is called
        mapData = MapLoaderForTiledMaps.load("test/test_map_jj.tmx", 32, "Wall");

        // Force NEAREST on tileset textures (prevents blurry tiles + reduces seams)
        forceNearestFiltering(mapData);

        // Renderer uses map + scale that your parser calculated
        tmxRenderer = new OrthogonalTiledMapRenderer(mapData.map, mapData.scale);

        debugShapes = new ShapeRenderer();

        // Center camera on map
        int mapW = mapData.map.getProperties().get("width", Integer.class);
        int mapH = mapData.map.getProperties().get("height", Integer.class);
        int tileW = mapData.map.getProperties().get("tilewidth", Integer.class);
        int tileH = mapData.map.getProperties().get("tileheight", Integer.class);

        float worldW = mapW * tileW * mapData.scale;
        float worldH = mapH * tileH * mapData.scale;

        camera.position.set(worldW / 2f, worldH / 2f, 0f);
        camera.update();

        batch = new SpriteBatch();

// Build wall stubs from collision rectangles
        rebuildWallStubs();

// Create a test player at spawn (or default)
        createOrResetPlayer();


        Gdx.input.setInputProcessor(this);
    }

    private void forceNearestFiltering(MapLoaderForTiledMaps.TiledMapData data) {
        if (data == null || data.map == null) return;

        for (TiledMapTileSet set : data.map.getTileSets()) {
            for (TiledMapTile tile : set) {
                if (tile == null) continue;
                TextureRegion region = tile.getTextureRegion();
                if (region == null) continue;

                Texture tex = region.getTexture();
                tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

                // All tiles in a set share the same texture, so we can break early
                break;
            }
        }
    }

    @Override
    public void render(float delta) {
        handleCameraInput(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        // Render TMX
        tmxRenderer.setView(camera);
        tmxRenderer.render();

        // Update and draw your real Player on top of the map
        if (player != null) {
            player.update(delta);

            // Camera follow
            camera.position.set(player.getPosition().x, player.getPosition().y, 0f);
            camera.update();

            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            player.draw(batch);
            batch.end();
        }


        // Debug: render collision rectangles from parser
        if (showCollision && mapData != null && mapData.collisionRects != null) {
            debugShapes.setProjectionMatrix(camera.combined);
            debugShapes.begin(ShapeRenderer.ShapeType.Line);

            for (Rectangle r : mapData.collisionRects) {
                debugShapes.rect(r.x, r.y, r.width, r.height);
            }

            debugShapes.end();
        }
    }

    private void rebuildWallStubs() {
        wallStubs.clear();
        if (mapData == null || mapData.collisionRects == null) return;

        for (Rectangle r : mapData.collisionRects) {
            wallStubs.add(new WallStub(r));
        }
    }

    private void createOrResetPlayer() {
        if (mapData == null) return;

        // If no spawn from TMX, spawn where the camera is currently looking
        Vector2 spawn = (mapData.playerSpawn != null)
                ? new Vector2(mapData.playerSpawn.x, mapData.playerSpawn.y)
                : new Vector2(camera.position.x, camera.position.y);

        player = new Player(spawn.x, spawn.y);

        // KeyBindings must be set, otherwise Player.update() will break
        KeyBindings kb = new KeyBindings();
        player.setKeyBindings(kb);

        // Provide walls for collision
        player.setWalls(wallStubs);

        // Snap camera onto the player so you immediately see them
        camera.position.set(spawn.x, spawn.y, 0f);
        camera.update();
    }



    private void handleCameraInput(float delta) {
        float move = camSpeed * delta * zoom;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) camera.position.y += move;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) camera.position.y -= move;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) camera.position.x -= move;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) camera.position.x += move;

        // Zoom controls
        if (Gdx.input.isKeyPressed(Input.Keys.O)) zoom += 1.0f * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.I)) zoom -= 1.0f * delta;

        zoom = MathUtils.clamp(zoom, 0.2f, 4.0f);
        camera.zoom = zoom;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
    }

    @Override
    public void dispose() {
        if (tmxRenderer != null) tmxRenderer.dispose();
        if (mapData != null) mapData.dispose();
        if (debugShapes != null) debugShapes.dispose();
        if (batch != null) batch.dispose();

    }

    // ---------------- InputProcessor ----------------

    @Override
    public boolean keyDown(int keycode) {

        // Reload TMX in-game (edit in Tiled -> Save -> press R)
        if (keycode == Input.Keys.R) {
            reloadMap();   // <-- copy the reloadMap() + centerCameraOnMap() methods below
            return true;
        }

        // Toggle collision debug outlines
        if (keycode == Input.Keys.C) {
            showCollision = !showCollision;
            return true;
        }

        // Back to menu
        if (keycode == Input.Keys.ESCAPE) {
            game.setScreen(new MenuScreen(game));
            return true;
        }

        // Attack test (SPACE)
        if (keycode == Input.Keys.SPACE) {
            if (player != null) player.attack();
            return true;
        }

        return false;
    }

    /** Reloads the TMX + collision objects and recreates the renderer. */
    private void reloadMap() {
        // Dispose old map + renderer
        if (tmxRenderer != null) {
            tmxRenderer.dispose();
            tmxRenderer = null;
        }
        if (mapData != null) {
            mapData.dispose(); // disposes the TiledMap
            mapData = null;
        }

        // Load again.
        // If your collision object layer is named "Objects", keep "Objects".
        // If you're unsure, set the last parameter to null and it will auto-detect common names.
        mapData = MapLoaderForTiledMaps.load("test/test_map_jj.tmx", 32, "Wall");
        // mapData = MapLoaderForTiledMaps.load("test/test_map_jj.tmx", 32, null);

        rebuildWallStubs();
        createOrResetPlayer();


        // Fix tile filtering (prevents blur/seams)
        forceNearestFiltering(mapData);

        // Recreate renderer with the correct scale
        tmxRenderer = new OrthogonalTiledMapRenderer(mapData.map, mapData.scale);

        // Optional but recommended: re-center camera so you SEE changes immediately
        centerCameraOnMap();
    }

    /** Centers the camera on the current map (uses map properties + your scale). */
    private void centerCameraOnMap() {
        if (mapData == null || mapData.map == null) return;

        int mapW = mapData.map.getProperties().get("width", Integer.class);
        int mapH = mapData.map.getProperties().get("height", Integer.class);
        int tileW = mapData.map.getProperties().get("tilewidth", Integer.class);
        int tileH = mapData.map.getProperties().get("tileheight", Integer.class);

        float worldW = mapW * tileW * mapData.scale;
        float worldH = mapH * tileH * mapData.scale;

        camera.position.set(worldW / 2f, worldH / 2f, 0f);
        camera.update();
    }

    private static class WallStub extends GameObject {
        public WallStub(Rectangle rect) {
            this.position = new Vector2(rect.x, rect.y);
            this.bounds = new Rectangle(rect.x, rect.y, rect.width, rect.height);
        }

        @Override public void update(float delta) { }
        @Override public void render(SpriteBatch batch) { }
        @Override public void draw(SpriteBatch batch) { }
    }



    @Override public boolean keyUp(int keycode) { return false; }
    @Override public boolean keyTyped(char character) { return false; }
    @Override public boolean touchDown(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchUp(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchDragged(int screenX, int screenY, int pointer) { return false; }
    @Override public boolean mouseMoved(int screenX, int screenY) { return false; }
    @Override public boolean scrolled(float amountX, float amountY) { return false; }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
