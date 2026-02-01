package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public final class GhostDeathEffect {
    private static Texture tex;
    private static Animation<TextureRegion> anim;
    private static final int FRAMES = 4;
    private static final int FRAME_W = 11;
    private static final int FRAME_H = 23;
    private static final float FRAME_DURATION = 0.08f;

    private GhostDeathEffect() {}

    private static void ensureLoaded() {
        if (tex != null)
            return;
        tex = new Texture("textures/mobs/Ghost_animation.png");
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[] frames = new TextureRegion[FRAMES];
        for (int i = 0; i < FRAMES; i++) {
            frames[i] = new TextureRegion(tex, i * FRAME_W, 0, FRAME_W, FRAME_H);
        }
        anim = new Animation<>(FRAME_DURATION, frames);
        anim.setPlayMode(Animation.PlayMode.NORMAL);
    }

    public static float getTotalDuration() {
        return FRAMES * FRAME_DURATION;
    }

    public static void draw(SpriteBatch batch, float x, float y, float timeLeft) {
        ensureLoaded();
        float elapsed = getTotalDuration() - timeLeft;
        TextureRegion frame = anim.getKeyFrame(elapsed, false);
        if (frame != null) {
            batch.draw(frame, x + 2f, y, 12, 16);
        }
    }
}
