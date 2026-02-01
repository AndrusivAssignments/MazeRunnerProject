package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.components.CharacterAnimator;

/**
 * Bird enemy that can dash towards the player in a straight line.
 * Uses the birds.png texture (5th row, 10 columns).
 * Behavior: Patrols normally, dashes when player is in line of sight.
 * Dash has a 5 second cooldown.
 */
public class BirdEnemy extends Enemy {
    private static Texture birdsTexture;

    // Dash mechanics
    private boolean isDashing = false;
    private float dashCooldown = 0f;
    private static final float DASH_COOLDOWN_TIME = 5f; // 5 seconds between dashes
    private static final float DASH_SPEED = 200f; // Fast dash speed
    private static final float DASH_DURATION = 0.4f; // How long the dash lasts
    private float dashTimer = 0f;
    private Vector2 dashDirection = new Vector2();

    private static final float DASH_RANGE = 180f; // Range to detect player for dash

    public BirdEnemy(float x, float y) {
        super(x, y);

        // Load bird texture
        if (birdsTexture == null) {
            birdsTexture = new Texture("textures/mobs/birds.png");
            birdsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }

        // Randomize bird variant (rows 0-5)
        int row = com.badlogic.gdx.math.MathUtils.random(0, 5);

        // Create animator using bird sprites
        // birds.png has 6 rows of different birds.
        // Assuming uniform frame count across rows.
        CharacterAnimator birdAnimator = new CharacterAnimator(
                birdsTexture,
                row, row, row, row, // Use same row for all directions (simple sprite)
                0, 4, // Use 4 frames for animation to be safe (some rows might be shorter)
                16, 16, // 16x16 sprite size
                0.12f);

        // Resize bounds to 16x16 (match sprite size)
        getBounds().setSize(16, 16);

        // Replace the animator
        setAnimator(birdAnimator);
        
        // Use evadeOnLose behavior (Chase -> Evade on lose)
        getAIComponent().setEvadeOnLose(true);
        // Increase Aggro range significantly so it can spot player easily
        getAIComponent().setRanges(250f, 350f, 20f);
    }

    @Override
    public float getSpeed() {
        return 150f; // 3x normal speed (fast!)
    }

    @Override
    public void update(float delta) {
        // ... (rest is same, but need to be careful with replace range)
        // I will copy the whole update method just to be safe or use smaller chunks?
        // Let's stick to replacing everything up to update() and the draw().
        
        // Update dash cooldown
        if (dashCooldown > 0f) {
            dashCooldown -= delta;
        }

        // Handle dashing state
        if (isDashing) {
            dashTimer -= delta;

            if (dashTimer <= 0f) {
                // End dash
                isDashing = false;
                dashTimer = 0f;
            } else {
                // Continue dash - move in dash direction
                float oldX = getPosition().x;
                float oldY = getPosition().y;

                getPosition().x += dashDirection.x * DASH_SPEED * delta;
                getBounds().setPosition(getPosition().x, getPosition().y);

                if (getMovementComponent().isCollidingWithWalls()) {
                    getPosition().x = oldX;
                    getBounds().setPosition(getPosition().x, getPosition().y);
                    isDashing = false; // Stop dash on wall collision
                }

                getPosition().y += dashDirection.y * DASH_SPEED * delta;
                getBounds().setPosition(getPosition().x, getPosition().y);

                if (getMovementComponent().isCollidingWithWalls()) {
                    getPosition().y = oldY;
                    getBounds().setPosition(getPosition().x, getPosition().y);
                    isDashing = false; // Stop dash on wall collision
                }

                getAnimator().update(delta, true);
                return; // Skip normal AI during dash
            }
        }

        // Try to initiate dash if cooldown is ready and player is in range
        if (dashCooldown <= 0f && getPlayer() != null) {
            if (canDashToPlayer()) {
                startDash();
            }
        }

        // Normal enemy update (calls AIComponent override)
        super.update(delta);
    }

    /**
     * Check if the bird can dash towards the player.
     * Returns true if player is in line of sight (straight line) and within range.
     */
    private boolean canDashToPlayer() {
        if (getPlayer() == null)
            return false;

        Vector2 playerPos = getPlayer().getPosition();
        Vector2 myPos = getPosition();

        float dx = playerPos.x - myPos.x;
        float dy = playerPos.y - myPos.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        // Check if player is within dash range
        if (distance > DASH_RANGE || distance < 20f) {
            return false;
        }

        // Check if roughly aligned (for straight line dash)
        // Allow some tolerance for alignment
        float tolerance = 30f;
        boolean horizontallyAligned = Math.abs(dy) < tolerance;
        boolean verticallyAligned = Math.abs(dx) < tolerance;

        return horizontallyAligned || verticallyAligned;
    }

    /**
     * Start a dash towards the player.
     */
    private void startDash() {
        if (getPlayer() == null)
            return;

        Vector2 playerPos = getPlayer().getPosition();
        Vector2 myPos = getPosition();

        // Calculate dash direction (normalized)
        dashDirection.set(playerPos.x - myPos.x, playerPos.y - myPos.y);
        dashDirection.nor();

        // Update animator direction based on dash
        if (Math.abs(dashDirection.x) > Math.abs(dashDirection.y)) {
            if (dashDirection.x > 0) {
                getAnimator().setDirection(CharacterAnimator.Direction.RIGHT);
            } else {
                getAnimator().setDirection(CharacterAnimator.Direction.LEFT);
            }
        } else {
            if (dashDirection.y > 0) {
                getAnimator().setDirection(CharacterAnimator.Direction.UP);
            } else {
                getAnimator().setDirection(CharacterAnimator.Direction.DOWN);
            }
        }

        isDashing = true;
        dashTimer = DASH_DURATION;
        dashCooldown = DASH_COOLDOWN_TIME;
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Center the 48x48 sprite on the 20x20 hitbox
        // Offset = (20 - 48) / 2 = -14
        float drawX = (float) Math.floor(getPosition().x - 14f);
        float drawY = (float) Math.floor(getPosition().y - 14f);

        Color oldColor = new Color(batch.getColor());
        de.tum.cit.fop.maze.components.EnemyAIComponent.AIState state = getAIComponent().getState();

        // Tint blue when hit
        if (isHitActive()) {
            batch.setColor(0f, 0f, 1f, getDisappearAlpha());
        } else if (isDashing) {
            // Yellow when Dashing (Thrusting)
            batch.setColor(1f, 1f, 0f, getDisappearAlpha());
        } else if (state == de.tum.cit.fop.maze.components.EnemyAIComponent.AIState.CHASE || 
                   state == de.tum.cit.fop.maze.components.EnemyAIComponent.AIState.ATTACK) {
            // Red when saw player (Chasing)
            batch.setColor(1f, 0.2f, 0.2f, getDisappearAlpha());
        } else {
            batch.setColor(1f, 1f, 1f, getDisappearAlpha());
        }

        batch.draw(getAnimator().getCurrentFrame(), drawX, drawY, 48, 48);
        batch.setColor(oldColor);
    }

    public boolean isDashing() {
        return isDashing;
    }

    public float getDashCooldown() {
        return dashCooldown;
    }
}
