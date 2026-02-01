package de.tum.cit.fop.maze.game.dialog;

/**
 * Data class representing a single dialog step in a tutorial or message
 * sequence.
 */
public class DialogData {
    private final String title;
    private final String message;
    private final String imagePath;
    private final DialogType type;
    private final String[] buttonLabels;

    /**
     * Creates a dialog with all options.
     *
     * @param title        Header text for the dialog
     * @param message      Body text (supports multi-line with \n)
     * @param imagePath    Optional path to an image/icon (null for no image)
     * @param type         Visual style of the dialog
     * @param buttonLabels Custom button labels (null uses defaults)
     */
    public DialogData(String title, String message, String imagePath, DialogType type, String[] buttonLabels) {
        this.title = title;
        this.message = message;
        this.imagePath = imagePath;
        this.type = type != null ? type : DialogType.INFO;
        this.buttonLabels = buttonLabels != null ? buttonLabels : new String[] { "Next" };
    }

    /**
     * Creates a simple info dialog with default styling.
     */
    public DialogData(String title, String message) {
        this(title, message, null, DialogType.INFO, null);
    }

    /**
     * Creates a dialog with a specific type.
     */
    public DialogData(String title, String message, DialogType type) {
        this(title, message, null, type, null);
    }

    /**
     * Creates a dialog with an image.
     */
    public DialogData(String title, String message, String imagePath) {
        this(title, message, imagePath, DialogType.INFO, null);
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getImagePath() {
        return imagePath;
    }

    public DialogType getType() {
        return type;
    }

    public String[] getButtonLabels() {
        return buttonLabels;
    }

    public boolean hasImage() {
        return imagePath != null && !imagePath.isEmpty();
    }

    /**
     * Builder class for creating DialogData instances.
     */
    public static class Builder {
        private String title = "";
        private String message = "";
        private String imagePath = null;
        private DialogType type = DialogType.INFO;
        private String[] buttonLabels = null;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder image(String imagePath) {
            this.imagePath = imagePath;
            return this;
        }

        public Builder type(DialogType type) {
            this.type = type;
            return this;
        }

        public Builder buttons(String... labels) {
            this.buttonLabels = labels;
            return this;
        }

        public DialogData build() {
            return new DialogData(title, message, imagePath, type, buttonLabels);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
