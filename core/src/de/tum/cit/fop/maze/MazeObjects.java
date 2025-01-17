package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class MazeObjects {
    protected Animation<TextureRegion> OptionalAnimation;
    protected TextureRegion mazeTexture;
    protected Rectangle mazeRectangle;
    protected Vector2 position;
    protected boolean ignore;


    public MazeObjects(int x, int y, TextureRegion textureregion) {
        mazeTexture = textureregion;
        mazeRectangle = new Rectangle(x,y,64,64);
        position = new Vector2(x,y);

    }



    public TextureRegion getMazeTexture() {

        return mazeTexture;
    }

    public Rectangle getMazeRectangle() {

        return mazeRectangle;
    }
    public void setMazeRectangle(int x, int y){

        mazeRectangle.setPosition(x, y);
    }
    public void deactivateHitbox(){
        this.mazeRectangle.setPosition(1000, 1000);
    }

    public void loadOptionalAnimation() {}

    public void render(SpriteBatch batch) {

        batch.draw(mazeTexture, position.x, position.y, 64, 64);
    }
}

