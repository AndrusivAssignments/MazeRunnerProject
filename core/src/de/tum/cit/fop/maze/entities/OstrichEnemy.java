package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.components.CharacterAnimator;

public class OstrichEnemy extends Enemy {
    private static Texture upTex;
    private static Texture downTex;
    private static Texture leftTex;
    private static Texture rightTex;
    private static Animation<TextureRegion> upAnim;
    private static Animation<TextureRegion> downAnim;
    private static Animation<TextureRegion> leftAnim;
    private static Animation<TextureRegion> rightAnim;

    private float stateTime = 0f;

    public OstrichEnemy(float x, float y) {
        super(x, y);
        ensureLoaded();
    }

    private static void ensureLoaded() {
        if (upTex != null)
            return;
        upTex = new Texture("textures/mobs/Ostrich_Up.png");
        downTex = new Texture("textures/mobs/Ostrich_down.png");
        leftTex = new Texture("textures/mobs/Ostrich_left.png");
        rightTex = new Texture("textures/mobs/Ostrich_right.png");
        upTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        downTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        leftTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rightTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        upAnim = buildAnim(upTex);
        downAnim = buildAnim(downTex);
        leftAnim = buildAnim(leftTex);
        rightAnim = buildAnim(rightTex);
    }

    private static Animation<TextureRegion> buildAnim(Texture tex) {
        TextureRegion[][] frames = TextureRegion.split(tex, 32, 32);
        Animation<TextureRegion> anim = new Animation<>(0.12f, frames[0]);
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
        batch.draw(frame, drawX, drawY, 16, 16);
        batch.setColor(oldColor);
    }
}
