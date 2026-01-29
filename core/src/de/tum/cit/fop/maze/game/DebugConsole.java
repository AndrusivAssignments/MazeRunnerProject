package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class DebugConsole implements Disposable {
    private Stage consoleStage;
    private TextField consoleInput;
    private boolean isConsoleOpen = false;
    private InputProcessor lastInputProcessor;
    private de.tum.cit.fop.maze.game.debug.CommandManager commandManager;
    private MazeRunnerGame game;

    public DebugConsole(SpriteBatch spriteBatch, Skin skin, MazeRunnerGame game) {
        this.game = game;
        this.commandManager = new de.tum.cit.fop.maze.game.debug.CommandManager();

        consoleStage = new Stage(new ScreenViewport(), spriteBatch);
        consoleInput = new TextField("", skin);
        consoleInput.setMessageText("Enter command...");
        consoleInput.setWidth(Gdx.graphics.getWidth());
        consoleInput.setPosition(0, Gdx.graphics.getHeight() - consoleInput.getHeight()); // Top of screen

        consoleInput.setTextFieldListener((textField, c) -> {
            if (c == '\r' || c == '\n') {
                String input = textField.getText();
                if (!input.trim().isEmpty()) {
                    commandManager.handleCommand(game, input);
                    textField.setText(""); // Clear input
                }
            }
        });

        consoleStage.addActor(consoleInput);
    }

    public void render() {
        // Check for toggle input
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
        consoleInput.setWidth(width);
        consoleInput.setPosition(0, height - consoleInput.getHeight());
    }

    private void toggleConsole() {
        isConsoleOpen = !isConsoleOpen;
        if (isConsoleOpen) {
            lastInputProcessor = Gdx.input.getInputProcessor();
            Gdx.input.setInputProcessor(consoleStage);
            consoleStage.setKeyboardFocus(consoleInput);
        } else {
            // Don't restore lastInputProcessor if screen changed while console was open
            // Instead, let the current screen's show() method handle it, or use null
            // The screen will restore its own input processor when it receives focus
            com.badlogic.gdx.Screen currentScreen = game.getScreen();
            if (currentScreen instanceof de.tum.cit.fop.maze.screens.BaseScreen) {
                // BaseScreen has a stage, trigger its show() to restore input processor
                currentScreen.show();
            } else if (currentScreen instanceof de.tum.cit.fop.maze.screens.GameScreen) {
                // GameScreen doesn't use scene2d, set to null
                Gdx.input.setInputProcessor(null);
            } else {
                // Fallback to last known processor
                Gdx.input.setInputProcessor(lastInputProcessor);
            }
            consoleInput.setText(""); // Clear input on close
        }
    }

    public boolean isOpen() {
        return isConsoleOpen;
    }

    @Override
    public void dispose() {
        consoleStage.dispose();
    }
}
