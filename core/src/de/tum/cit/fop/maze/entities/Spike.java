package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;

public class Spike extends Enemy
{
    public enum SpikeState { SLEEPING, WAKING, CHASING }
    private SpikeState state = SpikeState.SLEEPING;
    private List<GameObject> toys;

    private Texture sleepingTexture;
    private Texture awakeTexture;

    public Spike(float x, float y) {
        super(x, y); // Calls Enemy constructor
        this.speed = 90f; // Spike can be faster than normal enemies!
        this.sleepingTexture = new Texture(Gdx.files.internal("textures/dog.png"));
        this.awakeTexture = new Texture(Gdx.files.internal("textures/dog.png"));
    }

    public void setToys(List<GameObject> toys) {
        this.toys = toys;
    }
    @Override
    public void update(float deltaTime) {
        if (state == SpikeState.SLEEPING) {
            if (toys != null) {
                for (GameObject obj : toys) {
                    if (obj instanceof Toy && ((Toy) obj).isTriggered()) {
                        state = SpikeState.CHASING;
                        // Optional: play a bark sound here
                        break;
                    }
                }
            }
            // While sleeping, we don't call super.update(), so he stays still.
        } else {
            // Once awake, he moves like a normal Enemy
            super.update(deltaTime);
        }
    }
    @Override
    public void draw(SpriteBatch batch) {
        // --- ADD THIS VISUAL LOGIC ---
        // Pick the texture based on the current state
        Texture currentTex = (state == SpikeState.SLEEPING) ? sleepingTexture : awakeTexture;

        // Draw Spike at his current position
        batch.draw(currentTex, position.x, position.y, 16, 16);
    }
}
