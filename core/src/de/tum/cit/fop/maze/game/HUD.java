package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.entities.InventoryItem;
import de.tum.cit.fop.maze.entities.Collectible;
import de.tum.cit.fop.maze.components.PickupNotification;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;

import java.util.ArrayList;
import java.util.List;

/**
 * The HUD (Heads-Up Display) renders the user interface overlay on top of the game world.
 * It displays health (stress), stamina, score, timer, inventory, and objectives.
 */
public class HUD implements Disposable {
    private final OrthographicCamera camera;
    private final Texture objectsTexture;
    private final Texture faceNormal;
    private final Texture faceCrying;
    private final Texture faceAttacked;
    private final TextureRegion fullHeart;
    private final TextureRegion emptyHeart;
    private final TextureRegion keyIcon;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;
    private final Texture appleIcon;

    // Pickup notifications
    private final List<PickupNotification> pickupNotifications = new ArrayList<>();

    private float elapsedTime = 0f;

    private static final int HEART_SIZE = 24;
    private static final int KEY_SIZE = 24;
    private static final int PADDING = 10;
    private static final int FACE_SIZE = 64;

    /**
     * Constructor for HUD.
     *
     * @param viewportWidth  The width of the viewport.
     * @param viewportHeight The height of the viewport.
     * @param font           The font to use for text rendering.
     */
    public HUD(float viewportWidth, float viewportHeight, BitmapFont font) {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, viewportWidth, viewportHeight);
        this.font = font;
        this.shapeRenderer = new ShapeRenderer();

        objectsTexture = new Texture(Gdx.files.internal("textures/objects.png"));
        objectsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        faceNormal = new Texture(Gdx.files.internal("textures/face_normal.png"));
        faceCrying = new Texture(Gdx.files.internal("textures/face_crying.png"));
        faceAttacked = new Texture(Gdx.files.internal("textures/face_attacked.png"));

        TextureRegion[][] tiles = TextureRegion.split(objectsTexture, 16, 16);

        // Hearts: Row 0, Cols 4 & 8
        fullHeart = tiles[0][4];
        emptyHeart = tiles[0][8];

        // Key: Use the texture from the Key class (heart.png)
        keyIcon = de.tum.cit.fop.maze.entities.Key.getKeyTextureRegion();

        // Apple icon for inventory
        appleIcon = new Texture(Gdx.files.internal("textures/apple_icon.png"));
        appleIcon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    /**
     * Resizes the HUD viewport.
     *
     * @param width  The new width.
     * @param height The new height.
     */
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.update();
    }

    /**
     * Renders fixed UI elements (Timer, Keys, Stats, Inventory, Objectives) in SCREEN coordinates.
     *
     * @param batch          The sprite batch.
     * @param player         The player entity.
     * @param delta          The time delta.
     * @param isPaused       Whether the game is paused.
     * @param score          The current score.
     * @param closestExitPos The position of the closest exit (for the compass).
     * @param worldZoom      The camera zoom level.
     */
    public void renderUI(SpriteBatch batch, Player player, float delta, boolean isPaused, int score,
            com.badlogic.gdx.math.Vector2 closestExitPos, float worldZoom) {
        if (player == null)
            return;

        if (!isPaused) {
            elapsedTime += delta;
        }

        float barHeight = 70f;
        float barWidth = camera.viewportWidth / 2f;
        float faceX = 20;
        float faceY = camera.viewportHeight - barHeight + (barHeight - FACE_SIZE) / 2;

        // --- Draw Translucent Top Bar Background ---
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);

        // Background Fill
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.rect(
                0, camera.viewportHeight - barHeight,
                barWidth, barHeight,
                new Color(0f, 0f, 0.5f, 0f), // Bottom Left
                new Color(0f, 0f, 0.5f, 0f), // Bottom Right
                new Color(0f, 0f, 0.5f, 0.8f), // Top Right
                new Color(0f, 0f, 0.5f, 0.8f) // Top Left
        );
        shapeRenderer.end();

        // White Frame & Face Frame
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(0, camera.viewportHeight - barHeight, barWidth, barHeight);
        shapeRenderer.rect(faceX, faceY, FACE_SIZE, FACE_SIZE);
        shapeRenderer.end();

        // --- Draw Direction Arrow ---
        if (closestExitPos != null) {
            float pX = player.getPosition().x;
            float pY = player.getPosition().y;

            // Vector from player to exit in world coordinates
            float dx = closestExitPos.x - pX;
            float dy = closestExitPos.y - pY;
            float distWorld = com.badlogic.gdx.math.Vector2.dst(0, 0, dx, dy);
            float angleRad = com.badlogic.gdx.math.MathUtils.atan2(dy, dx);

            // Screen center
            float centerX = camera.viewportWidth / 2f;
            float centerY = camera.viewportHeight / 2f;

            // Map world vector to screen vector
            // 1 world unit = (1 / zoom) screen pixels
            // But we must check if zoom is 0 to avoid div by zero (unlikely but safe)
            float scale = (worldZoom > 0.001f) ? (1f / worldZoom) : 1f;
            float screenDx = dx * scale;
            float screenDy = dy * scale;

            // Target position on screen relative to center
            float targetX = centerX + screenDx;
            float targetY = centerY + screenDy;

            // Clamp to screen bounds with padding
            float padding = 40f;
            float minX = padding;
            float maxX = camera.viewportWidth - padding;
            float minY = padding;
            float maxY = camera.viewportHeight - padding;

            float clampedX = com.badlogic.gdx.math.MathUtils.clamp(targetX, minX, maxX);
            float clampedY = com.badlogic.gdx.math.MathUtils.clamp(targetY, minY, maxY);

            // If the target is way off screen, we want the arrow on the edge pointing
            // towards it.
            // But strict clamping to rect behaves slightly different than "direction on
            // circle".
            // Rect clamping is usually better for HUD.
            // However, if we just clamp (targetX, targetY), we preserve the correct visual
            // direction
            // from the center ONLY if we intersect the ray from center with the screen
            // bounds.
            // Simple clamp might distort direction at corners.
            // Ray intersection is better.

            // Ray from (centerX, centerY) with direction (screenDx, screenDy)
            // Intersect with [minX, maxX] x [minY, maxY]

            // Slope m = screenDy / screenDx
            // Check intersections with vertical edges x=minX, x=maxX
            // Check intersections with horizontal edges y=minY, y=maxY

            float intersectX = targetX;
            float intersectY = targetY;

            boolean offScreen = (targetX < minX || targetX > maxX || targetY < minY || targetY > maxY);

            if (offScreen) {
                float tMin = Float.MAX_VALUE;

                // Ray: P(t) = Center + t * Dir
                // We want to find smallest positive t such that P(t) is on boundary.
                // Dir = (screenDx, screenDy)

                // x = minX
                if (screenDx != 0) {
                    float t = (minX - centerX) / screenDx;
                    if (t > 0 && t < tMin)
                        tMin = t;
                    t = (maxX - centerX) / screenDx;
                    if (t > 0 && t < tMin)
                        tMin = t;
                }

                // y = minY
                if (screenDy != 0) {
                    float t = (minY - centerY) / screenDy;
                    if (t > 0 && t < tMin)
                        tMin = t;
                    t = (maxY - centerY) / screenDy;
                    if (t > 0 && t < tMin)
                        tMin = t;
                }

                if (tMin != Float.MAX_VALUE) {
                    intersectX = centerX + tMin * screenDx;
                    intersectY = centerY + tMin * screenDy;

                    // Additional clamp to handle corner precision issues
                    intersectX = com.badlogic.gdx.math.MathUtils.clamp(intersectX, minX, maxX);
                    intersectY = com.badlogic.gdx.math.MathUtils.clamp(intersectY, minY, maxY);
                }
            }

            // Draw Arrow at intersectX, intersectY
            float arrowSize = 20f;

            float cos = com.badlogic.gdx.math.MathUtils.cos(angleRad);
            float sin = com.badlogic.gdx.math.MathUtils.sin(angleRad);

            // Points relative to (0,0) with rotation
            // Tip
            float tX = cos * arrowSize;
            float tY = sin * arrowSize;
            // Back Left
            float blX = cos * -arrowSize - sin * (arrowSize / 2);
            float blY = sin * -arrowSize + cos * (arrowSize / 2);
            // Back Right
            float brX = cos * -arrowSize - sin * (-arrowSize / 2);
            float brY = sin * -arrowSize + cos * (-arrowSize / 2);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.GOLD);
            shapeRenderer.triangle(
                    intersectX + tX, intersectY + tY,
                    intersectX + blX, intersectY + blY,
                    intersectX + brX, intersectY + brY);
            shapeRenderer.end();

            // Draw Distance Text
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            // font is member variable
            float oldScaleX = font.getData().scaleX;
            float oldScaleY = font.getData().scaleY;
            font.getData().setScale(0.4f);

            String distText = (int) distWorld + "m";
            // Position text near arrow (offset towards center)
            float textOffset = 30f;
            float textX = intersectX - cos * textOffset - 10; // Simple center adjustment
            float textY = intersectY - sin * textOffset;

            // Ensure text stays on screen
            textX = com.badlogic.gdx.math.MathUtils.clamp(textX, padding + 10, camera.viewportWidth - padding - 30);
            textY = com.badlogic.gdx.math.MathUtils.clamp(textY, padding + 10, camera.viewportHeight - padding - 10);

            font.draw(batch, distText, textX, textY);

            font.getData().setScale(oldScaleX, oldScaleY);
            batch.end();

            // Resume blending for next shapes if needed, but we ended shapeRenderer
            // And started batch.
            // Need to restore state if outer code expects it?
            // renderUI main block handles shape/batch begin/end.

            // Re-enable blend for next ops in this function? No, next is batch begin.
        }

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Draw Face
        Texture currentFace;
        float timeSinceHit = player.getTimeSinceLastHit();
        int stress = player.getStress();
        boolean tintRed = false;

        if (timeSinceHit < 3.0f) {
            currentFace = faceAttacked;
            if (timeSinceHit < 1.0f) {
                tintRed = true;
            }
        } else {
            if (stress < 50) {
                currentFace = faceNormal;
            } else {
                currentFace = faceCrying;
            }
        }

        if (tintRed) {
            batch.setColor(Color.RED);
        }
        batch.draw(currentFace, faceX, faceY, FACE_SIZE, FACE_SIZE);
        if (tintRed) {
            batch.setColor(Color.WHITE);
        }

        // Scale Font Down
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;
        font.getData().setScale(0.5f);

        // Stats Text (Vertical)
        float startX = faceX + FACE_SIZE + 15;
        float startY = camera.viewportHeight - 15;
        float gap = 18;
        float col2Offset = 150; // Offset for the second column

        // Column 1
        // Stress
        font.draw(batch, "Stress: " + stress + "/100", startX, startY);

        // Stamina
        int stamina = (int) ((player.getCurrentStamina() / player.getMaxStamina()) * 100);
        font.draw(batch, "Stamina: " + stamina + "/100", startX, startY - gap);

        // Column 2
        // Points
        font.draw(batch, "Points: " + score, startX + col2Offset, startY);

        // Reset Font Scale
        font.getData().setScale(originalScaleX, originalScaleY);

        // 2. Draw Timer (Top Right)
        int minutes = (int) (elapsedTime / 60);
        int seconds = (int) (elapsedTime % 60);
        String timerText = String.format("%02d:%02d", minutes, seconds);

        // Position timer in top right
        float timerX = camera.viewportWidth - 80 - PADDING;
        float timerY = camera.viewportHeight - PADDING - 5;
        font.draw(batch, timerText, timerX, timerY);

        batch.end();

        // --- Draw Invincibility Cooldown Bar (Left side) ---
        if (player.getInvincibilityDuration() > 0) {
            float cooldownBarWidth = 20f;
            float cooldownBarHeight = 150f;
            float cooldownBarX = PADDING;
            float cooldownBarY = camera.viewportHeight / 2 - cooldownBarHeight / 2;

            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.setProjectionMatrix(camera.combined);

            // Background (dark)
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.8f);
            shapeRenderer.rect(cooldownBarX, cooldownBarY, cooldownBarWidth, cooldownBarHeight);

            // Fill bar based on state
            float fillPercent;
            Color barColor;
            String label;

            if (player.isInvincible()) {
                // During invincibility: yellow bar decreasing
                fillPercent = player.getInvincibilityTimer() / player.getInvincibilityDuration();
                barColor = Color.YELLOW;
                label = "INVINCIBLE";
            } else if (player.isOnInvincibilityCooldown()) {
                // During cooldown: red bar increasing
                fillPercent = 1f - (player.getInvincibilityCooldownTimer() / player.getInvincibilityCooldownMax());
                barColor = Color.RED;
                label = "COOLDOWN";
            } else {
                // Ready to use: green full bar
                fillPercent = 1f;
                barColor = Color.GREEN;
                label = "READY [Y]";
            }

            // Draw fill
            shapeRenderer.setColor(barColor);
            float fillHeight = cooldownBarHeight * fillPercent;
            shapeRenderer.rect(cooldownBarX, cooldownBarY, cooldownBarWidth, fillHeight);
            shapeRenderer.end();

            // Border
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.rect(cooldownBarX, cooldownBarY, cooldownBarWidth, cooldownBarHeight);
            shapeRenderer.end();

            Gdx.gl.glDisable(GL20.GL_BLEND);

            // Label
            batch.begin();
            float labelScale = 0.3f;
            font.getData().setScale(labelScale);
            font.setColor(barColor);
            font.draw(batch, label, cooldownBarX + cooldownBarWidth + 5, cooldownBarY + cooldownBarHeight / 2 + 5);
            font.setColor(Color.WHITE);
            font.getData().setScale(originalScaleX, originalScaleY);
            batch.end();
        }

        // --- Draw To-Do List (Right side) ---
        renderTodoList(batch, player);

        renderInventory(batch, player);
    }

    /**
     * Renders the To-Do list of objectives.
     *
     * @param batch  The sprite batch.
     * @param player The player entity.
     */
    private void renderTodoList(SpriteBatch batch, Player player) {
        float todoWidth = 220f; // Made wider
        float todoX = camera.viewportWidth - todoWidth - PADDING;
        float todoY = camera.viewportHeight - 110;
        float lineHeight = 24f; // Slightly more spacing

        // Gather objectives
        int appleTotal = player.getAppleTotal();
        int teddyTotal = player.getTeddyTotal();
        int letterTotal = player.getLetterTotal();
        int codeTotal = player.getCodeTotal();

        int taskCount = 1; // Exit is always a task
        if (player.isRequireAllApples() && appleTotal > 0)
            taskCount++;
        if (teddyTotal > 0)
            taskCount++;
        if (letterTotal > 0)
            taskCount++;
        if (codeTotal > 0)
            taskCount++;

        float todoHeight = 40 + (taskCount * lineHeight); // Increased padding

        // Background
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
        shapeRenderer.rect(todoX - 10, todoY - todoHeight + 20, todoWidth + 20, todoHeight + 10);
        shapeRenderer.end();

        // Border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(todoX - 10, todoY - todoHeight + 20, todoWidth + 20, todoHeight + 10);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        font.getData().setScale(0.5f); // Slightly larger font

        // Title
        font.setColor(Color.GOLD);
        font.draw(batch, "OBJECTIVES", todoX, todoY);

        float currentY = todoY - lineHeight - 5;

        // Render Tasks
        if (player.isRequireAllApples() && appleTotal > 0) {
            renderTask(batch, "Collect Apples", player.getAppleCollected(), appleTotal, todoX, currentY);
            currentY -= lineHeight;
        }
        if (teddyTotal > 0) {
            renderTask(batch, "Find Teddy Bears", player.getTeddyCollected(), teddyTotal, todoX, currentY);
            currentY -= lineHeight;
        }
        if (letterTotal > 0) {
            renderTask(batch, "Find Letters", player.getLetterCollected(), letterTotal, todoX, currentY);
            currentY -= lineHeight;
        }
        if (codeTotal > 0) {
            renderTask(batch, "Find Codes", player.getCodeCollected(), codeTotal, todoX, currentY);
            currentY -= lineHeight;
        }

        // Task: Find the exit
        boolean canExit = player.hasAllObjectives();
        if (canExit) {
            font.setColor(Color.GREEN);
            font.draw(batch, "[ ] Find the exit!", todoX, currentY);
        } else {
            font.setColor(Color.GRAY);
            font.draw(batch, "[ ] Find the exit", todoX, currentY);
        }

        font.setColor(Color.WHITE);
        font.getData().setScale(oldScaleX, oldScaleY);
        batch.end();
    }

    /**
     * Helper to render a single task item.
     *
     * @param batch   The sprite batch.
     * @param label   The task label.
     * @param current The current count.
     * @param total   The total required.
     * @param x       The x position.
     * @param y       The y position.
     */
    private void renderTask(SpriteBatch batch, String label, int current, int total, float x, float y) {
        boolean complete = current >= total;
        if (complete) {
            font.setColor(Color.GREEN);
            font.draw(batch, "[X] " + label + " (" + current + "/" + total + ")", x, y);
        } else {
            font.setColor(Color.WHITE);
            font.draw(batch, "[ ] " + label + " (" + current + "/" + total + ")", x, y);
        }
    }

    /**
     * Render endless mode specific UI (level and apple collection progress).
     *
     * @param batch           The sprite batch.
     * @param currentLevel    The current level.
     * @param applesCollected The number of apples collected.
     * @param applesRequired  The number of apples required.
     */
    public void renderEndlessUI(SpriteBatch batch, int currentLevel, int applesCollected, int applesRequired) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        font.getData().setScale(0.6f);

        // Level display (top left below stats bar)
        String levelText = "LEVEL " + currentLevel;
        float levelX = 20;
        float levelY = camera.viewportHeight - 90;
        font.setColor(Color.GOLD);
        font.draw(batch, levelText, levelX, levelY);

        // Apple progress (next to level)
        String appleText = "Apples: " + applesCollected + "/" + applesRequired;
        float appleX = 20;
        float appleY = camera.viewportHeight - 115;

        // Color based on progress
        if (applesCollected >= applesRequired) {
            font.setColor(Color.GREEN);
        } else if (applesCollected >= applesRequired * 0.5f) {
            font.setColor(Color.YELLOW);
        } else {
            font.setColor(Color.WHITE);
        }
        font.draw(batch, appleText, appleX, appleY);

        font.setColor(Color.WHITE);
        font.getData().setScale(oldScaleX, oldScaleY);
        batch.end();
    }

    /**
     * Renders the player's inventory bar.
     *
     * @param batch  The sprite batch.
     * @param player The player entity.
     */
    private void renderInventory(SpriteBatch batch, Player player) {
        InventoryItem[] inventory = player.getInventory();
        if (inventory == null)
            return;

        int slotSize = 56;
        int padding = 5;
        int numSlots = inventory.length;
        float totalWidth = numSlots * slotSize + (numSlots - 1) * padding;
        float startX = (camera.viewportWidth - totalWidth) / 2;
        float startY = 10; // Bottom of screen

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);

        // Draw slots
        for (int i = 0; i < numSlots; i++) {
            float x = startX + i * (slotSize + padding);

            // Slot background
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            if (i == player.getSelectedSlot()) {
                shapeRenderer.setColor(1f, 1f, 1f, 0.4f); // Highlight selected
            } else {
                shapeRenderer.setColor(0f, 0f, 0f, 0.5f);
            }
            shapeRenderer.rect(x, startY, slotSize, slotSize);
            shapeRenderer.end();

            // Border
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            if (i == player.getSelectedSlot()) {
                shapeRenderer.setColor(Color.YELLOW);
            } else {
                shapeRenderer.setColor(Color.WHITE);
            }
            shapeRenderer.rect(x, startY, slotSize, slotSize);
            shapeRenderer.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Save font scale
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        // Draw items
        for (int i = 0; i < numSlots; i++) {
            if (inventory[i] != null) {
                float x = startX + i * (slotSize + padding);
                Texture tex;
                // Use special apple icon for apples
                if (inventory[i].getType() == Collectible.Type.APPLE) {
                    tex = appleIcon;
                } else {
                    tex = Collectible.getTexture(inventory[i].getType());
                }
                if (tex != null) {
                    batch.draw(tex, x + 4, startY + 4, slotSize - 8, slotSize - 8);

                    // Draw quantity if > 1
                    if (inventory[i].getQuantity() > 1) {
                        font.getData().setScale(0.5f);
                        font.setColor(Color.WHITE);
                        String qty = String.valueOf(inventory[i].getQuantity());
                        // specific positioning for quantity
                        font.draw(batch, qty, x + slotSize - 20, startY + 18);
                    }
                }
            }
        }

        // Restore font scale
        font.getData().setScale(oldScaleX, oldScaleY);
        batch.end();
    }

    /**
     * Disposes of HUD assets.
     */
    @Override
    public void dispose() {
        objectsTexture.dispose();
        shapeRenderer.dispose();
        // Font is owned by GameScreen/Skin, so we don't dispose it here if passed in.
    }

    /**
     * Gets the elapsed time.
     *
     * @return The elapsed time in seconds.
     */
    public float getElapsedTime() {
        return elapsedTime;
    }

    /**
     * Sets the elapsed time.
     *
     * @param elapsedTime The new elapsed time.
     */
    public void setElapsedTime(float elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    /**
     * Add a pickup notification for a collected item.
     * If the same item type was recently collected, stack the quantity.
     *
     * @param type The type of item collected.
     */
    public void addPickupNotification(Collectible.Type type) {
        // Check if we already have a notification for this type
        for (PickupNotification notification : pickupNotifications) {
            if (notification.getItemType() == type) {
                notification.addQuantity(1);
                return;
            }
        }
        // Otherwise create a new notification
        pickupNotifications.add(new PickupNotification(type));
    }

    /**
     * Update all pickup notifications.
     *
     * @param delta The time delta.
     */
    public void updatePickupNotifications(float delta) {
        pickupNotifications.removeIf(notification -> notification.update(delta));
    }

    /**
     * Render pickup notifications on the left side of the screen.
     *
     * @param batch The sprite batch.
     */
    public void renderPickupNotifications(SpriteBatch batch) {
        if (pickupNotifications.isEmpty())
            return;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        font.getData().setScale(0.5f);

        float iconSize = 40f;
        float startX = PADDING + 50; // Left side, below invincibility bar
        float startY = camera.viewportHeight / 2 - 100; // Mid-left area
        float spacing = iconSize + 10;

        int index = 0;
        for (PickupNotification notification : pickupNotifications) {
            float y = startY - (index * spacing);
            notification.draw(batch, font, startX, y, iconSize);
            index++;
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        batch.end();
    }
}