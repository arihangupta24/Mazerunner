package de.tum.cit.fop.maze.Miscellaneous;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import de.tum.cit.fop.maze.Behaviour.Character;
import de.tum.cit.fop.maze.Behaviour.Enemy;
import de.tum.cit.fop.maze.Behaviour.Player;
import de.tum.cit.fop.maze.Behaviour.Shadow;
import de.tum.cit.fop.maze.MazeRunnerGame;

import java.util.Map;

/**
 * The Event class handles different game events that add variety and challenges to the gameplay.
 * Events include shadow following, banana frenzy, timed bombs, and power-up rain.
 *
 * <p>This class manages the logic and behavior for each event and integrates them into the game loop.</p>
 *
 * @author Luca Aquilani
 * @since 4.0
 */
public class Event {

    /** List of available events represented as characters. */
    private final char[] eventList = {'s', 'b', 't', 's', 'b', 't', 'r'};

    /** The current active event and objects needed for the different events */
    private char currentEvent;
    private int eventClock;
    private Shadow eventShadow;
    private float bombTimer;
    private float rainTimer;
    /**
     * Constructor for the Event class.
     * Initializes the event list, selects a random event, and sets default timers.
     */
    public Event() {
        eventClock = 0;
        currentEvent = eventList[MathUtils.random(eventList.length - 1)];
        currentEvent = 't';
        eventShadow = new Shadow(0, 0);
        bombTimer = 30f;
        rainTimer = 5f;
    }

    /**
     * Draws event-related information to the screen.
     *
     * @param info The event information to display.
     */
    public void drawEventInfo(String info) {
        // Implementation for displaying event info can be added here.
    }

    /**
     * Provides a description of the current event.
     *
     * @return A string describing the active event.
     */
    public String EventInfo() {
        String info;
        switch (currentEvent) {
            case 's':
                info = "SHADOW: You can't escape from your shadow!";
                break;
            case 'b':
                info = "BANANA FRENZY: The monkeys ate delicious bananas, they are much stronger now!";
                break;
            case 't':
                info = "BOMB: A bomb has been set off. Get out, before it's too late!";
                break;
            case 'r':
                info = "POWERUP RAIN: It's raining powerups! Hallelujah!";
                break;
            default:
                info = "ERROR, event not working!";
                break;
        }
        return info;
    }

    /**
     * Handles the behavior of the current event based on the game's state.
     *
     * @param game  The MazeRunnerGame instance to modify.
     * @param delta The time elapsed since the last frame.
     */
    public void eventHandler(MazeRunnerGame game, float delta) {
        switch (currentEvent) {
            case 's':
                shadowEvent(game, delta);
                break;
            case 'b':
                bananaEvent(game, delta);
                break;
            case 't':
                timerEvent(game, delta);
                break;
            case 'r':
                rainEvent(game, delta);
                break;
        }
    }

    /**
     * Manages the shadow event where a shadow mirrors the player's movements.
     *
     * @param game  The MazeRunnerGame instance to modify.
     * @param delta The time elapsed since the last frame.
     */
    public void shadowEvent(MazeRunnerGame game, float delta) {
        if (game.isPaused()) return;
        eventClock++;

        if (eventClock == 1) {
            eventShadow = game.getTestShadow();
            eventShadow.clearPlayerMovement();
            eventShadow.setPosition(-100, -100);
        }

        Player player = game.getPlayer();

        if (eventClock == 40) {
            eventShadow.setPosition(player.position.x, player.position.y);
        } else {
            eventShadow.recordPlayerMovement(player.getX(), player.getY(), player.getCurrentDirection());
            eventShadow.update(delta);
            eventShadow.render(game.getSpriteBatch(), delta);
        }

        if (game.collisionCheck(game.getPlayer(), eventShadow.getHitbox()) && !game.isPaused()) {
            game.reduceHealth();

        }
    }

    /**
     * Handles the banana frenzy event, enhancing enemy attributes.
     *
     * @param game  The MazeRunnerGame instance to modify.
     * @param delta The time elapsed since the last frame.
     */
    public void bananaEvent(MazeRunnerGame game, float delta) {
        for (Character character : game.getCharacters()) {
            if (character instanceof Enemy) {
                ((Enemy) character).setBanana(2);
            }
        }
    }

    /**
     * Handles the power-up rain event, generating power-ups at random locations.
     *
     * @param game  The MazeRunnerGame instance to modify.
     * @param delta The time elapsed since the last frame.
     */
    public void rainEvent(MazeRunnerGame game, float delta) {
        if (!game.isPaused()) rainTimer -= delta;

        if (rainTimer <= 0) {
            for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                Map.Entry<Integer, Integer> position = entry.getKey();
                int column = position.getKey() * 64;
                int row = position.getValue() * 64;

                if (entry.getValue() == 6) {
                    game.generateNewPowerups(column, row, 99);
                }
            }
            rainTimer = 3f;
        }
    }

    /**
     * Handles the timer bomb event, displaying a countdown and triggering an explosion.
     *
     * @param game  The MazeRunnerGame instance to modify.
     * @param delta The time elapsed since the last frame.
     */
    public void timerEvent(MazeRunnerGame game, float delta) {
        if (bombTimer == 0f) {
            game.getSoundEffects().playExplosionSound();
        }

        if (!game.isPaused()) bombTimer -= delta;

        if (bombTimer <= 0) {
            game.getSpriteBatch().draw(game.getExplosionAnimation().getKeyFrame(-bombTimer), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }

        if (bombTimer <= -1f) game.goToYouLose();
    }

    /**
     * Displays the countdown timer for the bomb event on the screen.
     *
     * @param game The MazeRunnerGame instance used for rendering.
     */
    public void timerBomb(MazeRunnerGame game) {
        if (bombTimer < 30f && bombTimer > 0) {
            game.getSkin().getFont("font").draw(
                    game.getSpriteBatch(),
                    "TIME LEFT: " + String.format("%.1f", bombTimer),
                    Gdx.graphics.getWidth() / 2,
                    Gdx.graphics.getHeight() - 180
            );
        }
    }
}

