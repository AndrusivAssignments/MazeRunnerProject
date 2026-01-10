package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class CharacterAnimator {

    public enum Direction { DOWN, RIGHT, UP, LEFT }

    private Animation<TextureRegion> downAnim, rightAnim, upAnim, leftAnim;
    private Animation<TextureRegion> currentAnim;
    private float stateTime = 0f;
    private float frameDuration;

    /**
     * SIMPLE CONSTRUCTOR (For Player)
     * Assumes: Column 0, 4 frames wide, standard row order (D, R, U, L)
     */
    public CharacterAnimator(Texture texture, int startRow, int frameWidth, int frameHeight, float frameDuration) {
        this(texture, startRow, startRow+1, startRow+2, startRow+3, 0, 4, frameWidth, frameHeight, frameDuration);
    }

    /**
     * ADVANCED CONSTRUCTOR (For Mobs/Ghosts)
     * Allows custom row mapping, column offsets, and frame counts.
     */
    public CharacterAnimator(Texture texture, int downRow, int rightRow, int upRow, int leftRow,
                             int startCol, int frameCount,
                             int frameWidth, int frameHeight, float frameDuration) {
        this.frameDuration = frameDuration;

        TextureRegion[][] tmp = TextureRegion.split(texture, frameWidth, frameHeight);

        // Create animations for each direction using specific rows and columns
        downAnim  = createAnim(tmp[downRow], startCol, frameCount);
        rightAnim = createAnim(tmp[rightRow], startCol, frameCount);
        upAnim    = createAnim(tmp[upRow], startCol, frameCount);
        leftAnim  = createAnim(tmp[leftRow], startCol, frameCount);

        currentAnim = downAnim;
    }

    private Animation<TextureRegion> createAnim(TextureRegion[] row, int startCol, int length) {
        TextureRegion[] frames = new TextureRegion[length];
        // Copy specific columns from the row
        System.arraycopy(row, startCol, frames, 0, length);
        return new Animation<>(frameDuration, frames);
    }

    public void update(float delta, boolean isMoving) {
        if (isMoving) {
            stateTime += delta;
        } else {
            stateTime = 0;
        }
    }

    public void setDirection(Direction dir) {
        switch (dir) {
            case DOWN:  currentAnim = downAnim; break;
            case RIGHT: currentAnim = rightAnim; break;
            case UP:    currentAnim = upAnim; break;
            case LEFT:  currentAnim = leftAnim; break;
        }
    }

    public TextureRegion getCurrentFrame() {
        return currentAnim.getKeyFrame(stateTime, true);
    }
}
