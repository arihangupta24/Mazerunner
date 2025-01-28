package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import de.tum.cit.fop.maze.MazeRunnerGame;


/**
 * The {@code Collectables} class represents collectible items in the maze runner game.
 * These items can provide various power-ups, such as increasing the player's health,
 * adding time, boosting score, or enabling special abilities like sprinting.
 *
 * @author
 * <p>
 * Each collectible has properties such as its position, type, and whether it has
 * already been collected by the player or not. It also contains logic for rendering the
 * collectible and activating its corresponding power-up effect when collected.
 * </p>
 */

public class Collectables extends MazeObjects {

    /**
     * indicates whether the collectable has been collected by the Player or not.
     */
    private boolean isCollected;

    /**
     * indicates whether the collectable is a Key.
     */
    private boolean isKey;

    /**
     * indicates whether the collectable is a Life/Heart.
     */
    private boolean isLife;

    /**
     * character representation of current power-up type.
     * possible values:
     * <ul>
     *     <li>'f': Sprint power-up</li>
     *     <li>'h': Health power-up</li>
     *     <li>'t': Time extension power-up</li>
     *     <li>'d': Diamond Score boost (+150 points)</li>
     *     <li>'s': Coin score boost (+10 points)</li>
     *     <li>'c': Coin score boost (+5 points)</li>
     * </ul>
     */
    private char currentPowerUp;

    /**
     * Timer used for sprint power-ups.(???)
     */
    private float sprintTimer;

    /**
     * the default size of collectables, when rendered.
     */
    private int customsize = 48;


    /**
     * Constructor to initialize a collectible item as a key or other type, with default
     * {@code isLife} as {@code false}.
     *
     * @param x             The x-coordinate of the collectible's position.
     * @param y             The y-coordinate of the collectible's position.
     * @param textureRegion The texture region representing the collectible's image.
     * @param isKey         {@code true} if the collectible is a key; {@code false} otherwise.
     */
    public Collectables(int x, int y, TextureRegion textureRegion, boolean isKey) {
        this(x, y, textureRegion, 'k', isKey, false);
    }

    /**
     * Constructor initializes a collectible item with specific properties.
     *
     * @param x             The x-coordinate of the collectible's position.
     * @param y             The y-coordinate of the collectible's position.
     * @param textureRegion The texture region representing the collectible's image.
     * @param powerChar     The character representing the type of power-up.
     * @param isKey         {@code true} if the collectible is a key; {@code false} otherwise.
     * @param isLife        {@code true} if the collectible is life/Heart; {@code false} otherwise.
     */
    public Collectables(int x, int y, TextureRegion textureRegion, char powerChar, boolean isKey, boolean isLife) {
        super(x, y, textureRegion);  // Call parent constructor
        this.isCollected = false;
        this.isKey = isKey;
        this.isLife = isLife;
        currentPowerUp = powerChar;
        sprintTimer = 0f;
        if(currentPowerUp == 'c' || currentPowerUp == 's') customsize = 28;
    }


    /**
     * Activates the power-up effect of the collectible when collected by the player.
     *
     * @param game The current instance of the {@code MazeRunnerGame}.
     */
    public void activatePowerup(MazeRunnerGame game) {
        if(!isCollected){
            switch (currentPowerUp){
                case 'f':
                    game.getPlayer().setSprintClock(600);
                    game.getSoundEffects().playPowerUp();
                    break;
                case 'h':
                    game.setHealth(Math.min(6, game.gethealth()) + 2);
                    game.getSoundEffects().playPowerUp();

                    break;
                case 't':
                    game.setGameTime(game.getGameTime() + 10);
                    game.getSoundEffects().playPowerUp();

                    break;
                case 'd':
                    game.addToScore(150);
                    game.getSoundEffects().playPowerUp();

                    break;
                case 's':
                    game.addToScore(10);
                    game.getSoundEffects().playCoinSound();
                    break;
                case 'c':
                    game.addToScore(5);
                    game.getSoundEffects().playCoinSound();
                default:
                    break;
            }
            isCollected = true;
        }
    }


    /**
     * Checks whether the collectible is a key.
     *
     * @return {@code true} if the collectible is a key; {@code false} otherwise.
     */
    public boolean isKey() {
        return isKey;
    }

    /**
     * Renders the collectible item if it has not been collected.
     *
     * @param batch The {@code SpriteBatch} used to draw the collectible.
     */
    @Override
    public void render(SpriteBatch batch) {
        if (!isCollected) {  // Only render if the item is not collected
            batch.draw(mazeTexture, position.x, position.y, customsize, customsize);
        }
    }

    /**
     * Checks whether the collectible has been collected.
     *
     * @return {@code true} if the collectible has been collected; {@code false} otherwise.
     */
    public boolean isCollected() {
        return isCollected;
    }


    /**
     * Checks whether the collectible gives life/Heart to the player.
     *
     * @return {@code true} if the collectible gives life; {@code false} otherwise.
     */
    public boolean isLife() {
        return isLife;
    }


    /**
     * Boosts the player's speed when the collectible is collected.
     *
     * @param player The player to boost.
     */
    public void boostPlayer(Player player) {
        if (this.isCollected) {
            player.setSpeed(384);
        }
    }

}