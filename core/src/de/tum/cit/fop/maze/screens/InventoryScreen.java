package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.entities.Collectible;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

/**
 * Screen for managing and viewing the player's inventory.
 * Also allows selling items for XP.
 */
public class InventoryScreen implements Screen {

    private final Stage stage;
    private final MazeRunnerGame game;
    private Texture backgroundTexture;
    private Texture frameTexture; // Texture for the frame background

    private Label applesLabel, teddiesLabel, lettersLabel, codesLabel;
    private Label xpLabel;

    /**
     * Constructor for InventoryScreen.
     *
     * @param game The main game instance.
     */
    public InventoryScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        backgroundTexture = new Texture(Gdx.files.internal("screens/inventory_background.jpg"));
        
        // Create 1x1 brownish semi-transparent pixel
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.6f, 0.4f, 0.2f, 0.85f); // Brownish with transparency
        pixmap.fill();
        frameTexture = new Texture(pixmap);
        pixmap.dispose();

        buildUI();
    }

    /**
     * Builds the inventory UI layout.
     */
    private void buildUI() {
        stage.clear();
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.center();
        stage.addActor(mainTable);

        // Inner frame table
        Table frameTable = new Table();
        frameTable.setBackground(new TextureRegionDrawable(new TextureRegion(frameTexture)));
        frameTable.pad(40); // Padding inside the frame
        
        mainTable.add(frameTable); // Add frame to main table (centered by default)

        // Title
        frameTable.add(new Label("Inventory", game.getSkin())).padBottom(30).colspan(3).row();

        // XP Display
        xpLabel = new Label("XP: " + game.getSkillManager().getTotalXP(), game.getSkin());
        frameTable.add(xpLabel).colspan(3).padBottom(20).row();

        // Get global inventory
        int[] inv = game.getGlobalInventory();

        // Apple Row
        applesLabel = new Label("Apples: " + inv[0], game.getSkin());
        TextButton sellApples = new TextButton("Sell (1000 XP each)", game.getSkin());
        sellApples.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.sellGlobalItem(Collectible.Type.APPLE, 1);
                refreshUI();
            }
        });
        frameTable.add(applesLabel).padRight(20);
        frameTable.add(sellApples).row();

        // Teddy Row
        teddiesLabel = new Label("Teddies: " + inv[1], game.getSkin());
        TextButton sellTeddies = new TextButton("Sell (5000 XP each)", game.getSkin());
        sellTeddies.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.sellGlobalItem(Collectible.Type.TEDDY, 1);
                refreshUI();
            }
        });
        frameTable.add(teddiesLabel).padRight(20).padTop(10);
        frameTable.add(sellTeddies).padTop(10).row();

        // Letter Row
        lettersLabel = new Label("Letters: " + inv[2], game.getSkin());
        TextButton sellLetters = new TextButton("Sell (3000 XP each)", game.getSkin());
        sellLetters.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.sellGlobalItem(Collectible.Type.LETTER, 1);
                refreshUI();
            }
        });
        frameTable.add(lettersLabel).padRight(20).padTop(10);
        frameTable.add(sellLetters).padTop(10).row();

        // Code Row
        codesLabel = new Label("Codes: " + inv[3], game.getSkin());
        TextButton sellCodes = new TextButton("Sell (4000 XP each)", game.getSkin());
        sellCodes.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.sellGlobalItem(Collectible.Type.CODE, 1);
                refreshUI();
            }
        });
        frameTable.add(codesLabel).padRight(20).padTop(10);
        frameTable.add(sellCodes).padTop(10).row();

        // Back Button
        TextButton backButton = new TextButton("Back", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        frameTable.add(backButton).colspan(3).padTop(40);
    }

    /**
     * Refreshes the inventory display and XP label.
     */
    private void refreshUI() {
        int[] inv = game.getGlobalInventory();
        applesLabel.setText("Apples: " + inv[0]);
        teddiesLabel.setText("Teddies: " + inv[1]);
        lettersLabel.setText("Letters: " + inv[2]);
        codesLabel.setText("Codes: " + inv[3]);
        xpLabel.setText("XP: " + game.getSkillManager().getTotalXP());
    }

    /**
     * Renders the screen.
     *
     * @param delta Time since last render.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        stage.act(delta);
        stage.draw();
    }

    /**
     * Called when the screen is resized.
     *
     * @param width  The new width.
     * @param height The new height.
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Called when this screen becomes the current screen.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        refreshUI();
    }

    /**
     * Called when this screen is no longer the current screen.
     */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Disposes of the screen assets.
     */
    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        if (frameTexture != null) frameTexture.dispose();
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}
}