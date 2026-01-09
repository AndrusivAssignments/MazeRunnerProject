package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import java.util.Random;

public class Enemy extends GameObject {
    private static Texture enemyTexture;

    private float speed = 50f;
    private Vector2 direction; // Stores the current X,Y movement direction
    private float changeDirectionTimer = 0f;

    // stores a list of walls for collision detection
    private List<GameObject> walls;

    public Enemy(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 14, 14); // Slightly smaller than 16x16 to avoid getting stuck

        // Default direction: Moving Right
        this.direction = new Vector2(1, 0);

        if (enemyTexture == null) {
            enemyTexture = new Texture(Gdx.files.internal("textures/mobs.png"));
        }
        this.texture = enemyTexture;
    }

    // Call this from GameScreen (just like for Player)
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

        // 3. Optional: Randomly change direction occasionally so they don't get stuck in loops
        changeDirectionTimer += delta;
        if (changeDirectionTimer > 2.0f) {
            pickNewDirection();
            changeDirectionTimer = 0;
        }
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
        // Simple Logic: Pick one of 4 directions (Up, Down, Left, Right)
        Random random = new Random();
        int i = random.nextInt(4);
        switch (i) {
            case 0: direction.set(1, 0); break;  // Right
            case 1: direction.set(-1, 0); break; // Left
            case 2: direction.set(0, 1); break;  // Up
            case 3: direction.set(0, -1); break; // Down
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y, 16, 16);
    }
}
