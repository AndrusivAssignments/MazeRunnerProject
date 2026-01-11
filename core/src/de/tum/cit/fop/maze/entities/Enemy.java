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
    private GameObject player;

    // Combat
    private int hp = 3; // 3 hits to kill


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

    public void takeHit() {
        hp--;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    @Override
    public void update(float delta) {
        // Decide direction towards player (avoid walls)
        float moveDist = speed * delta + 1f;
        if (player != null) {
            pickBestChaseDirection(moveDist);
        }

        // Move (axis separated avoids getting stuck)
        float moveAmount = speed * delta;

        // X
        if (direction.x != 0) {
            float oldX = position.x;
            position.x += direction.x * moveAmount;
            bounds.setPosition(position.x, position.y);

            if (isCollidingWithWalls()) {
                position.x = oldX;
                bounds.setPosition(position.x, position.y);
                if (player != null) pickBestChaseDirection(moveDist);
            }
        }

        // Y
        if (direction.y != 0) {
            float oldY = position.y;
            position.y += direction.y * moveAmount;
            bounds.setPosition(position.x, position.y);

            if (isCollidingWithWalls()) {
                position.y = oldY;
                bounds.setPosition(position.x, position.y);
                if (player != null) pickBestChaseDirection(moveDist);
            }
        }

        animator.update(delta, true);
    }

    private boolean isCollidingWithWalls() {
        if (walls == null) return false;
        for (GameObject wall : walls) {
            if (bounds.overlaps(wall.getBounds())) return true;
        }
        return false;
    }


    private boolean wouldCollide(Vector2 dir, float moveDist) {
        if (walls == null) return false;

        Rectangle next = new Rectangle(bounds);
        next.setPosition(position.x + dir.x * moveDist, position.y + dir.y * moveDist);

        for (GameObject wall : walls) {
            if (next.overlaps(wall.getBounds())) return true;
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
        float drawX = (float) Math.floor(position.x);
        float drawY = (float) Math.floor(position.y);
        batch.draw(animator.getCurrentFrame(), position.x, position.y, 16, 16);
    }
}
