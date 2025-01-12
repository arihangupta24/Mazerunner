
package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.utils.Array;


public class AnimatedMazeObj extends MazeObjects{
   /* private char type;
    private int frameHeight;
    private int frameWidth;
    private int rows;
    private int cols;
    private int animFrames;
    private Array<TextureRegion>[] framesRegions;*/
   float triggerClock;
    private Texture tempTexture;
    public AnimatedMazeObj(int x, int y, TextureRegion region, Animation<TextureRegion> animation) {
        super(x,y,region);
        OptionalAnimation = animation;
        triggerClock = 0;
       // this.frameHeight = height;
       // this.frameWidth = width;
       // this.rows = rows;
       // this.cols = cols;
      //  this.animFrames = animFrames;
       // this.framesRegions = new Array[rows];
    }


  /*  public void loadOptionalAnimation(int startcolumn, int startrow) {
        mazeTexture = new TextureRegion(mazeTexture, startcolumn, startrow, frameWidth, frameHeight);
        for(int i = 0; i < animFrames; i++){
            for(int j = 0; j < rows; j++){
                framesRegions[i].add(new TextureRegion(mazeTexture, frameWidth*(j+startcolumn), frameHeight*(startrow+i), frameWidth, frameHeight));
            }
        }
        for(int i = 0; i < framesRegions.length; i++){
            OptionalAnimations[i] = new Animation<>(0.2f, framesRegions[i]);
        }

    } */


    public void trigger(float delta) {
        triggerClock += delta;
        mazeTexture = OptionalAnimation.getKeyFrame(triggerClock, false);
    }
    public Animation getAnimation(){
        return OptionalAnimation;
    }
}

