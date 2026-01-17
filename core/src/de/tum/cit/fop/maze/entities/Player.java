package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.components.CharacterAnimator;
import de.tum.cit.fop.maze.components.DamageVisualEffect;
import de.tum.cit.fop.maze.utils.KeyBindings;

import java.util.Iterator;
import java.util.List;

public class Player extends GameObject {
    private CharacterAnimator animator;
    private static Texture playerTexture;
    private KeyBindings keyBindings;

    // Movement settings
    private float speed = 100f;
    private float sprintMultiplier = 2.0f;

    // Stamina settings
    private float maxStamina = 100f;
    private float currentStamina = 100f;
    private float staminaRegenTimer = 0f;
    private float staminaRegenDelay = 1.0f; // delay before regen starts

    // Discrete stamina drain settings
    private float sprintTickTimer = 0f;
    private float sprintTickInterval = 0.2f; // Time between drains
    private float staminaDrainChunk = 6f; // Amount drained per tick

    // Discrete stamina regen settings
    private float regenTickTimer = 0f;
    private float regenTickInterval = 0.2f; // Time between regens
    private float staminaRegenChunk = 3f; // Amount recharged per tick

    // Game State
    private int lives = 5;
    private boolean hasKey = false;
    private List<GameObject> walls;
    private List<GameObject> enemies;
    private List<GameObject> keys;
    private List<GameObject> traps;
    private List<GameObject> exits;

    // --- Attack settings ---
    private float attackCooldown = 0.25f; // seconds between attacks
    private float attackTimer = 0f;

    //Trap damage
    private float trapDamageCooldown = 1.7f; // seconds between damage ticks
    private float trapDamageTimer = 0f;

    //Enemy damage
    private float enemyDamageCooldown = 0.8f;
    private float enemyDamageTimer = 0f;

    // Facing direction used for attacks (even while standing still)
    private CharacterAnimator.Direction facing = CharacterAnimator.Direction.DOWN;

    private de.tum.cit.fop.maze.game.MazeRunnerGame game;
    private boolean hasRunOutOfStamina = false;


    // --- Damage visual effect ---
    private DamageVisualEffect damageEffect;

    // Texture region for the HUD arrow pointing to the exit
    private com.badlogic.gdx.graphics.g2d.TextureRegion arrowRegion;

    // Font used to display the number of lives and key collection status on the HUD
    private com.badlogic.gdx.graphics.g2d.BitmapFont hudFont;

    // Sound Effects!
    private com.badlogic.gdx.audio.Sound attackSound;    // Sword swing sound
    private com.badlogic.gdx.audio.Sound enemyDeathSound; // Enemy defeated sound
    private com.badlogic.gdx.audio.Sound keyPickupSound;  // Key/Cheese collection sound
    private com.badlogic.gdx.audio.Sound levelUpSound;    // Success/Level finish sound
    private com.badlogic.gdx.audio.Sound gameOverSound;   // Player death sound
    private com.badlogic.gdx.audio.Sound damagedSound; // Sound for taking damage (traps, enemies, etc.)

    public Player(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x + 3, y + 3, 10, 10);

        if (playerTexture == null) {
            playerTexture = new Texture(Gdx.files.internal("textures/character.png"));
            // Pixel-art: avoid blurry / half-frame sampling
            playerTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }

        // startRow = 0 because the player is at the top of the image
        this.animator = new CharacterAnimator(playerTexture, 0, 16, 32, 0.1f);
        this.damageEffect = new DamageVisualEffect(0.25f);

        // Initialize the arrow texture and wrap it in a TextureRegion for rotation support
        Texture tempTexture = new Texture(Gdx.files.internal("textures/arrow.png"));
        this.arrowRegion = new com.badlogic.gdx.graphics.g2d.TextureRegion(tempTexture);

        // Initialize the font for HUD and set a smaller scale for better visibility above the player
        this.hudFont = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        this.hudFont.getData().setScale(0.7f);

        // Load sounds from assets/audio folder
        this.attackSound = Gdx.audio.newSound(Gdx.files.internal("music/sound effects/attack.mp3"));
        this.enemyDeathSound = Gdx.audio.newSound(Gdx.files.internal("music/sound effects/killed.mp3"));
        this.keyPickupSound = Gdx.audio.newSound(Gdx.files.internal("music/sound effects/obtainedKey.mp3"));
        this.levelUpSound = Gdx.audio.newSound(Gdx.files.internal("music/sound effects/level-complete.mp3"));
        this.gameOverSound = Gdx.audio.newSound(Gdx.files.internal("music/sound effects/failed.mp3"));
        this.damagedSound = Gdx.audio.newSound(Gdx.files.internal("music/sound effects/damaged.mp3"));
    }

    public void setKeyBindings(KeyBindings keyBindings) {
        this.keyBindings = keyBindings;
    }

    public void setWalls(List<GameObject> walls) {
        this.walls = walls;
    }

    public void setEnemies(List<GameObject> enemies) {
        this.enemies = enemies;
    }

    public void setKeys(List<GameObject> keys) {
        this.keys = keys;
    }

    public void setTraps(List<GameObject> traps) {
        this.traps = traps;
    }

    public void setExits(List<GameObject> exits) {
        this.exits = exits;
    }

    public boolean isFinished() {
        if (!hasKey || exits == null) return false;
        for (GameObject exit : exits) {
            if (bounds.overlaps(exit.getBounds())) {

                // Play success sound before finishing
                if (levelUpSound != null) levelUpSound.play(1.0f);
                return true;
            }
        }
        return false;
    }

    /**
     * Trigger the attack animation in the current facing direction.
     * (Damage to enemies is handled in GameScreen.tryAttack()).
     */
    public void attack() {
        Gdx.app.log("Player", "Attempting attack. Timer: " + attackTimer);
        if (attackTimer <= 0f) {
            Gdx.app.log("Player", "Attack triggering animation");
            animator.playAttack(facing);

            // Play attack sound
            if (attackSound != null) attackSound.play(1.0f);

            tryAttack();
            attackTimer = attackCooldown;
        }
    }

    public CharacterAnimator.Direction getFacing() {
        return facing;
    }

    @Override
    public void update(float delta) {
        attackTimer -= delta;
        trapDamageTimer -= delta;
        enemyDamageTimer -= delta;

        damageEffect.update(delta);

        checkKeyPickup();
        checkTrapDamage();
        checkEnemyContactDamage();

        float currentSpeed = speed;
        boolean isSprinting = false;

        // Determine if player intends to move
        boolean isMovingInput = Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.LEFT)) ||
                Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.RIGHT)) ||
                Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.UP)) ||
                Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.DOWN));

        if (isMovingInput && Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.SPRINT)) && currentStamina > 0) {
            currentSpeed *= sprintMultiplier;
            isSprinting = true;

            // Discrete stamina drain
            sprintTickTimer += delta;
            if (sprintTickTimer >= sprintTickInterval) {
                currentStamina -= staminaDrainChunk;
                if (currentStamina < 0) currentStamina = 0;
                if (currentStamina == 0) hasRunOutOfStamina = true;
                sprintTickTimer = 0f; // Reset timer for next chunk
            }

            staminaRegenTimer = 0f; // Reset regen timer
        } else {
            // Reset sprint tick timer so next sprint starts with a delay (or set to interval for instant start)
            // Setting to 0 means you get a small grace period before the first chunk drops
            sprintTickTimer = 0f;

            staminaRegenTimer += delta;
            if (staminaRegenTimer >= staminaRegenDelay) {
                // Discrete stamina regen
                regenTickTimer += delta;
                if (regenTickTimer >= regenTickInterval) {
                    currentStamina += staminaRegenChunk;
                    if (currentStamina > maxStamina) currentStamina = maxStamina;
                    regenTickTimer = 0f;
                }
            } else {
                regenTickTimer = 0f; // Reset tick timer while waiting for delay
            }
        }

        // ✅ If attacking: do not move, only advance attack animation
        if (animator.isAttacking()) {
            animator.update(delta, false);
            return;
        }

        float moveAmount = currentSpeed * delta;
        float dx = 0;
        float dy = 0;
        boolean isMoving = false;

        // Check Input & Update Animation Direction + facing
        if (Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.LEFT))) {
            dx -= moveAmount;
            animator.setDirection(CharacterAnimator.Direction.LEFT);
            facing = CharacterAnimator.Direction.LEFT;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.RIGHT))) {
            dx += moveAmount;
            animator.setDirection(CharacterAnimator.Direction.RIGHT);
            facing = CharacterAnimator.Direction.RIGHT;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.UP))) {
            dy += moveAmount;
            animator.setDirection(CharacterAnimator.Direction.UP);
            facing = CharacterAnimator.Direction.UP;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(keyBindings.get(KeyBindings.Action.DOWN))) {
            dy -= moveAmount;
            animator.setDirection(CharacterAnimator.Direction.DOWN);
            facing = CharacterAnimator.Direction.DOWN;
            isMoving = true;
        }

        // Update Animation State (walk)
        animator.update(delta, isMoving);

        // Movement & Collision Logic
        if (dx != 0) {
            float oldX = position.x;
            position.x += dx;
            updateBounds();
            if (isCollidingWithWalls()) {
                position.x = oldX;

                updateBounds();
            }
        }

        if (dy != 0) {
            float oldY = position.y;
            position.y += dy;
            updateBounds();
            if (isCollidingWithWalls()) {
                position.y = oldY;
                updateBounds();
            }
        }
    }

    private void checkEnemyContactDamage() {
        if (enemies == null) return;
        if (enemyDamageTimer > 0f) return;

        Rectangle pb = getBounds();
        for (GameObject obj : enemies) {
            if (!(obj instanceof Enemy)) continue;
            Rectangle eb = obj.getBounds();
            if (eb != null && pb.overlaps(eb)) {
                takeDamage();
                enemyDamageTimer = enemyDamageCooldown;
                break;
            }
        }
    }

    private void checkTrapDamage() {
        if (traps == null) return;
        if (trapDamageTimer > 0f) return;

        Rectangle pb = getBounds();
        for (GameObject obj : traps) {
            Rectangle tb = obj.getBounds();
            if (tb != null && pb.overlaps(tb)) {
                takeDamage();
                trapDamageTimer = trapDamageCooldown;
                break; // only take 1 tick per cooldown
            }
        }
    }

    private void checkKeyPickup() {
        if (keys == null) return;

        Rectangle pb = getBounds();

        Iterator<GameObject> it = keys.iterator();
        while (it.hasNext()) {
            GameObject obj = it.next();
            if (!(obj instanceof de.tum.cit.fop.maze.entities.Key)) continue;

            de.tum.cit.fop.maze.entities.Key key = (de.tum.cit.fop.maze.entities.Key) obj;
            Rectangle kb = key.getBounds();

            if (kb != null && pb.overlaps(kb) && !key.isCollected()) {
                key.collect();        // key disappears (draw() won’t render it)
                collectKey();  // player now has the key

                // Play key pickup sound
                if (keyPickupSound != null) keyPickupSound.play(1.0f);


                if (game != null) {
                    game.getScoreManager().keyCollected();
                }
                it.remove();          // remove from list so hitbox/debug also disappears
                break;
            }
        }
    }

    private void tryAttack() {
        if (enemies == null) return;

        // Use the player's sprite position (NOT the tiny 10x10 bounds)
        float pX = getPosition().x;
        float pY = getPosition().y;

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
        CharacterAnimator.Direction facing = getFacing();

        switch (facing) {
            case LEFT ->
                    attackBox.set(centerX - range - closeRadius, centerY - thickness / 2f, range + closeRadius, thickness);
            case RIGHT -> attackBox.set(centerX, centerY - thickness / 2f, range + closeRadius, thickness);
            case UP -> attackBox.set(centerX - thickness / 2f, centerY, thickness, range + closeRadius);
            case DOWN ->
                    attackBox.set(centerX - thickness / 2f, centerY - range - closeRadius, thickness, range + closeRadius);
        }

        Enemy closest = null;
        float bestDist2 = Float.MAX_VALUE;

        for (GameObject obj : enemies) {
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
            closest.applyKnockbackFrom(getBounds());

            // Show damage text
            if (game != null && game.getScreen() instanceof de.tum.cit.fop.maze.screens.GameScreen) {
                ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen()).spawnDamageText(closest.getPosition().x, closest.getPosition().y, 1);
            }

            if (closest.isDead()) {
                // Play enemy death sound
                if (enemyDeathSound != null) enemyDeathSound.play(1.0f);

                if (game != null) {
                    game.getAchievementManager().notifyEvent(de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.ENEMY_DEFEATED, null);
                    game.getScoreManager().enemyKilled();
                }
                Iterator<GameObject> it = enemies.iterator();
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

    private void updateBounds() {
        bounds.setPosition(position.x + 3, position.y + 3);
    }

    private boolean isCollidingWithWalls() {
        if (walls != null) {
            for (GameObject wall : walls) {
                if (bounds.overlaps(wall.getBounds())) return true;
            }
        }
        if (!hasKey && exits != null) {
            for (GameObject exit : exits) {
                if (bounds.overlaps(exit.getBounds())) return true;
            }
        }
        return false;
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        float drawX = (float) Math.floor(position.x);
        float drawY = (float) Math.floor(position.y);


        // Save the current batch color (IMPORTANT)
        com.badlogic.gdx.graphics.Color old = batch.getColor();
        // Copy it, because batch.getColor() returns a reference
        old = new com.badlogic.gdx.graphics.Color(old);

        if (damageEffect.isActive()) {
            batch.setColor(1f, 0f, 0f, 1f);
        }

        if (animator.isAttacking()) {
            float attackX = drawX - 8f;
            float attackY = drawY;
            batch.draw(animator.getCurrentFrame(), attackX, attackY, 32, 32);
        } else {
            batch.draw(animator.getCurrentFrame(), drawX, drawY, 16, 32);
        }

        // HUD ARROW LOGIC: points towards the closest exit !
        if (exits != null && !exits.isEmpty()) {
            // 1. Identify the closest exit using Euclidean distance
            GameObject closestExit = exits.get(0);
            float minDistance = position.dst(closestExit.getPosition());

            for (GameObject exit : exits) {
                float dist = position.dst(exit.getPosition());
                if (dist < minDistance) {
                    minDistance = dist;
                    closestExit = exit;
                }
            }
            // 2. Calculate the angle between the player and the target exit
            float dx = closestExit.getPosition().x - position.x;
            float dy = closestExit.getPosition().y - position.y;
            float angle = com.badlogic.gdx.math.MathUtils.atan2(dy, dx) * com.badlogic.gdx.math.MathUtils.radiansToDegrees;

            // 3. Render the arrow above the player's head with the calculated rotation
            batch.draw(arrowRegion,
                    drawX, drawY + 35, // positioned slightly above the character/player
                    8, 8,  // origin point for rotation (center of 8 x 8 texture)
                    16, 16,  // width and height of the arrow
                    1f, 1f,  // scale
                    angle - 90f);  // corrected angle (adjusting for original sprite orientation)
        }

        // HUD TEXT: display lives and key status
        hudFont.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        // Render the number of lives left above the arrow
        hudFont.draw(batch, "LIVES: " + lives, drawX - 10, drawY + 80);
        // Render the current key collection status (Requirement: Key collection status)
        String keyStatus = hasKey ? "FOUND!" : "SEARCHING...";
        hudFont.draw(batch, "KEY: " + keyStatus, drawX - 10, drawY + 68);

        // Restore batch color so nothing else becomes red
        batch.setColor(old);
    }


    public void takeDamage() {
        if (lives > 0) {
            lives--;

            // 1. Play damaged sound effect every time a life is lost
            if (damagedSound != null) {
                damagedSound.play(1.0f);
            }

        // 2. Play game over sound effect if the player loses their last life
        if (lives == 0 && gameOverSound != null) {
            gameOverSound.play(1.0f);
        }
    }
        damageEffect.trigger();
}

    public void collectKey() { hasKey = true; }
    public boolean hasKey() { return hasKey; }
    public int getLives() { return lives; }
    public float getCurrentStamina() { return currentStamina; }
    public float getMaxStamina() { return maxStamina; }
    public void setLives(int lives) { this.lives = lives; }
    public void setHasKey(boolean hasKey) { this.hasKey = hasKey; }
    public void setGame(de.tum.cit.fop.maze.game.MazeRunnerGame game) { this.game = game; }
    public boolean hasRunOutOfStamina() { return hasRunOutOfStamina; }
}

