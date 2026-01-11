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

    public Player(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x + 3, y + 3, 10, 10);

        if (playerTexture == null) {
            playerTexture = new Texture(Gdx.files.internal("textures/character.png"));
        }

        // Initialize the helper
        // startRow = 0 because the player is at the top of the image
        this.animator = new CharacterAnimator(playerTexture, 0, 16, 32, 0.1f);
    }

    public void setWalls(List<GameObject> walls) {
        this.walls = walls;
    }

    @Override
    public void update(float delta) {
        float currentSpeed = speed;
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed *= sprintMultiplier;
        }

        float moveAmount = currentSpeed * delta;
        float dx = 0;
        float dy = 0;
        boolean isMoving = false;

        // Check Input & Update Animation Direction
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            dx -= moveAmount;
            animator.setDirection(CharacterAnimator.Direction.LEFT);
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            dx += moveAmount;
            animator.setDirection(CharacterAnimator.Direction.RIGHT);
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            dy += moveAmount;
            animator.setDirection(CharacterAnimator.Direction.UP);
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            dy -= moveAmount;
            animator.setDirection(CharacterAnimator.Direction.DOWN);
            isMoving = true;
        }

        // Update Animation State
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
            if (bounds.overlaps(wall.getBounds())) {
                return true;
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
        // Just ask the animator for the current frame!
        batch.draw(animator.getCurrentFrame(), position.x, position.y, 16, 32);
    }

    public void takeDamage() { lives--; }
    public void collectKey() { hasKey = true; }
    public boolean hasKey() { return hasKey; }
    public int getLives() { return lives; }
}
