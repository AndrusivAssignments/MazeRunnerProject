package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class GameOverScreen extends BaseScreen {
    private String mapPath;

    public GameOverScreen(MazeRunnerGame game, String mapPath) {
        super(game);
        this.mapPath = mapPath;
        if (backgroundTexture != null) backgroundTexture.dispose();
        backgroundTexture = new Texture(Gdx.files.internal("textures/GameOver.png"));
    }

    @Override
    protected void createUI() {
        Label title = new Label("GAME OVER", game.getSkin());
        title.setFontScale(2.0f);
        table.add(title).padBottom(50).row();

        TextButton restartButton = new TextButton("Restart Day", game.getSkin());
        table.add(restartButton).width(300).padBottom(20).row();
        restartButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (mapPath != null) {
                    game.goToGame(mapPath);
                } else {
                    game.goToLevelScreen();
                }
            }
        });

        TextButton menuButton = new TextButton("Main Menu", game.getSkin());
        table.add(menuButton).width(300).row();
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }
}
