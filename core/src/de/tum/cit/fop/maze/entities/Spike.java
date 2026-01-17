package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;

public class Spike extends Enemy
{
    public enum SpikeState { SLEEPING, WAKING, CHASING }
    private SpikeState state = SpikeState.SLEEPING;
    private List<GameObject> toys;
    private Sound barkSound;
    private boolean hasBarked = false;

    private Texture dogTexture;


    public Spike(float x, float y) {
        super(x, y); // Calls Enemy constructor
        this.speed = 90f; // Spike can be faster than normal enemies!
        this.barkSound = Gdx.audio.newSound(Gdx.files.internal("music/dog_barking.wav"));
        this.dogTexture = new Texture(Gdx.files.internal("textures/dog.png"));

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
                        //play a bark sound here
                        if (!hasBarked) {
                            barkSound.play(1.0f);
                            hasBarked = true;
                        }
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
        if (state == SpikeState.SLEEPING) {
            // Visual trick: Darken the sprite to show he is "asleep"
            batch.setColor(Color.GRAY);
            batch.draw(dogTexture, position.x, position.y, 16, 16);
            batch.setColor(Color.WHITE); // Always reset color to white
        } else {
            // Draw normally (awake)
            batch.draw(dogTexture, position.x, position.y, 16, 16);
        }
    }
    public void dispose() {
        if (barkSound != null) barkSound.dispose();
        if (dogTexture != null) dogTexture.dispose();
    }
}
