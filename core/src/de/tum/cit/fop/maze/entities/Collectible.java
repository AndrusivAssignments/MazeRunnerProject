package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Collectible extends GameObject {
    public enum Type {
        APPLE,
        HP,
        SHIELD,
        TEDDY,
        LETTER,
        CODE
    }

    private static Texture appleTexture;
    private static Texture appleIconTexture;
    private static Texture hpTexture;
    private static Texture shieldTexture;
    private static Texture teddyTexture;
    private static Texture letterTexture;
    private static Texture codeTexture;
    private static Animation<TextureRegion> appleAnim;
    private static Animation<TextureRegion> appleShineAnim;
    private static Texture[] appleShineTextures;
    private float stateTime = 0f;

    private final Type type;
    private boolean collected = false;

    public Collectible(float x, float y, Type type) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);
        this.type = type;

        if (appleTexture == null) {
            appleTexture = new Texture(Gdx.files.internal("textures/Apple.png"));
            TextureRegion[][] frames = TextureRegion.split(appleTexture, 16, 16);
            TextureRegion[] row = frames[0];
            appleAnim = new Animation<>(0.08f, row);
            appleAnim.setPlayMode(Animation.PlayMode.LOOP);
        }
        if (appleShineAnim == null) {
            int[] ids = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28 };
            appleShineTextures = new Texture[ids.length];
            TextureRegion[] shineFrames = new TextureRegion[ids.length];
            for (int i = 0; i < ids.length; i++) {
                String path = "textures/animation/rwbj2_" + ids[i] + ".png";
                appleShineTextures[i] = new Texture(Gdx.files.internal(path));
                shineFrames[i] = new TextureRegion(appleShineTextures[i]);
            }
            appleShineAnim = new Animation<>(0.06f, shineFrames);
            appleShineAnim.setPlayMode(Animation.PlayMode.LOOP);
        }
        if (appleIconTexture == null) {
            appleIconTexture = new Texture(Gdx.files.internal("textures/apple_icon.png"));
            appleIconTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        if (hpTexture == null) {
            hpTexture = new Texture(Gdx.files.internal("textures/heart.png"));
        }
        if (shieldTexture == null) {
            shieldTexture = new Texture(Gdx.files.internal("textures/keys/Shield.png"));
        }
        if (teddyTexture == null) {
            teddyTexture = new Texture(Gdx.files.internal("textures/keys/Teddy.png"));
        }
        if (letterTexture == null) {
            letterTexture = new Texture(Gdx.files.internal("textures/keys/Letter.png"));
        }
        if (codeTexture == null) {
            codeTexture = new Texture(Gdx.files.internal("textures/keys/Code.png"));
        }
    }

    public Type getType() {
        return type;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public static Texture getTexture(Type type) {
        return switch (type) {
            case APPLE -> appleIconTexture;
            case HP -> hpTexture;
            case SHIELD -> shieldTexture;
            case TEDDY -> teddyTexture;
            case LETTER -> letterTexture;
            case CODE -> codeTexture;
        };
    }

    @Override
    public void update(float deltaTime) {
        if (type == Type.APPLE || type == Type.TEDDY || type == Type.LETTER || type == Type.CODE) {
            stateTime += deltaTime;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (type == Type.APPLE && appleAnim != null) {
            TextureRegion frame = appleAnim.getKeyFrame(stateTime);
            float width = 10f;
            float height = 10f;
            float offsetX = 3f;
            float offsetY = 3f;
            batch.draw(frame, position.x + offsetX, position.y + offsetY, width, height);
            drawShine(batch);
            return;
        }

        Texture tex = switch (type) {
            case APPLE -> appleTexture;
            case HP -> hpTexture;
            case SHIELD -> shieldTexture;
            case TEDDY -> teddyTexture;
            case LETTER -> letterTexture;
            case CODE -> codeTexture;
        };
        if (tex != null) {
            float width = 16f;
            float height = 16f;
            float offsetX = 0f;
            float offsetY = 0f;
            if (type == Type.SHIELD) {
                width = 40f;
                height = 24f;
                offsetX = -12f;
                offsetY = -4f;
            } else if (type == Type.TEDDY || type == Type.LETTER || type == Type.CODE) {
                width = 24f;
                height = 16f;
                offsetX = -4f;
            }
            batch.draw(tex, position.x + offsetX, position.y + offsetY, width, height);
            if (type == Type.TEDDY || type == Type.LETTER || type == Type.CODE) {
                drawShine(batch);
            }
        }
    }

    private void drawShine(SpriteBatch batch) {
        if (appleShineAnim == null)
            return;
        TextureRegion shine = appleShineAnim.getKeyFrame(stateTime);
        float s = 16f;
        float sx = position.x;
        float sy = position.y;
        batch.draw(shine, sx, sy, s, s);
    }
}
