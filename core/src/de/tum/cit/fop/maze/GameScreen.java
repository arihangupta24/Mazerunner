package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;

    public float sinusInput = 0f;

    /**
     * Constructor for GameScreen. Sets up the camera and font.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public GameScreen(MazeRunnerGame game) {
        this.game = game;

        // Create and configure the camera for the game view
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.75f;

        // Get the font from the game's skin
        font = game.getSkin().getFont("font");
    }
    int playerx = 100;
    int playery = 100;


    // Screen interface methods with necessary functionality
    @Override
    public void render(float delta) {





        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();

        }
        if (Gdx.input.isKeyPressed(Input.Keys.DPAD_UP)) {
            playery += 3;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DPAD_DOWN) & playery > 0) {
            playery-=3;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DPAD_LEFT) & playerx > 0) {
            playerx-=3;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DPAD_RIGHT)) {
            playerx+=3;
        }


        ScreenUtils.clear(0, 0, 0, 1); // Clear the screen

        camera.update(); // Update the camera

        // Move text in a circular path to have an example of a moving object
        sinusInput += delta;
        float textX = (float) (camera.position.x + Math.sin(sinusInput) * 100);
        float textY = (float) (camera.position.y + Math.cos(sinusInput) * 100);

        // Set up and begin drawing with the sprite batch
        game.getSpriteBatch().setProjectionMatrix(camera.combined);
        TextureRegion test = game.getWallRegion();

        game.getSpriteBatch().begin();// Important to call this before drawing anything
        game.getSpriteBatch().draw(game.getWallRegion(), 50,50, 255,255);


        // Render the text
        font.draw(game.getSpriteBatch(), "Press ESC to go to menu", textX, textY);

        // Draw the character next to the text :) / We can reuse sinusInput here
       // if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
        game.getSpriteBatch().draw(game.getPlayer().render(game.getSpriteBatch()).getKeyFrame(sinusInput),
                game.getPlayer().playerX,
                game.getPlayer().playerY,
                game.getPlayer().Animheight,
                game.getPlayer().Animwidth
        );
      //  }



        game.getSpriteBatch().end(); // Important to call this after drawing everything
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {

    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
    }

    // Additional methods and logic can be added as needed for the game screen
}
