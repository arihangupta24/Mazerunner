//package de.tum.cit.fop.maze;
//
//import com.badlogic.gdx.Gdx;
//import com.badlogic.gdx.Input;
//import com.badlogic.gdx.Screen;
//import com.badlogic.gdx.graphics.OrthographicCamera;
//import com.badlogic.gdx.graphics.g2d.BitmapFont;
//import com.badlogic.gdx.graphics.g2d.TextureRegion;
//import com.badlogic.gdx.math.Rectangle;
//import com.badlogic.gdx.utils.ScreenUtils;
//
//import java.util.Map;
//
///**
// * The GameScreen class is responsible for rendering the gameplay screen.
// * It handles the game logic and rendering of the game elements.
// */
//public class GameScreen implements Screen {
//
//    private final MazeRunnerGame game;
//    private final OrthographicCamera camera;
//    private final BitmapFont font;
//    private final Rectangle hitboxTest;
//    private Map<Map.Entry<Integer, Integer>, Integer> levelData;
//
//    public float sinusInput = 0f;
//
//    /**
//     * Constructor for GameScreen. Sets up the camera and font.
//     *
//     * @param game The main game class, used to access global resources and methods.
//     */
//    public GameScreen(MazeRunnerGame game) {
//        this.game = game;
//
//        // Create and configure the camera for the game view
//        camera = new OrthographicCamera();
//        camera.setToOrtho(false);
//        camera.zoom = 2f;
//
//        // Get the font from the game's skin
//        font = game.getSkin().getFont("font");
//        hitboxTest = new Rectangle(300, 100, 64, 64);
//        levelData = LevelLoader.loadLevel("Maps/level-1.properties");
//        game.setMazeLayout(levelData);
//        game.loadAllMazeElements();
//    }
//
//
//    // Screen interface methods with necessary functionality
//    @Override
//    public void render(float delta) {
//
//
//
//
//
//        // Check for escape key press to go back to the menu
//        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
//            game.goToMenu();
//
//        }
//
//
//
//        ScreenUtils.clear(0, 0, 0, 1); // Clear the screen
//
//        camera.position.set(game.getPlayer().getPlayerX() , game.getPlayer().getPlayerY(),0 );
//        camera.update(); // Update the camera
//
//        // Move text in a circular path to have an example of a moving object
//        sinusInput += delta;
//
//
//
//        game.setMazeLayout(LevelLoader.loadLevel("Maps/level-1.properties"));
//        // Set up and begin drawing with the sprite batch
//        game.getSpriteBatch().setProjectionMatrix(camera.combined);
//
//        game.getSpriteBatch().begin();// Important to call this before drawing anything
//
//        game.getSpriteBatch().draw(game.getFloorRegion2(), 0, 0, 1000, 1000);
//
//        if(Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)) game.getPlayer().move(delta);
//
//        TextureRegion tileTexture = null;
//
//                boolean collisionDetected = false;
//
//                game.allCollisionCheck();
//                game.renderAllElements(game.getSpriteBatch(), delta);
//
//                if (!(game.collisionCheck(game.getPlayer(), hitboxTest))) {
//                    game.getSpriteBatch().draw(game.getHeartRegion(0), 300, 100, 64, 64);
//                }
//
//
//
//
//        game.getSpriteBatch().end(); // Important to call this after drawing everything
//    }
//
//    @Override
//    public void resize(int width, int height) {
//        camera.setToOrtho(false);
//    }
//
//    @Override
//    public void pause() {
//    }
//
//    @Override
//    public void resume() {
//    }
//
//    @Override
//    public void show() {
//
//    }
//
//    @Override
//    public void hide() {
//    }
//
//    @Override
//    public void dispose() {
//    }
//
//    // Additional methods and logic can be added as needed for the game screen
//}


//version 2

package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.Map;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private final Rectangle hitboxTest;
    private Map<Map.Entry<Integer, Integer>, Integer> levelData;

    private Collectables keyItem;  // Declare the key item
    private Collectables lifeItem; // Declare the life item
    private boolean keyCollected = false;  // Track if the key has been collected
    private boolean lifeCollected = false; // Track if the life has been collected

    private int keys = 0;  // Persistent key count
    private int lives = 3; // Persistent life count

    private TextureRegion keyIcon;
    private TextureRegion keyBef;
    private TextureRegion lifeIcon;
    private TextureRegion lifeBef;

    private float barHeight = 80;  // Height of the floating bar

    public float sinusInput = 0f;


    public GameScreen(MazeRunnerGame game) {
        this.game = game;

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 2f;

        font = game.getSkin().getFont("font");
        hitboxTest = new Rectangle(300, 100, 64, 64);
        levelData = LevelLoader.loadLevel("Maps/level-1.properties");
        game.setMazeLayout(levelData);
        game.loadAllMazeElements();

        Texture keyTexture = new Texture("heart_full.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);
        keyItem = new Collectables(100, 100, keyRegion, true);

        Texture lifeTexture = new Texture("heart_full.png");
        TextureRegion lifeRegion = new TextureRegion(lifeTexture);
        lifeItem = new Collectables(700, 650, lifeRegion, false, true);

        Texture keyIconTexture = new Texture("heart_full.png");
        keyIcon = new TextureRegion(keyIconTexture);
        Texture keyIconBef = new Texture("heart_empty.png");
        keyBef = new TextureRegion(keyIconBef);

        Texture lifeIconTexture = new Texture("heart_full.png");
        lifeIcon = new TextureRegion(lifeIconTexture);
        Texture lifeIconBef = new Texture("heart_empty.png");
        lifeBef = new TextureRegion(lifeIconBef);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
        }

        ScreenUtils.clear(0, 0, 0, 1);

        camera.position.set(game.getPlayer().getPlayerX(), game.getPlayer().getPlayerY(), 0);
        camera.update();

        game.setMazeLayout(LevelLoader.loadLevel("Maps/level-1.properties"));

        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin();

        game.getSpriteBatch().draw(game.getFloorRegion2(), 0, 0, 1000, 1000);

        game.allCollisionCheck();
        game.renderAllElements(game.getSpriteBatch(), delta);

        if (!keyCollected) {
            keyItem.render(game.getSpriteBatch());
        }
        if (!lifeCollected) {
            lifeItem.render(game.getSpriteBatch());
        }

        if (game.collisionCheck(game.getPlayer(), keyItem.getMazeRectangle()) && !keyCollected) {
            keyCollected = true;
            keys++;
        }

        if (game.collisionCheck(game.getPlayer(), lifeItem.getMazeRectangle()) && !lifeCollected) {
            lifeCollected = true;
            lives++;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)) {
            game.getPlayer().move(delta);
//            Collectables collectables = lifeItem;
//            collectables.boostPlayer(game.getPlayer());
        }

        if (keyCollected) { // it replaces the light heart with dark after collecting key
            game.getSpriteBatch().draw(keyIcon, camera.viewportWidth - 700, -100, 56, 56);
        } else {
            game.getSpriteBatch().draw(keyBef, camera.viewportWidth - 700, -100, 56, 56);
        }
        font.draw(game.getSpriteBatch(), "Keys: " + keys, 10, -100 + barHeight / 2);

        if (lifeCollected) { //it replaces the light heart with dark after collecting Life
            game.getSpriteBatch().draw(lifeIcon, camera.viewportWidth - 600, -100, 56, 56);
        } else {
            game.getSpriteBatch().draw(lifeBef, camera.viewportWidth - 600, -100, 56, 56);
        }
        font.draw(game.getSpriteBatch(), "Lives: " + lives, 200, -100 + barHeight / 2);

        if (!(game.collisionCheck(game.getPlayer(), hitboxTest))) {
            game.getSpriteBatch().draw(game.getHeartRegion(0), 300, 100, 64, 64);
        }

        game.getSpriteBatch().end();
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
}
