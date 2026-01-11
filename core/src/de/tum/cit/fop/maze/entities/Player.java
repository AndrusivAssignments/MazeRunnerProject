package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class Player extends GameObject {
    private CharacterAnimator animator;
    private static Texture playerTexture;

    // Movement settings
    private float speed = 100f;
    private float sprintMultiplier = 2.0f;

    // Game State
    private int lives = 5;
    private boolean hasKey = false;
    private List<GameObject> walls;

    // Facing direction used for attacks (even while standing still)
    private CharacterAnimator.Direction facing = CharacterAnimator.Direction.DOWN;

    // --- Damage flash ---
    private boolean isRed = false;
    private float redTimer = 0f;
    private static final float RED_DURATION = 0.25f;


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
    }

    public void setWalls(List<GameObject> walls) {
        this.walls = walls;
    }

    /**
     * Trigger the attack animation in the current facing direction.
     * (Damage to enemies is handled in GameScreen.tryAttack()).
     */
    public void attack() {
        animator.playAttack(facing);
    }

    public CharacterAnimator.Direction getFacing() {
        return facing;
    }

    @Override
    public void update(float delta) {
        if (isRed) {
            redTimer -= delta;
            if (redTimer <= 0f) {
                isRed = false;
                redTimer = 0f;
            }
        }

        float currentSpeed = speed;
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed *= sprintMultiplier;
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
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            dx -= moveAmount;
            animator.setDirection(CharacterAnimator.Direction.LEFT);
            facing = CharacterAnimator.Direction.LEFT;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            dx += moveAmount;
            animator.setDirection(CharacterAnimator.Direction.RIGHT);
            facing = CharacterAnimator.Direction.RIGHT;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            dy += moveAmount;
            animator.setDirection(CharacterAnimator.Direction.UP);
            facing = CharacterAnimator.Direction.UP;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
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

    private void updateBounds() {
        bounds.setPosition(position.x + 3, position.y + 3);
    }

    private boolean isCollidingWithWalls() {
        if (walls == null) return false;
        for (GameObject wall : walls) {
            if (bounds.overlaps(wall.getBounds())) return true;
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

        if (isRed) {
            batch.setColor(1f, 0f, 0f, 1f);
        }

        if (animator.isAttacking()) {
            float attackX = drawX - 8f;
            float attackY = drawY;
            batch.draw(animator.getCurrentFrame(), attackX, attackY, 32, 32);
        } else {
            batch.draw(animator.getCurrentFrame(), drawX, drawY, 16, 32);
        }

        // Restore batch color so nothing else becomes red
        batch.setColor(old);
    }



    public void takeDamage() {
        if (lives > 0) lives--;
        isRed = true;
        redTimer = RED_DURATION;
    }

    public void collectKey() { hasKey = true; }
    public boolean hasKey() { return hasKey; }
    public int getLives() { return lives; }
    public void setLives(int lives) { this.lives = lives; }
    public void setHasKey(boolean hasKey) { this.hasKey = hasKey; }
}
