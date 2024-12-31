package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private final Rectangle hitboxTest;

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
        camera.zoom = 0.6f;

        // Get the font from the game's skin
        font = game.getSkin().getFont("font");
        hitboxTest = new Rectangle(300, 100, 64, 64);
    }


    // Screen interface methods with necessary functionality
    @Override
    public void render(float delta) {





        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();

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
        game.getSpriteBatch().draw(game.getWallRegion(), 500,500, 255,255);


        // Render the text
      //  font.draw(game.getSpriteBatch(), "Press ESC to go to menu", textX, textY);

      //Render the player (unoptimized)
        /*
        game.getSpriteBatch().draw(game.getPlayer().getCurrentAnimation(delta).getKeyFrame(sinusInput),
        game.getPlayer().getPosition().x,
        game.getPlayer().getPosition().y,
    64,
    128
        );
    */

        if(Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)) game.getPlayer().move(delta, false);
        game.getPlayer().render(game.getSpriteBatch(), delta);
        game.collisionCheck(delta);

        if(!(game.getPlayer().getAttackHitbox().overlaps(hitboxTest))) {
            game.getSpriteBatch().draw(game.getHeartRegion(0), 300, 100, 64, 64);
        }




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
