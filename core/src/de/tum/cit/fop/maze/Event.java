package de.tum.cit.fop.maze;

import com.badlogic.gdx.math.MathUtils;

public class Event {
    private final char[] eventList = {'s', 'b', 't', 'r'};
    private char currentEvent;
    private int eventClock;

    public Event() {
        eventClock = 0;
        //currentEvent = eventList[MathUtils.random(eventList.length-1)];
        currentEvent = 'b';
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

    public void eventHandler(MazeRunnerGame game) {

        switch (currentEvent) {
            case 's':
                shadowEvent(game);
                break;
            case 'b':
                bananaEvent(game);
                break;
            case 't':
                timerEvent(game);
                break;
            case 'r':
                rainEvent(game);
                break;
        }
    }

    public void shadowEvent(MazeRunnerGame game) {}

    public void bananaEvent(MazeRunnerGame game) {
        for(Character character: game.getCharacters()){
            if(character instanceof Enemy){
                ((Enemy) character).setBanana(2);
            }
        }
    }

    public void rainEvent(MazeRunnerGame game) {}

    public void timerEvent(MazeRunnerGame game) {}

}
