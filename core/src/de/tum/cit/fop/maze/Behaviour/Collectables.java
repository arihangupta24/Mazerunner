package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import de.tum.cit.fop.maze.MazeRunnerGame;


/**
 * The {@code Collectables} class represents collectible items in the maze runner game.
 * These items can provide various power-ups, such as increasing the player's health,
 * adding time, boosting score, or enabling special abilities like sprinting.
 *
 * @author Ansar Ahmad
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
        this(x, y, textureRegion, 'k');
    }

    /**
     * Constructor initializes a collectible item with specific properties.
     *
     * @param x             The x-coordinate of the collectible's position.
     * @param y             The y-coordinate of the collectible's position.
     * @param textureRegion The texture region representing the collectible's image.
     * @param powerChar     The character representing the type of power-up.
     */
    public Collectables(int x, int y, TextureRegion textureRegion, char powerChar) {
        super(x, y, textureRegion);
        this.isCollected = false;
        currentPowerUp = powerChar;
        if (currentPowerUp == 'c' || currentPowerUp == 's') customsize = 28;
    }


    /**
     * Activates the power-up effect of the collectible when collected by the player.
     *
     * @param game The current instance of the {@code MazeRunnerGame}.
     */
    public void activatePowerup(MazeRunnerGame game) {
        if (!isCollected) {
            isCollected = true;
            switch (currentPowerUp) {
                case 'f':
                    game.getPlayer().setSprintClock(600);
                    game.getSoundEffects().playPowerUp();
                    break;
                case 'h':
                    /**
                     * check if the player got 3 full hearts, then skip the 4th one. otherwise add to the health.
                     */
                    int maxHealth = 6;
                    if (game.gethealth() < maxHealth) {
                        game.setHealth(Math.min(maxHealth, game.gethealth() + 2));
                        game.getSoundEffects().playPowerUp();
                    }
                    else isCollected = false;
                    break;
                case 't':
                    if(!(game.getGameTime()<=0f)) {
                        game.setGameTime(game.getGameTime() + 10);
                        game.getSoundEffects().playPowerUp();
                    }
                    else isCollected = false;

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
        }
    }

    /**
     * Renders the collectible item if it has not been collected.
     *
     * @param batch The {@code SpriteBatch} used to draw the collectible.
     */
    @Override
    public void render(SpriteBatch batch) {
        if (!isCollected) {
            batch.draw(mazeTexture, position.x, position.y, customsize, customsize);
        }
    }

}