package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.Random;

public class Collectables extends MazeObjects {

    private boolean isCollected; // To check if the item has been collected by the player
    private boolean isKey; // To distinguish the key from other collectibles
    private boolean isLife; // To distinguish life-giving collectable from others
    private char currentPowerUp;
    private float sprintTimer;
    private int customsize = 48;


    // Constructor to initialize a collectible item (key or life), with default isLife as false
    public Collectables(int x, int y, TextureRegion textureRegion, boolean isKey) {
        this(x, y, textureRegion, 'k', isKey, false);  // Default isLife to false for non-life items
    }


    // Constructor to initialize a collectible item (key)
    public Collectables(int x, int y, TextureRegion textureRegion, char powerchar, boolean isKey, boolean isLife) {
        super(x, y, textureRegion);  // Call parent constructor
        this.isCollected = false;
        this.isKey = isKey;
        this.isLife = isLife;
        currentPowerUp = powerchar;
        sprintTimer = 0f;
        if(currentPowerUp == 'c' || currentPowerUp == 's') customsize = 28;
    }


    public void activatePowerup(MazeRunnerGame game, float delta) {
        if(!isCollected){
            switch (currentPowerUp){
                case 'f':
                    flashPowerup(game, delta);
                    break;
                case 'h':
                    game.setHealth(Math.min(6, game.gethealth()) + 2);
                    break;
                case 't':
                    game.setGameTime(game.getGameTime() + 10); // Add 10 seconds to the remaining time
                    break;
                case 'd':
                    game.addToScore(150);
                    break;
                case 's':
                    game.addToScore(10);
                    break;
                case 'c':
                    game.addToScore(5);
                default:
                    break;
            }
            isCollected = true;
        }
    }

    public void flashPowerup(MazeRunnerGame game, float delta) {
        sprintTimer += delta;
        if(sprintTimer < 10f) {
            game.getPlayer().setSprintPower(true);
        }
        else{
            game.getPlayer().setSprintPower(false);
            sprintTimer = 0;
        }
    }


    // Method to check if the item is a key
    public boolean isKey() {
        return isKey;
    }

    // Render the collectible item (only if it's not collected)
    @Override
    public void render(SpriteBatch batch) {
        if (!isCollected) {  // Only render if the item is not collected
            batch.draw(mazeTexture, position.x, position.y, customsize, customsize);
        }
    }

    // Getter for isCollected status
    public boolean isCollected() {
        return isCollected;
    }

    public boolean isLife() {
        return isLife;
    }

    public void boostPlayer(Player player) {
        if (this.isCollected) {
            player.setSpeed(384);
        }
    }

}