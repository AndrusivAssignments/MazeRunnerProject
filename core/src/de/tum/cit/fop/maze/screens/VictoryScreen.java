package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class VictoryScreen implements Screen
{
    private final MazeRunnerGame game;
    private final Stage stage;
    private Texture backgroundTexture;
    private float spawnTimer=0;
    private Texture cheeseTexture;
    public VictoryScreen(MazeRunnerGame game)
    {
        this.game=game;
        this.stage = new Stage(new ScreenViewport());
        this.backgroundTexture = new Texture(Gdx.files.internal("textures/story-screen.png"));
        this.cheeseTexture= new Texture("textures/cheese.png");

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle label1Style = new Label.LabelStyle(game.getSkin().getFont("font"), Color.GOLD);
        Label titleLabel= new Label("VICTORY!",label1Style);
        titleLabel.setFontScale(2.5f);
        table.add(titleLabel).padBottom(50).row();

        TextButton nextButton = new TextButton("Play again",game.getSkin());
        table.add(nextButton).width(250).height(60).padBottom(10).row();

        TextButton menuButton = new TextButton("Main Menu", game.getSkin());
        table.add(menuButton).width(250).height(60);

        nextButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelScreen();
            }
        });

        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }

    @Override
    public void show()
    {
          Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta)
    {
        ScreenUtils.clear(0, 0, 0.2f, 1);
        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        spawnTimer+=delta;
        if(spawnTimer>0.08f)
        {
            stage.addActor(new FallingCheese(cheeseTexture));
            spawnTimer=0;
        }
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

    }

    @Override
    public void resize(int width, int height)
    {
       stage.getViewport().update(width, height,true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide()
    {
        Gdx.input.setInputProcessor(null);

    }

    @Override
    public void dispose()
    {
        stage.dispose();
        backgroundTexture.dispose();

    }
}
