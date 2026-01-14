package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class VictoryScreen extends BaseScreen {

    public VictoryScreen(MazeRunnerGame game) {
        super(game);
        if (backgroundTexture != null) backgroundTexture.dispose();
        backgroundTexture = new Texture(Gdx.files.internal("textures/victory.jpg"));
    }

    @Override
    protected void createUI() {
        Label title = new Label("VICTORY!", game.getSkin());
        title.setFontScale(2.0f);
        table.add(title).padBottom(50).row();

        Label message = new Label("You escaped the maze!", game.getSkin());
        table.add(message).padBottom(30).row();

        TextButton nextLevelButton = new TextButton("Select Level", game.getSkin());
        table.add(nextLevelButton).width(300).padBottom(20).row();
        nextLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelScreen();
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
