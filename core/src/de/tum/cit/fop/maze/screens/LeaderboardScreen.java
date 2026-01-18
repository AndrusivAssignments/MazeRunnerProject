package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.leaderboard.HighScore;

public class LeaderboardScreen extends BaseScreen {

    public LeaderboardScreen(MazeRunnerGame game) {
        super(game);
    }

    @Override
    protected void createUI() {
        Gdx.app.log("LeaderboardScreen", "createUI called");
        try {
            table.clear();
            table.setFillParent(true);

            Label title = new Label("Leaderboard", game.getSkin());
            title.setFontScale(1.2f);
            table.add(title).padBottom(30).row();

            // Header Row
            Table headerTable = new Table(game.getSkin());
            Label rankLabel = new Label("Rank", game.getSkin());
            rankLabel.setFontScale(0.75f);
            Label nameLabel = new Label("Name", game.getSkin());
            nameLabel.setFontScale(0.75f);
            Label scoreLabel = new Label("Score", game.getSkin());
            scoreLabel.setFontScale(0.75f);
            Label timeLabel = new Label("Time survived", game.getSkin());
            timeLabel.setFontScale(0.75f);
            headerTable.add(rankLabel).width(80).padRight(10);
            headerTable.add(nameLabel).width(200).padRight(10);
            headerTable.add(scoreLabel).width(100).padRight(10);
            headerTable.add(timeLabel).width(120);

            table.add(headerTable).padBottom(10).row();

            // Scrollable List
            Table listTable = new Table(game.getSkin());
            listTable.top();

            if (game.getLeaderboardManager() == null) {
                Gdx.app.error("LeaderboardScreen", "LeaderboardManager is null!");
                table.add(new Label("Error: Leaderboard Manager is null", game.getSkin())).row();
                return;
            }

            int rank = 1;
            for (HighScore score : game.getLeaderboardManager().getHighScores()) {
                listTable.add(new Label(String.valueOf(rank++), game.getSkin())).width(80).padRight(10).align(Align.center);
                listTable.add(new Label(score.getName(), game.getSkin())).width(200).padRight(10).align(Align.left);
                listTable.add(new Label(String.valueOf(score.getScore()), game.getSkin())).width(100).padRight(10).align(Align.left);

                // Format time
                int minutes = (int) score.getSurvivalTime() / 60;
                int seconds = (int) score.getSurvivalTime() % 60;
                String timeStr = String.format("%02d:%02d", minutes, seconds);

                listTable.add(new Label(timeStr, game.getSkin())).width(120).align(Align.left);
                listTable.row().padBottom(5);
            }

            ScrollPane scrollPane = new ScrollPane(listTable, game.getSkin());
            scrollPane.setFadeScrollBars(false);

            table.add(scrollPane).width(600).height(400).padBottom(20).row();

            TextButton backButton = new TextButton("Back", game.getSkin());
            backButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToMenu();
                }
            });
            table.add(backButton).width(200);
        } catch (Exception e) {
            Gdx.app.error("LeaderboardScreen", "Error in createUI", e);
        }
    }
}
