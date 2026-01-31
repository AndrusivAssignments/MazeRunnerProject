package de.tum.cit.fop.maze.game.dialog;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages tutorial sequences, tracking which have been shown and providing
 * access to predefined tutorials.
 */
public class TutorialManager {
    private static final String PREFS_NAME = "MazeRunnerTutorials";
    private static final String SEEN_PREFIX = "seen_";

    private final Map<String, DialogSequence> sequences;
    private final Preferences prefs;
    private DialogSequence activeSequence;
    private Runnable onSequenceComplete;

    public TutorialManager() {
        this.sequences = new HashMap<>();
        this.prefs = Gdx.app.getPreferences(PREFS_NAME);
        registerBuiltInTutorials();
    }

    /**
     * Registers all built-in tutorial sequences.
     */
    private void registerBuiltInTutorials() {
        // Controls Tutorial
        registerSequence(DialogSequence.builder("controls")
                .addDialog("Welcome!",
                        "Welcome to Maze Runner!\n\nLet's learn the basics of how to play.",
                        DialogType.INFO)
                .addDialog("Movement",
                        "Use WASD or Arrow Keys to move your character.\n\n" +
                                "W/↑ = Up\nS/↓ = Down\nA/← = Left\nD/→ = Right",
                        DialogType.TIP)
                .addDialog("Sprinting",
                        "Hold SHIFT while moving to sprint!\n\n" +
                                "Sprinting uses stamina, so watch your stamina bar.",
                        DialogType.TIP)
                .addDialog("Attacking",
                        "Press SPACE or Left Click to attack enemies.\n\n" +
                                "Timing is key - attack before they get too close!",
                        DialogType.WARNING)
                .build());

        // Objectives Tutorial
        registerSequence(DialogSequence.builder("objectives")
                .addDialog("Your Mission",
                        "Each level has objectives you must complete.\n\n" +
                                "Check the objectives panel in the top-right corner.",
                        DialogType.OBJECTIVE)
                .addDialog("Collecting Items",
                        "Look for items scattered around the maze:\n\n" +
                                "• Apples - Restore health\n" +
                                "• Keys - Open locked doors\n" +
                                "• Letters/Codes - Complete objectives",
                        DialogType.INFO)
                .addDialog("Finding the Exit",
                        "Once all objectives are complete, find the exit!\n\n" +
                                "The exit will be highlighted when available.",
                        DialogType.TIP)
                .build());

        // Combat Tutorial
        registerSequence(DialogSequence.builder("combat")
                .addDialog("Enemies",
                        "Beware of enemies patrolling the maze!\n\n" +
                                "They will chase you if you get too close.",
                        DialogType.WARNING)
                .addDialog("Taking Damage",
                        "Getting hit by enemies increases your stress.\n\n" +
                                "High stress = Low health. Keep calm!",
                        DialogType.WARNING)
                .addDialog("Power-Ups",
                        "Find power-ups to help you:\n\n" +
                                "• Shield - Temporary invincibility\n" +
                                "• HP - Reduces stress",
                        DialogType.TIP)
                .build());

        // Inventory Tutorial
        registerSequence(DialogSequence.builder("inventory")
                .addDialog("Inventory",
                        "Press I or TAB to view your inventory.\n\n" +
                                "Here you can see collected items and keys.",
                        DialogType.INFO)
                .addDialog("Keys & Doors",
                        "Keys are used to open locked doors.\n\n" +
                                "Walk up to a door while holding a key to unlock it.",
                        DialogType.TIP)
                .build());
    }

    /**
     * Registers a custom dialog sequence.
     */
    public void registerSequence(DialogSequence sequence) {
        sequences.put(sequence.getId(), sequence);
    }

    /**
     * Gets a sequence by ID.
     */
    public DialogSequence getSequence(String id) {
        return sequences.get(id);
    }

    /**
     * Shows a tutorial if it hasn't been seen before.
     *
     * @param id The tutorial ID
     * @return true if the tutorial was started, false if already seen
     */
    public boolean showTutorialIfNotSeen(String id) {
        if (hasSeenTutorial(id)) {
            return false;
        }
        return startTutorial(id);
    }

    /**
     * Forces a tutorial to show regardless of seen status.
     */
    public boolean forceShowTutorial(String id) {
        return startTutorial(id);
    }

    /**
     * Starts a tutorial sequence.
     */
    private boolean startTutorial(String id) {
        DialogSequence sequence = sequences.get(id);
        if (sequence == null) {
            Gdx.app.log("TutorialManager", "Unknown tutorial: " + id);
            return false;
        }
        sequence.reset();
        activeSequence = sequence;
        return true;
    }

    /**
     * Checks if a tutorial has been seen.
     */
    public boolean hasSeenTutorial(String id) {
        return prefs.getBoolean(SEEN_PREFIX + id, false);
    }

    /**
     * Marks a tutorial as seen.
     */
    public void markAsSeen(String id) {
        prefs.putBoolean(SEEN_PREFIX + id, true);
        prefs.flush();
    }

    /**
     * Clears all tutorial progress (for testing/debug).
     */
    public void resetAllProgress() {
        prefs.clear();
        prefs.flush();
    }

    /**
     * Returns the currently active sequence, if any.
     */
    public DialogSequence getActiveSequence() {
        return activeSequence;
    }

    /**
     * Returns true if a tutorial is currently active.
     */
    public boolean isTutorialActive() {
        return activeSequence != null && !activeSequence.isComplete();
    }

    /**
     * Advances to the next dialog in the active sequence.
     *
     * @return The next dialog, or null if complete
     */
    public DialogData nextDialog() {
        if (activeSequence == null)
            return null;

        DialogData next = activeSequence.next();
        if (next == null) {
            completeTutorial();
        }
        return next;
    }

    /**
     * Gets the current dialog in the active sequence.
     */
    public DialogData getCurrentDialog() {
        return activeSequence != null ? activeSequence.current() : null;
    }

    /**
     * Skips the current tutorial.
     */
    public void skipTutorial() {
        if (activeSequence != null) {
            activeSequence.skip();
            completeTutorial();
        }
    }

    /**
     * Called when a tutorial is complete or skipped.
     */
    private void completeTutorial() {
        if (activeSequence != null) {
            markAsSeen(activeSequence.getId());
            activeSequence = null;
            if (onSequenceComplete != null) {
                onSequenceComplete.run();
            }
        }
    }

    /**
     * Sets a callback for when a tutorial sequence completes.
     */
    public void setOnSequenceComplete(Runnable callback) {
        this.onSequenceComplete = callback;
    }
}
