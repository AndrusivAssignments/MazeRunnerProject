package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;

import java.awt.*;
import java.awt.image.ImageObserver;
import java.awt.image.ImageProducer;

public class FallingCheese extends Image
{
    public FallingCheese(Texture texture)
    {
        super( new TextureRegionDrawable(new TextureRegion(texture)));

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float startX= MathUtils.random(0,screenWidth-32);

        this.setPosition(startX,screenHeight+50);
        this.setSize(32,32);
        this.setOrigin(Align.center);

        this.addAction(Actions.sequence
                (Actions.parallel
                (Actions.moveTo(startX+ MathUtils.random(-50,50),-100,MathUtils.random(2f,4f)),
                        Actions.rotateBy(MathUtils.random(360,720),4f)),Actions.removeActor()));

    }


}
