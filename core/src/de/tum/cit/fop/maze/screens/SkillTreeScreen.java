package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.SkillManager;

/**
 * Screen for displaying and purchasing skill upgrades.
 * Shows three skill trees: Vision, Speed, and Invincibility.
 */
public class SkillTreeScreen extends BaseScreen {

    private Label xpLabel;
    private Texture visionIcon;
    private Texture speedIcon;
    private Texture invincibilityIcon;

    public SkillTreeScreen(MazeRunnerGame game) {
        super(game);
        // Textures are loaded here but createUI is called in super(), 
        // so we need to ensure createUI can handle nulls or load them before if possible.
        // However, super() calls createUI immediately. 
        // So we must move texture loading to *before* super() if possible, but we can't.
        // Or we lazy load / check in createUI?
        // Actually, BaseScreen constructor calls createUI. At that point, fields in subclass are not yet initialized if we do it after super().
        // BUT, we can't do it before super().
        // Solution: Load textures inside createUI if they are null, or move texture loading to an init method called by createUI.
        // Let's rely on checking if they are null in createUI (which is called by super), 
        // OR better: since createUI is called by super constructor, the fields will be null.
        // We will initialize them in the constructor *but* since super calls createUI, we have a problem.
        // We will check for null in createUI and load them there if needed.
    }

    private void loadTextures() {
        if (visionIcon == null) visionIcon = new Texture(Gdx.files.internal("textures/skills/Vision.png"));
        if (speedIcon == null) speedIcon = new Texture(Gdx.files.internal("textures/skills/speed.png"));
        if (invincibilityIcon == null) invincibilityIcon = new Texture(Gdx.files.internal("textures/skills/Invisibility.png"));
    }

    private SkillManager getSkillManager() {
        return game.getSkillManager();
    }

    @Override
    protected void createUI() {
        loadTextures(); // Ensure textures are loaded
        
        SkillManager skillManager = getSkillManager();
        table.pad(40);

        // Title
        Label title = new Label("Skill Tree", game.getSkin());
        table.add(title).colspan(3).padBottom(30).row();

        // XP Display
        xpLabel = new Label("XP: " + skillManager.getTotalXP(), game.getSkin());
        table.add(xpLabel).colspan(3).padBottom(40).row();

        // Skill Trees (3 columns)
        Table skillsContainer = new Table();

        // Vision Skill Tree
        Table visionTree = createSkillTree(
                "Vision",
                "Increases your sight radius in the fog.",
                SkillManager.SkillType.VISION,
                new String[] { "Fog +30", "Fog +60", "Fog +100" },
                visionIcon);
        skillsContainer.add(visionTree).pad(20).top();

        // Speed Skill Tree
        Table speedTree = createSkillTree(
                "Speed",
                "Move faster through the maze.",
                SkillManager.SkillType.SPEED,
                new String[] { "Speed x1.7", "Speed x1.9", "Speed x2.0" },
                speedIcon);
        skillsContainer.add(speedTree).pad(20).top();

        // Invincibility Skill Tree
        Table invincibilityTree = createSkillTree(
                "Invincibility",
                "Become immune to damage temporarily.\nPress Y to activate.",
                SkillManager.SkillType.INVINCIBILITY,
                new String[] { "3 seconds", "4 seconds", "5 seconds" },
                invincibilityIcon);
        skillsContainer.add(invincibilityTree).pad(20).top();

        table.add(skillsContainer).colspan(3).row();

        // Back Button
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backButton).colspan(3).width(200).padTop(40);
    }

    private Table createSkillTree(String name, String description, SkillManager.SkillType type,
            String[] levelDescriptions, Texture icon) {
        SkillManager skillManager = getSkillManager();
        Table tree = new Table();
        tree.pad(15);

        // Skill Name
        Label nameLabel = new Label(name, game.getSkin());
        tree.add(nameLabel).padBottom(10).row();
        
        // Icon
        if (icon != null) {
            Image img = new Image(icon);
            img.setScaling(Scaling.fit);
            tree.add(img).size(128, 128).padBottom(10).row();
        }

        // Description
        Label descLabel = new Label(description, game.getSkin());
        descLabel.setWrap(true);
        tree.add(descLabel).width(200).padBottom(15).row();

        // Current Level
        int currentLevel = skillManager.getSkillLevel(type);
        Label levelLabel = new Label("Level: " + currentLevel + "/3", game.getSkin());
        tree.add(levelLabel).padBottom(10).row();

        // Level Progress Indicators
        Table levelIndicators = new Table();
        for (int i = 1; i <= 3; i++) {
            String indicatorText = (i <= currentLevel) ? "[X]" : "[ ]";
            Label indicator = new Label(indicatorText + " " + levelDescriptions[i - 1], game.getSkin());
            if (i <= currentLevel) {
                indicator.setColor(Color.GREEN);
            } else if (i == currentLevel + 1) {
                indicator.setColor(Color.YELLOW);
            } else {
                indicator.setColor(Color.GRAY);
            }
            levelIndicators.add(indicator).left().row();
        }
        tree.add(levelIndicators).padBottom(15).row();

        // Upgrade Button
        if (skillManager.isMaxLevel(type)) {
            Label maxLabel = new Label("MAX LEVEL", game.getSkin());
            maxLabel.setColor(Color.GOLD);
            tree.add(maxLabel).row();
        } else {
            int cost = skillManager.getUpgradeCost(type);
            boolean canAfford = skillManager.canAffordSkill(type);

            TextButton upgradeButton = new TextButton("Upgrade (" + cost + " XP)", game.getSkin());
            upgradeButton.setDisabled(!canAfford);

            if (!canAfford) {
                upgradeButton.setColor(Color.GRAY);
            }

            upgradeButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (skillManager.purchaseSkill(type)) {
                        // Rebuild UI to reflect changes
                        table.clear();
                        createUI();
                    }
                }
            });
            tree.add(upgradeButton).width(180).row();
        }

        return tree;
    }

    @Override
    public void show() {
        super.show();
        // Refresh XP display when returning to this screen
        if (xpLabel != null) {
            xpLabel.setText("XP: " + getSkillManager().getTotalXP());
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        if (visionIcon != null) visionIcon.dispose();
        if (speedIcon != null) speedIcon.dispose();
        if (invincibilityIcon != null) invincibilityIcon.dispose();
    }
}
