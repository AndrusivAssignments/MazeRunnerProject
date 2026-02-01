package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

public class GhostEnemy extends Enemy {
    private static Texture upTex;
    private static Texture downTex;
    private static Texture leftTex;
    private static Texture rightTex;
    private static Animation<TextureRegion> upAnim;
    private static Animation<TextureRegion> downAnim;
    private static Animation<TextureRegion> leftAnim;
    private static Animation<TextureRegion> rightAnim;

    private float stateTime = 0f;

    public GhostEnemy(float x, float y) {
        super(x, y);
        ensureLoaded();
    }

    private static void ensureLoaded() {
        if (upTex != null)
            return;
        upTex = new Texture("textures/mobs/Ghost_up.png");
        downTex = new Texture("textures/mobs/Ghost_down.png");
        leftTex = new Texture("textures/mobs/Ghost_left.png");
        rightTex = new Texture("textures/mobs/Ghost_right.png");
        upTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        downTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        leftTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rightTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        upAnim = buildAnimDefault(upTex);
        downAnim = buildAnimDown(downTex);
        leftAnim = buildAnimLeftRight(leftTex);
        rightAnim = buildAnimLeftRight(rightTex);
    }

    private static Animation<TextureRegion> buildAnimDefault(Texture tex) {
        int frameH = tex.getHeight();
        int frameW = tex.getWidth() / 4;
        int step = frameW;
        int startX = 0;
        TextureRegion[] frames = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            int x = startX + i * step;
            frames[i] = new TextureRegion(tex, x, 0, frameW, frameH);
        }
        Animation<TextureRegion> anim = new Animation<>(0.12f, frames);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    private static Animation<TextureRegion> buildAnimLeftRight(Texture tex) {
        int frameH = tex.getHeight();
        int frameW = 14;
        int step = 15;
        int startX = 1;
        TextureRegion[] frames = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            int x = startX + i * step;
            frames[i] = new TextureRegion(tex, x, 0, frameW, frameH);
        }
        Animation<TextureRegion> anim = new Animation<>(0.12f, frames);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    private static Animation<TextureRegion> buildAnimDown(Texture tex) {
        int frameH = tex.getHeight();
        int frameW = 14;
        int step = 15;
        int startX = 1;
        TextureRegion[] frames = new TextureRegion[4];
        for (int i = 0; i < 4; i++) {
            int x = startX + i * step;
            frames[i] = new TextureRegion(tex, x, 0, frameW, frameH);
        }
        Animation<TextureRegion> anim = new Animation<>(0.12f, frames);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        Vector2 dir = getDirection();
        if (dir.len2() > 0.001f) {
            stateTime += delta;
        } else {
            stateTime = 0f;
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        float drawX = (float) Math.floor(getPosition().x);
        float drawY = (float) Math.floor(getPosition().y);

        Color oldColor = new Color(batch.getColor());
        if (isHitActive()) {
            batch.setColor(0f, 0f, 1f, getDisappearAlpha());
        } else {
            batch.setColor(1f, 1f, 1f, getDisappearAlpha());
        }

        Vector2 dir = getDirection();
        Animation<TextureRegion> anim;
        if (Math.abs(dir.x) > Math.abs(dir.y)) {
            anim = dir.x >= 0 ? rightAnim : leftAnim;
        } else {
            anim = dir.y >= 0 ? upAnim : downAnim;
        }
        TextureRegion frame = anim.getKeyFrame(stateTime, true);
        float width = 12f;
        float height = 16f;
        float offsetX = 2f;
        batch.draw(frame, drawX + offsetX, drawY, width, height);
        batch.setColor(oldColor);
    }
}
