package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import java.util.Random;

public class Enemy extends GameObject {
    private CharacterAnimator animator;
    private static Texture mobsTexture;
    private List<Enemy> enemies; // all enemies in the level (including this one)


    private float speed = 50f;
    private Vector2 direction; // Stores the current X,Y movement direction
    private float changeDirectionTimer = 0f;

    // stores a list of walls for collision detection
    private List<GameObject> walls;
    private GameObject player;

    // Combat
    private int hp = 3;// 3 hits to kill

    private float stuckTimer = 0f;
    private static final float STUCK_THRESHOLD = 0.15f;

    private final int renderOffsetId = System.identityHashCode(this);
    private static final float STOP_RADIUS = 10f;
    private float turnCooldown = 0f;
    private static final float TURN_COOLDOWN_TIME = 0.15f;// prevents flip-flop

    // --- AI States ---
    private enum AIState { PATROL, CHASE, ATTACK, EVADE }
    private AIState state = AIState.PATROL;

    // --- Ranges (tune these) ---
    private static final float AGGRO_RANGE = 90f;       // start chasing if player within this
    private static final float LOSE_RANGE  = 120f;      // stop chasing if player beyond this
    private static final float ATTACK_RANGE = 18f;      // go to ATTACK if within this

    // --- Attack behaviour ---
    private float attackCooldown = 1.8f;
    private float attackTimer = 0f;

    // --- Patrol behaviour ---
    private float patrolTurnTimer = 0f;
    private static final float PATROL_TURN_INTERVAL = 1.2f;

    // --- Decision frequency (prevents constant flip-flop) ---
    private float thinkTimer = 0f;
    private static final float THINK_INTERVAL = 0.15f;  // how often to re-evaluate direction/state

    // --- Hit reaction (knockback) ---
    private float knockbackTimer = 0f;
    private final Vector2 knockbackVel = new Vector2();
    private static final float KNOCKBACK_DURATION = 0.10f;
    private static final float KNOCKBACK_SPEED = 120f; // pixels/sec

    // --- Damage flash ---
    private boolean isHit = false;
    private float hitTimer = 0f;
    private static final float HIT_DURATION = 0.25f;


    public Enemy(float x, float y) {
        this.position = new Vector2(x, y);
        // Collision box slightly smaller (14x14) to avoid getting stuck
        this.bounds = new Rectangle(x, y, 14, 14);

        // Default direction: Moving Right
        this.direction = new Vector2(1, 0);

        if (mobsTexture == null) {
            mobsTexture = new Texture(Gdx.files.internal("textures/mobs.png"));
            mobsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        }

        // INITIALIZE GHOST ANIMATOR
        // 1. Rows: Down=4, Right=6, Up=7, Left=5 (Based on mobs.png layout)
        // 2. StartCol: 6 (Ghost is the 3rd monster group)
        // 3. FrameCount: 3 (Ghost has 3 frames per row)
        this.animator = new CharacterAnimator(
            mobsTexture,
            4, 6, 7, 5,  // Row Indices for Down, Right, Up, Left
            6, 3,        // Start Column, Frame Count
            16, 16,      // Width, Height
            0.15f        // Duration
        );

        // Sync initial animation state
        updateAnimatorDirection();
    }

    public void setWalls(List<GameObject> walls) {
        this.walls = walls;
    }

    public void setPlayer(GameObject player) {
        this.player = player;
    }

    public void setEnemies(List<Enemy> enemies) {
        this.enemies = enemies;
    }

    public void takeHit() {
        hp--;
        isHit = true;
        hitTimer = HIT_DURATION;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    @Override
    public void update(float delta) {

        // --- Knockback takes priority over AI movement ---
        if (knockbackTimer > 0f) {
            knockbackTimer -= delta;

            float oldX = position.x;
            float oldY = position.y;

            // move in small axis-separated steps
            position.x += knockbackVel.x * delta;
            bounds.setPosition(position.x, position.y);
            if (isCollidingWithWalls() || isCollidingWithEnemies()) {
                position.x = oldX;
                bounds.setPosition(position.x, position.y);
                knockbackVel.x = 0f;
            }

            position.y += knockbackVel.y * delta;
            bounds.setPosition(position.x, position.y);
            if (isCollidingWithWalls() || isCollidingWithEnemies()) {
                position.y = oldY;
                bounds.setPosition(position.x, position.y);
                knockbackVel.y = 0f;
            }

            // Optional: don't walk animation during knockback
            animator.update(delta, false);
            return;
        }

        // timers
        if (turnCooldown > 0f) turnCooldown -= delta;
        if (attackTimer > 0f) attackTimer -= delta;
        if (hitTimer > 0f) {
            hitTimer -= delta;
            if (hitTimer <= 0f) {
                isHit = false;
            }
        }
        thinkTimer -= delta;
        patrolTurnTimer -= delta;

        // If no player exists, just patrol
        if (player == null) {
            doPatrol(delta);
            return;
        }

        // compute distance to player
        Rectangle pb = player.getBounds();
        float px = pb.x + pb.width / 2f;
        float py = pb.y + pb.height / 2f;

        float ex = bounds.x + bounds.width / 2f;
        float ey = bounds.y + bounds.height / 2f;

        float dxp = px - ex;
        float dyp = py - ey;
        float dist2 = dxp * dxp + dyp * dyp;

        float aggro2  = AGGRO_RANGE * AGGRO_RANGE;
        float lose2   = LOSE_RANGE * LOSE_RANGE;
        float attack2 = ATTACK_RANGE * ATTACK_RANGE;

        // --- State transitions (only every THINK_INTERVAL) ---
        if (thinkTimer <= 0f) {
            thinkTimer = THINK_INTERVAL;

            // Optional: low HP -> evade instead of chase
            if (hp <= 1 && dist2 < aggro2) {
                state = AIState.EVADE;
            } else {
                switch (state) {
                    case PATROL -> {
                        if (dist2 <= aggro2) state = AIState.CHASE;
                    }
                    case CHASE -> {
                        if (dist2 <= attack2) state = AIState.ATTACK;
                        else if (dist2 >= lose2) state = AIState.PATROL;
                    }
                    case ATTACK -> {
                        if (dist2 > attack2) state = AIState.CHASE;
                    }
                    case EVADE -> {
                        // if far enough away, go back to patrol
                        if (dist2 >= lose2) state = AIState.PATROL;
                    }
                }
            }
        }

        // --- Run behaviour ---
        switch (state) {
            case PATROL -> doPatrol(delta);
            case CHASE  -> doChase(delta);
            case ATTACK -> doAttack(delta);   // IMPORTANT: no shoving jitter
            case EVADE  -> doEvade(delta);
        }
    }

    private void doPatrol(float delta) {
        // choose a random direction occasionally
        if (patrolTurnTimer <= 0f) {
            patrolTurnTimer = PATROL_TURN_INTERVAL * (0.8f + new Random().nextFloat() * 0.6f);
            pickNewDirection();
        }
        moveWithCollisions(delta);
    }

    private void doChase(float delta) {
        float moveAmount = speed * delta;
        float probeDist = Math.max(4f, moveAmount);

        // only re-pick when allowed (prevents jitter)
        if (turnCooldown <= 0f) {
            pickBestChaseDirection(probeDist);
            turnCooldown = TURN_COOLDOWN_TIME;
        }

        moveWithCollisions(delta);
    }

    private void doAttack(float delta) {
        // Face the player (so animation looks correct)
        facePlayer();

        // Don't move -> prevents collision jitter on top of player
        animator.update(delta, false);

        // Example: deal damage with cooldown (you can hook into Player.takeDamage())
        if (attackTimer <= 0f) {
            attackTimer = attackCooldown;

            if (player instanceof Player p) {
                p.takeDamage(); // simple example; or call a method in GameScreen
            }
        }
    }

    private void doEvade(float delta) {
        float moveAmount = speed * 1.15f * delta;
        float probeDist = Math.max(4f, moveAmount);

        if (turnCooldown <= 0f) {
            pickBestEvadeDirection(probeDist);
            turnCooldown = TURN_COOLDOWN_TIME;
        }

        moveWithCollisions(delta);
    }

    private void facePlayer() {
        if (player == null) return;
        Rectangle pb = player.getBounds();

        float px = pb.x + pb.width / 2f;
        float py = pb.y + pb.height / 2f;

        float ex = bounds.x + bounds.width / 2f;
        float ey = bounds.y + bounds.height / 2f;

        float dx = px - ex;
        float dy = py - ey;

        if (Math.abs(dx) > Math.abs(dy)) {
            direction.set(Math.signum(dx), 0);
        } else {
            direction.set(0, Math.signum(dy));
        }
        updateAnimatorDirection();
    }

    private void moveWithCollisions(float delta) {
        float moveAmount = speed * delta;

        float oldX = position.x;
        float oldY = position.y;

        boolean movedX = false;
        boolean movedY = false;

        // X
        if (direction.x != 0) {
            position.x += direction.x * moveAmount;
            bounds.setPosition(position.x, position.y);
            if (isCollidingWithWalls() || isCollidingWithEnemies()) {
                position.x = oldX;
                bounds.setPosition(position.x, position.y);
            } else movedX = true;
        }

        // Y
        if (direction.y != 0) {
            position.y += direction.y * moveAmount;
            bounds.setPosition(position.x, position.y);
            if (isCollidingWithWalls() || isCollidingWithEnemies()) {
                position.y = oldY;
                bounds.setPosition(position.x, position.y);
            } else movedY = true;
        }

        boolean moved = movedX || movedY;

        // If blocked, pick a different direction (prevents wall jitter)
        if (!moved && turnCooldown <= 0f) {
            pickNewDirection();
            turnCooldown = TURN_COOLDOWN_TIME;
        }

        animator.update(delta, moved);
    }



    private boolean isCollidingWithWalls() {
        if (walls == null) return false;
        for (GameObject wall : walls) {
            if (bounds.overlaps(wall.getBounds())) return true;
        }
        return false;
    }

    private boolean isCollidingWithEnemies() {
        if (enemies == null) return false;
        for (Enemy e : enemies) {
            if (e == this) continue;
            if (bounds.overlaps(e.getBounds())) return true;
        }
        return false;
    }



    private boolean wouldCollide(Vector2 dir, float moveDist) {
        Rectangle next = new Rectangle(bounds);
        next.setPosition(position.x + dir.x * moveDist, position.y + dir.y * moveDist);

        if (walls != null) {
            for (GameObject wall : walls) {
                if (next.overlaps(wall.getBounds())) return true;
            }
        }

        if (enemies != null) {
            for (Enemy e : enemies) {
                if (e == this) continue;
                if (next.overlaps(e.getBounds())) return true;
            }
        }

        return false;
    }



    private void pickBestChaseDirection(float moveDist) {
        if (player == null) return;

        Rectangle pb = player.getBounds();
        float targetX = pb.x + pb.width / 2f;
        float targetY = pb.y + pb.height / 2f;

        Vector2[] candidates = new Vector2[] {
                new Vector2(1, 0),
                new Vector2(-1, 0),
                new Vector2(0, 1),
                new Vector2(0, -1)
        };

        Vector2 best = null;
        float bestScore = Float.MAX_VALUE;

        for (Vector2 cand : candidates) {
            if (wouldCollide(cand, moveDist)) continue;

            float nx = position.x + cand.x * moveDist;
            float ny = position.y + cand.y * moveDist;

            float dx = targetX - nx;
            float dy = targetY - ny;
            float dist2 = dx * dx + dy * dy;

            // discourage reversing to reduce jitter
            float reversePenalty = (cand.dot(direction) < -0.5f) ? 5000f : 0f;

            float score = dist2 + reversePenalty;
            if (score < bestScore) {
                bestScore = score;
                best = cand;
            }
        }

        if (best != null) {
            direction.set(best);
            updateAnimatorDirection();
        }
    }

    private void pickBestEvadeDirection(float moveDist) {
        if (player == null) return;

        Rectangle pb = player.getBounds();
        float targetX = pb.x + pb.width / 2f;
        float targetY = pb.y + pb.height / 2f;

        Vector2[] candidates = new Vector2[] {
                new Vector2(1, 0),
                new Vector2(-1, 0),
                new Vector2(0, 1),
                new Vector2(0, -1)
        };

        Vector2 best = null;
        float bestScore = -Float.MAX_VALUE; // maximize

        for (Vector2 cand : candidates) {
            if (wouldCollide(cand, moveDist)) continue;

            float nx = position.x + cand.x * moveDist;
            float ny = position.y + cand.y * moveDist;

            float dx = targetX - nx;
            float dy = targetY - ny;
            float dist2 = dx * dx + dy * dy;

            // discourage reversing a little (optional)
            float reversePenalty = (cand.dot(direction) < -0.5f) ? 5000f : 0f;

            float score = dist2 - reversePenalty;
            if (score > bestScore) {
                bestScore = score;
                best = cand;
            }
        }

        if (best != null) {
            direction.set(best);
            updateAnimatorDirection();
        } else {
            pickNewDirection();
        }
    }



    private void pickNewDirection() {
        Random random = new Random();
        int i = random.nextInt(4);
        switch (i) {
            case 0: direction.set(1, 0); break;  // Right
            case 1: direction.set(-1, 0); break; // Left
            case 2: direction.set(0, 1); break;  // Up
            case 3: direction.set(0, -1); break; // Down
        }
        // Update the animation to match the new vector
        updateAnimatorDirection();
    }

    /**
     * Helper to translate Vector direction to Animation Enum
     */
    private void updateAnimatorDirection() {
        if (direction.x > 0) {
            animator.setDirection(CharacterAnimator.Direction.RIGHT);
        } else if (direction.x < 0) {
            animator.setDirection(CharacterAnimator.Direction.LEFT);
        } else if (direction.y > 0) {
            animator.setDirection(CharacterAnimator.Direction.UP);
        } else if (direction.y < 0) {
            animator.setDirection(CharacterAnimator.Direction.DOWN);
        }
    }

    public void applyKnockbackFrom(Rectangle sourceBounds) {
        if (sourceBounds == null) return;

        float sx = sourceBounds.x + sourceBounds.width / 2f;
        float sy = sourceBounds.y + sourceBounds.height / 2f;

        float ex = bounds.x + bounds.width / 2f;
        float ey = bounds.y + bounds.height / 2f;

        float dx = ex - sx;
        float dy = ey - sy;

        // Push away from source; pick a fallback if exactly centered
        if (dx == 0 && dy == 0) dx = 1f;

        // Prefer axis push like your movement style
        if (Math.abs(dx) > Math.abs(dy)) {
            knockbackVel.set(Math.signum(dx) * KNOCKBACK_SPEED, 0f);
        } else {
            knockbackVel.set(0f, Math.signum(dy) * KNOCKBACK_SPEED);
        }

        knockbackTimer = KNOCKBACK_DURATION;
    }


    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        float drawX = (float) Math.floor(position.x);
        float drawY = (float) Math.floor(position.y);

        // Small deterministic offset so stacked enemies are visible
        float offX = (renderOffsetId % 3) * 2f;
        float offY = ((renderOffsetId / 3) % 3) * 2f;

        // Correctly save the batch's color by creating a new Color object
        Color oldColor = new Color(batch.getColor());

        if (isHit) {
            batch.setColor(Color.BLUE);
        }

        batch.draw(animator.getCurrentFrame(), drawX + offX, drawY + offY, 16, 16);

        // Restore the old color
        batch.setColor(oldColor);
    }

}
