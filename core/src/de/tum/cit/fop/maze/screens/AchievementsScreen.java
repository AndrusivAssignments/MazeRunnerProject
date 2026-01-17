package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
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
    private Label detailsTitle;
    private Label detailsDesc;
    private Label detailsProgress;
    private ShapeRenderer shapeRenderer;

    public AchievementsScreen(MazeRunnerGame game) {
        super(game);
        shapeRenderer = new ShapeRenderer();
    }

    @Override
    protected void createUI() {
        // Clear the default table setup from BaseScreen if needed, or just use 'table'
        table.clear();
        table.setFillParent(true);

        // Header
        Label title = new Label("Skill Tree", game.getSkin());
        title.setFontScale(1.5f);
        table.add(title).pad(20).top().row();

        // --- Tree Area ---
        Group treeGroup = new Group();
        
        // Build map and calc size
        float maxX = 0, maxY = 0;
        Map<String, Achievement> achievementMap = new HashMap<>();
        for(Achievement a : game.getAchievementManager().getAchievements()) {
            achievementMap.put(a.getId(), a);
            maxX = Math.max(maxX, a.getX());
            maxY = Math.max(maxY, a.getY());
        }
        treeGroup.setSize(Math.max(800, maxX + 100), Math.max(600, maxY + 100));

        // 1. Line Renderer Actor (Background connections)
        Actor lineRenderer = new Actor() {
            @Override
            public void draw(com.badlogic.gdx.graphics.g2d.Batch batch, float parentAlpha) {
                // End batch to use ShapeRenderer
                batch.end();
                
                // Sync matrices
                shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
                shapeRenderer.setTransformMatrix(batch.getTransformMatrix());
                
                Gdx.gl.glEnable(GL20.GL_BLEND);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                
                for (Achievement a : game.getAchievementManager().getAchievements()) {
                    if (a.getParentId() != null) {
                        Achievement parent = achievementMap.get(a.getParentId());
                        if (parent != null) {
                            // Logic for connection color
                            boolean bothUnlocked = a.isUnlocked() && parent.isUnlocked();
                            boolean parentUnlocked = parent.isUnlocked();
                            
                            if (bothUnlocked) {
                                shapeRenderer.setColor(Color.GOLD);
                            } else if (parentUnlocked) {
                                shapeRenderer.setColor(Color.DARK_GRAY); // Path available but not completed
                            } else {
                                shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f); // Deep gray
                            }
                            
                            // Coords relative to the Group (Actor's coordinate system)
                            // We need to account for this Actor's position (which is 0,0 inside treeGroup)
                            // and treeGroup's position is handled by transform matrix? 
                            // Yes, transform matrix usually handles parent transforms.
                            // BUT, we need to use getX() / getY() of this actor? No, just a.getX().
                            
                            float pX = getParent().getX() + parent.getX() + 32; // Offset by half node size
                            float pY = getParent().getY() + parent.getY() + 32;
                            float cX = getParent().getX() + a.getX() + 32;
                            float cY = getParent().getY() + a.getY() + 32;
                            
                            // WAIT: getParent().getX() inside a ScrollPane might be the scroll offset?
                            // No, Group inside ScrollPane doesn't move its X/Y usually, the ScrollPane view moves.
                            // However, using ShapeRenderer with batch matrix:
                            // The batch matrix is already set up for the current drawing context.
                            // If we use `batch.getTransformMatrix()`, it includes the ScrollPane's translation.
                            // So we should just use local coordinates (a.getX(), a.getY()) relative to the Group.
                            // We do NOT add getParent().getX().
                            
                            float pX_local = parent.getX() + 32;
                            float pY_local = parent.getY() + 32;
                            float cX_local = a.getX() + 32;
                            float cY_local = a.getY() + 32;

                            shapeRenderer.rectLine(pX_local, pY_local, cX_local, cY_local, 5f);
                        }
                    }
                }
                shapeRenderer.end();
                
                // Restart batch
                batch.begin();
            }
        };
        // Ensure lineRenderer covers the whole group area so it doesn't get culled if we had culling
        lineRenderer.setSize(treeGroup.getWidth(), treeGroup.getHeight());
        treeGroup.addActor(lineRenderer);

        // 2. Add Nodes
        for (Achievement a : game.getAchievementManager().getAchievements()) {
            TextButton node = new TextButton("", game.getSkin());
            
            // Visual feedback
            if (a.isUnlocked()) {
                node.setColor(Color.GOLD);
                node.setText("OK");
            } else {
                 // Check if reachable (parent unlocked)
                boolean reachable = true;
                if (a.getParentId() != null) {
                    Achievement p = achievementMap.get(a.getParentId());
                    if (p != null && !p.isUnlocked()) reachable = false;
                }
                
                if (reachable) {
                    node.setColor(Color.WHITE);
                    node.setText("?");
                } else {
                    node.setColor(Color.DARK_GRAY);
                    node.setText("X");
                }
            }
            
            node.setSize(64, 64);
            node.setPosition(a.getX(), a.getY());
            
            node.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    showDetails(a);
                }
            });
            
            // Label below node
            Label nameLabel = new Label(a.getTitle(), game.getSkin());
            nameLabel.setFontScale(0.7f);
            nameLabel.setWidth(120);
            nameLabel.setWrap(true);
            nameLabel.setAlignment(Align.center);
            nameLabel.setPosition(a.getX() - 28, a.getY() - 40); 
            
            treeGroup.addActor(node);
            treeGroup.addActor(nameLabel);
        }

        ScrollPane scrollPane = new ScrollPane(treeGroup, game.getSkin());
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(false, false); // Allow both
        
        table.add(scrollPane).expand().fill().row();

        // --- Details Panel ---
        Table detailsPanel = new Table(game.getSkin());
        detailsPanel.setBackground(game.getSkin().getDrawable("default-rect")); // Try to find a bg, or generic
        // Fallback if "default-rect" missing? Use "button" up/down
        try {
            detailsPanel.setBackground(game.getSkin().getDrawable("button"));
        } catch(Exception e) {}

        detailsTitle = new Label("Select a node...", game.getSkin());
        detailsTitle.setFontScale(1.1f);
        detailsTitle.setAlignment(Align.center);
        
        detailsDesc = new Label("", game.getSkin());
        detailsDesc.setWrap(true);
        detailsDesc.setAlignment(Align.center);
        
        detailsProgress = new Label("", game.getSkin());
        detailsProgress.setAlignment(Align.center);
        
        detailsPanel.add(detailsTitle).pad(5).row();
        detailsPanel.add(detailsDesc).width(600).pad(5).row();
        detailsPanel.add(detailsProgress).pad(5).row();
        
        table.add(detailsPanel).height(120).fillX().pad(10).row();

        // Back Button
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backButton).width(200).padBottom(20);
    }

    private void showDetails(Achievement a) {
        String status = a.isUnlocked() ? " [UNLOCKED]" : " [LOCKED]";
        detailsTitle.setText(a.getTitle() + status);
        detailsDesc.setText(a.getDescription());
        
        if (a.getTargetValue() > 1 && !a.isUnlocked()) {
            detailsProgress.setText("Progress: " + a.getCurrentValue() + " / " + a.getTargetValue());
        } else {
            detailsProgress.setText("");
        }
        
        if (a.isUnlocked()) {
            detailsTitle.setColor(Color.GOLD);
        } else {
            detailsTitle.setColor(Color.WHITE);
        }
    }
    
    @Override
    public void dispose() {
        super.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }
}