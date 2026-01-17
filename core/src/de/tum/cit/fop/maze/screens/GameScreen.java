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

import de.tum.cit.fop.maze.entities.*;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.gamedata.AchievementManager;
import de.tum.cit.fop.maze.utils.MapLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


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
    private int score;
    private boolean isFrozen;
    private float freezeTime;
    private Texture clockTexture;

    private float gameTimer;
    private boolean gameActive=true;

    private MapLoader.MapData mapData;
    private Player player;
    private boolean isPaused = false;

    private String mapPath;

    private Sound collectedSound;

    // --- Attack settings ---
    private float attackCooldown = 0.25f; // seconds between attacks
    private float attackTimer = 0f;
    private float trapTriggerCooldown = 0f;

    private ShapeRenderer debugRenderer = new ShapeRenderer();

    //Trap damage
    private float trapDamageCooldown = 0.8f;// seconds between damage ticks
    private float freezeTriggerGuard;
    private float trapDamageTimer = 0f;

    private float enemyDamageCooldown = 0.8f;
    private float enemyDamageTimer = 0f;


    public float getGameTimer()
    {
        return this.gameTimer;
    }
    public int getCheeseCount()
    {
        return this.cheeseCount;
    }

    //comment
    public int getScore() {
        return this.score;
    }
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
            this.gameTimer=state.elapsedTimer;
            this.cheeseCount=state.cheeseCount;
            this.score = state.score;
        } else {
            this.mapPath = mapPath;
            this.gameTimer=0f;
            this.cheeseCount=0;
            this.score = 0;
        }
        mapData = MapLoader.loadMap(this.mapPath);
        if (state != null && this.cheeseCount > 0) {
            int toRemove = this.cheeseCount;
            Iterator<GameObject> it = mapData.keys.iterator();
            while (it.hasNext() && toRemove > 0) {
                GameObject obj = it.next();
                // Since you said Cheese is currently the "Key" class:
                if (obj instanceof de.tum.cit.fop.maze.entities.Key) {
                    it.remove();
                    toRemove--;
                }
            }
        }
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
        // Inside GameScreen constructor
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Spike) {
                Spike s = (Spike) obj;
                s.setToys(mapData.toys); // Give Spike the list of toys to monitor
            }
        }
        // Inside GameScreen constructor
        for (GameObject obj : mapData.enemies) {
            if (obj instanceof Spike) {
                ((Spike) obj).setToys(mapData.toys);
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
        //Texture clock
        clockTexture= new Texture(Gdx.files.internal("textures/clock.png"));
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
        trapDamageTimer -= delta;
        enemyDamageTimer -= delta;



        // SPACE -> attack (one hit per press + cooldown)
        if (!isPaused && Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && attackTimer <= 0f) {
            if (player != null) player.attack(); // play attack animation
            tryAttack();                         // apply damage to enemy in range
            attackTimer = attackCooldown;
        }

        if (!isPaused&&gameActive)
        {
            gameTimer+=delta;
            if(freezeTriggerGuard>0)
            {
                freezeTriggerGuard-=delta;
            }
                    if(isFrozen)
                   {
                     freezeTime -= delta;
                     if (freezeTime <= 0)
                     {
                         isFrozen = false;
                         freezeTime=0;
                         freezeTriggerGuard=1.5f;
                         trapDamageTimer=trapDamageCooldown;


                     }
                   }
                    else {


                        if (player != null)
                        {
                            List<GameObject> currentObstacles = new ArrayList<>(mapData.walls);
                            if (cheeseCount < 5) {
                                currentObstacles.addAll(mapData.exits);
                            }
                            player.setWalls(currentObstacles);
                                player.update(delta);
                                if(freezeTriggerGuard<=0)
                                {
                                    checkFreezeTraps();
                                }
                                checkPickups();
                            checkToyInteractions();
                            checkTrapDamage();
                            checkEnemyContactDamage();


                            //Logic for ending game
                            if (mapData != null && mapData.exits != null) {
                                for (GameObject exitObj : mapData.exits) {
                                    if (player.getBounds().overlaps(exitObj.getBounds())) {
                                        // Only win if Jerry has collected 5 cheeses
                                        if (cheeseCount >= 5)
                                        {
                                            gameActive=false;
                                            if (gameTimer <= 25.0f) {
                                                score += 200;

                                            }
                                            AchievementManager.getInstance().trigger("COLLECT_CHEESE", 1);
                                            game.showVictory(score);
                                            return;
                                        }
                                    }
                                }
                            }
                            if (player.getLives() <= 0)
                            {
                                gameActive=false;
                                AchievementManager.getInstance().trigger("FIRST_DEATH", 1);
                                game.showGameOver();
                                return;
                            }
                            //Move enemies only if not frozen
                            if(mapData!=null &&mapData.enemies!=null)
                            {
                                for(GameObject enemy:mapData.enemies)
                                {
                                    enemy.update(delta);
                                }
                            }


                        }
                    }
            // Round camera position for pixel-art stability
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



            // Update traps (animation)
            if (mapData != null && mapData.traps != null) {
                for (GameObject trap : mapData.traps) {
                    trap.update(delta);
                }
            }
            if (mapData != null && mapData.hearts != null)
            {
                for (GameObject heart : mapData.hearts)
                {
                    heart.update(delta);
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

        batch.setColor(1f, 1f, 1f, 1f);

        batch.end();

// --- Draw HUD (screen space) ---
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();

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
            if (isFrozen)
            {
                float clockSize=120f;
                float centerX=hudCamera.viewportWidth/2f;
                float centerY=hudCamera.viewportHeight/2f;
                batch.setColor(Color.WHITE);
                batch.draw(clockTexture,centerX-160,centerY-(clockSize/2),clockSize,clockSize);
                //Draw countdown text
                font.setColor(Color.GOLD); // Blue/Cyan fits a "freeze" theme
                font.getData().setScale(2.5f);

                // Display "6", "5", etc. using Math.ceil
                font.draw(batch, "FROZEN: " + (int)Math.ceil(freezeTime), centerX-30, centerY+15);
                font.getData().setScale(1.2f); //Reset scale so your other HUD elements don't break
            }
            font.getData().setScale(1.2f);
            font.setColor(Color.GOLD);
            float cheeseX=hudCamera.viewportWidth/2f-50;
            float cheeseY=hudCamera.viewportHeight-20;
            font.draw(batch, "Cheese: "+cheeseCount,cheeseX,cheeseY);
        }
        //Formatting the timer
        int minutes =(int)(gameTimer/60);
        int seconds=(int)(gameTimer%60);
        String timeString=String.format("Time: %02d:%02d",minutes,seconds);
        font.getData().setScale(1.2f);
        font.setColor(Color.WHITE);
        //Position it at the top right
        float timerX=hudCamera.viewportWidth-250;
        float timerY=hudCamera.viewportHeight-20;
        font.draw(batch,timeString,timerX,timerY);

        // Display Score
        String scoreString = "Score: " + score;
        float scoreX = hudCamera.viewportWidth - 250;
        float scoreY = hudCamera.viewportHeight - 50; // 30 pixels below timer
        font.draw(batch, scoreString, scoreX, scoreY);

        batch.end();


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
    private void checkPickups() {
        if (player == null || mapData == null) return;

        Rectangle pb = player.getBounds();

        // 1. Check Cheese and Keys (current keys list)
        Iterator<GameObject> it = mapData.keys.iterator();
        while (it.hasNext()) {
            GameObject obj = it.next();
            if (pb.overlaps(obj.getBounds())) {

                if (obj instanceof de.tum.cit.fop.maze.entities.Key)
                {
                    // Handle Cheese logic
                    cheeseCount++;
                    score+=100;
                    collectedSound.play(0.8f);
                    AchievementManager.getInstance().trigger("COLLECT_CHEESE", 1);
                    it.remove();
                }
            }
        }

        // 2. Check Hearts (new hearts list)
        Iterator<GameObject> heartIt = mapData.hearts.iterator();
        while (heartIt.hasNext()) {
            GameObject heart = heartIt.next();
            if(heart.getBounds()==null) continue;
            if (pb.overlaps(heart.getBounds())) {
                if (player.getLives() < maxLives) {
                    player.setLives(player.getLives() + 1);
                    score+=50;
                    collectedSound.play(0.8f);
                    heartIt.remove();
                    AchievementManager.getInstance().trigger("COLLECT_HEART", 1);
                }
            }
        }
    }




    private void checkEnemyContactDamage() {
        if (player == null || mapData == null || mapData.enemies == null) return;
        if (enemyDamageTimer > 0f) return;

        Rectangle pb = player.getBounds();
        for (GameObject obj : mapData.enemies) {
            if (!(obj instanceof Enemy)) continue;
            Rectangle eb = obj.getBounds();
            if (eb != null && pb.overlaps(eb)) {
                player.takeDamage();
                score=Math.max(0, score - 50);
                enemyDamageTimer = enemyDamageCooldown;
                break;
            }
        }
    }
    private void checkTrapDamage() {
        if (player == null || mapData == null || mapData.traps == null||isFrozen||freezeTriggerGuard>0) return;
        if (trapDamageTimer > 0f) return;

        Rectangle pb = player.getBounds();
        for (GameObject obj : mapData.traps) {
            Rectangle tb = obj.getBounds();
            if (tb != null && pb.overlaps(tb)) {
                player.takeDamage();
                score=Math.max(0, score - 50);
                trapDamageTimer = trapDamageCooldown;
                break;
            }
        }
    }
    private void checkFreezeTraps()
    {
        if(isFrozen||freezeTriggerGuard>0) return;

            Rectangle pb= player.getBounds();
            for(GameObject trap:mapData.traps)
            {
                if(pb.overlaps(trap.getBounds()))
                {
                    isFrozen=true;
                    score=Math.max(0, score - 50);
                    freezeTime=5.0f;
                    break;
                }
            }


    }
    private void checkToyInteractions() {
        // 1. Safety check to ensure mapData and toys list exist
        if (mapData == null || mapData.toys == null) return;

        Rectangle pb = player.getBounds();

        // 2. Loop through all toys on the map
        for (GameObject obj : mapData.toys) {
            if (obj instanceof Toy) {
                Toy toy = (Toy) obj;

                // 3. If Jerry overlaps an untriggered toy
                if (!toy.isTriggered() && pb.overlaps(toy.getBounds())) {
                    toy.trigger(); // This wakes up Spike

                    // 4. Optional: Penalty for being noisy
                    score = Math.max(0, score - 20);

                    // 5. Play the sound (using your existing collectedSound or a new one)
                    collectedSound.play(0.5f);

                }
            }
        }
    }

    /**
     * Attack logic:
     * - builds a small rectangle in front of the player based on facing
     * - hits the closest enemy inside it
     * - removes enemy when dead (3 hits) using an iterator
     */
    private void tryAttack()
    {
        if (player == null || mapData == null || mapData.enemies == null) return;

        // Use the player's sprite position (NOT the tiny 10x10 bounds)
        float pX = player.getPosition().x;
        float pY = player.getPosition().y;

        // Your player is drawn as 16x32
        float pW = 16f;
        float pH = 32f;

        float centerX = pX + pW / 2f;
        float centerY = pY + pH / 2f;

        // Tune these
        float range = 22f;       // how far forward the hit reaches
        float thickness = 24f;   // width of hit area
        float closeRadius = 10f; // catches enemies that are basically touching you

        Rectangle attackBox = new Rectangle();
        CharacterAnimator.Direction facing = player.getFacing();

        switch (facing) {
            case LEFT -> attackBox.set(centerX - range - closeRadius, centerY - thickness / 2f, range + closeRadius, thickness);
            case RIGHT -> attackBox.set(centerX, centerY - thickness / 2f, range + closeRadius, thickness);
            case UP -> attackBox.set(centerX - thickness / 2f, centerY, thickness, range + closeRadius);
            case DOWN -> attackBox.set(centerX - thickness / 2f, centerY - range - closeRadius, thickness, range + closeRadius);
        }

        Enemy closest = null;
        float bestDist2 = Float.MAX_VALUE;

        for (GameObject obj : mapData.enemies) {
            if (!(obj instanceof Enemy)) continue;

            Enemy e = (Enemy) obj;
            Rectangle eb = e.getBounds();
            if (eb == null) continue;

            // If enemy overlaps attack box, it's a hit
            if (attackBox.overlaps(eb)) {
                float ex = eb.x + eb.width / 2f;
                float ey = eb.y + eb.height / 2f;

                float dx = ex - centerX;
                float dy = ey - centerY;
                float dist2 = dx * dx + dy * dy;

                if (dist2 < bestDist2) {
                    bestDist2 = dist2;
                    closest = e;
                }
            }
        }

        if (closest != null) {
            closest.takeHit();
            closest.applyKnockbackFrom(player.getBounds());


            if (closest.isDead())
            {
                AchievementManager.getInstance().trigger("KILL_ENEMY", 1);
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
    public void dispose()
    {
        // Avoid disposing shared textures here if used in other screens.
        if(collectedSound!=null)
        {
            collectedSound.dispose();
        }
        if(clockTexture!=null)
        {
            clockTexture.dispose();
        }
    }
}
