package de.tum.cit.fop.maze.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;


/**
 * One of the simpler screens. Provides information about the story of the game and the mechanics.
 * This screen is only rendered the first  time you press start game.
 * @author Luca Aquilani
 */
public class Intro implements Screen {

    private final MazeRunnerGame game;
    private Stage stage;
    private SoundEffects sound;
    private SpriteBatch batch;
    private Texture backgroundTexture;


    public Intro(MazeRunnerGame game) {
        this.game = game;
        batch = game.getSpriteBatch();
        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(stage);
        sound = new SoundEffects();
        backgroundTexture = new Texture("Screens/beginners_guide.png");
        TextButton goToGameButton = new TextButton("Start Game", game.getSkin());
        Table table = new Table();
        table.setFillParent(true);
        table.bottom();
        stage.addActor(table);
        table.add(goToGameButton)
                .width(300)
                .padBottom(20)  // Padding between buttons
                .row();
        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sound.playClicking(); // Play clicking sound
                game.goToGame(); // Switch to Level Selector Screen
            }
        });
    }

    /**
     * Renders the image containing the info about the game (the text and icons are pre-rendered)
     * Also adds a button to start the game once the instructions have been read.
     */
    public void render(float delta) {
        game.getSpriteBatch().begin();

        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        game.getSpriteBatch().end();

        if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
            game.goToGame();
        }

        stage.act(delta);
        stage.draw();

    }

    @Override
    public void show() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
    }



}
