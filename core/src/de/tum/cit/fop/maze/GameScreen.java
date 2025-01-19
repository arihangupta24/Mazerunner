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
    private final OrthographicCamera guiCamera;
    private final BitmapFont font;
    private final Rectangle hitboxTest;
    private boolean Won = false;
    private boolean Lost = false;
    private Map<Map.Entry<Integer, Integer>, Integer> levelData;

    private Collectables keyItem;  // Declare the key item
    private Collectables lifeItem; // Declare the life item
    private Collectables flashItem;
    private boolean keyCollected;  // Track if the key has been collected
    private boolean lifeCollected = false; // Track if the life has been collected
    private boolean flashCollected = false;
    private SoundEffects sound;

    private int keys = 0;  // Persistent key count
    private int lives = 1; // Persistent life count
    private SoundEffects soundEffects;

    private TextureRegion keyIcon;
    private TextureRegion keyBef;
    private TextureRegion lifeIcon;
    private TextureRegion lifeBef;
    private TextureRegion flashIcon;
    private TextureRegion flashBef;

    private float barHeight = 80;  // Height of the floating bar

    public float sinusInput = 0f;

    // Timer for level completion
    private float levelTime = 90f; // 2 minutes in seconds
    private boolean timeUp = false; // Flag to control message display
    private float timeUpCounter = 0f; // Timer for showing the message
    private boolean showMainMenuButton = false; // Flag to control the button visibility

    //max health of player
    public static int maxHealth = 100;
    private Minimap minimap;

    //power up initial
    public int initialPower = 0;

    // Add these variables at the top of your class
    private boolean canSprint = false;
    private float sprintTimer = 0f;
    private final float maxSprintDuration = 5f; // Sprint lasts for 10 seconds


    public GameScreen(MazeRunnerGame game, String levelFile) {
        this.game = game;
        camera = new OrthographicCamera();
        guiCamera = new OrthographicCamera();
        guiCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.setToOrtho(false);
        camera.zoom = 1.5f;

        // Get the font from the game's skin
        font = game.getSkin().getFont("font");
        hitboxTest = new Rectangle(300, 100, 64, 64);
        sound = new SoundEffects();


        // Load level data
        levelData = LevelLoader.loadLevel(levelFile); // Load level from the file
        game.setMazeLayout(levelData);
        game.loadAllMazeElements();

        minimap = new Minimap(game.getMazeLayout(), camera);

        //rendering the key on maze
        Texture keyTexture = new Texture("key.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);
        keyItem = new Collectables(64, 640, keyRegion, true);
        keyCollected = false;
        soundEffects = new SoundEffects();

        //rendering flash on maze
        Texture flashTexture = new Texture("flash.png");
        TextureRegion flashRegion = new TextureRegion(flashTexture);
        flashItem = new Collectables(64, 440, flashRegion, false);

        //rendering the heart on maze
        Texture lifeTexture = new Texture("heart_full.png");
        TextureRegion lifeRegion = new TextureRegion(lifeTexture);
        lifeItem = new Collectables(400, 750, lifeRegion, false, true);

        //rendering key icon on the Bar below
        Texture keyIconTexture = new Texture("key.png");
        keyIcon = new TextureRegion(keyIconTexture);
        Texture keyIconBef = new Texture("key_bef.png");
        keyBef = new TextureRegion(keyIconBef);

        //rendering the heart on Bar below
        Texture lifeIconTexture = new Texture("heart_full.png");
        lifeIcon = new TextureRegion(lifeIconTexture);
        Texture lifeIconBef = new Texture("heart_empty.png");
        lifeBef = new TextureRegion(lifeIconBef);

    }

    /**
     * Checks if all enemies in the level have been defeated.
     *
     * @return true if all enemies are defeated, false otherwise.
     */
    public boolean areAllEnemiesDefeated() {
        for (Character character : game.getCharacters()) {
            if (character instanceof Enemy && !character.isDead()) {
                return false; // Return false if any enemy is alive.
            }
        }
        return true; // All enemies are defeated.
    }


    /**
     * Checks if the level was completed on time.
     *
     * @return true if the level was completed within the time limit, false otherwise.
     */
    public boolean isCompletedOnTime() {
        return levelTime > 0; // Level completed with time remaining.
    }



    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
        }

        // Check if the player has won
        if (keyCollected) {
            for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                if (entry.getValue() == 2) { // Exit tile
                    int exitX = entry.getKey().getKey() * 64;
                    int exitY = entry.getKey().getValue() * 64;

                    Rectangle exitRectangle = new Rectangle(exitX, exitY, 64, 64);
                    if (game.collisionCheck(game.getPlayer(), exitRectangle)) {
                        sound.stopWalkingSound();
                        game.setScreen(new YouWin(game)); // Transition to YouWin screen
                        Won = true;
                        return; // Stop further rendering
                    }
                }
            }
        }


        if (game.getPlayer().isDead()) { // Check if the player has no lives left
            game.setScreen(new YouLose(game));  // Transition to the "You Lose" screen
            sound.stopWalkingSound();
            Lost = true;
            return; // Stop further rendering of the game screen
        }

        ScreenUtils.clear(0, 0, 0, 1);



        // Update camera position
        float playerX = game.getPlayer().getX();
        float playerY = game.getPlayer().getY();

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        // Calculate the bounding box from the maze layout
        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            int x = entry.getKey().getKey() * 64;
            int y = entry.getKey().getValue() * 64;
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + 64);
            maxY = Math.max(maxY, y + 64);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.Z)) {
            camera.zoom = Math.max(0.5f, camera.zoom - 0.02f); // Zoom in
        }
        if (Gdx.input.isKeyPressed(Input.Keys.X)) {
            camera.zoom = Math.min(2.0f, camera.zoom + 0.02f); // Zoom out
        }

        // Ensure the camera is updated after zoom changes
        camera.update();

        // Clamp the camera position within the bounds
        float cameraX = Math.max(minX+64 + Gdx.graphics.getWidth() / 2, Math.min(playerX, maxX-64 - Gdx.graphics.getWidth() / 2));
        float cameraY = Math.max(minY+64 + Gdx.graphics.getHeight() / 2, Math.min(playerY, maxY-64 - Gdx.graphics.getHeight() / 2));

        camera.position.set(cameraX, cameraY, 0);
        camera.update();

        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().setProjectionMatrix(camera.combined);


        game.getSpriteBatch().begin();

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            if (entry.getValue() == 6 ||entry.getValue() == 4||entry.getValue() == 5||entry.getValue() == 1||entry.getValue() == 2) { // 6 represents the floor
                int x = entry.getKey().getKey() * 64;
                int y = entry.getKey().getValue() * 64;
                game.getSpriteBatch().draw(game.getFloorRegion(), x, y, 64, 64);
            }
        }

        game.getSpriteBatch().draw(game.getFloorRegion2(), 0, 0, 1000, 1000);
        game.allCollisionCheck(delta);
        game.attackCheck();

        if (game.getPlayer().isDead()){
            game.getPlayer().stopMovement();
//            showMainMenuButton = true;
        }
        if(keyCollected) {
            for(AnimatedMazeObj animatedMazeObj: game.getAnimatedMazeObjs()){
                animatedMazeObj.trigger(delta);
                animatedMazeObj.deactivateHitbox();
            }
        }
        game.renderAllElements(game.getSpriteBatch(), delta);
       //game.hitboxTesting(game.getSpriteBatch()); // activate if you want to test out hitboxes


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

        // Render the flash item if it has not been collected
        if (!flashCollected) {
            flashItem.render(game.getSpriteBatch());
        }

        // Check if the player collects the flash item
        if (game.collisionCheck(game.getPlayer(), flashItem.getMazeRectangle()) && !flashItem.isCollected()) {
            flashCollected =true; // Mark flash item as collected
            initialPower += 1; // Increase the power-up count
        }


        // Check if the player collects the flash item
        if (game.collisionCheck(game.getPlayer(), flashItem.getMazeRectangle()) && !flashItem.isCollected()) {
            flashCollected = true; // Mark flash item as collected
            canSprint = true;      // Enable sprinting
            sprintTimer = maxSprintDuration; // Set sprint time, but it won't start decreasing yet
        }

        // Sprinting logic: Timer only decreases when Shift is pressed
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && canSprint && sprintTimer > 0) {
            game.getPlayer().move(delta * 2);  // Sprint speed
            sprintTimer -= delta;              // Decrease timer while sprinting
            if (sprintTimer <= 0) {
                canSprint = false;             // Disable sprinting when time runs out
                sprintTimer = 0;               // Prevent negative values
            }
        } else {
            game.getPlayer().move(delta * 0.5f);  // Normal speed
        }

        game.getSpriteBatch().end();

        // Render the minimap
        minimap.render(game.getPlayer().getX(), game.getPlayer().getY());

        game.getSpriteBatch().setProjectionMatrix(guiCamera.combined);

        //******************Start GUI***************
        game.getSpriteBatch().begin();


        //  Total time to complete the Level
        if (!timeUp) {
            levelTime -= delta;
            if (levelTime <= 0) {
                timeUp = true;
                levelTime = 0; // Prevent negative time display
                timeUpCounter = 5f; // Start the 5-second counter
            }
        } else {
            // Stop player movement when time is up
            game.getPlayer().stopMovement();
            timeUpCounter -= delta;
            if (timeUpCounter <= 0) {
                showMainMenuButton = true;
            }
        }

        // Display the "Time Up" message if time has run out
        if (timeUp) {
            font.draw(game.getSpriteBatch(), "Time's Up!", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);

            if (showMainMenuButton) {
                // Draw a simple button (for demo purposes, a rectangle)
                font.draw(game.getSpriteBatch(), "Main Menu", Gdx.graphics.getWidth() / 2 - 70, Gdx.graphics.getHeight() / 2 - 50);

                // Check if the user clicks the button
                if (Gdx.input.justTouched()) {
                    game.goToMenu();  // Go to main menu if clicked
                }
            }
        }
        else {
            // Display remaining time
            font.draw(game.getSpriteBatch(), "Time: " + (int) levelTime, 10, Gdx.graphics.getHeight() - 100);
        }

        // Render Lives text and heart icons
        font.draw(game.getSpriteBatch(), "Lives:", 10, Gdx.graphics.getHeight() - 10);
        for (int i = 0; i < 3; i++) {
            if (i < lives) {
                game.getSpriteBatch().draw(lifeIcon, 120 + (i * 50), Gdx.graphics.getHeight() - 35, 30, 30);
            } else {
                game.getSpriteBatch().draw(lifeBef, 120 + (i * 50), Gdx.graphics.getHeight() - 35, 30, 30);
            }
        }

        //render the health
        font.draw(game.getSpriteBatch(), "Health: " + maxHealth, 10, Gdx.graphics.getHeight() - 140);


        // Display the remaining sprint time instead of power-up count
        if (flashCollected) {
            font.draw(game.getSpriteBatch(), "Sprint Time Left: " + String.format("%.1f", sprintTimer), 10, Gdx.graphics.getHeight() - 180);
        } else {
            font.draw(game.getSpriteBatch(), "Sprint Time Left: 0", 10, Gdx.graphics.getHeight() - 180);
        }


        // Render the key count text
        keys = keyCollected ? 1 : 0;

        font.draw(game.getSpriteBatch(), "Key:", 10, Gdx.graphics.getHeight() - 55);
        for (int i = 0; i < 1; i++) {
            if (i < keys) {
                game.getSpriteBatch().draw(keyIcon, 120 + (i * 50), Gdx.graphics.getHeight() - 90, 48, 48);
            } else {
                game.getSpriteBatch().draw(keyBef, 120 + (i * 50), Gdx.graphics.getHeight() - 90, 48, 48);
            }
        }

        game.hitboxTesting(game.getSpriteBatch());
//        game.renderAllElements(game.getSpriteBatch(), delta);
        // Switch back to the game world rendering matrix
        game.getSpriteBatch().end();
    }

    public boolean Won(){
        return Won;
    }

    public boolean Lost(){
        return Lost;
    }

    @Override
    public void resize(int width, int height) {

        camera.setToOrtho(false);
        guiCamera.setToOrtho(false, width, height);
        minimap.resize(null); // No viewport needed unless explicitly managed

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

        camera.setToOrtho(false);
        minimap.dispose();

    }
}

