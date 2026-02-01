package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.components.CharacterAnimator;
import de.tum.cit.fop.maze.components.EnemyAIComponent;
import de.tum.cit.fop.maze.components.EnemyMovementComponent;

import java.util.List;

public class Enemy extends GameObject {
    private CharacterAnimator animator;
    private static Texture mobsTexture;
    private static Texture customTexture;
    private static String customTexturePath;
    private static int customDownRow;
    private static int customRightRow;
    private static int customUpRow;
    private static int customLeftRow;
    private static int customStartCol;
    private static int customFrameCount;
    private static int customFrameW;
    private static int customFrameH;
    private static float customFrameDuration;
    private List<Enemy> enemies; // all enemies in the level (including this one)

    private float speed = 50f;
    private Vector2 direction; // Stores the current X,Y movement direction

    private List<GameObject> walls;
    private GameObject player;

    private int hp = 3; // 3 hits to kill

    private float turnCooldown = 0f;
    private static final float TURN_COOLDOWN_TIME = 0.15f; // prevents flip-flop

    private float knockbackTimer = 0f;
    private final Vector2 knockbackVel = new Vector2();
    private static final float KNOCKBACK_DURATION = 0.10f;
    private static final float KNOCKBACK_SPEED = 120f; // pixels/sec

    private boolean isHit = false;
    private float hitTimer = 0f;
    private static final float HIT_DURATION = 0.25f;
    private boolean deadHandled = false;

    private final EnemyAIComponent aiComponent;
    private final EnemyMovementComponent movementComponent;
    private float stuckTimer = 0f;
    private float lastX;
    private float lastY;

    private List<Rectangle> disappearZones;
    private float disappearAlpha = 1f;
    private static final float DISAPPEAR_FADE_SPEED = 0f;

    public Enemy(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 14, 14);
        this.direction = new Vector2(1, 0);
        this.lastX = x;
        this.lastY = y;

        if (customTexturePath == null) {
            setCustomSpriteSheet("textures/img.png", 0, 2, 3, 1, 0, 3, 32, 32, 0.15f);
        }

        if (customTexturePath != null) {
            if (customTexture == null) {
                customTexture = new Texture(customTexturePath);
                customTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
            this.animator = new CharacterAnimator(
                    customTexture,
                    customDownRow, customRightRow, customUpRow, customLeftRow,
                    customStartCol, customFrameCount,
                    customFrameW, customFrameH,
                    customFrameDuration
            );
        } else {
            if (mobsTexture == null) {
                mobsTexture = new Texture("textures/mobs.png");
                mobsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
            this.animator = new CharacterAnimator(
                    mobsTexture,
                    4, 6, 7, 5,
                    6, 3,
                    16, 16,
                    0.15f
            );
        }

        updateAnimatorDirection();

        this.aiComponent = new EnemyAIComponent(this);
        this.movementComponent = new EnemyMovementComponent(this);
    }

    @Override
    public void update(float delta) {
        updateDisappearFade(delta);
        float dx = position.x - lastX;
        float dy = position.y - lastY;
        if (dx * dx + dy * dy < 0.25f) {
            stuckTimer += delta;
        } else {
            stuckTimer = 0f;
            lastX = position.x;
            lastY = position.y;
        }
        if (stuckTimer > 1.0f) {
            movementComponent.pickNewDirection();
            stuckTimer = 0f;
        }

        if (knockbackTimer > 0f) {
            knockbackTimer -= delta;

            float oldX = position.x;
            float oldY = position.y;

            position.x += knockbackVel.x * delta;
            bounds.setPosition(position.x, position.y);
            if (movementComponent.isCollidingWithWalls() || movementComponent.isCollidingWithEnemies()) {
                position.x = oldX;
                bounds.setPosition(position.x, position.y);
                knockbackVel.x = 0f;
            }

            position.y += knockbackVel.y * delta;
            bounds.setPosition(position.x, position.y);
            if (movementComponent.isCollidingWithWalls() || movementComponent.isCollidingWithEnemies()) {
                position.y = oldY;
                bounds.setPosition(position.x, position.y);
                knockbackVel.y = 0f;
            }
            animator.update(delta, false);
            return;
        }

        if (turnCooldown > 0f) turnCooldown -= delta;
        if (hitTimer > 0f) {
            hitTimer -= delta;
            if (hitTimer <= 0f) {
                isHit = false;
            }
        }

        aiComponent.update(delta);
    }

    public void takeHit() {
        hp--;
        isHit = true;
        hitTimer = HIT_DURATION;
    }

    protected boolean isHitActive() {
        return isHit;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean isDeadHandled() {
        return deadHandled;
    }

    public void markDeadHandled() {
        deadHandled = true;
    }

    public void applyKnockbackFrom(Rectangle sourceBounds) {
        movementComponent.applyKnockbackFrom(sourceBounds);
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        float drawX = (float) Math.floor(position.x);
        float drawY = (float) Math.floor(position.y);

        Color oldColor = new Color(batch.getColor());
        float alphaNow = isInDisappearZone() ? 0f : 1f;
        if (isHit) {
            batch.setColor(0f, 0f, 1f, alphaNow);
        } else {
            batch.setColor(1f, 1f, 1f, alphaNow);
        }

        float drawW = (customTexturePath != null) ? customFrameW * 0.5f : 16f;
        float drawH = (customTexturePath != null) ? customFrameH * 0.5f : 16f;
        batch.draw(animator.getCurrentFrame(), drawX, drawY, drawW, drawH);
        batch.setColor(oldColor);
    }

    // Getters and Setters for components
    public CharacterAnimator getAnimator() { return animator; }
    protected void setAnimator(CharacterAnimator animator) { this.animator = animator; }
    public List<Enemy> getEnemies() { return enemies; }
    public void setEnemies(List<Enemy> enemies) { this.enemies = enemies; }
    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }
    public Vector2 getDirection() { return direction; }
    public List<GameObject> getWalls() { return walls; }
    public void setWalls(List<GameObject> walls) { this.walls = walls; }
    public GameObject getPlayer() { return player; }
    public void setPlayer(GameObject player) { this.player = player; }
    public int getHp() { return hp; }
    public float getTurnCooldown() { return turnCooldown; }
    public void setTurnCooldown(float turnCooldown) { this.turnCooldown = turnCooldown; }
    public float getTurnCooldownTime() { return TURN_COOLDOWN_TIME; }
    public EnemyMovementComponent getMovementComponent() { return movementComponent; }
    public Vector2 getKnockbackVel() { return knockbackVel; }
    public void setKnockbackTimer(float knockbackTimer) { this.knockbackTimer = knockbackTimer; }
    public float getKnockbackDuration() { return KNOCKBACK_DURATION; }
    public float getKnockbackSpeed() { return KNOCKBACK_SPEED; }

    public void updateAnimatorDirection() {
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

    public void setDisappearZones(List<Rectangle> zones) {
        this.disappearZones = zones;
    }

    public EnemyAIComponent getAIComponent() {
        return aiComponent;
    }

    protected float getDisappearAlpha() {
        return disappearAlpha;
    }

    private void updateDisappearFade(float delta) {
        float target = 1f;
        if (disappearZones != null) {
            Rectangle eb = getBounds();
            for (Rectangle r : disappearZones) {
                if (r != null && eb != null && eb.overlaps(r)) {
                    target = 0f;
                    break;
                }
            }
        }
        if (DISAPPEAR_FADE_SPEED <= 0f) {
            disappearAlpha = target;
            return;
        }
        float diff = target - disappearAlpha;
        float step = DISAPPEAR_FADE_SPEED * delta;
        if (Math.abs(diff) <= step) {
            disappearAlpha = target;
        } else {
            disappearAlpha += Math.signum(diff) * step;
        }
    }

    private boolean isInDisappearZone() {
        if (disappearZones == null)
            return false;
        Rectangle eb = getBounds();
        if (eb == null)
            return false;
        for (Rectangle r : disappearZones) {
            if (r != null && eb.overlaps(r)) {
                return true;
            }
        }
        return false;
    }

    public static void setCustomSpriteSheet(String path,
            int downRow, int rightRow, int upRow, int leftRow,
            int startCol, int frameCount,
            int frameW, int frameH, float frameDuration) {
        customTexturePath = path;
        customDownRow = downRow;
        customRightRow = rightRow;
        customUpRow = upRow;
        customLeftRow = leftRow;
        customStartCol = startCol;
        customFrameCount = frameCount;
        customFrameW = frameW;
        customFrameH = frameH;
        customFrameDuration = frameDuration;
        customTexture = null;
    }

    public static void clearCustomSpriteSheet() {
        customTexturePath = null;
        customTexture = null;
    }
}
