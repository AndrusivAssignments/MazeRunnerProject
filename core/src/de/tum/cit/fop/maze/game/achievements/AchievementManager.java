package de.tum.cit.fop.maze.game.achievements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AchievementManager {
    private static final String PREFS_NAME = "MazeRunnerAchievements";
    private List<Achievement> achievements;
    private Map<String, Achievement> achievementMap;
    private Preferences prefs;

    public enum EventType {
        ENEMY_DEFEATED,
        LEVEL_COMPLETED
    }

    public static class LevelCompletionData {
        public float timeElapsed;
        public int currentHealth;
        public int maxHealth;
        public int enemiesDefeated;
        public int totalEnemies;
        public boolean staminaDepleted; // For "Prepared"

        public LevelCompletionData(float timeElapsed, int currentHealth, int maxHealth, int enemiesDefeated,
                int totalEnemies, boolean staminaDepleted) {
            this.timeElapsed = timeElapsed;
            this.currentHealth = currentHealth;
            this.maxHealth = maxHealth;
            this.enemiesDefeated = enemiesDefeated;
            this.totalEnemies = totalEnemies;
            this.staminaDepleted = staminaDepleted;
        }
    }

    public AchievementManager() {
        achievements = new ArrayList<>();
        achievementMap = new HashMap<>();
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        loadAchievements();
        loadProgress();
    }

    private void loadAchievements() {
        Json json = new Json();
        try {
            ArrayList<Achievement> loadedList = json.fromJson(ArrayList.class, Achievement.class,
                    Gdx.files.internal("achievements.json"));
            for (Achievement a : loadedList) {
                achievements.add(a);
                achievementMap.put(a.getId(), a);
            }
            Gdx.app.log("AchievementManager", "Loaded " + achievements.size() + " achievements.");
        } catch (Exception e) {
            Gdx.app.error("AchievementManager", "Error loading achievements.json", e);
        }
    }

    private void loadProgress() {
        for (Achievement a : achievements) {
            boolean unlocked = prefs.getBoolean(a.getId() + "_unlocked", false);
            int current = prefs.getInteger(a.getId() + "_current", 0);
            a.setUnlocked(unlocked);
            a.setCurrentValue(current);
        }
    }

    private void saveProgress(Achievement a) {
        prefs.putBoolean(a.getId() + "_unlocked", a.isUnlocked());
        prefs.putInteger(a.getId() + "_current", a.getCurrentValue());
        prefs.flush();
    }

    public void notifyEvent(EventType type, Object data) {
        switch (type) {
            case ENEMY_DEFEATED:
                handleEnemyDefeated();
                break;
            case LEVEL_COMPLETED:
                if (data instanceof LevelCompletionData) {
                    handleLevelCompleted((LevelCompletionData) data);
                }
                break;
        }
    }

    private void handleEnemyDefeated() {
        // "First Strike"
        unlockIfConditionMet("first_strike", 1, true);

        // "Hunter"
        Achievement hunter = achievementMap.get("hunter");
        if (hunter != null && !hunter.isUnlocked()) {
            hunter.setCurrentValue(hunter.getCurrentValue() + 1);
            if (hunter.getCurrentValue() >= hunter.getTargetValue()) {
                unlock(hunter);
            } else {
                saveProgress(hunter); // Save partial progress
            }
        }
    }

    private void handleLevelCompleted(LevelCompletionData data) {
        // "The Forest Is Quiet"
        if (data.enemiesDefeated >= data.totalEnemies && data.totalEnemies > 0) {
            unlockIfConditionMet("forest_quiet", 1, false);
        }

        // "Quick Feet"
        if (data.timeElapsed < 100) {
            unlockIfConditionMet("quick_feet", 1, false);
        }

        // "Close Call"
        // <= 10% health or just 1 life remaining
        float healthPercent = (float) data.currentHealth / (float) data.maxHealth;
        if (healthPercent <= 0.25f) { // 1/5 = 0.2. Using 0.25 to be safe.
            unlockIfConditionMet("close_call", 1, false);
        }

        // "Prepared"
        if (!data.staminaDepleted) {
            unlockIfConditionMet("prepared", 1, false);
        }
    }

    private void unlockIfConditionMet(String id, int increment, boolean incremental) {
        Achievement a = achievementMap.get(id);
        if (a != null && !a.isUnlocked()) {
            if (incremental) {
                a.setCurrentValue(a.getCurrentValue() + increment);
            } else {
                a.setCurrentValue(a.getTargetValue()); // Instant complete
            }

            if (a.getCurrentValue() >= a.getTargetValue()) {
                unlock(a);
            } else {
                saveProgress(a);
            }
        }
    }

    private void unlock(Achievement a) {
        a.setUnlocked(true);
        a.setCurrentValue(a.getTargetValue());
        saveProgress(a);
        Gdx.app.log("AchievementManager", "Unlocked: " + a.getTitle());
        // TODO: Show on-screen notification
    }

    public void reset() {
        for (Achievement a : achievements) {
            a.setUnlocked(false);
            a.setCurrentValue(0);
            saveProgress(a);
        }
        Gdx.app.log("AchievementManager", "All achievements reset");
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }
}
