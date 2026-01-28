package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class CharacterAnimator {

    public enum Direction {
        DOWN, RIGHT, UP, LEFT
    }

    // Walk animations
    private Animation<TextureRegion> downAnim, rightAnim, upAnim, leftAnim;
    private Animation<TextureRegion> currentWalkAnim;

    // Attack animations (manual cut, 32x32)
    private Animation<TextureRegion> downAttackAnim, rightAttackAnim, upAttackAnim, leftAttackAnim;
    private Animation<TextureRegion> currentAttackAnim;

    private float walkStateTime = 0f;
    private float attackStateTime = 0f;
    private final float frameDuration;
    private boolean attacking = false;

    /**
     * SIMPLE CONSTRUCTOR (Player)
     * Walk = split grid (e.g., 16x32).
     * Attack = manual pixel-cut (32x32) exactly like the "correct" ResourcePack.
     */
    public CharacterAnimator(Texture texture, int startRow, int frameWidth, int frameHeight, float frameDuration) {
        this.frameDuration = frameDuration;

        // ---- WALK ANIMATIONS via split() ----
        TextureRegion[][] tmp = TextureRegion.split(texture, frameWidth, frameHeight);

        // Your walk mapping:
        // Row 0 = Down
        // Row 1 = Up
        // Row 2 = Right
        // Row 3 = Left
        // WALK (matches ResourcePack):
        // Row 0 = Down
        // Row 1 = Right
        // Row 2 = Up
        // Row 3 = Left
        downAnim = createAnim(tmp[startRow + 0], 0, 4, Animation.PlayMode.LOOP);
        rightAnim = createAnim(tmp[startRow + 1], 0, 4, Animation.PlayMode.LOOP);
        upAnim = createAnim(tmp[startRow + 2], 0, 4, Animation.PlayMode.LOOP);
        leftAnim = createAnim(tmp[startRow + 3], 0, 4, Animation.PlayMode.LOOP);

        // ---- ATTACK ANIMATIONS via manual cut() ----
        // This matches the working code you pasted:
        // start position: (0, 128 + row*32)
        // frame size: 32x32
        // step: +32px in X
        // frameCount: 4
        //
        // Direction rows for attack (from their getRowNumber_atk):
        // DOWN -> 0
        // UP -> 1
        // RIGHT-> 2
        // LEFT -> 3
        int attackBaseY = 128;
        int atkW = 32, atkH = 32;
        int frameCount = 4;

        downAttackAnim = createManualAnim(texture, 0, attackBaseY + 0 * atkH, atkW, atkH, frameCount, 32,
                Animation.PlayMode.NORMAL);
        upAttackAnim = createManualAnim(texture, 0, attackBaseY + 1 * atkH, atkW, atkH, frameCount, 32,
                Animation.PlayMode.NORMAL);
        rightAttackAnim = createManualAnim(texture, 0, attackBaseY + 2 * atkH, atkW, atkH, frameCount, 32,
                Animation.PlayMode.NORMAL);
        leftAttackAnim = createManualAnim(texture, 0, attackBaseY + 3 * atkH, atkW, atkH, frameCount, 32,
                Animation.PlayMode.NORMAL);

        // Default direction
        currentWalkAnim = downAnim;
        currentAttackAnim = downAttackAnim;
    }

    /**
     * ADVANCED CONSTRUCTOR (Mobs/Ghosts) — no attack animations
     */
    public CharacterAnimator(Texture texture, int downRow, int rightRow, int upRow, int leftRow,
            int startCol, int frameCount,
            int frameWidth, int frameHeight, float frameDuration) {
        this.frameDuration = frameDuration;

        TextureRegion[][] tmp = TextureRegion.split(texture, frameWidth, frameHeight);

        downAnim = createAnim(tmp[downRow], startCol, frameCount, Animation.PlayMode.LOOP);
        rightAnim = createAnim(tmp[rightRow], startCol, frameCount, Animation.PlayMode.LOOP);
        upAnim = createAnim(tmp[upRow], startCol, frameCount, Animation.PlayMode.LOOP);
        leftAnim = createAnim(tmp[leftRow], startCol, frameCount, Animation.PlayMode.LOOP);

        currentWalkAnim = downAnim;

        downAttackAnim = rightAttackAnim = upAttackAnim = leftAttackAnim = null;
        currentAttackAnim = null;
    }

    private Animation<TextureRegion> createAnim(TextureRegion[] row, int startCol, int length,
            Animation.PlayMode mode) {
        TextureRegion[] frames = new TextureRegion[length];
        System.arraycopy(row, startCol, frames, 0, length);
        Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
        anim.setPlayMode(mode);
        return anim;
    }

    /**
     * Manual frame cutting: creates frames from (startX + i*stepX, startY) with
     * size (w,h).
     * Exactly how the working ResourcePack cuts the attack sprites.
     */
    private Animation<TextureRegion> createManualAnim(
            Texture texture,
            int startX, int startY,
            int w, int h,
            int frames,
            int stepX,
            Animation.PlayMode mode) {

        TextureRegion[] arr = new TextureRegion[frames];
        for (int i = 0; i < frames; i++) {
            arr[i] = new TextureRegion(texture, startX + i * stepX, startY, w, h);
        }
        Animation<TextureRegion> anim = new Animation<>(frameDuration, arr);
        anim.setPlayMode(mode);
        return anim;
    }

    public void update(float delta, boolean isMoving) {
        if (attacking && currentAttackAnim != null) {
            attackStateTime += delta;

            if (currentAttackAnim.isAnimationFinished(attackStateTime)) {
                attacking = false;
                attackStateTime = 0f;
            }
            return;
        }

        if (isMoving) {
            walkStateTime += delta;
        } else {
            walkStateTime = 0f;
        }
    }

    public void setDirection(Direction dir) {
        // Don't change direction mid-swing
        if (attacking)
            return;

        switch (dir) {
            case DOWN:
                currentWalkAnim = downAnim;
                currentAttackAnim = downAttackAnim;
                break;
            case RIGHT:
                currentWalkAnim = rightAnim;
                currentAttackAnim = rightAttackAnim;
                break;
            case UP:
                currentWalkAnim = upAnim;
                currentAttackAnim = upAttackAnim;
                break;
            case LEFT:
                currentWalkAnim = leftAnim;
                currentAttackAnim = leftAttackAnim;
                break;
        }
    }

    public void playAttack(Direction dir) {
        if (downAttackAnim == null)
            return;

        // Force correct attack animation row immediately
        switch (dir) {
            case DOWN:
                currentAttackAnim = downAttackAnim;
                break;
            case RIGHT:
                currentAttackAnim = rightAttackAnim;
                break;
            case UP:
                currentAttackAnim = upAttackAnim;
                break;
            case LEFT:
                currentAttackAnim = leftAttackAnim;
                break;
        }

        attacking = true;
        attackStateTime = 0f;
    }

    public boolean isAttacking() {
        return attacking;
    }

    public TextureRegion getCurrentFrame() {
        if (attacking && currentAttackAnim != null) {
            return currentAttackAnim.getKeyFrame(attackStateTime, false);
        }
        return currentWalkAnim.getKeyFrame(walkStateTime, true);
    }
}
