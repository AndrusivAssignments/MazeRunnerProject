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
    private final Animation<TextureRegion> downAnim, upAnim, leftAnim, rightAnim;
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
        this.bounds = new Rectangle(x + 2, y + 2, 12, 12);

        if (playerTexture == null) {
            playerTexture = new Texture(Gdx.files.internal("textures/character.png"));
        }

        // 1. Split Texture (16 wide, 32 tall)
        int frameWidth = 16;
        int frameHeight = 32;
        TextureRegion[][] tmp = TextureRegion.split(playerTexture, frameWidth, frameHeight);

        // 2. Select ONLY the walking frames (First 4 columns of the first 4 rows)
        // We cannot just use tmp[0] because that includes the "emotional" sprites on the right.
        TextureRegion[] downFrames  = new TextureRegion[4];
        TextureRegion[] rightFrames = new TextureRegion[4];
        TextureRegion[] upFrames    = new TextureRegion[4];
        TextureRegion[] leftFrames  = new TextureRegion[4];

        for (int i = 0; i < 4; i++) {
            downFrames[i]  = tmp[0][i];
            rightFrames[i] = tmp[1][i];
            upFrames[i]    = tmp[2][i];
            leftFrames[i]  = tmp[3][i];
        }

        // 3. Initialize Animations
        downAnim  = new Animation<>(0.1f, downFrames);
        rightAnim = new Animation<>(0.1f, rightFrames);
        upAnim    = new Animation<>(0.1f, upFrames);
        leftAnim  = new Animation<>(0.1f, leftFrames);

        currentAnim = downAnim;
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
        boolean isMoving = false; // Track if we are moving

        // Check Input
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= moveAmount;
            currentAnim = leftAnim;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += moveAmount;
            currentAnim = rightAnim;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += moveAmount;
            currentAnim = upAnim;
            isMoving = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= moveAmount;
            currentAnim = downAnim;
            isMoving = true;
        }

        // Animation Logic: Only animate if moving
        if (isMoving) {
            stateTime += delta;
        } else {
            // If standing still, reset to frame 0 (idle pose)
            stateTime = 0;
        }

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
        // getKeyFrame(time, looping?)
        // If stateTime is 0 (idle), it grabs the first frame.
        TextureRegion currentFrame = currentAnim.getKeyFrame(stateTime, true);

        batch.draw(currentFrame, position.x, position.y, 16, 32);
    }

    public void takeDamage() { lives--; }
    public void collectKey() { hasKey = true; }
    public boolean hasKey() { return hasKey; }
    public int getLives() { return lives; }
}
