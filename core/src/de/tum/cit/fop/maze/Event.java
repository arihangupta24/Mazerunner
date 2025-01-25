package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

public class Event {
    private final char[] eventList = {'s', 'b', 't'};
    private char currentEvent;
    private int eventClock;
    private Shadow eventShadow;
    private float bombTimer;
    private SoundEffects sound;

    public Event() {
        eventClock = 0;
        currentEvent = eventList[MathUtils.random(eventList.length-1)];
        eventShadow = new Shadow(0,0);
        bombTimer = 30f;
        sound = new SoundEffects();
    }

    public void drawEventInfo(String info){

    }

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
                info = "kill yourself, now!";
                break;
        }
        return info;
    }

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

    public void shadowEvent(MazeRunnerGame game, float delta) {
        if(game.isPaused()) return;
        eventClock++;
        if (eventClock == 1){
            eventShadow = game.getTestShadow();
            eventShadow.setPosition(-100, -100);
        }
        Player player = game.getPlayer();
        if(eventClock == 40) {
            eventShadow.setPosition(player.position.x, player.position.y);
        }
        else {
            eventShadow.recordPlayerMovement(player.getX(), player.getY(), player.currentDirection);
            eventShadow.update(delta);
            eventShadow.render(game.getSpriteBatch(), delta);
        }

        if(game.collisionCheck(game.getPlayer(), eventShadow.getHitbox()) && !game.isPaused()) game.reduceHealth();
    }

    public void bananaEvent(MazeRunnerGame game, float delta) {
        for(Character character: game.getCharacters()){
            if(character instanceof Enemy){
                ((Enemy) character).setBanana(2);
            }
        }
    }

    public void rainEvent(MazeRunnerGame game, float delta) {}

    public void timerEvent(MazeRunnerGame game, float delta) {

        if(bombTimer == 0){
            sound.playExplosionSound();
        }
        if (!game.isPaused()) bombTimer -= delta;

        if(bombTimer <= 0){
            game.getSpriteBatch().draw(game.getExplosionAnimation().getKeyFrame(-bombTimer),0,0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if(bombTimer <= -1f) game.goToYouLose();
    }

    public void timerBomb(MazeRunnerGame game) {
        if(bombTimer < 30f && bombTimer > 0) game.getSkin().getFont("font").draw(game.getSpriteBatch(), "TIME LEFT: " + String.format("%.1f", bombTimer), Gdx.graphics.getWidth()/2, Gdx.graphics.getHeight() - 180);
    }

}
