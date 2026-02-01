package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.components.CharacterAnimator;
import de.tum.cit.fop.maze.components.DamageVisualEffect;
import de.tum.cit.fop.maze.utils.KeyBindings;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Player extends GameObject {
    private CharacterAnimator animator;
    private static Texture playerTexture;
    private static Texture redHoodTexture;
    private static String redHoodTexturePath = "textures/redlittlehood/Haley.png";
    private static String loadedRedHoodTexturePath = null;
    private static Texture attackDownTexture;
    private static Texture attackLeftTexture;
    private static Texture attackRightTexture;
    private static TextureRegion attackDownRegion;
    private static TextureRegion attackLeftRegion;
    private static TextureRegion attackRightRegion;
    private static Texture attackFxTexture;
    private static TextureRegion[] attackFxFrames;
    private static final int ATTACK_FX_FRAMES = 4;
    private static final int ATTACK_FX_FRAME_W = 16;
    private static final int ATTACK_FX_FRAME_H = 16;
    private static final int ATTACK_FX_FRAME_STEP = 16;
    private static final float ATTACK_FX_FRAME_DURATION = 0.08f;
    private static final float ATTACK_FX_SIZE = 12f;
    private static com.badlogic.gdx.graphics.g2d.Animation<TextureRegion> redHoodUpAnim;
    private static com.badlogic.gdx.graphics.g2d.Animation<TextureRegion> redHoodDownAnim;
    private static com.badlogic.gdx.graphics.g2d.Animation<TextureRegion> redHoodRightAnim;
    private static com.badlogic.gdx.graphics.g2d.Animation<TextureRegion> redHoodLeftAnim;
    private static TextureRegion[][] redHoodFrames;
    private static final int RED_HOOD_COLS = 4;
    private static final int RED_HOOD_ROWS = 4;
    private static final int HALEY_FRAME_W = 16;
    private static final int HALEY_FRAME_H = 32;
    private float walkStateTime = 0f;
    private static final float WALK_FRAME_DURATION = 0.12f;
    private KeyBindings keyBindings;
    private boolean isMoving = false;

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

    // Trap slow effect (Level 3)
    private boolean trapSlows = false;
    private float slowTimer = 0f;
    private static final float TRAP_SLOW_DURATION = 2f;
    private static final float TRAP_SLOW_MULTIPLIER = 0.5f;
    private static final float TRAP_SLOW_PULSE_SPEED = 8f;
    private static final float TRAP_SLOW_COOLDOWN = 0.5f;
    private boolean isOnTrap = false;
    private float trapSlowCooldown = 0f;
    private float slowPulseTime = 0f;
    private float disappearAlpha = 1f;
    private static final float DISAPPEAR_FADE_SPEED = 1000f;

    // Game State
    private int stress = 0;
    private int maxStress = 100;
    private boolean hasKey = false;
    private List<GameObject> walls;
    private List<GameObject> enemies;
    private List<GameObject> keys;
    private List<GameObject> collectibles;
    private List<GameObject> doors;
    private List<GameObject> traps;
    private List<GameObject> exits;
    private List<GameObject> powerups;
    private List<Rectangle> disappearZones;

    // --- Attack settings ---
    private float attackCooldown = 0.25f; // seconds between attacks
    private float attackTimer = 0f;
    private static final float ATTACK_VISUAL_DURATION = 0.2f;
    private float attackVisualTimer = 0f;
    private final List<AttackEffect> attackEffects = new ArrayList<>();
    private final List<DeathEffect> deathEffects = new ArrayList<>();

    // Trap damage
    private float trapDamageCooldown = 1.7f; // seconds between damage ticks
    private float trapDamageTimer = 0f;

    // Enemy damage
    private float enemyDamageCooldown = 0.8f;
    private float enemyDamageTimer = 0f;

    // Facing direction used for attacks (even while standing still)
    private CharacterAnimator.Direction facing = CharacterAnimator.Direction.DOWN;

    private de.tum.cit.fop.maze.game.MazeRunnerGame game;
    private boolean hasRunOutOfStamina = false;
    private boolean hasTakenDamage = false;

    // --- Damage visual effect ---
    private DamageVisualEffect damageEffect;
    private float timeSinceLastHit = 1000f;

    // --- Invincibility settings (from Skill Tree) ---
    private boolean isInvincible = false;
    private float invincibilityTimer = 0f;
    private float invincibilityDuration = 0f; // Set from SkillManager
    private float speedBonus = 1.0f; // Set from SkillManager
    private BitmapFont invincibilityFont; // For countdown display

    // --- Invincibility cooldown ---
    private static final float INVINCIBILITY_COOLDOWN = 10f;
    private float invincibilityCooldownTimer = 0f;
    private int shieldHits = 0;
    private float shieldFlashTimer = 0f;
    private static final float SHIELD_FLASH_DURATION = 0.15f;
    private int teddyCollected = 0;
    private int letterCollected = 0;
    private int codeCollected = 0;
    private int appleCollected = 0;
    private int teddyTotal = 0;
    private int letterTotal = 0;
    private int codeTotal = 0;
    private int appleTotal = 0;
    private boolean requireAllApples = false;
    private float doorMessageCooldown = 0f;
    private boolean isOnCooldown = false;
    private boolean godMode = false;

    // --- Inventory ---
    private static final int INVENTORY_SIZE = 9;
    private InventoryItem[] inventory;
    private int selectedSlot = 0;

    public Player(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x + 3, y + 3, 10, 10);

        // Initialize God Mode
        this.godMode = false;

        if (redHoodTexture != null) {
            redHoodTexture.dispose();
        }
        redHoodTexture = new Texture(Gdx.files.internal(redHoodTexturePath));
        loadedRedHoodTexturePath = redHoodTexturePath;
        redHoodTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        int frameW;
        int frameH;
        if (redHoodTexturePath.endsWith("Haley.png")) {
            frameW = HALEY_FRAME_W;
            frameH = HALEY_FRAME_H;
        } else {
            frameW = redHoodTexture.getWidth() / RED_HOOD_COLS;
            frameH = redHoodTexture.getHeight() / RED_HOOD_ROWS;
        }
        if (redHoodTexturePath.endsWith("Haley.png")) {
            redHoodFrames = cutBottomLeft(redHoodTexture, RED_HOOD_COLS, RED_HOOD_ROWS, frameW, frameH);
        } else {
            redHoodFrames = cutTopLeft(redHoodTexture, RED_HOOD_COLS, RED_HOOD_ROWS, frameW, frameH);
        }
        redHoodDownAnim = new com.badlogic.gdx.graphics.g2d.Animation<>(WALK_FRAME_DURATION, redHoodFrames[0]);
        redHoodRightAnim = new com.badlogic.gdx.graphics.g2d.Animation<>(WALK_FRAME_DURATION, redHoodFrames[1]);
        redHoodUpAnim = new com.badlogic.gdx.graphics.g2d.Animation<>(WALK_FRAME_DURATION, redHoodFrames[2]);
        redHoodLeftAnim = new com.badlogic.gdx.graphics.g2d.Animation<>(WALK_FRAME_DURATION, redHoodFrames[3]);
        redHoodUpAnim.setPlayMode(com.badlogic.gdx.graphics.g2d.Animation.PlayMode.LOOP);
        redHoodDownAnim.setPlayMode(com.badlogic.gdx.graphics.g2d.Animation.PlayMode.LOOP);
        redHoodRightAnim.setPlayMode(com.badlogic.gdx.graphics.g2d.Animation.PlayMode.LOOP);
        redHoodLeftAnim.setPlayMode(com.badlogic.gdx.graphics.g2d.Animation.PlayMode.LOOP);

        if (attackDownTexture == null) {
            attackDownTexture = new Texture(Gdx.files.internal("textures/redlittlehood/Attack_down.png"));
            attackDownRegion = new TextureRegion(attackDownTexture);
        }
        if (attackLeftTexture == null) {
            attackLeftTexture = new Texture(Gdx.files.internal("textures/redlittlehood/Attack_left.png"));
            attackLeftRegion = new TextureRegion(attackLeftTexture);
        }
        if (attackRightTexture == null) {
            attackRightTexture = new Texture(Gdx.files.internal("textures/redlittlehood/Attack_right.png"));
            attackRightRegion = new TextureRegion(attackRightTexture);
        }
        if (attackFxTexture == null) {
            attackFxTexture = new Texture(Gdx.files.internal("textures/redlittlehood/Attack_Animation.png"));
            attackFxFrames = new TextureRegion[ATTACK_FX_FRAMES];
            for (int i = 0; i < ATTACK_FX_FRAMES; i++) {
                int fxX = i * ATTACK_FX_FRAME_STEP;
                attackFxFrames[i] = new TextureRegion(attackFxTexture, fxX, 0, ATTACK_FX_FRAME_W,
                        ATTACK_FX_FRAME_H);
            }
        }

        // Fallback animator (single frame), used for attack logic.
        if (playerTexture == null) {
            playerTexture = redHoodTexture;
        }
        this.animator = new CharacterAnimator(
                playerTexture,
                0, 0, 0, 0,
                0, 1,
                16, 32,
                0.1f
        );
        this.damageEffect = new DamageVisualEffect(0.25f);

        // Initialize font for invincibility countdown
        this.invincibilityFont = new BitmapFont();
        this.invincibilityFont.getData().setScale(0.3f); // Bigger font for visibility

        // Initialize inventory
        this.inventory = new InventoryItem[INVENTORY_SIZE];
    }

    private static TextureRegion[][] cutTopLeft(Texture texture, int cols, int rows, int frameW, int frameH) {
        TextureRegion[][] out = new TextureRegion[rows][cols];
        int texH = texture.getHeight();
        for (int row = 0; row < rows; row++) {
            int y = texH - (row + 1) * frameH;
            for (int col = 0; col < cols; col++) {
                int x = col * frameW;
                out[row][col] = new TextureRegion(texture, x, y, frameW, frameH);
            }
        }
        return out;
    }

    private static TextureRegion[][] cutBottomLeft(Texture texture, int cols, int rows, int frameW, int frameH) {
        TextureRegion[][] out = new TextureRegion[rows][cols];
        for (int row = 0; row < rows; row++) {
            int y = row * frameH;
            for (int col = 0; col < cols; col++) {
                int x = col * frameW;
                out[row][col] = new TextureRegion(texture, x, y, frameW, frameH);
            }
        }
        return out;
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

    private int totalKeys = 0;

    public void setKeys(List<GameObject> keys) {
        this.keys = keys;
        if (keys != null) {
            this.totalKeys = keys.size();
        } else {
            this.totalKeys = 0;
        }
    }

    public void setCollectibles(List<GameObject> collectibles) {
        this.collectibles = collectibles;
        teddyTotal = 0;
        letterTotal = 0;
        codeTotal = 0;
        appleTotal = 0;
        if (collectibles != null) {
            for (GameObject obj : collectibles) {
                if (obj instanceof de.tum.cit.fop.maze.entities.Collectible c) {
                    switch (c.getType()) {
                        case TEDDY -> teddyTotal++;
                        case LETTER -> letterTotal++;
                        case CODE -> codeTotal++;
                        case APPLE -> appleTotal++;
                        default -> {
                        }
                    }
                }
            }
        }
    }

    public void setDoors(List<GameObject> doors) {
        this.doors = doors;
    }

    public int getTotalKeys() {
        return totalKeys;
    }

    public int getKeysCollectedCount() {
        if (keys == null)
            return 0;
        int inListCollected = 0;
        for (GameObject obj : keys) {
            if (obj instanceof de.tum.cit.fop.maze.entities.Key) {
                if (((de.tum.cit.fop.maze.entities.Key) obj).isCollected()) {
                    inListCollected++;
                }
            }
        }
        return (totalKeys - keys.size()) + inListCollected;
    }

    public void setTraps(List<GameObject> traps) {
        this.traps = traps;
    }

    public void setDisappearZones(List<Rectangle> zones) {
        this.disappearZones = zones;
    }


    public void setTrapSlows(boolean enabled) {
        this.trapSlows = enabled;
    }

    public void setPowerups(List<GameObject> powerups) {
        this.powerups = powerups;
    }

    public void setExits(List<GameObject> exits) {
        this.exits = exits;
    }

    public boolean isFinished() {
        if (!hasAllObjectives() || exits == null)
            return false;
        for (GameObject exit : exits) {
            if (bounds.overlaps(exit.getBounds()))
                return true;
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
            tryAttack();
            attackTimer = attackCooldown;
            attackVisualTimer = ATTACK_VISUAL_DURATION;
            spawnAttackEffect(getAttackFxX(), getAttackFxY());
        }
    }

    private float getAttackFxX() {
        float pX = getPosition().x;
        float pY = getPosition().y;
        float pW = 16f;
        float pH = 32f;
        float centerX = pX + pW / 2f - ATTACK_FX_SIZE / 2f;
        return switch (facing) {
            case LEFT -> centerX - 14f;
            case RIGHT -> centerX + 14f;
            default -> centerX;
        };
    }

    private float getAttackFxY() {
        float pX = getPosition().x;
        float pY = getPosition().y;
        float pW = 16f;
        float pH = 32f;
        float centerY = pY + pH / 2f - ATTACK_FX_SIZE / 2f;
        return switch (facing) {
            case UP -> centerY + 14f;
            case DOWN -> centerY - 14f;
            default -> centerY;
        };
    }

    public CharacterAnimator.Direction getFacing() {
        return facing;
    }

    @Override
    public void update(float delta) {
        if (godMode) {
            stress = 0;
            currentStamina = maxStamina;
            isInvincible = true;
            invincibilityTimer = 1f; // Prevent expiration
        }

        attackTimer -= delta;
        if (attackVisualTimer > 0f) {
            attackVisualTimer -= delta;
        }
        if (slowTimer > 0f) {
            slowTimer -= delta;
            if (slowTimer < 0f)
                slowTimer = 0f;
        }
        if (slowTimer > 0f) {
            slowPulseTime += delta;
        } else {
            slowPulseTime = 0f;
        }
        if (trapSlowCooldown > 0f) {
            trapSlowCooldown -= delta;
            if (trapSlowCooldown < 0f)
                trapSlowCooldown = 0f;
        }
        updateDisappearFade(delta);
        if (!attackEffects.isEmpty()) {
            Iterator<AttackEffect> it = attackEffects.iterator();
            while (it.hasNext()) {
                AttackEffect fx = it.next();
                fx.timeLeft -= delta;
                if (fx.timeLeft <= 0f) {
                    it.remove();
                }
            }
        }
        if (!deathEffects.isEmpty()) {
            Iterator<DeathEffect> it = deathEffects.iterator();
            while (it.hasNext()) {
                DeathEffect fx = it.next();
                fx.timeLeft -= delta;
                if (fx.timeLeft <= 0f) {
                    it.remove();
                }
            }
        }
        trapDamageTimer -= delta;
        enemyDamageTimer -= delta;
        timeSinceLastHit += delta;

        // Update invincibility timer
        if (isInvincible) {
            invincibilityTimer -= delta;
            if (invincibilityTimer <= 0) {
                isInvincible = false;
                invincibilityTimer = 0f;
                // Start cooldown
                isOnCooldown = true;
                invincibilityCooldownTimer = INVINCIBILITY_COOLDOWN;
                Gdx.app.log("Player", "Invincibility ended. Cooldown started (" + INVINCIBILITY_COOLDOWN + "s)");
            }
        }

        // Update cooldown timer
        if (isOnCooldown) {
            invincibilityCooldownTimer -= delta;
            if (invincibilityCooldownTimer <= 0) {
                isOnCooldown = false;
                invincibilityCooldownTimer = 0f;
                Gdx.app.log("Player", "Invincibility cooldown finished. Skill ready.");
            }
        }

        // Check for invincibility toggle (Y key by default)
        if (keyBindings != null && invincibilityDuration > 0 && !isInvincible && !isOnCooldown) {
            if (Gdx.input.isKeyJustPressed(keyBindings.get(KeyBindings.Action.INVINCIBILITY))) {
                activateInvincibility();
            }
        }

        damageEffect.update(delta);
        if (shieldFlashTimer > 0f) {
            shieldFlashTimer -= delta;
        }
        if (doorMessageCooldown > 0f) {
            doorMessageCooldown -= delta;
        }

        checkKeyPickup();
        checkCollectiblePickup();
        checkTrapDamage();
        checkEnemyContactDamage();
        checkPowerupPickup();

        // Check for remote pickup via J key or mouse click (within 2 blocks = 32
        // pixels)
        checkRemotePickup();

        float currentSpeed = speed * speedBonus; // Apply skill speed bonus
        if (slowTimer > 0f) {
            currentSpeed *= TRAP_SLOW_MULTIPLIER;
        }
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
                if (currentStamina < 0)
                    currentStamina = 0;
                if (currentStamina == 0)
                    hasRunOutOfStamina = true;
                sprintTickTimer = 0f; // Reset timer for next chunk
            }

            staminaRegenTimer = 0f; // Reset regen timer
        } else {
            // Reset sprint tick timer so next sprint starts with a delay (or set to
            // interval for instant start)
            // Setting to 0 means you get a small grace period before the first chunk drops
            sprintTickTimer = 0f;

            staminaRegenTimer += delta;
            if (staminaRegenTimer >= staminaRegenDelay) {
                // Discrete stamina regen
                regenTickTimer += delta;
                if (regenTickTimer >= regenTickInterval) {
                    currentStamina += staminaRegenChunk;
                    if (currentStamina > maxStamina)
                        currentStamina = maxStamina;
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
        isMoving = false;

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
        if (isMoving) {
            walkStateTime += delta;
        } else {
            walkStateTime = 0f;
        }
        // Keep walkStateTime running only while moving (for frame-by-frame animation).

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
        if (enemies == null)
            return;
        if (enemyDamageTimer > 0f)
            return;
        // Skip enemy collision entirely when invincible (walk through enemies)
        if (isInvincible)
            return;

        Rectangle pb = getBounds();
        for (GameObject obj : enemies) {
            if (!(obj instanceof Enemy))
                continue;



            Rectangle eb = obj.getBounds();
            if (eb != null && pb.overlaps(eb)) {
                takeDamage();
                enemyDamageTimer = enemyDamageCooldown;
                break;
            }
        }
    }

    private void checkTrapDamage() {
        if (traps == null)
            return;
        if (trapDamageTimer > 0f)
            return;

        Rectangle pb = getBounds();
        Iterator<GameObject> it = traps.iterator();
        boolean onTrapNow = false;
        while (it.hasNext()) {
            GameObject obj = it.next();
            Rectangle tb = obj.getBounds();
            if (tb != null && pb.overlaps(tb)) {
                onTrapNow = true;
                // Trap slow only (no stress/damage)
                if (trapSlows) {
                    if (!isOnTrap && trapSlowCooldown <= 0f) {
                        slowTimer = TRAP_SLOW_DURATION;
                    }
                }
                break;
            }
        }
        if (trapSlows) {
            if (onTrapNow) {
                isOnTrap = true;
            } else if (isOnTrap) {
                isOnTrap = false;
                trapSlowCooldown = TRAP_SLOW_COOLDOWN;
            }
        }
    }

    private void checkPowerupPickup() {
        if (powerups == null)
            return;

        Rectangle pb = getBounds();
        Iterator<GameObject> it = powerups.iterator();
        while (it.hasNext()) {
            GameObject obj = it.next();
            Rectangle tb = obj.getBounds();
            if (tb != null && pb.overlaps(tb)) {
                // Good mushroom: increase HP by 20 (reduce stress by 20)
                stress = Math.max(stress - 20, 0);
                it.remove(); // Remove collected mushroom
                break;
            }
        }
    }


    private void updateDisappearFade(float delta) {
        float target = 1f;
        if (disappearZones != null) {
            Rectangle pb = getBounds();
            for (Rectangle r : disappearZones) {
                if (r != null && pb.overlaps(r)) {
                    target = 0f;
                    break;
                }
            }
        }
        float diff = target - disappearAlpha;
        float step = DISAPPEAR_FADE_SPEED * delta;
        if (Math.abs(diff) <= step) {
            disappearAlpha = target;
        } else {
            disappearAlpha += Math.signum(diff) * step;
        }
    }

    private void checkCollectiblePickup() {
        if (collectibles == null)
            return;

        Rectangle pb = getBounds();
        Iterator<GameObject> it = collectibles.iterator();
        while (it.hasNext()) {
            GameObject obj = it.next();
            if (!(obj instanceof de.tum.cit.fop.maze.entities.Collectible))
                continue;
            Rectangle cb = obj.getBounds();
            if (cb != null && pb.overlaps(cb)) {
                de.tum.cit.fop.maze.entities.Collectible c = (de.tum.cit.fop.maze.entities.Collectible) obj;

                // Prevent double collection
                if (c.isCollected()) {
                    continue;
                }
                c.setCollected(true);

                if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.SHIELD) {
                    shieldHits = 3;
                } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.TEDDY) {
                    teddyCollected++;
                } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.LETTER) {
                    letterCollected++;
                } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.CODE) {
                    codeCollected++;
                } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.APPLE) {
                    appleCollected++;
                    // Trigger apple achievement
                    if (game != null) {
                        game.getAchievementManager().notifyEvent(
                                de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.APPLE_COLLECTED, null);
                    }
                }

                // Add to inventory
                addItem(c.getType(), 1);

                // Notify GameScreen for pickup notification
                if (game != null && game.getScreen() instanceof de.tum.cit.fop.maze.screens.GameScreen gs) {
                    gs.onCollectiblePickup(c.getType());
                }

                it.remove();
                break;
            }
        }
    }

    private void checkKeyPickup() {
        if (keys == null)
            return;

        Rectangle pb = getBounds();

        Iterator<GameObject> it = keys.iterator();
        while (it.hasNext()) {
            GameObject obj = it.next();
            if (!(obj instanceof de.tum.cit.fop.maze.entities.Key))
                continue;

            de.tum.cit.fop.maze.entities.Key key = (de.tum.cit.fop.maze.entities.Key) obj;

            // Remove key only after animation is done
            if (key.isAnimationFinished()) {
                it.remove();
                continue;
            }

            Rectangle kb = key.getBounds();

            if (kb != null && pb.overlaps(kb) && !key.isCollected()) {
                key.collect(); // Starts animation
                collectKey(); // player now has the key (logic)
                if (game != null) {
                    game.getScoreManager().keyCollected();
                }
                // Do not remove yet!
            }
        }
    }

    /**
     * Check for remote pickup via J key or mouse click.
     * Player can pick up items within 2 blocks (32 pixels) distance.
     */
    private void checkRemotePickup() {
        if (keyBindings == null)
            return;

        boolean mouseClicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);

        if (!mouseClicked)
            return;

        float playerCenterX = position.x + 8f;
        float playerCenterY = position.y + 16f;
        float pickupRange = 32f; // 2 blocks = 32 pixels

        // Try to pick up powerups (mushrooms)
        if (powerups != null) {
            Iterator<GameObject> it = powerups.iterator();
            while (it.hasNext()) {
                GameObject obj = it.next();
                float objCenterX = obj.getPosition().x + 8f;
                float objCenterY = obj.getPosition().y + 8f;
                float dist = Vector2.dst(playerCenterX, playerCenterY, objCenterX, objCenterY);

                if (dist <= pickupRange) {
                    // Good mushroom: increase HP by 20 (reduce stress by 20)
                    stress = Math.max(stress - 20, 0);
                    it.remove();
                    return; // Only pick up one item per interaction
                }
            }
        }

        // Try to pick up keys
        if (keys != null) {
            for (GameObject obj : keys) {
                if (!(obj instanceof de.tum.cit.fop.maze.entities.Key))
                    continue;
                de.tum.cit.fop.maze.entities.Key key = (de.tum.cit.fop.maze.entities.Key) obj;
                if (key.isCollected())
                    continue;

                float objCenterX = obj.getPosition().x + 8f;
                float objCenterY = obj.getPosition().y + 8f;
                float dist = Vector2.dst(playerCenterX, playerCenterY, objCenterX, objCenterY);

                if (dist <= pickupRange) {
                    key.collect();
                    collectKey();
                    if (game != null) {
                        game.getScoreManager().keyCollected();
                    }
                    return;
                }
            }
        }

        // Try to pick up collectibles
        if (collectibles != null) {
            Iterator<GameObject> it = collectibles.iterator();
            while (it.hasNext()) {
                GameObject obj = it.next();
                if (!(obj instanceof de.tum.cit.fop.maze.entities.Collectible))
                    continue;

                float objCenterX = obj.getPosition().x + 8f;
                float objCenterY = obj.getPosition().y + 8f;
                float dist = Vector2.dst(playerCenterX, playerCenterY, objCenterX, objCenterY);

                if (dist <= pickupRange) {
                    de.tum.cit.fop.maze.entities.Collectible c = (de.tum.cit.fop.maze.entities.Collectible) obj;

                    // Prevent double collection
                    if (c.isCollected()) {
                        continue;
                    }
                    c.setCollected(true);

                    if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.SHIELD) {
                        shieldHits = 3;
                    } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.TEDDY) {
                        teddyCollected++;
                    } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.LETTER) {
                        letterCollected++;
                    } else if (c.getType() == de.tum.cit.fop.maze.entities.Collectible.Type.CODE) {
                        codeCollected++;
                    }
                    addItem(c.getType(), 1);
                    it.remove();
                    return;
                }
            }
        }
    }

    private void tryAttack() {
        if (enemies == null)
            return;

        // Use the player's sprite position (NOT the tiny 10x10 bounds)
        float pX = getPosition().x;
        float pY = getPosition().y;

        // Your player is drawn as 16x32
        float pW = 16f;
        float pH = 32f;

        float centerX = pX + pW / 2f;
        float centerY = pY + pH / 2f;

        // Tune these
        float range = 22f; // how far forward the hit reaches
        float thickness = 24f; // width of hit area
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
            if (!(obj instanceof Enemy))
                continue;

            Enemy e = (Enemy) obj;
            Rectangle eb = e.getBounds();
            if (eb == null)
                continue;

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
            Rectangle eb = closest.getBounds();
            if (eb != null) {
                float fx = eb.x + eb.width / 2f - ATTACK_FX_SIZE / 2f;
                float fy = eb.y + eb.height / 2f - ATTACK_FX_SIZE / 2f;
                spawnAttackEffect(fx, fy);
            } else {
                spawnAttackEffect(closest.getPosition().x, closest.getPosition().y);
            }

            // Show damage text
            if (game != null && game.getScreen() instanceof de.tum.cit.fop.maze.screens.GameScreen) {
                ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen()).spawnDamageText(closest.getPosition().x,
                        closest.getPosition().y, 1);
            }

            if (closest.isDead()) {
                if (closest instanceof GhostEnemy) {
                    spawnDeathEffect(closest.getPosition().x, closest.getPosition().y);
                }
                if (game != null) {
                    game.getAchievementManager().notifyEvent(
                            de.tum.cit.fop.maze.game.achievements.AchievementManager.EventType.ENEMY_DEFEATED, null);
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

    public void teleportTo(float x, float y) {
        position.set(x, y);
        updateBounds();
    }

    private boolean isCollidingWithWalls() {
        if (walls != null) {
            for (GameObject wall : walls) {
                if (bounds.overlaps(wall.getBounds()))
                    return true;
            }
        }
        if (doors != null) {
            for (GameObject obj : doors) {
                if (!(obj instanceof de.tum.cit.fop.maze.entities.Door))
                    continue;
                de.tum.cit.fop.maze.entities.Door door = (de.tum.cit.fop.maze.entities.Door) obj;
                boolean lockedBedroom = "Door_bedroom".equalsIgnoreCase(door.getDoorId());
                boolean lockedTreehouse = "Door_treehouse".equalsIgnoreCase(door.getDoorId());
                if (!lockedBedroom && !lockedTreehouse)
                    continue;
                if (bounds.overlaps(door.getBounds())) {
                    boolean hasAllBears = teddyTotal == 0 || teddyCollected >= teddyTotal;
                    if (doorMessageCooldown <= 0f &&
                            game != null && game.getScreen() instanceof de.tum.cit.fop.maze.screens.GameScreen) {
                        if (lockedTreehouse) {
                            if (!hasAllBears) {
                                ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen())
                                        .spawnHintText(getPosition().x, getPosition().y + 24f,
                                                "First collect all the bears!");
                            } else if (!hasKey) {
                                ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen())
                                        .spawnHintText(getPosition().x, getPosition().y + 24f, "Find the  key");
                            }
                        } else if (lockedBedroom && teddyCollected < 13) {
                            ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen())
                                    .spawnHintText(getPosition().x, getPosition().y + 24f,
                                            "Find all the bears");
                        }
                        doorMessageCooldown = 1.0f;
                    }
                    if (lockedTreehouse && (!hasAllBears || !hasKey))
                        return true;
                    if (lockedBedroom && teddyCollected < 13)
                        return true;
                }
            }
        }
        if (!hasAllObjectives() && exits != null) {
            for (GameObject exit : exits) {
                if (bounds.overlaps(exit.getBounds())) {
                    if (doorMessageCooldown <= 0f &&
                            game != null && game.getScreen() instanceof de.tum.cit.fop.maze.screens.GameScreen) {
                        boolean teddyOk = teddyTotal == 0 || teddyCollected >= teddyTotal;
                        boolean letterOk = letterTotal == 0 || letterCollected >= letterTotal;
                        boolean codeOk = codeTotal == 0 || codeCollected >= codeTotal;
                        boolean applesOk = !requireAllApples || appleTotal == 0 || appleCollected >= appleTotal;
                        String msg;
                        if (requireAllApples && !applesOk) {
                            msg = "Collect all the Apples";
                        } else {
                            msg = hasKey && (!letterOk || !codeOk || !teddyOk)
                                    ? "Something is missing..."
                                    : "Find all the objects";
                        }
                        ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen())
                                .spawnHintText(getPosition().x, getPosition().y + 24f, msg);
                        doorMessageCooldown = 1.0f;
                    }
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isMoving() {
        return isMoving;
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

        drawAttackEffects(batch, old);
        drawDeathEffects(batch, old);

        if (slowTimer > 0f) {
            float pulse = 0.6f + 0.4f * MathUtils.sin(slowPulseTime * TRAP_SLOW_PULSE_SPEED);
            batch.setColor(0.2f * pulse, 0.4f * pulse, 1f * pulse, disappearAlpha);
        } else if (damageEffect.isActive()) {
            batch.setColor(1f, 0f, 0f, disappearAlpha);
        } else if (shieldFlashTimer > 0f) {
            batch.setColor(1f, 1f, 0.2f, disappearAlpha);
        } else if (isInvincible) {
            // Grey translucent effect when invincible
            batch.setColor(0.6f, 0.6f, 0.7f, 0.5f * disappearAlpha);
        } else {
            batch.setColor(1f, 1f, 1f, disappearAlpha);
        }

        if (attackVisualTimer > 0f && facing != CharacterAnimator.Direction.UP) {
            TextureRegion attackFrame = switch (facing) {
                case DOWN -> attackDownRegion;
                case LEFT -> attackLeftRegion;
                case RIGHT -> attackRightRegion;
                default -> null;
            };
            if (attackFrame != null) {
                batch.draw(attackFrame, drawX - 1f, drawY + 4f, 14, 22);
            } else {
                float attackX = drawX - 8f;
                float attackY = drawY;
                batch.draw(animator.getCurrentFrame(), attackX, attackY, 32, 32);
            }
        } else {
            com.badlogic.gdx.graphics.g2d.Animation<TextureRegion> anim = switch (facing) {
                case DOWN -> redHoodDownAnim;
                case RIGHT -> redHoodRightAnim;
                case UP -> redHoodUpAnim;
                case LEFT -> redHoodLeftAnim;
            };
            TextureRegion frame = null;
            if (anim != null) {
                frame = isMoving ? anim.getKeyFrame(walkStateTime, true) : anim.getKeyFrame(0f);
            }
            if (frame != null) {
                batch.draw(frame, drawX - 1f, drawY + 4f, 14, 22);
            } else {
                batch.draw(animator.getCurrentFrame(), drawX - 1f, drawY + 4f, 14, 22);
            }
        }

        // Restore batch color so nothing else becomes red
        batch.setColor(old);

        // Draw invincibility countdown timer above player
        if (isInvincible && invincibilityFont != null) {
            int secondsLeft = (int) Math.ceil(invincibilityTimer);
            String timerText = String.valueOf(secondsLeft);

            // Color cycle: yellow (0), orange (1), red (2) based on seconds
            Color timerColor;
            int colorIndex = secondsLeft % 3;
            switch (colorIndex) {
                case 0 -> timerColor = Color.RED;
                case 1 -> timerColor = Color.ORANGE;
                default -> timerColor = Color.YELLOW;
            }

            invincibilityFont.setColor(timerColor);
            // Draw timer above player's head
            invincibilityFont.draw(batch, timerText, drawX + 4, drawY + 48);
        }

        if (hasKey) {
            TextureRegion keyReg = Key.getKeyTextureRegion();
            if (keyReg != null) {
                // Draw key ontop of player
                batch.draw(keyReg, drawX + 4, drawY + 32, 8, 8);
            }
        }
    }

    private void spawnAttackEffect(float x, float y) {
        float total = ATTACK_FX_FRAMES * ATTACK_FX_FRAME_DURATION;
        float pX = getPosition().x;
        float pY = getPosition().y;
        attackEffects.add(new AttackEffect(x - pX, y - pY, total, true));
    }

    public void spawnDeathEffect(float x, float y) {
        deathEffects.add(new DeathEffect(x, y, GhostDeathEffect.getTotalDuration()));
    }

    private void drawAttackEffects(SpriteBatch batch, com.badlogic.gdx.graphics.Color baseColor) {
        if (attackFxFrames == null || attackEffects.isEmpty())
            return;
        for (AttackEffect fx : attackEffects) {
            float elapsed = fx.totalTime - fx.timeLeft;
            int frameIndex = (int) (elapsed / ATTACK_FX_FRAME_DURATION);
            if (frameIndex < 0)
                frameIndex = 0;
            if (frameIndex >= ATTACK_FX_FRAMES)
                frameIndex = ATTACK_FX_FRAMES - 1;
            batch.setColor(1f, 1f, 1f, 1f);
            float drawX = fx.followPlayer ? getPosition().x + fx.offsetX : fx.offsetX;
            float drawY = fx.followPlayer ? getPosition().y + fx.offsetY : fx.offsetY;
            batch.draw(attackFxFrames[frameIndex], drawX, drawY, ATTACK_FX_SIZE, ATTACK_FX_SIZE);
        }
        batch.setColor(baseColor);
    }

    private void drawDeathEffects(SpriteBatch batch, com.badlogic.gdx.graphics.Color baseColor) {
        if (deathEffects.isEmpty())
            return;
        for (DeathEffect fx : deathEffects) {
            GhostDeathEffect.draw(batch, fx.x, fx.y, fx.timeLeft);
        }
        batch.setColor(baseColor);
    }

    private static class AttackEffect {
        final float offsetX;
        final float offsetY;
        float timeLeft;
        final float totalTime;
        final boolean followPlayer;

        AttackEffect(float offsetX, float offsetY, float totalTime, boolean followPlayer) {
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.timeLeft = totalTime;
            this.totalTime = totalTime;
            this.followPlayer = followPlayer;
        }
    }

    private static class DeathEffect {
        final float x;
        final float y;
        float timeLeft;

        DeathEffect(float x, float y, float timeLeft) {
            this.x = x;
            this.y = y;
            this.timeLeft = timeLeft;
        }
    }

    public void takeDamage() {
        // Skip damage if invincible
        if (isInvincible) {
            return;
        }

        if (shieldHits > 0) {
            shieldHits--;
            shieldFlashTimer = SHIELD_FLASH_DURATION;
            return;
        }

        if (stress < maxStress)
            stress += 10;
        damageEffect.trigger();
        timeSinceLastHit = 0f;
        hasTakenDamage = true;

        if (game != null && game.getScreen() instanceof de.tum.cit.fop.maze.screens.GameScreen) {
            ((de.tum.cit.fop.maze.screens.GameScreen) game.getScreen()).triggerScreenShake(3.0f, 0.4f);
        }
    }

    /**
     * Activate invincibility for the duration set by the skill level.
     */
    public void activateInvincibility() {
        if (invincibilityDuration > 0 && !isOnCooldown) {
            isInvincible = true;
            invincibilityTimer = invincibilityDuration;
            Gdx.app.log("Player", "Invincibility activated for " + invincibilityDuration + " seconds");
        } else if (isOnCooldown) {
            Gdx.app.log("Player", "Cannot activate invincibility - on cooldown ("
                    + (int) Math.ceil(invincibilityCooldownTimer) + "s remaining)");
        } else {
            Gdx.app.log("Player", "Cannot activate invincibility - duration is 0 (skill not unlocked)");
        }
    }

    public boolean isInvincible() {
        return isInvincible;
    }

    public void setInvincibilityDuration(float duration) {
        this.invincibilityDuration = duration;
    }

    public int getTeddyCollected() {
        return teddyCollected;
    }

    public int getTeddyTotal() {
        return teddyTotal;
    }

    public int getLetterCollected() {
        return letterCollected;
    }

    public int getLetterTotal() {
        return letterTotal;
    }

    public int getCodeCollected() {
        return codeCollected;
    }

    public int getCodeTotal() {
        return codeTotal;
    }

    public int getAppleCollected() {
        return appleCollected;
    }

    public int getAppleTotal() {
        return appleTotal;
    }

    public boolean hasAllObjectives() {
        boolean teddyOk = teddyTotal == 0 || teddyCollected >= teddyTotal;
        boolean letterOk = letterTotal == 0 || letterCollected >= letterTotal;
        boolean codeOk = codeTotal == 0 || codeCollected >= codeTotal;
        boolean applesOk = !requireAllApples || appleTotal == 0 || appleCollected >= appleTotal;
        return teddyOk && letterOk && codeOk && applesOk;
    }

    public boolean isRequireAllApples() {
        return requireAllApples;
    }

    public void setRequireAllApples(boolean requireAllApples) {
        this.requireAllApples = requireAllApples;
    }

    // --- Cooldown getters for HUD ---
    public boolean isOnInvincibilityCooldown() {
        return isOnCooldown;
    }

    public float getInvincibilityCooldownTimer() {
        return invincibilityCooldownTimer;
    }

    public float getInvincibilityCooldownMax() {
        return INVINCIBILITY_COOLDOWN;
    }

    public float getInvincibilityTimer() {
        return invincibilityTimer;
    }

    public float getInvincibilityDuration() {
        return invincibilityDuration;
    }

    public void setSpeedBonus(float bonus) {
        this.speedBonus = bonus;
    }

    public float getTimeSinceLastHit() {
        return timeSinceLastHit;
    }

    public void collectKey() {
        hasKey = true;
    }

    public boolean hasKey() {
        return hasKey;
    }

    public int getStress() {
        return stress;
    }

    public int getMaxStress() {
        return maxStress;
    }

    public void getStress(int stress) {
        this.stress = stress;
    }

    public void setCurrentStamina(float currentStamina) {
        this.currentStamina = currentStamina;
        if (this.currentStamina > maxStamina)
            this.currentStamina = maxStamina;
        if (this.currentStamina < 0)
            this.currentStamina = 0;
    }

    /**
     * Sets stress (0-100).
     */
    public void setStress(int stress) {
        this.stress = Math.max(0, Math.min(maxStress, stress));
    }

    /**
     * Sets health (0-100). Maps to stress (100 Health = 0 Stress).
     */
    public void setHealth(int health) {
        setStress(100 - health);
    }

    public void setGodMode(boolean godMode) {
        this.godMode = godMode;
        if (!godMode) {
            isInvincible = false;
            invincibilityTimer = 0f;
        }
    }

    public boolean isGodMode() {
        return godMode;
    }

    public void kill() {
        this.stress = maxStress;
    }

    /*
     * Apply slow effect from Mud (called continuously while in Mud)
     */
    public void applyMudSlow() {
        // Keep slow timer active
        slowTimer = 0.2f;
    }

    public float getCurrentStamina() {
        return currentStamina;
    }

    public void setInvincible(boolean invincible) {
        this.isInvincible = invincible;
    }



    public float getMaxStamina() {
        return maxStamina;
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }

    public void setGame(de.tum.cit.fop.maze.game.MazeRunnerGame game) {
        this.game = game;
    }

    public boolean hasRunOutOfStamina() {
        return hasRunOutOfStamina;
    }

    public boolean hasTakenDamage() {
        return hasTakenDamage;
    }

    // --- Inventory Management ---

    public boolean addItem(de.tum.cit.fop.maze.entities.Collectible.Type type, int amount) {
        // 1. Check if item already exists in a slot
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (inventory[i] != null && inventory[i].getType() == type) {
                inventory[i].addQuantity(amount);
                return true;
            }
        }

        // 2. Find first empty slot
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (inventory[i] == null) {
                inventory[i] = new InventoryItem(type, amount);
                return true;
            }
        }
        return false; // Inventory full
    }

    public boolean removeItem(de.tum.cit.fop.maze.entities.Collectible.Type type, int amount) {
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (inventory[i] != null && inventory[i].getType() == type) {
                if (inventory[i].getQuantity() > amount) {
                    inventory[i].removeQuantity(amount);
                    return true;
                } else if (inventory[i].getQuantity() == amount) {
                    inventory[i] = null;
                    return true;
                } else {
                    return false; // Not enough quantity
                }
            }
        }
        return false;
    }

    public InventoryItem[] getInventory() {
        return inventory;
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public void setSelectedSlot(int index) {
        if (index >= 0 && index < INVENTORY_SIZE) {
            this.selectedSlot = index;
        }
    }

    /**
     * Returns the count of a specific item type in inventory.
     */
    public int getItemCount(de.tum.cit.fop.maze.entities.Collectible.Type type) {
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (inventory[i] != null && inventory[i].getType() == type) {
                return inventory[i].getQuantity();
            }
        }
        return 0;
    }

    /**
     * Eat an apple from inventory to reduce stress by 20.
     * @return true if apple was eaten, false if no apples in inventory
     */
    public boolean eatApple() {
        if (getItemCount(de.tum.cit.fop.maze.entities.Collectible.Type.APPLE) > 0) {
            removeItem(de.tum.cit.fop.maze.entities.Collectible.Type.APPLE, 1);
            // Reduce stress by 20 (clamped to 0)
            setStress(Math.max(0, stress - 20));
            Gdx.app.log("Player", "Ate apple! Stress now: " + stress);
            return true;
        }
        return false;
    }
}
