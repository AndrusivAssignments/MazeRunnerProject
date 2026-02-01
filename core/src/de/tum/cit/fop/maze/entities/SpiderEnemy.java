package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class SpiderEnemy extends Enemy {
    private static Texture downTex;
    private static Texture leftTex;
    private static Texture rightTex;
    private static Animation<TextureRegion> downAnim;
    private static Animation<TextureRegion> leftAnim;
    private static Animation<TextureRegion> rightAnim;

    private float stateTime = 0f;
    private final Dir dir;
    private final float spawnX;
    private final float spawnY;
    private final Rectangle triggerRect;
    private boolean active = false;
    private boolean falling = false;
    private float fallTimer = 0f;
    private static final float FALL_DURATION = 0.4f;
    private static final float FALL_HEIGHT = 24f;
    private boolean triggerReady = true;
    private boolean landed = false;
    private boolean disappearOnLand = false;

    public enum Dir { DOWN, LEFT, RIGHT }

    public SpiderEnemy(float x, float y, Dir dir) {
        super(x, y);
        this.dir = dir;
        this.spawnX = x;
        this.spawnY = y;
        this.triggerRect = new Rectangle(x, y, 16f, 16f);
        setSpeed(0f);
        ensureLoaded();
        // Start hidden above the spawn point
        getPosition().y = y + FALL_HEIGHT;
        getBounds().set(x, y + FALL_HEIGHT, 0f, 0f);
    }

    private static void ensureLoaded() {
        if (downTex != null)
            return;
        downTex = new Texture("textures/mobs/Spider_down.png");
        leftTex = new Texture("textures/mobs/Spider_left.png");
        rightTex = new Texture("textures/mobs/Spider_right.png");
        downTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        leftTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rightTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        downAnim = buildAnimDown(downTex);
        leftAnim = buildAnimSide(leftTex);
        rightAnim = buildAnimSide(rightTex);
    }

    private static Animation<TextureRegion> buildAnimSide(Texture tex) {
        int frameH = tex.getHeight();
        int gap = 1;
        int frameW = (tex.getWidth() - gap) / 2;
        TextureRegion[] frames = new TextureRegion[2];
        frames[0] = new TextureRegion(tex, 0, 0, frameW, frameH);
        frames[1] = new TextureRegion(tex, frameW + gap, 0, frameW, frameH);
        Animation<TextureRegion> anim = new Animation<>(0.18f, frames);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    private static Animation<TextureRegion> buildAnimDown(Texture tex) {
        int frameW = tex.getWidth();
        int gap = 1;
        int frameH = (tex.getHeight() - gap) / 2;
        TextureRegion[] frames = new TextureRegion[2];
        frames[0] = new TextureRegion(tex, 0, 0, frameW, frameH);
        frames[1] = new TextureRegion(tex, 0, frameH + gap, frameW, frameH);
        Animation<TextureRegion> anim = new Animation<>(0.18f, frames);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    @Override
    public void update(float delta) {
        boolean inTrigger = getPlayer() != null && getPlayer().getBounds() != null &&
                getPlayer().getBounds().overlaps(triggerRect);
        if (!inTrigger) {
            triggerReady = true;
        }

        if (!active) {
            if (triggerReady && inTrigger) {
                active = true;
                falling = true;
                fallTimer = 0f;
                triggerReady = false;
                landed = false;
                getPosition().x = spawnX;
                getPosition().y = spawnY + FALL_HEIGHT;
                getBounds().set(getPosition().x, getPosition().y, 0f, 0f);
            }
            return;
        }

        if (falling) {
            fallTimer += delta;
            float t = Math.min(1f, fallTimer / FALL_DURATION);
            getPosition().y = spawnY + (1f - t) * FALL_HEIGHT;
            getBounds().setPosition(getPosition().x, getPosition().y);
            stateTime += delta;
            if (t >= 1f) {
                falling = false;
                landed = true;
                getPosition().y = spawnY;
                getBounds().set(getPosition().x, getPosition().y, 16f, 16f);
                disappearOnLand = true;
            }
            return;
        }

        // Attack: if player triggered the spot, disappear immediately after landing
        if (landed && disappearOnLand) {
            active = false;
            falling = false;
            stateTime = 0f;
            triggerReady = false;
            landed = false;
            disappearOnLand = false;
            getBounds().set(getPosition().x, getPosition().y, 0f, 0f);
            return;
        }

        super.update(delta);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (!active && !falling) {
            return;
        }
        float drawX = (float) Math.floor(getPosition().x);
        float drawY = (float) Math.floor(getPosition().y);

        Color oldColor = new Color(batch.getColor());
        if (isHitActive()) {
            batch.setColor(0f, 0f, 1f, getDisappearAlpha());
        } else {
            batch.setColor(1f, 1f, 1f, getDisappearAlpha());
        }

        Animation<TextureRegion> anim;
        if (falling) {
            anim = downAnim;
        } else {
            anim = switch (dir) {
                case LEFT -> leftAnim;
                case RIGHT -> rightAnim;
                case DOWN -> downAnim;
            };
        }
        TextureRegion frame = anim.getKeyFrame(stateTime, false);
        batch.draw(frame, drawX, drawY, 16, 16);
        batch.setColor(oldColor);
    }
}
