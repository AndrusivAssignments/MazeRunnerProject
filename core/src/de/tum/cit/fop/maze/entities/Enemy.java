package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import java.util.Random;

public class Enemy extends GameObject {
    private CharacterAnimator animator;
    private static Texture mobsTexture;

    private float speed = 50f;
    private Vector2 direction; // Stores the current X,Y movement direction
    private float changeDirectionTimer = 0f;

    // stores a list of walls for collision detection
    private List<GameObject> walls;

    public Enemy(float x, float y) {
        this.position = new Vector2(x, y);
        // Collision box slightly smaller (14x14) to avoid getting stuck
        this.bounds = new Rectangle(x, y, 14, 14);

        // Default direction: Moving Right
        this.direction = new Vector2(1, 0);

        if (mobsTexture == null) {
            mobsTexture = new Texture(Gdx.files.internal("textures/mobs.png"));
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

    @Override
    public void update(float delta) {
        // 1. Move
        float oldX = position.x;
        float oldY = position.y;

        position.x += direction.x * speed * delta;
        position.y += direction.y * speed * delta;

        // Update collision box
        bounds.setPosition(position.x, position.y);

        // 2. Check Collision
        if (isCollidingWithWalls()) {
            // Hit a wall! Revert position
            position.set(oldX, oldY);
            bounds.setPosition(oldX, oldY);

            // "Bounce": Pick a new random direction
            pickNewDirection();
        }

        // 3. Randomly change direction occasionally
        changeDirectionTimer += delta;
        if (changeDirectionTimer > 2.0f) {
            pickNewDirection();
            changeDirectionTimer = 0;
        }

        // 4. Update Animation
        // Ghost is always moving/floating, so isMoving = true
        animator.update(delta, true);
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

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Draw the current frame from the animator
        // 16x16 matches your physics bounds (14x14) closely
        batch.draw(animator.getCurrentFrame(), position.x, position.y, 16, 16);
    }
}
