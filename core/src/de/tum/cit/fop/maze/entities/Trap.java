package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Trap entity - displays as bad mushroom (8x8 size).
 * Reduces player HP by 10 when picked up.
 */
public class Trap extends GameObject {

    private static final int SIZE = 8; // 8x8 mushroom size
    private final boolean visible;
    private final boolean hasShine;

    private static com.badlogic.gdx.graphics.g2d.Animation<com.badlogic.gdx.graphics.g2d.TextureRegion> shineAnim;
    private static Texture[] shineTextures;
    private float shineTime = 0f;

    private static Texture badMushroomTexture;
    private static TextureRegion mushroomRegion;

    public Trap(float x, float y) {
        this(x, y, true);
    }

    public Trap(float x, float y, boolean visible) {
        this(x, y, SIZE, SIZE, visible, false);
    }

    public Trap(float x, float y, float width, float height, boolean visible) {
        this(x, y, width, height, visible, false);
    }

    public Trap(float x, float y, float width, float height, boolean visible, boolean hasShine) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, width, height);
        this.visible = visible;
        this.hasShine = hasShine;
        ensureLoaded();
        ensureShineLoaded();
    }

    private static void ensureLoaded() {
        if (badMushroomTexture == null) {
            badMushroomTexture = new Texture(Gdx.files.internal("textures/badmushroom.png"));
            badMushroomTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            mushroomRegion = new TextureRegion(badMushroomTexture);
        }
    }

    private static void ensureShineLoaded() {
        if (shineAnim != null)
            return;
        int[] ids = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28 };
        shineTextures = new Texture[ids.length];
        com.badlogic.gdx.graphics.g2d.TextureRegion[] frames = new com.badlogic.gdx.graphics.g2d.TextureRegion[ids.length];
        for (int i = 0; i < ids.length; i++) {
            String path = "textures/animation/rwbj2_" + ids[i] + ".png";
            shineTextures[i] = new Texture(Gdx.files.internal(path));
            frames[i] = new com.badlogic.gdx.graphics.g2d.TextureRegion(shineTextures[i]);
        }
        shineAnim = new com.badlogic.gdx.graphics.g2d.Animation<>(0.06f, frames);
        shineAnim.setPlayMode(com.badlogic.gdx.graphics.g2d.Animation.PlayMode.LOOP);
    }

    @Override
    public void update(float deltaTime) {
        if (hasShine && shineAnim != null) {
            shineTime += deltaTime;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (visible && mushroomRegion != null) {
            batch.draw(mushroomRegion, position.x, position.y, SIZE, SIZE);
        }
        if (hasShine && shineAnim != null) {
            com.badlogic.gdx.graphics.g2d.TextureRegion frame = shineAnim.getKeyFrame(shineTime);
            float s = 16f;
            float cx = bounds.x + (bounds.width - s) / 2f;
            float cy = bounds.y + (bounds.height - s) / 2f;
            batch.draw(frame, cx, cy, s, s);
        }
    }
}
