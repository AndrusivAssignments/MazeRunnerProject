package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class CharacterAnimator {

    public enum Direction { DOWN, RIGHT, UP, LEFT }

    // Walk animations
    private Animation<TextureRegion> downAnim, rightAnim, upAnim, leftAnim;
    private Animation<TextureRegion> currentWalkAnim;

    // Attack animations
    private Animation<TextureRegion> downAttackAnim, rightAttackAnim, upAttackAnim, leftAttackAnim;
    private Animation<TextureRegion> currentAttackAnim;

    private float walkStateTime = 0f;
    private float attackStateTime = 0f;
    private final float frameDuration;
    private boolean attacking = false;

    /**
     * SIMPLE CONSTRUCTOR (Player)
     * Correctly maps the sprite sheet rows to actions.
     */
    public CharacterAnimator(Texture texture, int startRow, int frameWidth, int frameHeight, float frameDuration) {
        this.frameDuration = frameDuration;

        TextureRegion[][] tmp = TextureRegion.split(texture, frameWidth, frameHeight);

        // ---- WALK ANIMATIONS (Rows 0-3) ----
        // Visually checked from 'character.png':
        // Row 0 = Down
        // Row 1 = Up
        // Row 2 = Right
        // Row 3 = Left
        downAnim  = createAnim(tmp[startRow + 0], 0, 4, Animation.PlayMode.LOOP);
        upAnim    = createAnim(tmp[startRow + 1], 0, 4, Animation.PlayMode.LOOP);
        rightAnim = createAnim(tmp[startRow + 2], 0, 4, Animation.PlayMode.LOOP);
        leftAnim  = createAnim(tmp[startRow + 3], 0, 4, Animation.PlayMode.LOOP);

        // ---- ATTACK ANIMATIONS (Rows 7-10) ----
        // Visually checked from 'character.png':
        // Row 7  = Attack Down
        // Row 8  = Attack Up
        // Row 9  = Attack Right
        // Row 10 = Attack Left
        downAttackAnim  = createAnim(tmp[startRow + 4], 0, 4, Animation.PlayMode.NORMAL);
        upAttackAnim    = createAnim(tmp[startRow + 5], 0, 4, Animation.PlayMode.NORMAL);
        rightAttackAnim = createAnim(tmp[startRow + 6], 0, 4, Animation.PlayMode.NORMAL);
        leftAttackAnim  = createAnim(tmp[startRow + 7], 0, 4, Animation.PlayMode.NORMAL);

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

        downAnim  = createAnim(tmp[downRow],  startCol, frameCount, Animation.PlayMode.LOOP);
        rightAnim = createAnim(tmp[rightRow], startCol, frameCount, Animation.PlayMode.LOOP);
        upAnim    = createAnim(tmp[upRow],    startCol, frameCount, Animation.PlayMode.LOOP);
        leftAnim  = createAnim(tmp[leftRow],  startCol, frameCount, Animation.PlayMode.LOOP);

        currentWalkAnim = downAnim;

        // Mobs do not have attack anims here (null-safe)
        downAttackAnim = rightAttackAnim = upAttackAnim = leftAttackAnim = null;
        currentAttackAnim = null;
    }

    private Animation<TextureRegion> createAnim(TextureRegion[] row, int startCol, int length, Animation.PlayMode mode) {
        TextureRegion[] frames = new TextureRegion[length];
        System.arraycopy(row, startCol, frames, 0, length);
        Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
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
        // If we are currently attacking, we should generally NOT change the animation
        // direction mid-swing, or the sprite will glitch.
        if (attacking) return;

        switch (dir) {
            case DOWN:
                currentWalkAnim = downAnim;
                if (downAttackAnim != null) currentAttackAnim = downAttackAnim;
                break;
            case RIGHT:
                currentWalkAnim = rightAnim;
                if (rightAttackAnim != null) currentAttackAnim = rightAttackAnim;
                break;
            case UP:
                currentWalkAnim = upAnim;
                if (upAttackAnim != null) currentAttackAnim = upAttackAnim;
                break;
            case LEFT:
                currentWalkAnim = leftAnim;
                if (leftAttackAnim != null) currentAttackAnim = leftAttackAnim;
                break;
        }
    }

    public void playAttack(Direction dir) {
        if (downAttackAnim == null) return;

        // Force direction update so we attack in the requested direction
        // We temporarily bypass the "if(attacking)" check inside setDirection logic here
        // by manually setting the current anims if needed, or just relying on 'setDirection'
        // being called BEFORE playAttack in the Player class.

        // Better safety: Update currentAttackAnim immediately based on 'dir'
        switch (dir) {
            case DOWN:  currentAttackAnim = downAttackAnim; break;
            case RIGHT: currentAttackAnim = rightAttackAnim; break;
            case UP:    currentAttackAnim = upAttackAnim; break;
            case LEFT:  currentAttackAnim = leftAttackAnim; break;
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