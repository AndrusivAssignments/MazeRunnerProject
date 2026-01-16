package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.achievements.Achievement;

public class AchievementsScreen extends BaseScreen {

    public AchievementsScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        Label title = new Label("Achievements", game.getSkin());
        table.add(title).padBottom(40).row();

        // Create a table for the list of achievements
        Table achievementsTable = new Table();
        achievementsTable.top();

        for (Achievement a : game.getAchievementManager().getAchievements()) {
            // Achievement Item Container
            Table itemTable = new Table(game.getSkin());
            itemTable.setBackground(game.getSkin().getDrawable("button")); // Use button background for panel look
            itemTable.pad(10);

            String statusText = a.isUnlocked() ? "[UNLOCKED]" : "[LOCKED]";
            String color = a.isUnlocked() ? "white" : "gray"; // Assume gray font exists or just use dim

            Label nameLabel = new Label(a.getTitle(), game.getSkin()); // Use default font
            if (!a.isUnlocked()) {
                nameLabel.setColor(0.7f, 0.7f, 0.7f, 1f);
            }
            
            Label descLabel = new Label(a.getDescription(), game.getSkin());
            descLabel.setFontScale(0.8f);
            descLabel.setWrap(true);

            Label statusLabel = new Label(statusText, game.getSkin());
            statusLabel.setAlignment(Align.right);
            if (a.isUnlocked()) {
                statusLabel.setColor(0f, 1f, 0f, 1f);
            } else {
                statusLabel.setColor(1f, 0f, 0f, 1f);
            }

            // Progress (if not unlocked and not boolean)
            if (!a.isUnlocked() && a.getTargetValue() > 1) {
                Label progressLabel = new Label(a.getCurrentValue() + " / " + a.getTargetValue(), game.getSkin());
                progressLabel.setFontScale(0.8f);
                itemTable.add(nameLabel).expandX().left();
                itemTable.add(progressLabel).right().row();
            } else {
                itemTable.add(nameLabel).expandX().left().colspan(2).row();
            }
            
            itemTable.add(descLabel).expandX().fillX().left().padTop(5).colspan(2).row();
            itemTable.add(statusLabel).expandX().right().padTop(5).colspan(2);

            achievementsTable.add(itemTable).width(500).padBottom(10).row();
        }

        ScrollPane scrollPane = new ScrollPane(achievementsTable, game.getSkin());
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false); // Disable horizontal scrolling

        // Add scroll pane to main table
        table.add(scrollPane).width(550).height(400).padBottom(20).row();

        TextButton backButton = new TextButton("Back", game.getSkin());
        table.add(backButton).width(300);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }
}
