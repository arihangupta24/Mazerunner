//package de.tum.cit.fop.maze;
//
//import com.badlogic.gdx.graphics.Texture;
//import com.badlogic.gdx.graphics.g2d.SpriteBatch;
//import com.badlogic.gdx.math.Vector2;
//
///**
// * The Collectables class represents an item that can be collected by the player in the game.
// * This could be items like lives, energy, keys, or other power-ups.
// */
//public class Collectables {
//
//    private Vector2 position;  // Position of the collectible item
//    private Texture texture;  // Texture of the collectible item
//    private String type;  // Type of collectible item (e.g., "life", "key", "energy")
//    private boolean isCollected;  // Whether the item has been collected by the player
//
//    /**
//     * Constructor to create a new collectible item.
//     *
//     * @param x The x-coordinate of the collectible item.
//     * @param y The y-coordinate of the collectible item.
//     * @param textureFile The texture file name for the collectible item.
//     * @param type The type of the collectible item (e.g., "life", "key", "energy").
//     */
//    public Collectables(float x, float y, String textureFile, String type) {
//        this.position = new Vector2(x, y);
//        this.texture = new Texture(textureFile);  // Load the texture from the file
//        this.type = type;  // Set the collectible's type
//        this.isCollected = false;  // The item is not collected initially
//    }
//
//    /**
//     * This method will handle what happens when the player collects the item.
//     * It will update the player's stats depending on the collectible type.
//     *
//     * @param player The player object that is collecting the item.
//     */
//    public void collect(Player player) {
//        if (!isCollected) {
//            switch (type) {
//                case "life":
//                    player.setLives(player.getLives() + 1);  // Increase the player's lives
//                    break;
//                case "energy":
//                    // Increase player's energy (you can create an energy property in the player class)
//                    break;
//                case "key":
////                    player.addKey();  // Add key to the player's inventory (you can define an addKey method in the Player class)
//                    break;
//                // Add other cases for different types of collectibles here
//            }
//            isCollected = true;  // Mark the item as collected
//        }
//    }
//
//    /**
//     * Renders the collectible item to the screen if it has not been collected.
//     *
//     * @param spriteBatch The sprite batch used to draw the item.
//     */
//    public void render(SpriteBatch spriteBatch) {
//        if (!isCollected) {
//            spriteBatch.draw(texture, position.x, position.y);  // Draw the item at its position
//        }
//    }
//
//    // Getters and Setters
//
//    public Vector2 getPosition() {
//        return position;
//    }
//
//    public String getType() {
//        return type;
//    }
//
//    public boolean isCollected() {
//        return isCollected;
//    }
//
//    public void setCollected(boolean isCollected) {
//        this.isCollected = isCollected;
//    }
//
//    public void dispose() {
//        texture.dispose();  // Dispose of the texture to free memory when the item is no longer needed
//    }
//}
//
