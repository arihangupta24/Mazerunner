package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/**
 * The Player class represents a player character in the Maze Runner game.It handles movement and rendering of the playable character.
 * It is a subclass of the generic Character class, optimized for the utilisation of user input
 *
 * @author Luca Aquilani
 * @since 1.1
 */


public class Player  extends Character{
    //Constructor

    public Player() {
        super(500, 100, "John.png", 32, 19, 3, 4);
    }

    @Override
    public void move(float delta) {

        char direction;

        // Check for movement keys and set appropriate animation
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) direction = 'u';
        else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) direction = 'd';
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) direction = 'l';
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) direction = 'r';
        else direction = 'i';
        super.move(delta, direction);
    }

}