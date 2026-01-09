package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

public class Player extends GameObject {
    private static Texture playerTexture;

    // Animation fields
    private Animation<TextureRegion> downAnim, upAnim, leftAnim, rightAnim;
    private Animation<TextureRegion> currentAnim;
    private float stateTime = 0f;

    // Movement settings
    private float speed = 100f;
    private float sprintMultiplier = 2.0f;

    // Game State
    private int lives = 5;
    private boolean hasKey = false;
    private List<GameObject> walls;

    public Player(float x, float y) {
        this.position = new Vector2(x, y);
        // Collision box slightly smaller (12x12) for smooth movement
        this.bounds = new Rectangle(x + 2, y + 2, 12, 12);

        // 1. Load Texture
        if (playerTexture == null) {
            playerTexture = new Texture(Gdx.files.internal("textures/character.png"));
        }

        // 2. Split Texture (16 wide, 32 tall)
        int frameWidth = 16;
        int frameHeight = 32;
        TextureRegion[][] tmp = TextureRegion.split(playerTexture, frameWidth, frameHeight);

        // 3. Initialize Animations (0.1f = frame duration)
        // Array indices based on your character.png (0=Down, 1=Right, 2=Up, 3=Left)
        downAnim  = new Animation<>(0.5f, tmp[0]);
        rightAnim = new Animation<>(0.5f, tmp[1]);
        upAnim    = new Animation<>(0.5f, tmp[2]);
        leftAnim  = new Animation<>(0.5f, tmp[3]);

        // Set default animation
        currentAnim = downAnim;
    }

    public void setWalls(List<GameObject> walls) {
        this.walls = walls;
    }

    @Override
    public void update(float delta) {
        stateTime += delta; // Update animation timer
        float currentSpeed = speed;

        // Sprint check
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed *= sprintMultiplier;
        }

        float moveAmount = currentSpeed * delta;
        float dx = 0;
        float dy = 0;

        // Movement & Animation Switching
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= moveAmount;
            currentAnim = leftAnim; // Switch to Left Animation
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += moveAmount;
            currentAnim = rightAnim; // Switch to Right Animation
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += moveAmount;
            currentAnim = upAnim;    // Switch to Up Animation
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= moveAmount;
            currentAnim = downAnim;  // Switch to Down Animation
        }

        // Apply Movement & Collision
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
        bounds.setPosition(position.x + 2, position.y + 2);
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
        // 1. Get the current frame based on time
        TextureRegion currentFrame = currentAnim.getKeyFrame(stateTime, true);

        // 2. Draw it with correct size (16 width, 32 height)
        // We draw it slightly offset (y - 16) so the feet match the collision box,
        // since the character is taller than a single tile.
        batch.draw(currentFrame, position.x, position.y, 16, 32);
    }

    public void takeDamage() { lives--; }
    public void collectKey() { hasKey = true; }
    public boolean hasKey() { return hasKey; }
    public int getLives() { return lives; }
}
