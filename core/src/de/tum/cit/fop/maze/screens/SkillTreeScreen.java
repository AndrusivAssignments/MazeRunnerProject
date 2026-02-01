package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.SkillManager;

/**
 * Screen for displaying and purchasing skill upgrades.
 * Uses a radial tree layout expanding from the center.
 */
public class SkillTreeScreen extends BaseScreen {

    private Label xpLabel;
    private Texture visionIcon;
    private Texture speedIcon;
    private Texture invincibilityIcon;
    private Texture centerIcon; // Placeholder for center node

    private ShapeRenderer shapeRenderer;
    private Group graphGroup;

    /**
     * Constructor for SkillTreeScreen.
     *
     * @param game The main game instance.
     */
    public SkillTreeScreen(MazeRunnerGame game) {
        super(game);
    }

    /**
     * Loads the textures required for the skill icons.
     */
    private void loadTextures() {
        if (visionIcon == null) visionIcon = new Texture(Gdx.files.internal("textures/skills/Vision.png"));
        if (speedIcon == null) speedIcon = new Texture(Gdx.files.internal("textures/skills/speed.png"));
        if (invincibilityIcon == null) invincibilityIcon = new Texture(Gdx.files.internal("textures/skills/Invisibility.png"));
        if (centerIcon == null) centerIcon = new Texture(Gdx.files.internal("textures/animation/rwbj2_0.png")); // Reusing character texture or similar for center
    }

    /**
     * Creates the UI elements for the skill tree.
     */
    @Override
    protected void createUI() {
        loadTextures();
        shapeRenderer = new ShapeRenderer();

        // Clear default table content but keep it for UI overlay (XP, Back button)
        table.clear();
        table.setFillParent(true);
        table.top();

        // --- UI Overlay ---
        SkillManager skillManager = game.getSkillManager();
        xpLabel = new Label("XP: " + skillManager.getTotalXP(), game.getSkin());
        xpLabel.setFontScale(1.5f);
        table.add(xpLabel).pad(40).expandX().left().top().row();

        // Help text
        Label helpText = new Label("Hover nodes for details. Click to upgrade.", game.getSkin());
        helpText.setColor(Color.LIGHT_GRAY);
        table.add(helpText).expandX().center().top().row();

        table.add().expand().row(); // Spacer

        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backButton).bottom().left().pad(40).width(200);

        // --- Graph Group ---
        // We use a Group to manage the nodes and a direct draw call for lines
        graphGroup = new Group() {
            @Override
            public void draw(com.badlogic.gdx.graphics.g2d.Batch batch, float parentAlpha) {
                // End batch to draw lines
                batch.end();
                
                Gdx.gl.glEnable(GL20.GL_BLEND);
                Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                
                shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
                shapeRenderer.setTransformMatrix(batch.getTransformMatrix());
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                
                drawConnections(shapeRenderer);
                
                shapeRenderer.end();
                Gdx.gl.glDisable(GL20.GL_BLEND);
                
                // Restart batch for actors
                batch.begin();
                super.draw(batch, parentAlpha);
            }
        };
        graphGroup.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.addActor(graphGroup); // Add graph BEHIND the UI table if we added table first, but here table is added first in BaseScreen.
        // Re-order: Graph first (background), then Table (UI overlay)
        stage.clear();  // Remove existing table
        stage.addActor(graphGroup);
        stage.addActor(table); // Add table on top

        buildGraph();
    }
    
    /**
     * Builds the skill tree graph structure.
     */
    private void buildGraph() {
        float centerX = Gdx.graphics.getWidth() / 2f;
        float centerY = Gdx.graphics.getHeight() / 2f;
        float radiusStep = 120f; // Distance between levels

        // Center Node (Root)
        createNode(centerX, centerY, null, 0, centerIcon, "Start", "Your journey begins here.");

        // Branch 1: Vision (Top - 90 degrees)
        buildBranch(centerX, centerY, 90f, radiusStep, SkillManager.SkillType.VISION, 
                visionIcon, "Vision", new String[]{"Fog +30", "Fog +60", "Fog +100"});

        // Branch 2: Speed (Bottom Left - 210 degrees)
        buildBranch(centerX, centerY, 210f, radiusStep, SkillManager.SkillType.SPEED, 
                speedIcon, "Speed", new String[]{"Speed x1.7", "Speed x1.9", "Speed x2.0"});

        // Branch 3: Invincibility (Bottom Right - 330 degrees)
        buildBranch(centerX, centerY, 330f, radiusStep, SkillManager.SkillType.INVINCIBILITY, 
                invincibilityIcon, "Invincibility", new String[]{"3 seconds", "4 seconds", "5 seconds"});
    }

    /**
     * Helper to build a branch of the skill tree.
     *
     * @param cx       Center X coordinate.
     * @param cy       Center Y coordinate.
     * @param angleDeg Direction angle in degrees.
     * @param spacing  Spacing between nodes.
     * @param type     Skill type.
     * @param icon     Icon texture.
     * @param name     Skill name prefix.
     * @param descs    Descriptions for each level.
     */
    private void buildBranch(float cx, float cy, float angleDeg, float spacing, 
                             SkillManager.SkillType type, Texture icon, String name, String[] descs) {
        
        Vector2 dir = new Vector2(1, 0).setAngleDeg(angleDeg);
        
        for (int i = 1; i <= 3; i++) {
            float dist = i * spacing;
            float x = cx + dir.x * dist;
            float y = cy + dir.y * dist;
            
            String desc = (i <= descs.length) ? descs[i-1] : "";
            createSkillNode(x, y, type, i, icon, name + " " + i, desc);
        }
    }

    /**
     * Creates a generic central node.
     *
     * @param x     X position.
     * @param y     Y position.
     * @param type  Skill type (null for root).
     * @param level Skill level.
     * @param icon  Icon texture.
     * @param title Title text.
     * @param desc  Description text.
     */
    private void createNode(float x, float y, SkillManager.SkillType type, int level, Texture icon, String title, String desc) {
        // Just a visual center node, not interactable in terms of skills usually
        Image nodeImage = new Image(icon);
        nodeImage.setSize(64, 64);
        nodeImage.setPosition(x - 32, y - 32);
        
        // Circular background
        // We can just imply it or use a separate actor. For simplicity, just the icon.
        graphGroup.addActor(nodeImage);
    }
    
    /**
     * Creates an interactive skill node.
     *
     * @param x     X position.
     * @param y     Y position.
     * @param type  Skill type.
     * @param level Skill level.
     * @param icon  Icon texture.
     * @param title Title text.
     * @param desc  Description text.
     */
    private void createSkillNode(float x, float y, SkillManager.SkillType type, int level, Texture icon, String title, String desc) {
        SkillManager sm = game.getSkillManager();
        int currentLevel = sm.getSkillLevel(type);
        boolean isOwned = currentLevel >= level;
        boolean isUnlocked = currentLevel >= level - 1; // Can buy if previous level owned (or is level 1)
        boolean canAfford = sm.canAffordSkill(type);
        
        Color borderColor = Color.GRAY;
        if (isOwned) borderColor = Color.GREEN;
        else if (isUnlocked && canAfford) borderColor = Color.YELLOW;
        else if (isUnlocked) borderColor = Color.ORANGE; // Unlocked but too expensive
        
        SkillNode node = new SkillNode(x, y, icon, borderColor, isUnlocked, isOwned);
        node.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!isOwned && isUnlocked) {
                    if (sm.purchaseSkill(type)) {
                        Gdx.app.log("SkillTree", "Purchased " + title);
                        createUI(); // Refresh
                    } else {
                         Gdx.app.log("SkillTree", "Cannot afford " + title);
                    }
                }
            }
            
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                // Show Tooltip
                showTooltip(title, desc + "\nCost: " + sm.getUpgradeCost(type) + " XP", node.getX(), node.getY());
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                hideTooltip();
            }
        });
        
        graphGroup.addActor(node);
    }
    
    private Label tooltipLabel;
    
    /**
     * Shows a tooltip with skill information.
     *
     * @param title Title text.
     * @param desc  Description text.
     * @param x     X position.
     * @param y     Y position.
     */
    private void showTooltip(String title, String desc, float x, float y) {
        if (tooltipLabel == null) {
            tooltipLabel = new Label("", game.getSkin());
            tooltipLabel.getStyle().background = game.getSkin().newDrawable("white", new Color(0, 0, 0, 0.8f));
            graphGroup.addActor(tooltipLabel);
        }
        tooltipLabel.setText(title + "\n" + desc);
        tooltipLabel.pack();
        tooltipLabel.setPosition(x + 40, y + 40);
        tooltipLabel.setVisible(true);
        tooltipLabel.toFront();
    }
    
    /**
     * Hides the active tooltip.
     */
    private void hideTooltip() {
        if (tooltipLabel != null) tooltipLabel.setVisible(false);
    }

    /**
     * Draws lines connecting the nodes.
     *
     * @param sr The shape renderer.
     */
    private void drawConnections(ShapeRenderer sr) {
        float centerX = Gdx.graphics.getWidth() / 2f;
        float centerY = Gdx.graphics.getHeight() / 2f;
        
        sr.setColor(Color.WHITE);
        
        // Draw lines from Center to Level 1s
        drawBranchLine(sr, centerX, centerY, 90f, 120f, 3);
        drawBranchLine(sr, centerX, centerY, 210f, 120f, 3);
        drawBranchLine(sr, centerX, centerY, 330f, 120f, 3);
    }
    
    /**
     * Draws lines for a branch.
     *
     * @param sr      ShapeRenderer.
     * @param cx      Center X.
     * @param cy      Center Y.
     * @param angle   Angle of the branch.
     * @param spacing Spacing between nodes.
     * @param nodes   Number of nodes.
     */
    private void drawBranchLine(ShapeRenderer sr, float cx, float cy, float angle, float spacing, int nodes) {
        Vector2 dir = new Vector2(1, 0).setAngleDeg(angle);
        float prevX = cx;
        float prevY = cy;
        
        // Set line thickness (ShapeRenderer RectLine usually) but rectLine is only for Filled
        // simple line is for Line type. We are using Filled so use rectLine
        
        for (int i = 1; i <= nodes; i++) {
            float dist = i * spacing;
            float x = cx + dir.x * dist;
            float y = cy + dir.y * dist;
            
            sr.rectLine(prevX, prevY, x, y, 4f); // 4px width connection
            prevX = x;
            prevY = y;
        }
    }
    
    /**
     * Custom Actor for a Skill Node
     */
    private class SkillNode extends Group {
        public SkillNode(float x, float y, Texture texture, Color borderColor, boolean unlocked, boolean owned) {
            setPosition(x - 30, y - 30);
            setSize(60, 60); // Node size
            setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
            setTransform(true); // Enable transform for proper hit detection
            
            // Background / Border
            Image bg = new Image(game.getSkin().getDrawable("white")); // Assuming white drawable exists or use a texture
            // fallback if "white" doesn't exist in skin, use a generic color
            bg.setColor(borderColor);
            bg.setSize(60, 60);
            addActor(bg);
            
            // Inner black background
            Image inner = new Image(game.getSkin().newDrawable("white", Color.BLACK));
            inner.setSize(54, 54);
            inner.setPosition(3, 3);
            addActor(inner);
            
            // Icon
            Image icon = new Image(texture);
            icon.setSize(48, 48);
            icon.setPosition(6, 6);
            if (!unlocked) {
                icon.setColor(Color.DARK_GRAY);
            }
            addActor(icon);
            
            // Owned checkmark or similar?
            if (owned) {
                // Could add a small checkmark icon
            }
        }
    }

    /**
     * Disposes of resources.
     */
    @Override
    public void dispose() {
        super.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (visionIcon != null) visionIcon.dispose();
        if (speedIcon != null) speedIcon.dispose();
        if (invincibilityIcon != null) invincibilityIcon.dispose();
        if (centerIcon != null) centerIcon.dispose();
    }
}