package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import de.tum.cit.fop.maze.entities.Collectible;

/**
 * Represents a single pickup notification entry that displays on the HUD.
 * Shows the item image, name, and quantity collected within a time window.
 */
public class PickupNotification {
    private final Collectible.Type itemType;
    private int quantity;
    private float timeRemaining;
    private float bounceTime;
    private static final float MAX_LIFETIME = 4.0f;
    private static final float BOUNCE_DURATION = 0.3f;

    public PickupNotification(Collectible.Type type) {
        this.itemType = type;
        this.quantity = 1;
        this.timeRemaining = MAX_LIFETIME;
        this.bounceTime = BOUNCE_DURATION;
    }

    /**
     * Add more of the same item to this notification.
     */
    public void addQuantity(int amount) {
        quantity += amount;
        timeRemaining = MAX_LIFETIME; // Reset timer
        bounceTime = BOUNCE_DURATION; // Trigger bounce
    }

    /**
     * Update the notification.
     * 
     * @return true if the notification has expired
     */
    public boolean update(float delta) {
        timeRemaining -= delta;
        if (bounceTime > 0) {
            bounceTime -= delta;
        }
        return timeRemaining <= 0;
    }

    /**
     * Draw the notification.
     * 
     * @param batch    SpriteBatch to draw with
     * @param font     Font for text
     * @param x        X position
     * @param y        Y position
     * @param iconSize Size of the icon
     */
    public void draw(SpriteBatch batch, BitmapFont font, float x, float y, float iconSize) {
        Texture tex = Collectible.getTexture(itemType);
        if (tex == null)
            return;

        // Calculate bounce scale
        float scale = 1f;
        if (bounceTime > 0) {
            float bounceProgress = bounceTime / BOUNCE_DURATION;
            scale = 1f + 0.3f * (float) Math.sin(bounceProgress * Math.PI);
        }

        // Calculate fade alpha
        float alpha = Math.min(1f, timeRemaining / 0.5f); // Fade out in last 0.5s

        // Draw icon with bounce
        float scaledSize = iconSize * scale;
        float offset = (scaledSize - iconSize) / 2f;
        batch.setColor(1, 1, 1, alpha);
        batch.draw(tex, x - offset, y - offset, scaledSize, scaledSize);

        // Draw item name and quantity
        float textX = x + iconSize + 10;
        float textY = y + iconSize / 2 + 8;

        font.setColor(1, 1, 1, alpha);
        String itemName = getItemName();
        if (quantity > 1) {
            font.draw(batch, itemName + " x" + quantity, textX, textY);
        } else {
            font.draw(batch, itemName, textX, textY);
        }

        // Reset color
        batch.setColor(1, 1, 1, 1);
        font.setColor(1, 1, 1, 1);
    }

    private String getItemName() {
        return switch (itemType) {
            case SHIELD -> "Shield";
            case TEDDY -> "Teddy Bear";
            case LETTER -> "Letter";
            case CODE -> "Code";
            case APPLE -> "Apple";
            default -> "Item";
        };
    }

    public Collectible.Type getItemType() {
        return itemType;
    }

    public int getQuantity() {
        return quantity;
    }

    public float getTimeRemaining() {
        return timeRemaining;
    }
}
