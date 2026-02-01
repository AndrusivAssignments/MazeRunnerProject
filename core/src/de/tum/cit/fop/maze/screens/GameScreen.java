package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;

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
import de.tum.cit.fop.maze.entities.TeleportGate;
import de.tum.cit.fop.maze.entities.Wall;
import de.tum.cit.fop.maze.entities.Collectible;
import de.tum.cit.fop.maze.entities.Door;
import de.tum.cit.fop.maze.entities.OstrichEnemy;
import de.tum.cit.fop.maze.entities.ChickenEnemy;
import de.tum.cit.fop.maze.entities.GhostEnemy;
import de.tum.cit.fop.maze.entities.SpiderEnemy;
import de.tum.cit.fop.maze.game.HUD;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.entities.Trap;
import de.tum.cit.fop.maze.utils.KeyBindings;
import de.tum.cit.fop.maze.utils.MapLoader;
import de.tum.cit.fop.maze.utils.MapLoaderForTiledMaps;

import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;

import de.tum.cit.fop.maze.components.ScreenShake;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * The main game screen where the gameplay takes place.
 * It handles rendering the map, player, enemies, and HUD.
 * It also manages game logic like collisions, input handling, and level progression.
 */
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
    private BitmapFont hintFont;
    private final GlyphLayout hintLayout = new GlyphLayout();
    private float doorHintTimer = 0f;
    private boolean doorHintShown = false;
    private static final float DOOR_HINT_DELAY = 3f;
    private static final float DOOR_HINT_DURATION = 3f;
    private static final float DOOR_HINT_CHARS_PER_SEC = 10f;
    private static final float DOOR_HINT_OFFSET_Y = 40f;
    private String doorHintText = "";
    private boolean doorHintActive = false;
    private float doorHintElapsed = 0f;
    private float doorHintDuration = DOOR_HINT_DURATION;

    // --- Fog of War ---
    private boolean fogEnabled = false;
    private float fogRadius = 60f;
    private ShaderProgram fogShader;
    private Texture blankTexture;

    // --- Hints ---
    private boolean appleHintShown = false;
    private boolean day3HintShown = false;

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
    private static final float TELEPORT_COOLDOWN = 0.4f;
    private float teleportCooldown = 0f;
    private boolean mustLeaveTeleport = false;
    private static final float DAY2_EFFECT_START = 15f;
    private static final float DAY2_EFFECT_DURATION = 5f;
    private static final float DAY2_EFFECT_PERIOD = DAY2_EFFECT_START + DAY2_EFFECT_DURATION;
    private float day2ShakeCooldown = 0f;

    // --- Level Progression (Endless Mode) ---
    private int currentLevel = 1;
    private int applesCollected = 0;
    private int applesRequired = 15;
    private Exit levelExit = null;
    private boolean exitSpawned = false;

    // --- Stress Fade Effect ---
    private boolean fadingOut = false;
    private float fadeTime = 0f;
    private static final float FADE_DURATION = 2.0f;

    // --- Endless Mode UI ---
    private com.badlogic.gdx.scenes.scene2d.Stage endlessStage;
    private com.badlogic.gdx.scenes.scene2d.ui.TextButton exitButton;

    /**
     * Constructor for endless mode with procedural generation.
     *
     * @param game       The main game instance.
     * @param seed       The seed for random generation.
     * @param difficulty The difficulty level.
     */
    public GameScreen(MazeRunnerGame game, long seed, int difficulty) {
        this.game = game;
        this.keyBindings = game.getKeyBindings();
        this.isEndlessMode = true;
        this.fogEnabled = true; // Fog on in endless mode
        this.endlessSeed = seed;
        this.endlessDifficulty = difficulty;
        this.mapPath = "endless_procedural";
        setEnemySpriteForMap(this.mapPath);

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
        initHintFont();

        // Generate procedural map
        Gdx.app.log("GameScreen", "Generating endless map with seed=" + seed + ", difficulty=" + difficulty);
        mapData = de.tum.cit.fop.maze.utils.ProceduralMapGenerator.generate(seed, difficulty);

        // Create player
        player = new Player(mapData.entryPoint.x, mapData.entryPoint.y);
        player.setKeyBindings(keyBindings);
        player.setWalls(mapData.walls);
        player.setEnemies(mapData.enemies);
        player.setKeys(mapData.keys);
        player.setCollectibles(mapData.collectibles);
        player.setDoors(mapData.doors);
        player.setTraps(mapData.traps);
        player.setPowerups(mapData.powerups);
        player.setExits(mapData.exits);
        player.setRequireAllApples(isLevel1Tmx() || isLevel3Tmx());
        player.setTrapSlows(isLevel3Tmx());
        player.setDisappearZones(mapData.disappearZones);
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
                e.setDisappearZones(mapData.disappearZones);
            }
        }



                hud = new HUD(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), font);

        // Apply skill bonuses
        if (game.getSkillManager() != null) {
            fogRadius = 60f + game.getSkillManager().getVisionBonus();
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

        // Endless mode exit button (text)
        exitButton = new com.badlogic.gdx.scenes.scene2d.ui.TextButton("Exit", game.getSkin());
        exitButton.getLabel().setFontScale(0.8f);
        exitButton.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                showExitConfirmation();
            }
        });

        uiTable.add(exitButton).width(100).height(40);

        endlessStage.addActor(uiTable);

        // Add stage to input processor
        com.badlogic.gdx.InputMultiplexer multiplexer = new com.badlogic.gdx.InputMultiplexer();
        multiplexer.addProcessor(endlessStage);
        Gdx.input.setInputProcessor(multiplexer);
    }

    /**
     * Constructor for standard game mode.
     *
     * @param game    The main game instance.
     * @param mapPath The path to the map file.
     * @param state   The saved game state to load (can be null).
     */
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
        initHintFont();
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
            setKeyTextureForMap("maps/level1/Level_1.tmx");
            setEnemySpriteForMap("maps/level1/Level_1.tmx");
            loadTmxMap("maps/level1/Level_1.tmx");
        } else if (isLevelThreeProperties(this.mapPath)) {
            // ✅ LEVEL 3 is TMX
            setKeyTextureForMap("maps/level3/level3-map.tmx");
            setEnemySpriteForMap("maps/level3/level3-map.tmx");
            loadTmxMap("maps/level3/level3-map.tmx");
        } else if (this.mapPath.endsWith(".tmx")) {
            setKeyTextureForMap(this.mapPath);
            setEnemySpriteForMap(this.mapPath);
            loadTmxMap(this.mapPath);
        } else {
            // ✅ other levels stay properties
            setKeyTextureForMap(this.mapPath);
            setEnemySpriteForMap(this.mapPath);
            mapData = MapLoader.loadMap(this.mapPath);
        }

        // Spawn random bird enemies for later levels (Days 2, 3, 4)
        if (shouldSpawnBirds(this.mapPath)) {
            // Spawn 5-7 random birds (increased by 3)
            spawnRandomBirds(mapData, 5 + MathUtils.random(2));
        }

        // Spawn random mushrooms (Good & Bad) for Story Mode
        spawnRandomMushrooms(mapData, 8);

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
        player.setCollectibles(mapData.collectibles);
        player.setDoors(mapData.doors);
        player.setTraps(mapData.traps);
        player.setPowerups(mapData.powerups);
        player.setExits(mapData.exits);
        player.setRequireAllApples(isLevel1Tmx() || isLevel3Tmx());
        player.setTrapSlows(isLevel3Tmx());
        player.setDisappearZones(mapData.disappearZones);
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
                e.setDisappearZones(mapData.disappearZones);
            }
        }



                hud = new HUD(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), font);

        // Apply skill bonuses from SkillManager
        if (game.getSkillManager() != null) {
            // Apply vision bonus to fog radius
            fogRadius = 60f + game.getSkillManager().getVisionBonus();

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

    /**
     * Gets the player entity.
     *
     * @return The player.
     */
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

    private void setKeyTextureForMap(String mapPath) {
        if (mapPath != null &&
                (mapPath.contains("Level_2") || mapPath.contains("level2"))) {
            de.tum.cit.fop.maze.entities.Key.setTexturePath("textures/keys/Key_corr.png");
        } else {
            de.tum.cit.fop.maze.entities.Key.setTexturePath("textures/heart.png");
        }
    }

    private void setEnemySpriteForMap(String mapPath) {
        Enemy.setCustomSpriteSheet(
                "textures/img.png",
                0, 2, 3, 1,
                0, 3,
                32, 32,
                0.15f);
    }

    private boolean isLevel2Tmx() {
        return "maps/Level_2/Level_2.tmx".equals(mapPath);
    }

    private boolean isLevel1Tmx() {
        return "maps/level1/Level_1.tmx".equals(mapPath);
    }

    private boolean isDay3() {
        return mapPath != null && mapPath.contains("Level_4.tmx");
    }


    private boolean isLevel3Tmx() {
        return "maps/level3/level3-map.tmx".equals(mapPath);
    }

    private void renderTmxLayersBefore(String layerName) {
        int idx = tmxData.map.getLayers().getIndex(layerName);
        if (idx < 0) {
            tmxRenderer.render();
            return;
        }
        int[] layers = tileLayerIndices(0, idx - 1);
        tmxRenderer.render(layers);
    }

    private void renderTmxLayersFrom(String layerName) {
        int idx = tmxData.map.getLayers().getIndex(layerName);
        if (idx < 0) {
            tmxRenderer.render();
            return;
        }
        int[] layers = tileLayerIndices(idx, tmxData.map.getLayers().getCount() - 1);
        tmxRenderer.render(layers);
    }

    private int[] tileLayerIndices(int start, int end) {
        List<Integer> indices = new ArrayList<>();
        int max = tmxData.map.getLayers().getCount() - 1;
        int s = Math.max(0, start);
        int e = Math.min(end, max);
        for (int i = s; i <= e; i++) {
            MapLayer layer = tmxData.map.getLayers().get(i);
            if (layer instanceof TiledMapTileLayer) {
                indices.add(i);
            }
        }
        int[] arr = new int[indices.size()];
        for (int i = 0; i < indices.size(); i++) {
            arr[i] = indices.get(i);
        }
        return arr;
    }

    private void drawKeysUnderPlants() {
        if (mapData == null || mapData.keys == null)
            return;
        SpriteBatch batch = game.getSpriteBatch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (GameObject obj : mapData.keys) {
            obj.draw(batch);
        }
        batch.end();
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
                    String name = obj.getName() == null ? "" : obj.getName();
                    if (type.isEmpty())
                        type = name;
                    Rectangle r = boundsOf(obj);
                    if (r == null)
                        continue;

                    r.x *= tmxData.scale;
                    r.y *= tmxData.scale;
                    r.width *= tmxData.scale;
                    r.height *= tmxData.scale;

                    boolean isDisappear = type.equalsIgnoreCase("Dissapear");
                    boolean isStart = type.equalsIgnoreCase("Start");
                    boolean blocks = (type.isEmpty()) ||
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

                    if (blocks && !isDisappear && !isStart)
                        addTiledWallsFromRect(r, 16f);

                    if (type.equalsIgnoreCase("Trap")) {
                        mapData.traps.add(new Trap(r.x, r.y, r.width, r.height, false, false));
                        continue;
                    }
                    if (isDisappear) {
                        mapData.disappearZones.add(new Rectangle(r));
                        continue;
                    }
                    if (isStart) {
                        continue;
                    }

                    if (type.equalsIgnoreCase("Exit")) {
                        mapData.exits.add(new Exit(r.x, r.y));
                    }
                }
            }
        }

        // Handle Exit layer objects (e.g., Exit + fences)
        MapLayer exitLayer = tmxData.map.getLayers().get("Exit");
        if (exitLayer != null) {
            for (MapObject obj : exitLayer.getObjects()) {
                String type = safeType(obj);
                Rectangle r = boundsOf(obj);
                if (r == null)
                    continue;

                r.x *= tmxData.scale;
                r.y *= tmxData.scale;
                r.width *= tmxData.scale;
                r.height *= tmxData.scale;

                if (type.equalsIgnoreCase("Fence")) {
                    addTiledWallsFromRect(r, 16f);
                } else if (type.equalsIgnoreCase("Exit")) {
                    mapData.exits.add(new Exit(r.x, r.y));
                }
            }
        }

        // Handle Doors layer objects (e.g., Door_bedroom)
        MapLayer doorsLayer = tmxData.map.getLayers().get("Doors");
        if (doorsLayer != null) {
            for (MapObject obj : doorsLayer.getObjects()) {
                String type = safeType(obj);
                Rectangle r = boundsOf(obj);
                if (r == null)
                    continue;

                r.x *= tmxData.scale;
                r.y *= tmxData.scale;
                r.width *= tmxData.scale;
                r.height *= tmxData.scale;

                mapData.doors.add(new Door(r.x, r.y, r.width, r.height, type));
            }
        }

        if (tmxData.rawCollectibles.size > 0) {
            for (int i = 0; i < tmxData.rawCollectibles.size; i += 2) {
                String type = (String) tmxData.rawCollectibles.get(i);
                Vector2 pos = (Vector2) tmxData.rawCollectibles.get(i + 1);

                // Determine collectible type based on string
                if (type.equalsIgnoreCase("Apple")) {
                    mapData.collectibles.add(new Collectible(pos.x, pos.y, Collectible.Type.APPLE));
                } else if (type.equalsIgnoreCase("Teddy") || type.equalsIgnoreCase("TeddyBear")) {
                    mapData.collectibles.add(new Collectible(pos.x, pos.y, Collectible.Type.TEDDY));
                } else if (type.equalsIgnoreCase("Letter")) {
                    mapData.collectibles.add(new Collectible(pos.x, pos.y, Collectible.Type.LETTER));
                } else if (type.equalsIgnoreCase("Code")) {
                    mapData.collectibles.add(new Collectible(pos.x, pos.y, Collectible.Type.CODE));
                } else if (type.equalsIgnoreCase("Key")) {
                    mapData.keys.add(new Key(pos.x, pos.y));
                }
            }
        }

        // spawnCollectiblesFromLayer("Apples"); // Handled by MapLoaderForTiledMaps
        spawnKeysFromLayer("Gems");
        spawnCollectiblesFromLayer("Collectables"); // Kept if different from "Collectibles"
        spawnKeysFromLayer("Key");
        spawnTrapsFromLayer("Trap");
        spawnTrapsFromLayer("Traps");
        spawnTeleportsFromLayer("Teleport");

        // Safety: Deduplicate collectibles sharing exact position and type
        java.util.Set<String> seenCollectibles = new java.util.HashSet<>();
        java.util.Iterator<GameObject> cIt = mapData.collectibles.iterator();
        while (cIt.hasNext()) {
            GameObject obj = cIt.next();
            if (obj instanceof Collectible) {
                Collectible c = (Collectible) obj;
                // Round position to avoid float precision issues, though here they likely match exactly
                String key = c.getType() + "@" + (int) c.getPosition().x + "," + (int) c.getPosition().y;
                if (seenCollectibles.contains(key)) {
                    Gdx.app.log("GameScreen", "Removing duplicate collectible: " + key);
                    cIt.remove();
                } else {
                    seenCollectibles.add(key);
                }
            }
        }

        MapLayer enemyLayer = tmxData.map.getLayers().get("Enemy Spawn");
        if (enemyLayer != null) {
            for (MapObject obj : enemyLayer.getObjects()) {
                Rectangle r = boundsOf(obj);
                if (r == null)
                    continue;

                float x = r.x * tmxData.scale;
                float y = r.y * tmxData.scale;

                String type = safeType(obj);
                String cls = obj.getProperties().get("class", String.class);
                String name = obj.getName() == null ? "" : obj.getName();
                String kind = !type.isEmpty() ? type : (cls != null ? cls : name);

                if ("Ostrich".equalsIgnoreCase(kind)) {
                    mapData.enemies.add(new OstrichEnemy(x, y));
                } else if ("Spider_fall".equalsIgnoreCase(kind)) {
                    mapData.enemies.add(new SpiderEnemy(x, y, SpiderEnemy.Dir.DOWN));
                } else if ("Spider_left".equalsIgnoreCase(kind)) {
                    mapData.enemies.add(new SpiderEnemy(x, y, SpiderEnemy.Dir.LEFT));
                } else if ("Spider_right".equalsIgnoreCase(kind)) {
                    mapData.enemies.add(new SpiderEnemy(x, y, SpiderEnemy.Dir.RIGHT));
                } else if ("Chicken".equalsIgnoreCase(kind) && isLevel1Tmx()) {
                    mapData.enemies.add(new ChickenEnemy(x, y));
                } else if (isLevel2Tmx()) {
                    mapData.enemies.add(new GhostEnemy(x, y));
                } else {
                    mapData.enemies.add(new ChickenEnemy(x, y));
                }
            }
        } else {
            for (Vector2 p : tmxData.enemySpawns) {
                mapData.enemies.add(new ChickenEnemy(p.x, p.y));
            }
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

    private void spawnCollectiblesFromLayer(String layerName) {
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

            String type = safeType(obj);
            Collectible.Type ctype = switch (type.toLowerCase()) {
                case "apple" -> Collectible.Type.APPLE;
                case "hp" -> Collectible.Type.HP;
                case "shield" -> Collectible.Type.SHIELD;
                case "teddy" -> Collectible.Type.TEDDY;
                case "letter" -> Collectible.Type.LETTER;
                case "code" -> Collectible.Type.CODE;
                default -> null;
            };

            if (ctype != null) {
                mapData.collectibles.add(new Collectible(x, y, ctype));
            }
        }
    }

    private void spawnTeleportsFromLayer(String layerName) {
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
            float w = r.width * tmxData.scale;
            float h = r.height * tmxData.scale;

            String type = safeType(obj);
            String name = obj.getName() == null ? "" : obj.getName();
            String gateId = !type.isEmpty() ? type : name;

            mapData.teleports.add(new TeleportGate(x, y, w, h, gateId));
        }
    }

    private void spawnTrapsFromLayer(String layerName) {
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

            mapData.traps.add(new Trap(x, y));
        }
    }

    private void handleTeleport(float delta) {
        if (player == null || mapData == null || mapData.teleports == null || mapData.teleports.isEmpty())
            return;

        if (teleportCooldown > 0f) {
            teleportCooldown -= delta;
            return;
        }

        Rectangle pb = player.getBounds();

        if (mustLeaveTeleport) {
            boolean stillOnGate = false;
            for (GameObject obj : mapData.teleports) {
                Rectangle gb = obj.getBounds();
                if (gb != null && pb.overlaps(gb)) {
                    stillOnGate = true;
                    break;
                }
            }
            if (stillOnGate)
                return;
            mustLeaveTeleport = false;
        }

        TeleportGate hitGate = null;
        for (GameObject obj : mapData.teleports) {
            if (!(obj instanceof TeleportGate))
                continue;
            TeleportGate gate = (TeleportGate) obj;
            if (pb.overlaps(gate.getBounds())) {
                hitGate = gate;
                break;
            }
        }

        if (hitGate == null)
            return;

        TeleportGate target = null;
        String id = hitGate.getGateId();
        if ("Gate1".equalsIgnoreCase(id)) {
            target = findGateById("Gate2");
        } else if ("Gate2".equalsIgnoreCase(id)) {
            target = findGateById("Gate1");
        }
        if (target == null) {
            for (GameObject obj : mapData.teleports) {
                if (obj instanceof TeleportGate && obj != hitGate) {
                    target = (TeleportGate) obj;
                    break;
                }
            }
        }

        if (target != null) {
            player.teleportTo(target.getBounds().x, target.getBounds().y);
            teleportCooldown = TELEPORT_COOLDOWN;
            mustLeaveTeleport = true;
        }
    }

    private TeleportGate findGateById(String id) {
        if (mapData == null || mapData.teleports == null)
            return null;
        for (GameObject obj : mapData.teleports) {
            if (obj instanceof TeleportGate) {
                TeleportGate gate = (TeleportGate) obj;
                if (gate.getGateId().equalsIgnoreCase(id))
                    return gate;
            }
        }
        return null;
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

    /**
     * Called when the screen becomes the current screen.
     */
    @Override
    public void show() {
        isPaused = false;
        if (isEndlessMode && endlessStage != null) {
            Gdx.input.setInputProcessor(endlessStage);
        } else {
            Gdx.input.setInputProcessor(null);
        }
    }

    /**
     * Called to render the game content.
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        // Console Trigger: CTRL+C or META+C
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            if (Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || 
                Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT) || 
                Gdx.input.isKeyPressed(Input.Keys.SYM)) {
                
                Gdx.input.getTextInput(new Input.TextInputListener() {
                    @Override
                    public void input(String text) {
                        handleConsoleCommand(text);
                    }

                    @Override
                    public void canceled() {
                    }
                }, "Developer Console", "", "e.g. give all");
            }
        }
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

        // Inventory Selection & Interaction
        if (!isPaused && !isConsoleOpen && player != null) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1))
                player.setSelectedSlot(0);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2))
                player.setSelectedSlot(1);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3))
                player.setSelectedSlot(2);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4))
                player.setSelectedSlot(3);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5))
                player.setSelectedSlot(4);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6))
                player.setSelectedSlot(5);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7))
                player.setSelectedSlot(6);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_8))
                player.setSelectedSlot(7);
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_9))
                player.setSelectedSlot(8);

            // Drop Item (G)
            if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
                de.tum.cit.fop.maze.entities.InventoryItem[] inv = player.getInventory();
                int slot = player.getSelectedSlot();
                if (inv[slot] != null) {
                    de.tum.cit.fop.maze.entities.Collectible.Type type = inv[slot].getType();
                    if (player.removeItem(type, 1)) {
                        // Spawn in world
                        if (mapData != null && mapData.collectibles != null) {
                            mapData.collectibles.add(new de.tum.cit.fop.maze.entities.Collectible(
                                    player.getPosition().x, player.getPosition().y, type));
                        }
                    }
                }
            }

            // Eat Apple (E key) - reduces stress
            if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                player.eatApple();
            }
        }

        if (!isPaused && !isConsoleOpen) {
            if (player != null) {
                player.update(delta);
                handleTeleport(delta);
                if (isLevel2Tmx() && !doorHintShown) {
                    doorHintTimer += delta;
                    if (doorHintTimer >= DOOR_HINT_DELAY) {
                        spawnHintText(player.getPosition().x, player.getPosition().y + 24f, "Find all the bears");
                        doorHintShown = true;
                    }
                }

                // Track survival time and apple collection in endless mode
                if (isEndlessMode) {
                    survivalTime += delta;

                    // Check for apple collection
                    int newAppleCount = 0;
                    for (GameObject obj : mapData.collectibles) {
                        if (obj instanceof de.tum.cit.fop.maze.entities.Collectible) {
                            de.tum.cit.fop.maze.entities.Collectible collectible = (de.tum.cit.fop.maze.entities.Collectible) obj;
                            if (collectible.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.APPLE) {
                                newAppleCount++;
                            }
                        }
                    }

                    // Update apple collected count (decreases as apples are collected/removed)
                    int applesRemaining = newAppleCount;
                    applesCollected = applesRequired - applesRemaining;

                    // Spawn exit when enough apples collected
                    if (applesCollected >= applesRequired && !exitSpawned) {
                        spawnLevelExit();
                        exitSpawned = true;
                        Gdx.app.log("GameScreen",
                                "Exit spawned! Apples collected: " + applesCollected + "/" + applesRequired);
                    }

                    // Check if player reached the exit
                    if (exitSpawned && levelExit != null && player.getBounds().overlaps(levelExit.getBounds())) {
                        progressToNextLevel();
                    }
                }

                player.setHasKey(mapData.keys.isEmpty());

                if (player.getStress() >= player.getMaxStress()) {
                    if (!fadingOut) {
                        fadingOut = true;
                        fadeTime = 0f;
                        Gdx.app.log("GameScreen", "Max stress reached. Fading out...");
                    }
                }

                if (fadingOut) {
                    fadeTime += delta;
                    if (fadeTime >= FADE_DURATION) {
                        if (isEndlessMode) {
                            game.showGameOver(mapPath, survivalTime);
                        } else {
                            game.showGameOver(mapPath);
                        }
                        return;
                    }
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
                            player.hasRunOutOfStamina(),
                            player.hasTakenDamage());

                    game.getAchievementManager().notifyEvent(
                            de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.LEVEL_COMPLETED,
                            data);

                    Gdx.app.log("GameScreen", "Player finished level. Calling showVictory with mapPath: " + mapPath);
                    if (isEndlessMode) {
                        progressToNextLevel();
                    } else {
                        int score = game.getScoreManager().calculateFinalScore(hud.getElapsedTime());
                        game.showVictory(mapPath, score, hud.getElapsedTime());
                    }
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

            // Hint for eating apples in Level 1 (Day 1)
            if (isLevel1Tmx() && !appleHintShown && player != null && player.isMoving()) {
                spawnFloatingText(player.getPosition().x, player.getPosition().y + 20, "Press E to eat apples", Color.WHITE);
                appleHintShown = true;
            }

            // Hint for Day 3
            if (isDay3() && !day3HintShown && player != null && player.isMoving()) {
                spawnFloatingText(player.getPosition().x, player.getPosition().y + 20, "Find the statue with the green emerald", Color.WHITE);
                day3HintShown = true;
            }

            if (mapData != null && mapData.traps != null) {
                Iterator<GameObject> iter = mapData.traps.iterator();
                while(iter.hasNext()) {
                    GameObject trap = iter.next();
                    trap.update(delta);
                    if (player != null && player.getBounds().overlaps(trap.getBounds())) {
                        spawnDamageText(player.getPosition().x, player.getPosition().y, 10);
                        player.takeDamage();
                        iter.remove();
                        Gdx.app.log("GameScreen", "Player stepped on a trap!");
                    }
                }
            }

            if (mapData != null && mapData.keys != null) {
                for (GameObject key : mapData.keys)
                    key.update(delta);
            }

            if (mapData != null && mapData.collectibles != null) {
                for (GameObject collectible : mapData.collectibles)
                    collectible.update(delta);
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
            if (doorHintActive) {
                doorHintElapsed += delta;
                if (doorHintElapsed >= doorHintDuration) {
                    doorHintActive = false;
                }
            }

            // Check for Mud tiles to slow down player (check "Mud" layer by name)
            if (useTmx && tmxData != null && player != null) {
                int px = (int) ((player.getPosition().x + 8f) / 16f); // Use center of player
                int py = (int) ((player.getPosition().y + 8f) / 16f);
                for (com.badlogic.gdx.maps.MapLayer layer : tmxData.map.getLayers()) {
                    if (layer instanceof com.badlogic.gdx.maps.tiled.TiledMapTileLayer) {
                        com.badlogic.gdx.maps.tiled.TiledMapTileLayer tileLayer = (com.badlogic.gdx.maps.tiled.TiledMapTileLayer) layer;
                        // Check if this is the "Mud" layer by name
                        if ("Mud".equalsIgnoreCase(layer.getName())) {
                            com.badlogic.gdx.maps.tiled.TiledMapTileLayer.Cell cell = tileLayer.getCell(px, py);
                            if (cell != null && cell.getTile() != null) {
                                player.applyMudSlow();
                                break;
                            }
                        }
                    }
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
            if (isLevel2Tmx()) {
                renderTmxLayersBefore("Plants");
                drawKeysUnderPlants();
                renderTmxLayersFrom("Plants");
            } else {
                tmxRenderer.render();
            }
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

                if (useTmx && (obj instanceof Wall || obj instanceof Exit))
                    continue; // skip wall drawing only in TMX mode
                if (useTmx && obj instanceof Door)
                    continue;
                if (useTmx && isLevel2Tmx() && obj instanceof Key)
                    continue; // already drawn between layers in Level_2
                obj.draw(batch);
            }
        }
        if (player != null) {
            player.draw(batch);
        }

        if (doorHintActive && player != null && hintFont != null) {
            int count = Math.min(doorHintText.length(), (int) (doorHintElapsed * DOOR_HINT_CHARS_PER_SEC));
            String drawText = doorHintText.substring(0, count);
            hintFont.getData().setScale(0.5f);
            hintFont.setColor(1f, 1f, 1f, 1f);
            hintLayout.setText(hintFont, drawText);
            float drawX = (float) Math.floor(player.getPosition().x);
            float drawY = (float) Math.floor(player.getPosition().y);
            float centerX = drawX + 8f;
            float hx = (float) Math.floor(centerX - hintLayout.width / 2f);
            float hy = (float) Math.floor(drawY + DOOR_HINT_OFFSET_Y);
            hintFont.draw(batch, drawText, hx, hy);
            hintFont.setColor(1f, 1f, 1f, 1f);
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

        if (mapData != null && mapData.collectibles != null) {
            for (GameObject obj : mapData.collectibles) {
                Rectangle r = obj.getBounds();
                if (r != null)
                    debugRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }

        if (mapData != null && mapData.teleports != null) {
            for (GameObject obj : mapData.teleports) {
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
        hud.renderUI(game.getSpriteBatch(), player, delta, isPaused || isConsoleOpen, baseScore, closestExitPos,
                camera.zoom);

        // --- Pickup Notifications ---
        hud.updatePickupNotifications(delta);
        hud.renderPickupNotifications(game.getSpriteBatch());

        // --- ENDLESS MODE UI (Level & Apple Progress) ---
        if (isEndlessMode) {
            hud.renderEndlessUI(game.getSpriteBatch(), currentLevel, applesCollected, applesRequired);
        }

        // --- ENDLESS MODE UI (Exit Button) ---
        if (isEndlessMode && endlessStage != null) {
            endlessStage.act(delta);
            endlessStage.draw();
        }

        // --- STRESS FADE OVERLAY ---
        if (fadingOut) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            float alpha = MathUtils.clamp(fadeTime / FADE_DURATION, 0f, 1f);

            debugRenderer.begin(ShapeRenderer.ShapeType.Filled);
            debugRenderer.setColor(0f, 0f, 0f, alpha);

            // Draw overlay covering the entire screen
            float leftView = camera.position.x - camera.viewportWidth * camera.zoom / 2;
            float bottomView = camera.position.y - camera.viewportHeight * camera.zoom / 2;
            float viewWidth = camera.viewportWidth * camera.zoom;
            float viewHeight = camera.viewportHeight * camera.zoom;

            debugRenderer.rect(leftView, bottomView, viewWidth, viewHeight);
            debugRenderer.end();

            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

    }

    /**
     * Spawn a damage text indicator at the specified position.
     *
     * @param x      The x position.
     * @param y      The y position.
     * @param damage The damage value to display.
     */
    public void spawnDamageText(float x, float y, int damage) {
        // Bouncing damage number with random horizontal velocity
        float randomVelX = (float) (Math.random() - 0.5) * 60f; // -30 to +30
        float velY = 80f; // Initial upward velocity
        floatingTexts.add(new FloatingText(x, y + 16f, "-" + damage, 0.8f, randomVelX, velY,
                com.badlogic.gdx.graphics.Color.RED, true));
    }

    /**
     * Spawn a floating text at the specified position.
     *
     * @param x     The x position.
     * @param y     The y position.
     * @param text  The text to display.
     * @param color The color of the text.
     */
    public void spawnFloatingText(float x, float y, String text, Color color) {
        // Text that floats up slowly
        floatingTexts.add(new FloatingText(x, y, text, 3.0f, 20f, color, 0f));
    }

    /**
     * Spawns a hint text near the player.
     *
     * @param x    The x position.
     * @param y    The y position.
     * @param text The hint text.
     */
    public void spawnHintText(float x, float y, String text) {
        String clean = text == null ? "" : text.trim().replaceAll("\s+", " ");
        if (clean.isEmpty())
            return;
        doorHintText = clean;
        doorHintElapsed = 0f;
        doorHintDuration = "First collect all the bears!".equals(clean) ? DOOR_HINT_DURATION + 1f : DOOR_HINT_DURATION;
        doorHintActive = true;
    }

    /**
     * Called when the player picks up a collectible.
     * Triggers the pickup notification in the HUD.
     */
    public void onCollectiblePickup(de.tum.cit.fop.maze.entities.Collectible.Type type) {
        if (game != null) {
            game.playPickupSound();
        }
        if (hud != null) {
            hud.addPickupNotification(type);
        }
    }

    private void initHintFont() {
        if (hintFont != null)
            return;
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("craft/newfont/Game Paused DEMO.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = 16;
        param.color = Color.WHITE;
        hintFont = generator.generateFont(param);
        hintFont.setUseIntegerPositions(true);
        hintFont.getRegion().getTexture().setFilter(
                com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest,
                com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest);
        generator.dispose();
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        hud.resize(width, height);

        if (isEndlessMode && endlessStage != null) {
            endlessStage.getViewport().update(width, height, true);
        }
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
        if (hintFont != null)
            hintFont.dispose();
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
     * Spawn an exit when the player has collected enough apples.
     */
    private void spawnLevelExit() {
        if (mapData == null || mapData.entryPoint == null)
            return;

        // Find a random floor position far from the entry point
        float mapWidth = mapData.gridWidth * 16f;
        float mapHeight = mapData.gridHeight * 16f;

        // Place exit far from spawn
        float exitX = mapData.entryPoint.x + mapWidth * 0.6f;
        float exitY = mapData.entryPoint.y + mapHeight * 0.6f;

        // Clamp to map bounds
        exitX = Math.max(50f, Math.min(exitX, mapWidth - 50f));
        exitY = Math.max(50f, Math.min(exitY, mapHeight - 50f));

        levelExit = new Exit(exitX, exitY);
        mapData.exits.add(levelExit);

        // Show notification
        spawnHintText(player.getPosition().x, player.getPosition().y + 40f,
                "Exit has appeared! Collect " + applesRequired + " apples!");
    }

    /**
     * Progress to the next level - generate a new map with increased difficulty.
     */
    private void progressToNextLevel() {
        currentLevel++;

        // Increase difficulty and apple requirement
        // Difficulty now scales continuously: 1, 2, 3, 4, 5, 6, 7, 8...
        // This allows enemy counts to keep increasing indefinitely
        endlessDifficulty = Math.min(10, currentLevel); // Cap at difficulty 10 for balance
        applesRequired = 10 + (currentLevel * 5); // 15, 20, 25, 30...

        Gdx.app.log("GameScreen", "Progressing to level " + currentLevel +
                ", difficulty " + endlessDifficulty + ", apples required: " + applesRequired);

        // Generate new map with scaling difficulty
        mapData = de.tum.cit.fop.maze.utils.ProceduralMapGenerator.generate(endlessSeed + currentLevel,
                endlessDifficulty);

        // Reset player position
        player.getPosition().set(mapData.entryPoint.x, mapData.entryPoint.y);

        // Reset level state
        applesCollected = 0;
        exitSpawned = false;
        levelExit = null;

        // Update all entity references
        updatePlayerReferences();

        // Show level notification
        spawnHintText(player.getPosition().x, player.getPosition().y + 40f,
                "Level " + currentLevel + "! Collect " + applesRequired + " apples!");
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
        player.setCollectibles(mapData.collectibles);
        player.setDoors(mapData.doors);
        player.setTraps(mapData.traps);
        player.setPowerups(mapData.powerups);
        player.setExits(mapData.exits);
        player.setRequireAllApples(isLevel1Tmx() || isLevel3Tmx());
        player.setTrapSlows(isLevel3Tmx());
        player.setDisappearZones(mapData.disappearZones);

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
                e.setDisappearZones(mapData.disappearZones);
            }
        }

        if (isLevel2Tmx()) {
            mapData.enemies.removeIf(e -> e instanceof de.tum.cit.fop.maze.entities.BirdEnemy);
        }
    }

    private boolean shouldSpawnBirds(String mapPath) {
        if (mapPath == null)
            return false;
        // Levels 2, 3, 4 (Days 2, 3, 4)
        return mapPath.contains("Level_2") || mapPath.contains("level3") || mapPath.contains("level4");
    }

    private void spawnRandomBirds(de.tum.cit.fop.maze.utils.MapLoader.MapData mapData, int count) {
        float minX = 0, minY = 0, maxX = 0, maxY = 0;

        // Determine bounds from tmxData if available
        if (tmxData != null && tmxData.map != null) {
            int w = tmxData.map.getProperties().get("width", Integer.class);
            int h = tmxData.map.getProperties().get("height", Integer.class);
            // tilewidth/height properties in TiledMap
            int tw = tmxData.map.getProperties().get("tilewidth", Integer.class);
            int th = tmxData.map.getProperties().get("tileheight", Integer.class);
            maxX = w * tw * tmxData.scale;
            maxY = h * th * tmxData.scale;
        } else {
            // Fallback to walls/floor bounds
            for (GameObject w : mapData.walls) {
                maxX = Math.max(maxX, w.getPosition().x);
                maxY = Math.max(maxY, w.getPosition().y);
            }
        }

        if (maxX == 0 || maxY == 0)
            return;

        Gdx.app.log("GameScreen", "Spawning " + count + " birds in bounds " + maxX + "x" + maxY);

        for (int i = 0; i < count; i++) {
            float x, y;
            boolean safe;
            int attempts = 0;
            do {
                x = com.badlogic.gdx.math.MathUtils.random(minX + 64, maxX - 64);
                y = com.badlogic.gdx.math.MathUtils.random(minY + 64, maxY - 64);
                safe = true;
                com.badlogic.gdx.math.Rectangle rect = new com.badlogic.gdx.math.Rectangle(x, y, 16, 16);

                // Check walls collision
                for (GameObject w : mapData.walls) {
                    if (w.getBounds().overlaps(rect)) {
                        safe = false;
                        break;
                    }
                }
                attempts++;
            } while (!safe && attempts < 50);

            if (safe) {
                de.tum.cit.fop.maze.entities.BirdEnemy bird = new de.tum.cit.fop.maze.entities.BirdEnemy(x, y);
                mapData.enemies.add(bird);
            }
        }
    }

    private void spawnRandomMushrooms(de.tum.cit.fop.maze.utils.MapLoader.MapData mapData, int count) {
        float minX = 0, minY = 0, maxX = 0, maxY = 0;

        // Determine bounds
        if (tmxData != null && tmxData.map != null) {
            int w = tmxData.map.getProperties().get("width", Integer.class);
            int h = tmxData.map.getProperties().get("height", Integer.class);
            int tw = tmxData.map.getProperties().get("tilewidth", Integer.class);
            int th = tmxData.map.getProperties().get("tileheight", Integer.class);
            maxX = w * tw * tmxData.scale;
            maxY = h * th * tmxData.scale;
        } else {
            for (GameObject w : mapData.walls) {
                maxX = Math.max(maxX, w.getPosition().x);
                maxY = Math.max(maxY, w.getPosition().y);
            }
        }

        if (maxX == 0 || maxY == 0) return;

        Gdx.app.log("GameScreen", "Spawning " + count + " mushrooms in bounds " + maxX + "x" + maxY);

        for (int i = 0; i < count; i++) {
            float x, y;
            boolean safe;
            int attempts = 0;
            do {
                // Align to 16x16 grid
                float rawX = MathUtils.random(minX + 32, maxX - 32);
                float rawY = MathUtils.random(minY + 32, maxY - 32);
                x = (float) Math.floor(rawX / 16f) * 16f;
                y = (float) Math.floor(rawY / 16f) * 16f;

                safe = true;
                Rectangle rect = new Rectangle(x, y, 16, 16);

                // Check walls
                for (GameObject w : mapData.walls) {
                    if (w.getBounds().overlaps(rect)) {
                        safe = false;
                        break;
                    }
                }
                // Check existing mushrooms/traps
                if (safe) {
                    for (GameObject t : mapData.traps) {
                        if (t.getBounds().overlaps(rect)) { safe = false; break; }
                    }
                    for (GameObject p : mapData.powerups) {
                        if (p.getBounds().overlaps(rect)) { safe = false; break; }
                    }
                }
                // Check player start (entry)
                if (safe) {
                   if (mapData.entryPoint != null && mapData.entryPoint.dst(x, y) < 64) {
                       safe = false;
                   }
                }

                attempts++;
            } while (!safe && attempts < 50);

            if (safe) {
                if (MathUtils.randomBoolean()) {
                    // Bad Mushroom (Trap)
                    mapData.traps.add(new de.tum.cit.fop.maze.entities.Trap(x, y));
                } else {
                    // Good Mushroom (PowerUp)
                    mapData.powerups.add(new de.tum.cit.fop.maze.entities.PowerUp(x, y));
                }
            }
        }
    }

    public boolean handleConsoleCommand(String command) {
        if (command == null || command.trim().isEmpty()) return false;

        String[] parts = command.trim().toLowerCase().split("\\s+");
        switch (parts[0]) {
            case "god" -> {
                if (player != null) {
                    player.setGodMode(!player.isGodMode());
                    Gdx.app.log("Console", "God Mode: " + player.isGodMode());
                    return true;
                }
            }
            case "kill" -> {
                if (player != null) {
                    player.kill();
                    Gdx.app.log("Console", "Player killed.");
                    return true;
                }
            }
            case "finish" -> {
                spawnLevelExit();
                Gdx.app.log("Console", "Level exit spawned.");
                return true;
            }
            case "give" -> {
                if (parts.length > 1 && parts[1].equals("all") && player != null) {
                    player.addItem(de.tum.cit.fop.maze.entities.Collectible.Type.APPLE, 10);
                    player.addItem(de.tum.cit.fop.maze.entities.Collectible.Type.TEDDY, 10);
                    player.addItem(de.tum.cit.fop.maze.entities.Collectible.Type.LETTER, 10);
                    player.addItem(de.tum.cit.fop.maze.entities.Collectible.Type.CODE, 10);
                    player.setHasKey(true);
                    Gdx.app.log("Console", "Granted all items.");
                    return true;
                }
            }
            case "endless" -> {
                long seed = System.currentTimeMillis();
                int diff = 1;
                if (parts.length > 1) {
                    try { seed = Long.parseLong(parts[1]); } catch(Exception e) {}
                }
                if (parts.length > 2) {
                    try { diff = Integer.parseInt(parts[2]); } catch(Exception e) {}
                }
                game.goToEndlessGame(seed, diff);
                Gdx.app.log("Console", "Starting Endless Mode: " + seed + " / " + diff);
                return true;
            }
            case "level" -> {
                if (parts.length > 1) {
                    String arg = parts[1];
                    String path = switch(arg) {
                        case "1" -> "maps/level1/Level_1.tmx";
                        case "2" -> "maps/level-2.properties";
                        case "3" -> "maps/level3/level3-map.tmx";
                        case "4" -> "maps/level-4.properties";
                        case "5" -> "maps/level-5.properties";
                        default -> arg.contains("/") ? arg : "maps/" + arg;
                    };
                    game.goToGame(path);
                    Gdx.app.log("Console", "Switching to level: " + path);
                    return true;
                }
            }
        }
        return false;
    }


    private void showExitConfirmation() {
        isPaused = true;
        
        com.badlogic.gdx.scenes.scene2d.ui.Dialog dialog = new com.badlogic.gdx.scenes.scene2d.ui.Dialog("Exit Game", game.getSkin()) {
            @Override
            protected void result(Object object) {
                if (object instanceof Integer) {
                    int choice = (Integer) object;
                    if (choice == 1) { // Save & Quit
                        game.saveGame();
                        game.goToMenu();
                    } else if (choice == 2) { // Don't Save (End Run)
                        game.showGameOver(mapPath, survivalTime);
                    } else { // Cancel
                        isPaused = false;
                    }
                }
            }
        };

        dialog.text("Do you want to save your progress before exiting?");
        dialog.button("Save & Quit", 1).padBottom(20);
        dialog.button("Don't Save", 2).padBottom(20);
        dialog.button("Cancel", 0).padBottom(20);

        dialog.show(endlessStage);
    }
}