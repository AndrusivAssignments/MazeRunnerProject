package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Toy extends GameObject
{
    private boolean triggered = false;
    private Texture texture;
    private Sound squeakSound;

    public Toy(float x, float y) {
        this.position = new com.badlogic.gdx.math.Vector2(x, y);
        this.bounds = new com.badlogic.gdx.math.Rectangle(x, y, 16, 16);
        this.texture = new Texture(Gdx.files.internal("textures/toy.png"));
        this.squeakSound = Gdx.audio.newSound(Gdx.files.internal("music/TeasingSound.mp3"));
    }

    public boolean isTriggered() { return triggered; }

    public void trigger() {
        if (!triggered) {
            triggered = true;
            // Play a squeaky toy sound here!
            squeakSound.play(1.0f);
        }
    }
    @Override
    public void update(float deltaTime)
    {
        if (bounds != null) {
            bounds.setPosition(position.x, position.y);
        }
    }

    @Override
    public void render(SpriteBatch batch)
    {
      draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch)
    {
        if (triggered) batch.setColor(com.badlogic.gdx.graphics.Color.GRAY);
        batch.draw(texture, position.x, position.y, 16, 16);
        batch.setColor(com.badlogic.gdx.graphics.Color.WHITE);
    }
    public void dispose()
    {
        texture.dispose();
        squeakSound.dispose();
    }
}
