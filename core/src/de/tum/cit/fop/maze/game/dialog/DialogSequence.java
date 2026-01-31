package de.tum.cit.fop.maze.game.dialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Container for a series of related dialogs that form a tutorial or story
 * sequence.
 */
public class DialogSequence {
    private final String id;
    private final List<DialogData> dialogs;
    private int currentIndex;
    private boolean completed;

    /**
     * Creates a new dialog sequence.
     *
     * @param id      Unique identifier for this sequence
     * @param dialogs List of dialogs in order
     */
    public DialogSequence(String id, List<DialogData> dialogs) {
        this.id = id;
        this.dialogs = new ArrayList<>(dialogs);
        this.currentIndex = 0;
        this.completed = false;
    }

    /**
     * Creates a new dialog sequence from varargs.
     */
    public DialogSequence(String id, DialogData... dialogs) {
        this(id, Arrays.asList(dialogs));
    }

    /**
     * Returns the unique identifier of this sequence.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the current dialog.
     */
    public DialogData current() {
        if (currentIndex >= 0 && currentIndex < dialogs.size()) {
            return dialogs.get(currentIndex);
        }
        return null;
    }

    /**
     * Advances to the next dialog and returns it.
     *
     * @return The next dialog, or null if sequence is complete
     */
    public DialogData next() {
        if (hasNext()) {
            currentIndex++;
            return current();
        }
        completed = true;
        return null;
    }

    /**
     * Goes back to the previous dialog.
     *
     * @return The previous dialog, or null if at the beginning
     */
    public DialogData previous() {
        if (hasPrevious()) {
            currentIndex--;
            return current();
        }
        return null;
    }

    /**
     * Returns true if there are more dialogs after the current one.
     */
    public boolean hasNext() {
        return currentIndex < dialogs.size() - 1;
    }

    /**
     * Returns true if there are dialogs before the current one.
     */
    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    /**
     * Returns true if the sequence has been fully viewed.
     */
    public boolean isComplete() {
        return completed || currentIndex >= dialogs.size();
    }

    /**
     * Resets the sequence to the beginning.
     */
    public void reset() {
        currentIndex = 0;
        completed = false;
    }

    /**
     * Returns the current position in the sequence (0-indexed).
     */
    public int getCurrentIndex() {
        return currentIndex;
    }

    /**
     * Returns the total number of dialogs in the sequence.
     */
    public int getSize() {
        return dialogs.size();
    }

    /**
     * Returns formatted progress string like "1/5".
     */
    public String getProgressString() {
        return (currentIndex + 1) + "/" + dialogs.size();
    }

    /**
     * Marks the sequence as complete without viewing all dialogs (for skip).
     */
    public void skip() {
        completed = true;
        currentIndex = dialogs.size();
    }

    /**
     * Builder class for creating dialog sequences fluently.
     */
    public static class Builder {
        private final String id;
        private final List<DialogData> dialogs = new ArrayList<>();

        public Builder(String id) {
            this.id = id;
        }

        public Builder addDialog(DialogData dialog) {
            dialogs.add(dialog);
            return this;
        }

        public Builder addDialog(String title, String message) {
            dialogs.add(new DialogData(title, message));
            return this;
        }

        public Builder addDialog(String title, String message, DialogType type) {
            dialogs.add(new DialogData(title, message, type));
            return this;
        }

        public DialogSequence build() {
            return new DialogSequence(id, dialogs);
        }
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }
}
