package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class DebugConsole implements Disposable {
    private Stage consoleStage;
    private TextField consoleInput;
    private Label outputLabel;
    private Table consoleTable;
    private boolean isConsoleOpen = false;
    private InputProcessor lastInputProcessor;
    private de.tum.cit.fop.maze.game.debug.CommandManager commandManager;
    private MazeRunnerGame game;
    private StringBuilder outputBuffer = new StringBuilder();
    private com.badlogic.gdx.graphics.Texture bgTexture;
    private com.badlogic.gdx.scenes.scene2d.ui.ScrollPane scrollPane;

    public DebugConsole(SpriteBatch spriteBatch, Skin skin, MazeRunnerGame game) {
        this.game = game;
        this.commandManager = new de.tum.cit.fop.maze.game.debug.CommandManager(this);

        consoleStage = new Stage(new ScreenViewport(), spriteBatch);

        // Create console layout
        consoleTable = new Table();
        consoleTable.setFillParent(true);
        consoleTable.top();

        // Create dark background
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.9f); // Darker background
        pixmap.fill();
        bgTexture = new com.badlogic.gdx.graphics.Texture(pixmap);
        pixmap.dispose();
        
        consoleTable.setBackground(new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(bgTexture)));

        // Input field
        consoleInput = new TextField("", skin);
        consoleInput.setMessageText("try help");
        consoleInput.addListener(new com.badlogic.gdx.scenes.scene2d.ui.TextTooltip("try help", skin));

        consoleInput.setTextFieldListener((textField, c) -> {
            if (c == '\r' || c == '\n') {
                String input = textField.getText();
                if (!input.trim().isEmpty()) {
                    appendOutput("> " + input);
                    commandManager.handleCommand(game, input);
                    textField.setText("");
                }
            }
        });

        // Output label for displaying command results
        outputLabel = new Label("", skin);
        outputLabel.setColor(Color.LIME); // Green messages
        outputLabel.setWrap(true);
        outputLabel.setAlignment(Align.topLeft);

        // ScrollPane for output
        scrollPane = new com.badlogic.gdx.scenes.scene2d.ui.ScrollPane(
                outputLabel, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false); // Disable horizontal scrolling
        
        // Make messages area darker (using same background or distinct?)
        // User asked for "messages area darker" too.
        // But the whole table is dark now.
        // Let's make the scrollPane standard, the table is the container.
        // If I background the table, the scrollPane sits on top.
        // If I want scrollPane darker, I can add background to it.
        // But 0.9f is already very dark.

        // Add to table
        consoleTable.add(consoleInput).fillX().expandX().height(60).row();
        consoleTable.add(scrollPane).fillX().expandX().height(600).pad(5);

        consoleStage.addActor(consoleTable);
    }

    /**
     * Append text to the console output display.
     */
    public void appendOutput(String text) {
        outputBuffer.append(text).append("\n");
        // Keep only last ~2000 characters to prevent overflow
        if (outputBuffer.length() > 2000) {
            outputBuffer.delete(0, outputBuffer.length() - 2000);
        }
        outputLabel.setText(outputBuffer.toString());
        Gdx.app.log("Console", text); // Also log for debugging

        // Auto-scroll to bottom
        Gdx.app.postRunnable(() -> {
            scrollPane.layout();
            scrollPane.setScrollPercentY(1f);
        });
    }

    /**
     * Clear the console output.
     */
    public void clearOutput() {
        outputBuffer.setLength(0);
        outputLabel.setText("");
    }

    public void render() {
        // Check for toggle input (Ctrl+C)
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)
                && (Gdx.input.isKeyPressed(Input.Keys.SYM) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT))) {
            toggleConsole();
        }

        if (isConsoleOpen) {
            consoleStage.act(Gdx.graphics.getDeltaTime());
            consoleStage.draw();
        }
    }

    public void resize(int width, int height) {
        consoleStage.getViewport().update(width, height, true);
    }

    private void toggleConsole() {
        isConsoleOpen = !isConsoleOpen;
        if (isConsoleOpen) {
            lastInputProcessor = Gdx.input.getInputProcessor();
            Gdx.input.setInputProcessor(consoleStage);
            consoleStage.setKeyboardFocus(consoleInput);
        } else {
            com.badlogic.gdx.Screen currentScreen = game.getScreen();
            if (currentScreen instanceof de.tum.cit.fop.maze.screens.BaseScreen) {
                currentScreen.show();
            } else if (currentScreen instanceof de.tum.cit.fop.maze.screens.GameScreen) {
                Gdx.input.setInputProcessor(null);
            } else {
                Gdx.input.setInputProcessor(lastInputProcessor);
            }
            consoleInput.setText("");
        }
    }

    public boolean isOpen() {
        return isConsoleOpen;
    }

    @Override
    public void dispose() {
        consoleStage.dispose();
        if (bgTexture != null) bgTexture.dispose();
    }
}
