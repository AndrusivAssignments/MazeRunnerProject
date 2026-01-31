package de.tum.cit.fop.maze.game.dialog;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * Overlay UI component for displaying dialog boxes on top of the game.
 */
public class DialogOverlay implements Disposable {
    private final Stage stage;
    private final Skin skin;
    private final ShapeRenderer shapeRenderer;

    private Window dialogWindow;
    private Label titleLabel;
    private Label messageLabel;
    private Label progressLabel;
    private Image dialogImage;
    private Table buttonTable;

    private DialogData currentDialog;
    private TutorialManager tutorialManager;
    private Runnable onComplete;
    private Runnable onSkip;

    private boolean visible = false;
    private float fadeAlpha = 0f;
    private static final float FADE_DURATION = 0.2f;

    public DialogOverlay(SpriteBatch batch, Skin skin) {
        this.skin = skin;
        this.stage = new Stage(new ScreenViewport(), batch);
        this.shapeRenderer = new ShapeRenderer();

        createDialogWindow();
    }

    private void createDialogWindow() {
        dialogWindow = new Window("", skin);
        dialogWindow.setModal(true);
        dialogWindow.setMovable(false);
        dialogWindow.setResizable(false);
        dialogWindow.pad(20);

        // Title
        titleLabel = new Label("", skin);
        titleLabel.setFontScale(1.2f);
        titleLabel.setAlignment(Align.center);

        // Progress indicator
        progressLabel = new Label("", skin);
        progressLabel.setFontScale(0.8f);
        progressLabel.setColor(Color.LIGHT_GRAY);

        // Image (optional)
        dialogImage = new Image();
        dialogImage.setVisible(false);

        // Message
        messageLabel = new Label("", skin);
        messageLabel.setWrap(true);
        messageLabel.setAlignment(Align.topLeft);

        // Button table
        buttonTable = new Table();

        // Layout
        Table contentTable = new Table();
        contentTable.defaults().pad(10);

        Table headerTable = new Table();
        headerTable.add(titleLabel).expandX().fillX();
        headerTable.add(progressLabel).right();

        contentTable.add(headerTable).expandX().fillX().colspan(2).row();
        contentTable.add(dialogImage).size(64, 64).padRight(15);
        contentTable.add(messageLabel).width(350).expandY().fillY().row();
        contentTable.add(buttonTable).colspan(2).padTop(20).right();

        dialogWindow.add(contentTable).expand().fill();

        // Initially hidden
        dialogWindow.setVisible(false);
        stage.addActor(dialogWindow);
    }

    /**
     * Shows a dialog from the TutorialManager.
     */
    public void showTutorial(TutorialManager manager) {
        this.tutorialManager = manager;
        DialogData dialog = manager.getCurrentDialog();
        if (dialog != null) {
            show(dialog);
            updateProgress();
        }
    }

    /**
     * Shows a single dialog.
     */
    public void show(DialogData dialog) {
        this.currentDialog = dialog;

        // Update content
        titleLabel.setText(dialog.getTitle());
        messageLabel.setText(dialog.getMessage());

        // Style based on type
        applyTypeStyle(dialog.getType());

        // Image
        if (dialog.hasImage()) {
            try {
                Texture tex = new Texture(Gdx.files.internal(dialog.getImagePath()));
                dialogImage.setDrawable(new Image(tex).getDrawable());
                dialogImage.setVisible(true);
            } catch (Exception e) {
                dialogImage.setVisible(false);
            }
        } else {
            dialogImage.setVisible(false);
        }

        // Buttons
        updateButtons(dialog);

        // Position and show
        dialogWindow.pack();
        dialogWindow.setSize(Math.max(450, dialogWindow.getWidth()), dialogWindow.getHeight());
        centerDialog();

        visible = true;
        dialogWindow.setVisible(true);
        dialogWindow.getColor().a = 0;
        dialogWindow.addAction(Actions.fadeIn(FADE_DURATION));

        Gdx.input.setInputProcessor(stage);
    }

    private void applyTypeStyle(DialogType type) {
        Color titleColor;
        switch (type) {
            case WARNING:
                titleColor = new Color(1f, 0.6f, 0.2f, 1f); // Orange
                break;
            case TIP:
                titleColor = new Color(0.4f, 0.9f, 0.4f, 1f); // Green
                break;
            case OBJECTIVE:
                titleColor = new Color(0.4f, 0.7f, 1f, 1f); // Blue
                break;
            default:
                titleColor = Color.WHITE;
        }
        titleLabel.setColor(titleColor);
    }

    private void updateButtons(DialogData dialog) {
        buttonTable.clear();

        String[] labels = dialog.getButtonLabels();

        // Skip button (if in a sequence)
        if (tutorialManager != null && tutorialManager.getActiveSequence() != null) {
            TextButton skipBtn = new TextButton("Skip Tutorial", skin);
            skipBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    skipTutorial();
                }
            });
            buttonTable.add(skipBtn).padRight(20);
        }

        // Main button(s)
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextButton btn = new TextButton(labels[i], skin);
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onButtonClick(index);
                }
            });
            buttonTable.add(btn).minWidth(100).padLeft(10);
        }
    }

    private void updateProgress() {
        if (tutorialManager != null && tutorialManager.getActiveSequence() != null) {
            progressLabel.setText(tutorialManager.getActiveSequence().getProgressString());
        } else {
            progressLabel.setText("");
        }
    }

    private void onButtonClick(int buttonIndex) {
        if (tutorialManager != null && tutorialManager.isTutorialActive()) {
            // Advance to next dialog
            DialogData next = tutorialManager.nextDialog();
            if (next != null) {
                show(next);
                updateProgress();
            } else {
                hide();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        } else {
            hide();
            if (onComplete != null) {
                onComplete.run();
            }
        }
    }

    private void skipTutorial() {
        if (tutorialManager != null) {
            tutorialManager.skipTutorial();
        }
        hide();
        if (onSkip != null) {
            onSkip.run();
        } else if (onComplete != null) {
            onComplete.run();
        }
    }

    /**
     * Hides the dialog overlay.
     */
    public void hide() {
        visible = false;
        dialogWindow.addAction(Actions.sequence(
                Actions.fadeOut(FADE_DURATION),
                Actions.run(() -> dialogWindow.setVisible(false))));
        currentDialog = null;
    }

    private void centerDialog() {
        dialogWindow.setPosition(
                (stage.getWidth() - dialogWindow.getWidth()) / 2,
                (stage.getHeight() - dialogWindow.getHeight()) / 2);
    }

    /**
     * Updates and renders the overlay.
     */
    public void render(float delta) {
        if (!visible && dialogWindow.getColor().a <= 0) {
            return;
        }

        // Handle keyboard input
        if (visible) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) ||
                    Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                onButtonClick(0);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                if (tutorialManager != null && tutorialManager.isTutorialActive()) {
                    skipTutorial();
                } else {
                    hide();
                }
            }
        }

        // Draw darkened background
        if (visible || dialogWindow.getColor().a > 0) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.6f * dialogWindow.getColor().a);
            shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // Draw stage
        stage.act(delta);
        stage.draw();
    }

    /**
     * Updates viewport on resize.
     */
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        if (dialogWindow.isVisible()) {
            centerDialog();
        }
    }

    /**
     * Returns true if the overlay is currently visible.
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * Sets a callback for when the dialog sequence completes.
     */
    public void setOnComplete(Runnable onComplete) {
        this.onComplete = onComplete;
    }

    /**
     * Sets a callback for when the tutorial is skipped.
     */
    public void setOnSkip(Runnable onSkip) {
        this.onSkip = onSkip;
    }

    /**
     * Returns the stage for input processing.
     */
    public Stage getStage() {
        return stage;
    }

    @Override
    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
    }
}
