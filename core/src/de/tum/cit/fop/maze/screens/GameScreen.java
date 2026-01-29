package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Polyline;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

import de.tum.cit.fop.maze.components.FloatingText;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.entities.Exit;
import de.tum.cit.fop.maze.entities.GameObject;
import de.tum.cit.fop.maze.entities.Key;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.entities.Wall;
import de.tum.cit.fop.maze.game.HUD;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.utils.KeyBindings;
import de.tum.cit.fop.maze.utils.MapLoader;
import de.tum.cit.fop.maze.utils.MapLoaderForTiledMaps;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import de.tum.cit.fop.maze.components.DamageVisualEffect;
import de.tum.cit.fop.maze.components.FloatingText;
import de.tum.cit.fop.maze.components.ScreenShake;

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

    private final ShapeRenderer debugRenderer = new ShapeRenderer();
    private final List<FloatingText> floatingTexts = new ArrayList<>();
    private ScreenShake screenShake;

    // --- Fog of War ---
    private boolean fogEnabled = true;
    private float fogRadius = 100f;
    private ShaderProgram fogShader;
    private Texture blankTexture;

    // --- TMX (level 1 only) ---
    private boolean useTmx = false;
    private MapLoaderForTiledMaps.TiledMapData tmxData;
    private OrthogonalTiledMapRenderer tmxRenderer;

    // --- Background for properties maps ---
    private Texture grassBackground;

    // --- Endless Mode ---
    private boolean isEndlessMode = false;
    private int endlessDifficulty = 1;
    private float survivalTime = 0f;
    private long endlessSeed;
    private static final float EXPANSION_BOUNDARY = 300f; // pixels from edge to trigger expansion

    // --- Endless Mode UI ---
    private com.badlogic.gdx.scenes.scene2d.Stage endlessStage;
    private com.badlogic.gdx.scenes.scene2d.ui.TextButton exitButton;

    // Constructor for endless mode with procedural generation
    public GameScreen(MazeRunnerGame game, long seed, int difficulty) {
        this.game = game;
        this.keyBindings = game.getKeyBindings();
        this.isEndlessMode = true;
        this.endlessSeed = seed;
        this.endlessDifficulty = difficulty;
        this.mapPath = "endless_procedural";

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.1f;

        screenShake = new ScreenShake();

        // Initialize Shader
        ShaderProgram.pedantic = false;
        fogShader = new ShaderProgram(
                Gdx.files.internal("shaders/fog.vert"),
                Gdx.files.internal("shaders/fog.frag"));
        if (!fogShader.isCompiled()) {
            Gdx.app.error("GameScreen", "Shader compilation failed: " + fogShader.getLog());
        }

        // Initialize Blank Texture
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();

        // Initialize grass background
        grassBackground = new Texture(Gdx.files.internal("maps/grass.jpg"));
        grassBackground.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        font = game.getSkin().getFont("font");

        // Generate procedural map
        Gdx.app.log("GameScreen", "Generating endless map with seed=" + seed + ", difficulty=" + difficulty);
        mapData = de.tum.cit.fop.maze.utils.ProceduralMapGenerator.generate(seed, difficulty);

        // Create player
        player = new Player(mapData.entryPoint.x, mapData.entryPoint.y);
        player.setKeyBindings(keyBindings);
        player.setWalls(mapData.walls);
        player.setEnemies(mapData.enemies);
        player.setKeys(mapData.keys);
        player.setTraps(mapData.traps);
        player.setPowerups(mapData.powerups);
        player.setExits(mapData.exits);
        player.setGame(game);

        this.initialEnemyCount = mapData.enemies.size();

        // Enemy AI setup
        List<GameObject> enemyObstacles = new ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
        enemyObstacles.addAll(mapData.entries);

        List<Enemy> enemyList = new ArrayList<>();
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy)
                enemyList.add((Enemy) obj);
        }

        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                Enemy e = (Enemy) obj;
                e.setWalls(enemyObstacles);
                e.setPlayer(player);
                e.setEnemies(enemyList);
            }
        }

        hud = new HUD(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), font);

        // Apply skill bonuses
        if (game.getSkillManager() != null) {
            fogRadius = 100f + game.getSkillManager().getVisionBonus();
            player.setSpeedBonus(game.getSkillManager().getSpeedMultiplier());
            player.setInvincibilityDuration(game.getSkillManager().getInvincibilityDuration());
        }

        game.getScoreManager().reset();
        game.setEndlessMode(true);

        // Create endless mode UI with exit button
        endlessStage = new com.badlogic.gdx.scenes.scene2d.Stage(
                new com.badlogic.gdx.utils.viewport.ScreenViewport());
        com.badlogic.gdx.scenes.scene2d.ui.Table uiTable = new com.badlogic.gdx.scenes.scene2d.ui.Table();
        uiTable.setFillParent(true);
        uiTable.top().right().padTop(80).padRight(10); // Below time counter

        exitButton = new com.badlogic.gdx.scenes.scene2d.ui.TextButton("Exit", game.getSkin());
        exitButton.getLabel().setFontScale(0.8f);
        exitButton.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                // End game and trigger leaderboard entry
                game.showGameOver(mapPath, survivalTime);
            }
        });
        uiTable.add(exitButton).width(100).height(40);
        endlessStage.addActor(uiTable);

        // Add stage to input processor
        com.badlogic.gdx.InputMultiplexer multiplexer = new com.badlogic.gdx.InputMultiplexer();
        multiplexer.addProcessor(endlessStage);
        Gdx.input.setInputProcessor(multiplexer);
    }

    public GameScreen(MazeRunnerGame game, String mapPath, de.tum.cit.fop.maze.game.gamedata.GameState state) {
        this.game = game;
        this.keyBindings = game.getKeyBindings();

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.1f;

        screenShake = new ScreenShake();

        // Initialize Shader
        ShaderProgram.pedantic = false;
        fogShader = new ShaderProgram(
                Gdx.files.internal("shaders/fog.vert"),
                Gdx.files.internal("shaders/fog.frag"));
        if (!fogShader.isCompiled()) {
            Gdx.app.error("GameScreen", "Shader compilation failed: " + fogShader.getLog());
        }

        // Initialize Blank Texture
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();

        // Initialize grass background for properties maps
        grassBackground = new Texture(Gdx.files.internal("maps/grass.jpg"));
        grassBackground.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        font = game.getSkin().getFont("font");
        // Decide which map to load
        // -------------------- LOAD MAP (CLEAN) --------------------
        if (state != null)
            this.mapPath = state.mapPath;
        else
            this.mapPath = mapPath;

        // ✅ DEBUG: see which map path you are actually getting
        Gdx.app.log("GameScreen", "mapPath = " + this.mapPath);

        // ✅ FIX: If someone passes "assets/..." convert it to LibGDX internal path
        if (this.mapPath.startsWith("assets/")) {
            this.mapPath = this.mapPath.substring("assets/".length());
            Gdx.app.log("GameScreen", "normalized mapPath = " + this.mapPath);
        }

        if (isLevelOneProperties(this.mapPath)) {
            // ✅ LEVEL 1 is TMX
            loadTmxMap("maps/level1/Level_1.tmx");
        } else if (isLevelThreeProperties(this.mapPath)) {
            // ✅ LEVEL 3 is TMX
            loadTmxMap("maps/level3/level3-map.tmx");
        } else if (this.mapPath.endsWith(".tmx")) {
            loadTmxMap(this.mapPath);
        } else {
            // ✅ other levels stay properties
            mapData = MapLoader.loadMap(this.mapPath);
        }

        // Create player (spawn comes from mapData.entryPoint)
        if (state == null) {
            player = new Player(mapData.entryPoint.x, mapData.entryPoint.y);
        } else {
            player = new Player(state.playerPositionX, state.playerPositionY);

            // Load health/stress ONLY if your GameState contains it.
            // If you don't have playerStress in GameState, keep this line commented.
            // player.setStress(state.playerStress);

            player.setHasKey(state.playerHasKey);
        }

        player.setKeyBindings(keyBindings);
        player.setWalls(mapData.walls);
        player.setEnemies(mapData.enemies);
        player.setKeys(mapData.keys);
        player.setTraps(mapData.traps);
        player.setPowerups(mapData.powerups);
        player.setExits(mapData.exits);
        player.setGame(game);

        this.initialEnemyCount = mapData.enemies.size();

        // Enemy AI setup (unchanged)
        List<GameObject> enemyObstacles = new ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
        // enemyObstacles.addAll(mapData.traps);
        enemyObstacles.addAll(mapData.entries);

        List<Enemy> enemyList = new ArrayList<>();
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy)
                enemyList.add((Enemy) obj);
        }

        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                Enemy e = (Enemy) obj;
                e.setWalls(enemyObstacles);
                e.setPlayer(player);
                e.setEnemies(enemyList);
            }
        }

        hud = new HUD(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), font);

        // Apply skill bonuses from SkillManager
        if (game.getSkillManager() != null) {
            // Apply vision bonus to fog radius
            fogRadius = 100f + game.getSkillManager().getVisionBonus();

            // Apply speed and invincibility to player
            player.setSpeedBonus(game.getSkillManager().getSpeedMultiplier());
            player.setInvincibilityDuration(game.getSkillManager().getInvincibilityDuration());
        }

        // Score state (unchanged)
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

    // --- Debug/Console support methods (used by CommandManager) ---

    /** Exposes HUD for debug console commands (elapsed time, etc.) */
    public HUD getHUD() {
        return hud;
    }

    /** Removes all enemies from the current map (debug command support). */
    public void removeAllEnemies() {
        if (mapData != null && mapData.enemies != null) {
            mapData.enemies.clear();
        }
    }

    /** Returns the current number of enemies alive (debug command support). */
    public int getEnemyCount() {
        if (mapData == null || mapData.enemies == null)
            return 0;
        return mapData.enemies.size();
    }

    public String getMapPath() {
        return mapPath;
    }

    // Converts Player stress (0..100) to health (100..0)
    private static int getPlayerHealth(Player p) {
        if (p == null)
            return 0;
        return p.getMaxStress() - p.getStress(); // 0..100
    }

    private static boolean isLevelOneProperties(String mapPath) {
        return mapPath != null && mapPath.endsWith("level-1.properties");
    }

    private static boolean isLevelThreeProperties(String mapPath) {
        return mapPath != null && mapPath.endsWith("level-3.properties");
    }

    private void loadTmxMap(String tmxPath) {
        useTmx = true;

        String collisionLayerName = "Collision";
        if (tmxPath.contains("level2") || tmxPath.contains("Level_2") ||
                tmxPath.contains("level4") || tmxPath.contains("Level_4")) {
            collisionLayerName = "CollisionObjects";
        }

        tmxData = MapLoaderForTiledMaps.load(tmxPath, 16, collisionLayerName);
        tmxRenderer = new OrthogonalTiledMapRenderer(tmxData.map, 1f);

        mapData = new MapLoader.MapData();

        MapLayer collision = null;
        String[] candidateNames = { "CollisionObjects", "Collision", "Walls" };

        // 1. Try to find an Object Layer (not Tile Layer) with one of the names
        for (String name : candidateNames) {
            for (MapLayer layer : tmxData.map.getLayers()) {
                if (layer.getName().equalsIgnoreCase(name) && !(layer instanceof TiledMapTileLayer)) {
                    if (layer.getObjects().getCount() > 0) {
                        collision = layer;
                        break;
                    }
                }
            }
            if (collision != null)
                break;
        }

        // 2. If no Object Layer found, try to find a Tile Layer with one of the names
        if (collision == null) {
            for (String name : candidateNames) {
                collision = tmxData.map.getLayers().get(name);
                if (collision != null)
                    break;
            }
        }

        if (collision != null) {
            if (collision instanceof TiledMapTileLayer) {
                TiledMapTileLayer tileLayer = (TiledMapTileLayer) collision;
                for (int x = 0; x < tileLayer.getWidth(); x++) {
                    for (int y = 0; y < tileLayer.getHeight(); y++) {
                        TiledMapTileLayer.Cell cell = tileLayer.getCell(x, y);
                        if (cell != null && cell.getTile() != null) {
                            float wx = x * tileLayer.getTileWidth() * tmxData.scale;
                            float wy = y * tileLayer.getTileHeight() * tmxData.scale;
                            float ww = tileLayer.getTileWidth() * tmxData.scale;
                            float wh = tileLayer.getTileHeight() * tmxData.scale;
                            addTiledWallsFromRect(new Rectangle(wx, wy, ww, wh), 16f);
                        }
                    }
                }
            } else {
                for (MapObject obj : collision.getObjects()) {
                    String type = safeType(obj);
                    Rectangle r = boundsOf(obj);
                    if (r == null)
                        continue;

                    r.x *= tmxData.scale;
                    r.y *= tmxData.scale;
                    r.width *= tmxData.scale;
                    r.height *= tmxData.scale;

                    boolean blocks = type.isEmpty() ||
                            type.equalsIgnoreCase("End") ||
                            type.equalsIgnoreCase("Fence") ||
                            type.equalsIgnoreCase("Water") ||
                            type.equalsIgnoreCase("Stone") ||
                            type.equalsIgnoreCase("Bush") ||
                            type.equalsIgnoreCase("Tent") ||
                            type.equalsIgnoreCase("Wall") ||
                            type.equalsIgnoreCase("Grass") ||
                            type.equalsIgnoreCase("Tree") ||
                            type.equalsIgnoreCase("House") ||
                            type.equalsIgnoreCase("Collision");

                    if (blocks)
                        addTiledWallsFromRect(r, 16f);

                    if (type.equalsIgnoreCase("Exit")) {
                        mapData.exits.add(new Exit(r.x, r.y));
                    }
                }
            }
        }

        spawnKeysFromLayer("Apples");
        spawnKeysFromLayer("Gems");
        spawnKeysFromLayer("Collectables");
        spawnKeysFromLayer("Key");

        for (Vector2 p : tmxData.enemySpawns) {
            mapData.enemies.add(new Enemy(p.x, p.y));
        }

        if (tmxData.playerSpawn != null) {
            mapData.entryPoint.set(tmxData.playerSpawn.x, tmxData.playerSpawn.y);
        } else {
            mapData.entryPoint.set(32f, 32f);
        }

        mapData.gridWidth = tmxData.map.getProperties().get("width", Integer.class);
        mapData.gridHeight = tmxData.map.getProperties().get("height", Integer.class);
    }

    private void addTiledWallsFromRect(Rectangle r, float tileSize) {
        int startX = (int) Math.floor(r.x / tileSize);
        int endX = (int) Math.ceil((r.x + r.width) / tileSize);
        int startY = (int) Math.floor(r.y / tileSize);
        int endY = (int) Math.ceil((r.y + r.height) / tileSize);

        for (int tx = startX; tx < endX; tx++) {
            for (int ty = startY; ty < endY; ty++) {
                mapData.walls.add(new Wall(tx * tileSize, ty * tileSize));
            }
        }
    }

    private void spawnKeysFromLayer(String layerName) {
        if (tmxData == null)
            return;

        MapLayer layer = tmxData.map.getLayers().get(layerName);
        if (layer == null)
            return;

        for (MapObject obj : layer.getObjects()) {
            Rectangle r = boundsOf(obj);
            if (r == null)
                continue;

            float x = r.x * tmxData.scale;
            float y = r.y * tmxData.scale;

            mapData.keys.add(new Key(x, y));
        }
    }

    private static String safeType(MapObject obj) {
        String t = obj.getProperties().get("type", String.class);
        return (t == null) ? "" : t;
    }

    private static Rectangle boundsOf(MapObject obj) {
        if (obj instanceof RectangleMapObject) {
            return new Rectangle(((RectangleMapObject) obj).getRectangle());
        }
        if (obj instanceof EllipseMapObject) {
            Ellipse e = ((EllipseMapObject) obj).getEllipse();
            return new Rectangle(e.x, e.y, e.width, e.height);
        }
        if (obj instanceof PolygonMapObject) {
            Polygon p = ((PolygonMapObject) obj).getPolygon();
            float[] v = p.getTransformedVertices();
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            for (int i = 0; i < v.length; i += 2) {
                float x = v[i], y = v[i + 1];
                if (x < minX)
                    minX = x;
                if (y < minY)
                    minY = y;
                if (x > maxX)
                    maxX = x;
                if (y > maxY)
                    maxY = y;
            }
            return new Rectangle(minX, minY, maxX - minX, maxY - minY);
        }
        if (obj instanceof PolylineMapObject) {
            Polyline pl = ((PolylineMapObject) obj).getPolyline();
            float[] v = pl.getTransformedVertices();
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            for (int i = 0; i < v.length; i += 2) {
                float x = v[i], y = v[i + 1];
                if (x < minX)
                    minX = x;
                if (y < minY)
                    minY = y;
                if (x > maxX)
                    maxX = x;
                if (y > maxY)
                    maxY = y;
            }
            return new Rectangle(minX, minY, maxX - minX, maxY - minY);
        }

        // fallback for point objects
        Float x = obj.getProperties().get("x", Float.class);
        Float y = obj.getProperties().get("y", Float.class);
        if (x != null && y != null)
            return new Rectangle(x, y, 0, 0);

        return null;
    }

    // ---------------- SCREEN ----------------

    @Override
    public void show() {
        isPaused = false;
        if (isEndlessMode && endlessStage != null) {
            Gdx.input.setInputProcessor(endlessStage);
        } else {
            Gdx.input.setInputProcessor(null);
        }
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

        // Pause (or end game in endless mode)
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (isEndlessMode) {
                // In endless mode, ESC ends the game and prompts for leaderboard entry
                game.showGameOver(mapPath, survivalTime);
                return;
            } else {
                game.goToPauseMenu();
                return;
            }
        }

        boolean isConsoleOpen = game.getDebugConsole() != null && game.getDebugConsole().isOpen();

        // Attack
        if (!isPaused && !isConsoleOpen && Gdx.input.isKeyJustPressed(keyBindings.get(KeyBindings.Action.ATTACK))) {
            Gdx.app.log("GameScreen", "Attack key pressed");
            if (player != null)
                player.attack();
        }

        if (!isPaused && !isConsoleOpen) {
            if (player != null) {
                player.update(delta);

                // Track survival time in endless mode
                if (isEndlessMode) {
                    survivalTime += delta;

                    // Check if player is approaching map boundaries and expand
                    float playerX = player.getPosition().x;
                    float playerY = player.getPosition().y;
                    float mapMaxX = mapData.gridWidth * 16f;
                    float mapMaxY = mapData.gridHeight * 16f;

                    // Expand north if near top edge
                    if (playerY > mapMaxY - EXPANSION_BOUNDARY) {
                        de.tum.cit.fop.maze.utils.ProceduralMapGenerator.expandMap(
                                mapData, endlessSeed, endlessDifficulty, 0);
                        updatePlayerReferences();
                    }
                    // Expand east if near right edge
                    if (playerX > mapMaxX - EXPANSION_BOUNDARY) {
                        de.tum.cit.fop.maze.utils.ProceduralMapGenerator.expandMap(
                                mapData, endlessSeed, endlessDifficulty, 1);
                        updatePlayerReferences();
                    }
                    // Expand south if near bottom edge
                    if (playerY < EXPANSION_BOUNDARY) {
                        de.tum.cit.fop.maze.utils.ProceduralMapGenerator.expandMap(
                                mapData, endlessSeed, endlessDifficulty, 2);
                        // Player position needs to be shifted too
                        player.getPosition().y += 60 * 16f;
                        updatePlayerReferences();
                    }
                    // Expand west if near left edge
                    if (playerX < EXPANSION_BOUNDARY) {
                        de.tum.cit.fop.maze.utils.ProceduralMapGenerator.expandMap(
                                mapData, endlessSeed, endlessDifficulty, 3);
                        // Player position needs to be shifted too
                        player.getPosition().x += 60 * 16f;
                        updatePlayerReferences();
                    }
                }

                player.setHasKey(mapData.keys.isEmpty());

                if (player.getStress() >= player.getMaxStress()) {
                    if (isEndlessMode) {
                        game.showGameOver(mapPath, survivalTime);
                    } else {
                        game.showGameOver(mapPath);
                    }
                    return;
                }

                if (player.isFinished()) {
                    int currentEnemies = mapData.enemies.size();
                    int enemiesDefeated = initialEnemyCount - currentEnemies;

                    int playerHealth = getPlayerHealth(player); // 0..100

                    de.tum.cit.fop.maze.game.achievements.AchievementManager.LevelCompletionData data = new de.tum.cit.fop.maze.game.achievements.AchievementManager.LevelCompletionData(
                            hud.getElapsedTime(),
                            playerHealth,
                            100, // max health in your model
                            enemiesDefeated,
                            initialEnemyCount,
                            player.hasRunOutOfStamina());

                    game.getAchievementManager().notifyEvent(
                            de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.LEVEL_COMPLETED,
                            data);

                    Gdx.app.log("GameScreen", "Player finished level. Calling showVictory with mapPath: " + mapPath);
                    int score = game.getScoreManager().calculateFinalScore(hud.getElapsedTime());
                    game.showVictory(mapPath, score, hud.getElapsedTime());
                    return;
                }

                camera.position.set(
                        (float) Math.floor(player.getPosition().x),
                        (float) Math.floor(player.getPosition().y),
                        0);
            }

            if (mapData != null && mapData.enemies != null) {
                for (GameObject enemy : mapData.enemies)
                    enemy.update(delta);
            }

            if (mapData != null && mapData.traps != null) {
                for (GameObject trap : mapData.traps)
                    trap.update(delta);
            }

            if (mapData != null && mapData.keys != null) {
                for (GameObject key : mapData.keys)
                    key.update(delta);
            }

            if (mapData != null && mapData.powerups != null) {
                for (GameObject powerup : mapData.powerups)
                    powerup.update(delta);
            }

            Iterator<FloatingText> it = floatingTexts.iterator();
            while (it.hasNext()) {
                FloatingText text = it.next();
                if (text.update(delta)) {
                    it.remove();
                }
            }
        }

        // Camera clamping
        float viewW = camera.viewportWidth * camera.zoom;
        float viewH = camera.viewportHeight * camera.zoom;

        if (mapData != null && mapData.gridWidth > 0 && mapData.gridHeight > 0) {
            float mapW = mapData.gridWidth * 16f;
            float mapH = mapData.gridHeight * 16f;

            float minX = viewW / 2;
            float minY = viewH / 2;
            float maxX = mapW - viewW / 2;
            float maxY = mapH - viewH / 2;

            // Center if map is smaller than view
            if (maxX < minX) {
                camera.position.x = mapW / 2;
            } else {
                camera.position.x = MathUtils.clamp(camera.position.x, minX, maxX);
            }

            if (maxY < minY) {
                camera.position.y = mapH / 2;
            } else {
                camera.position.y = MathUtils.clamp(camera.position.y, minY, maxY);
            }
        }

        camera.update();
        camera.position.x = (int) camera.position.x;
        camera.position.y = (int) camera.position.y;

        screenShake.update(delta, camera);

        ScreenUtils.clear(0, 0, 0, 1);

        // ✅ Draw TMX background for level 1
        if (useTmx && tmxRenderer != null) {
            tmxRenderer.setView(camera);
            tmxRenderer.render();
        }

        SpriteBatch batch = game.getSpriteBatch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // ✅ Draw grass background for properties-based maps
        if (!useTmx && mapData != null && grassBackground != null) {
            float mapW = mapData.gridWidth * 16f;
            float mapH = mapData.gridHeight * 16f;
            float tileSize = 16f; // 16x16 tiles

            for (float x = 0; x < mapW; x += tileSize) {
                for (float y = 0; y < mapH; y += tileSize) {
                    batch.draw(grassBackground, x, y, tileSize, tileSize);
                }
            }
        }

        if (mapData != null) {
            for (GameObject obj : mapData.getAllObjects()) {
                // Fog filtering removed from here because we overlay black now
                // But wait, if we want to hide objects "under" the fog (not just darken), we
                // shouldn't draw them?
                // The overlay covers them anyway. Drawing them is wasted GPU but simpler logic.
                // However, "Fog of War" usually means you don't see them.
                // If I keep filtering, objects "pop" in/out at edge.
                // If I don't filter, they fade in/out with the circle edge if using texture,
                // but with sharp circle they pop anyway.
                // Let's keep filtering for performance? No, overlay covers it.
                // BUT, overlay punch-hole might reveal objects.
                // Let's remove filtering to ensure objects near edge are visible inside the
                // circle.

                if (useTmx && obj instanceof Wall)
                    continue; // skip wall drawing only in TMX mode
                obj.draw(batch);
            }
        }
        if (player != null) {
            player.draw(batch);
        }

        // Draw floating texts
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        font.getData().setScale(0.2f);
        for (FloatingText text : floatingTexts) {
            text.draw(batch, font);
        }
        font.getData().setScale(oldScaleX, oldScaleY);

        batch.end();

        // --- FOG OVERLAY (Shader) ---
        if (fogEnabled && player != null && fogShader.isCompiled()) {
            batch.setShader(fogShader);
            batch.setProjectionMatrix(camera.combined);
            batch.begin();

            // Center of the fog (player position)
            float pX = player.getPosition().x + 8; // Assuming 16x16 sprite centered
            float pY = player.getPosition().y + 16;

            fogShader.setUniformf("u_center", pX, pY);
            fogShader.setUniformf("u_radius", fogRadius);
            fogShader.setUniformf("u_softness", 50f); // Gradient width

            float leftView = camera.position.x - viewW / 2;
            float bottomView = camera.position.y - viewH / 2;

            // Draw full screen quad
            batch.draw(blankTexture, leftView, bottomView, viewW, viewH);

            batch.end();
            batch.setShader(null);
        }
        // Find closest exit
        Vector2 closestExitPos = null;
        if (player != null && mapData != null && mapData.exits != null && !mapData.exits.isEmpty()) {
            float minDist2 = Float.MAX_VALUE;
            for (GameObject exit : mapData.exits) {
                float dst2 = player.getPosition().dst2(exit.getPosition());
                if (dst2 < minDist2) {
                    minDist2 = dst2;
                    closestExitPos = exit.getPosition();
                }
            }
        }

        // Debug hitboxes
        debugRenderer.setProjectionMatrix(camera.combined);
        debugRenderer.begin(ShapeRenderer.ShapeType.Line);
        debugRenderer.setColor(1f, 1f, 1f, 1f); // WHITE hitboxes

        if (player != null) {
            Rectangle r = player.getBounds();
            debugRenderer.rect(r.x, r.y, r.width, r.height);
        }

        if (mapData != null && mapData.walls != null) {
            for (GameObject obj : mapData.walls) {
                Rectangle r = obj.getBounds();
                if (r != null)
                    debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

        // Enemies
        if (mapData != null && mapData.enemies != null) {
            for (GameObject obj : mapData.enemies) {
                Rectangle r = obj.getBounds();
                if (r != null)
                    debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

        // Traps
        if (mapData != null && mapData.traps != null) {
            for (GameObject obj : mapData.traps) {
                Rectangle r = obj.getBounds();
                if (r != null)
                    debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

        // Keys
        if (mapData != null && mapData.keys != null) {
            for (GameObject obj : mapData.keys) {
                Rectangle r = obj.getBounds();
                if (r != null)
                    debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }
        debugRenderer.end();

        // --- BRIGHTNESS OVERLAY ---
        float brightness = game.getBrightness();
        if (brightness < 1.0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            // Calculate darkness (inverse of brightness)
            float darkness = 1.0f - brightness;

            debugRenderer.begin(ShapeRenderer.ShapeType.Filled);
            debugRenderer.setColor(0f, 0f, 0f, darkness);

            // Draw overlay covering the entire screen
            float leftView = camera.position.x - camera.viewportWidth * camera.zoom / 2;
            float bottomView = camera.position.y - camera.viewportHeight * camera.zoom / 2;
            float viewWidth = camera.viewportWidth * camera.zoom;
            float viewHeight = camera.viewportHeight * camera.zoom;

            debugRenderer.rect(leftView, bottomView, viewWidth, viewHeight);
            debugRenderer.end();

            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // HUD - Rendered AFTER brightness overlay to stay bright
        int baseScore = (int) game.getScoreManager().getBaseScore();
        hud.renderUI(game.getSpriteBatch(), player, delta, isPaused || isConsoleOpen, baseScore, closestExitPos);

        // --- ENDLESS MODE UI (Exit Button) ---
        if (isEndlessMode && endlessStage != null) {
            endlessStage.act(delta);
            endlessStage.draw();
        }

    }

    // ✅ Called from Player.attack() to show floating damage numbers
    public void spawnDamageText(float x, float y, int damage) {
        // small offset so it appears above the enemy
        floatingTexts.add(new FloatingText(x, y + 16f, "-" + damage + " HP", 1.0f, 20f));
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        hud.resize(width, height);
    }

    @Override
    public void pause() {
        isPaused = true;
    }

    @Override
    public void resume() {
        isPaused = false;
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        if (hud != null)
            hud.dispose();

        if (tmxRenderer != null) {
            tmxRenderer.dispose();
            tmxRenderer = null;
        }
        if (tmxData != null) {
            tmxData.dispose();
            tmxData = null;
        }
        if (fogShader != null)
            fogShader.dispose();
        if (blankTexture != null)
            blankTexture.dispose();
        debugRenderer.dispose();
    }

    public void triggerScreenShake(float intensity, float duration) {
        if (screenShake != null) {
            screenShake.shake(intensity, duration);
        }
    }

    public boolean isFogEnabled() {
        return fogEnabled;
    }

    public void setFogEnabled(boolean enabled) {
        this.fogEnabled = enabled;
    }

    public void setFogRadius(float radius) {
        this.fogRadius = radius;
    }

    public float getFogRadius() {
        return fogRadius;
    }

    /**
     * Update player's references to map entities after map expansion.
     * Called when the endless map expands to ensure player interacts with new
     * content.
     */
    private void updatePlayerReferences() {
        if (player == null || mapData == null)
            return;

        player.setWalls(mapData.walls);
        player.setEnemies(mapData.enemies);
        player.setKeys(mapData.keys);
        player.setTraps(mapData.traps);
        player.setPowerups(mapData.powerups);
        player.setExits(mapData.exits);

        // Update enemy AI references
        java.util.List<GameObject> enemyObstacles = new java.util.ArrayList<>();
        enemyObstacles.addAll(mapData.walls);
        enemyObstacles.addAll(mapData.exits);
        enemyObstacles.addAll(mapData.entries);

        java.util.List<Enemy> enemyList = new java.util.ArrayList<>();
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy)
                enemyList.add((Enemy) obj);
        }

        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Enemy) {
                Enemy e = (Enemy) obj;
                e.setWalls(enemyObstacles);
                e.setPlayer(player);
                e.setEnemies(enemyList);
            }
        }
    }
}
