package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * MazeObject is the basis for every *static* object of the maze.
 * Each tile has its own texture and hitbox, which can be used to handle their interactions with the characters
 */

public class MazeObjects {
    public Vector2 position;
    protected Animation<TextureRegion> OptionalAnimation;
    protected TextureRegion mazeTexture;
    protected Rectangle mazeRectangle;
    protected boolean ignore;


    /**
     *
     * Given the x and y position, the position Vector and hitbox Rectangle are handled accordingly
     * @param textureregion the region used for rendering the Object.
     */
    public MazeObjects(int x, int y, TextureRegion textureregion) {
        mazeTexture = textureregion;
        mazeRectangle = new Rectangle(x,y,64,64);
        position = new Vector2(x,y);
    }

    public void render(SpriteBatch batch) {
        batch.draw(mazeTexture, position.x, position.y, 64, 64);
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


}

