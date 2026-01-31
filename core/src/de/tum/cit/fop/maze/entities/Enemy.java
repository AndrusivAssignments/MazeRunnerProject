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

    private final EnemyAIComponent aiComponent;
    private final EnemyMovementComponent movementComponent;

    public Enemy(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 14, 14);
        this.direction = new Vector2(1, 0);

        if (mobsTexture == null) {
            mobsTexture = new Texture("textures/mobs.png");
            mobsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }

        this.animator = new CharacterAnimator(
                mobsTexture,
                4, 6, 7, 5,
                6, 3,
                16, 16,
                0.15f);

        updateAnimatorDirection();

        this.aiComponent = new EnemyAIComponent(this);
        this.movementComponent = new EnemyMovementComponent(this);
    }

    @Override
    public void update(float delta) {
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

        if (turnCooldown > 0f)
            turnCooldown -= delta;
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

    public boolean isDead() {
        return hp <= 0;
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
        if (isHit) {
            batch.setColor(Color.BLUE);
        }

        batch.draw(animator.getCurrentFrame(), drawX, drawY, 16, 16);
        batch.setColor(oldColor);
    }

    // Getters and Setters for components
    public CharacterAnimator getAnimator() {
        return animator;
    }

    public void setAnimator(CharacterAnimator animator) {
        this.animator = animator;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public void setEnemies(List<Enemy> enemies) {
        this.enemies = enemies;
    }

    public float getSpeed() {
        return speed;
    }

    public Vector2 getDirection() {
        return direction;
    }

    public List<GameObject> getWalls() {
        return walls;
    }

    public void setWalls(List<GameObject> walls) {
        this.walls = walls;
    }

    public GameObject getPlayer() {
        return player;
    }

    public void setPlayer(GameObject player) {
        this.player = player;
    }

    public int getHp() {
        return hp;
    }

    public float getTurnCooldown() {
        return turnCooldown;
    }

    public void setTurnCooldown(float turnCooldown) {
        this.turnCooldown = turnCooldown;
    }

    public float getTurnCooldownTime() {
        return TURN_COOLDOWN_TIME;
    }

    public EnemyMovementComponent getMovementComponent() {
        return movementComponent;
    }

    public Vector2 getKnockbackVel() {
        return knockbackVel;
    }

    public void setKnockbackTimer(float knockbackTimer) {
        this.knockbackTimer = knockbackTimer;
    }

    public float getKnockbackDuration() {
        return KNOCKBACK_DURATION;
    }

    public float getKnockbackSpeed() {
        return KNOCKBACK_SPEED;
    }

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
}
