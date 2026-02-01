package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer; // Keep if needed, though likely unused now
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.achievements.Achievement;

import java.util.HashMap;
import java.util.Map;

public class AchievementsScreen extends BaseScreen {
    private Texture lockedTexture;
    private Texture unlockedTexture;

    public AchievementsScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        // Load textures here (not in constructor, since BaseScreen calls createUI before subclass constructor finishes)
        if (lockedTexture == null) {
            lockedTexture = new Texture(Gdx.files.internal("textures/locked.png"));
        }
        if (unlockedTexture == null) {
            unlockedTexture = new Texture(Gdx.files.internal("textures/unlocked.png"));
        }

        table.clear();
        table.setFillParent(true);
        table.pad(20);

        // Header
        Label title = new Label("Achievements", game.getSkin());
        title.setFontScale(1.5f);
        title.setAlignment(Align.center);
        table.add(title).padBottom(20).top().center().row();

        // --- List Area ---
        Table listTable = new Table();
        listTable.top();

        for (Achievement a : game.getAchievementManager().getAchievements()) {
            // Row Container
            Table row = new Table();
            row.setBackground(game.getSkin().newDrawable("white", new Color(0, 0, 0, 0.5f))); // Semi-transparent background

            // Icon Stack
            Stack iconStack = new Stack();
            
            // Background for icon (Green if unlocked)
            Image iconBg = new Image(game.getSkin().newDrawable("white"));
            if (a.isUnlocked()) {
                iconBg.setColor(Color.GREEN);
            } else {
                iconBg.setColor(Color.DARK_GRAY);
            }
            iconStack.add(iconBg);

            // The Lock Image
            Image lockImage = new Image(a.isUnlocked() ? unlockedTexture : lockedTexture);
            iconStack.add(lockImage);

            row.add(iconStack).size(64, 64).pad(10);

            // Text Info
            Table infoTable = new Table();
            infoTable.left();
            
            Label nameLabel = new Label(a.getTitle(), game.getSkin());
            nameLabel.setFontScale(1.1f);
            if (a.isUnlocked()) nameLabel.setColor(Color.GOLD);
            
            Label descLabel = new Label(a.getDescription(), game.getSkin());
            descLabel.setWrap(true);
            descLabel.setFontScale(0.8f);

            infoTable.add(nameLabel).left().row();
            infoTable.add(descLabel).left().width(400).row();
            
            // Progress if applicable
            if (a.getTargetValue() > 1 && !a.isUnlocked()) {
                Label progLabel = new Label("Progress: " + a.getCurrentValue() + "/" + a.getTargetValue(), game.getSkin());
                progLabel.setColor(Color.LIGHT_GRAY);
                infoTable.add(progLabel).left().padTop(5);
            }

            row.add(infoTable).expandX().fillX().padLeft(15);

            // Add row to list
            listTable.add(row).expandX().fillX().padBottom(10).row();
        }

        ScrollPane scrollPane = new ScrollPane(listTable, game.getSkin());
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false); // Disable X scrolling

        table.add(scrollPane).expand().fill().padBottom(20).row();

        // Back Button
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backButton).width(200).bottom();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (lockedTexture != null) lockedTexture.dispose();
        if (unlockedTexture != null) unlockedTexture.dispose();
    }
}

