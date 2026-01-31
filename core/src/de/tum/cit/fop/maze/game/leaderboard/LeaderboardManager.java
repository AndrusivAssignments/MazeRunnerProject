package de.tum.cit.fop.maze.game.leaderboard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardManager {
    private static final String PREFS_NAME = "MazeRunnerLeaderboard";
    private static final String KEY_SCORES = "highScores";
    private static final int MAX_SCORES = 10;

    private ArrayList<HighScore> highScores;

    public LeaderboardManager() {
        highScores = new ArrayList<>();
        loadScores();
    }

    @SuppressWarnings("unchecked")
    private void loadScores() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        String scoresJson = prefs.getString(KEY_SCORES, "[]");
        Gdx.app.log("LeaderboardManager", "Loading scores: " + scoresJson);

        Json json = new Json();
        try {
            highScores = json.fromJson(ArrayList.class, HighScore.class, scoresJson);
            if (highScores == null) {
                highScores = new ArrayList<>();
            }
        } catch (Exception e) {
            Gdx.app.error("LeaderboardManager", "Error loading scores", e);
            highScores = new ArrayList<>();
        }
        Collections.sort(highScores);
    }

    public void saveScores() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        Json json = new Json();
        String scoresJson = json.toJson(highScores);
        prefs.putString(KEY_SCORES, scoresJson);
        prefs.flush();
    }

    public void addScore(HighScore score) {
        highScores.add(score);
        Collections.sort(highScores);

        if (highScores.size() > MAX_SCORES) {
            highScores.remove(highScores.size() - 1);
        }

        saveScores();
    }

    public List<HighScore> getHighScores() {
        return Collections.unmodifiableList(highScores);
    }

    public void clearScores() {
        highScores.clear();
        saveScores();
        Gdx.app.log("LeaderboardManager", "All scores cleared");
    }

    public boolean isHighScore(int score) {
        if (highScores.size() < MAX_SCORES)
            return true;
        return score > highScores.get(highScores.size() - 1).getScore();
    }
}
