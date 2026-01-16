package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class DebugScreen extends BaseScreen {

    public DebugScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        Label title = new Label("Debug: Select Screen", game.getSkin());
        table.add(title).padBottom(20).row();

        Table scrollTable = new Table();
        ScrollPane scrollPane = new ScrollPane(scrollTable, game.getSkin());
        scrollPane.setFadeScrollBars(false);
        
        table.add(scrollPane).width(400).height(400).row();
        
        TextButton backButton = new TextButton("Back to Menu", game.getSkin());
        table.add(backButton).width(300).padTop(20);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });

        // Add buttons for each screen
        addButton(scrollTable, "Menu Screen", () -> game.goToMenu());
        addButton(scrollTable, "Game Screen (Level 1)", () -> game.goToGame("maps/level-1.properties"));
        addButton(scrollTable, "Level Selection", () -> game.goToLevelScreen());
        addButton(scrollTable, "Settings", () -> game.goToSettings());
        addButton(scrollTable, "Achievements", () -> game.goToAchievements());
        addButton(scrollTable, "Endless Survival", () -> game.goToEndlessSurvival());
        addButton(scrollTable, "Pause Menu", () -> game.goToPauseMenu());
        addButton(scrollTable, "Victory Screen (Preview)", () -> game.showVictory(null, 0, 0f));
        addButton(scrollTable, "Game Over Screen (Preview)", () -> game.showGameOver(null));
        addButton(scrollTable, "Entry Screen", () -> game.setScreen(new EntryScreen(game)));
    }

    private void addButton(Table table, String text, Runnable action) {
        TextButton button = new TextButton(text, game.getSkin());
        table.add(button).width(350).padBottom(10).row();
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
    }
}
