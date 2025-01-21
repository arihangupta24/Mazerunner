package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Collectables extends MazeObjects {

    private boolean isCollected; // To check if the item has been collected by the player
    private boolean isKey; // To distinguish the key from other collectibles
    private boolean isLife; // To distinguish life-giving collectable from others


    // Constructor to initialize a collectible item (key or life), with default isLife as false
    public Collectables(int x, int y, TextureRegion textureRegion, boolean isKey) {
        this(x, y, textureRegion, isKey, false);  // Default isLife to false for non-life items
    }


    // Constructor to initialize a collectible item (key)
    public Collectables(int x, int y, TextureRegion textureRegion, boolean isKey, boolean isLife) {
        super(x, y, textureRegion);  // Call parent constructor
        this.isCollected = false;
        this.isKey = isKey;
        this.isLife = isLife;
    }

    // Method to check if the player has collected the item
//    public boolean checkCollection(Player player) {
//        // Check if the player's rectangle intersects with the collectible's rectangle
//        if (!isCollected && player.getHitbox().overlaps(getMazeRectangle())) {
//            isCollected = true;  // Mark as collected
//            // You can add more functionality here like updating the game state or triggering an event
//
//            // increase players lives
//            if (isLife) {
//                player.totalLives(1); // inscrease player's live by 1
//            }
//        }
//        return isCollected;
//    }



    // Method to check if the item is a key
    public boolean isKey() {
        return isKey;
    }

    // Render the collectible item (only if it's not collected)
    @Override
    public void render(SpriteBatch batch) {
        if (!isCollected) {  // Only render if the item is not collected
            super.render(batch);  // Use parent render logic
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