package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {
    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;

    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;

    // UI Skin
    private Skin skin;
    private Player player;
    private Rectangle bounds;
    private Array<TextureRegion> hearts;
    private TextureRegion fullhearts;
    private TextureRegion emptyhearts;

    // Character animation downwards
    private Animation<TextureRegion> characterDownAnimation;
    private TextureRegion wallRegion;

    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();


    }

    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch(); // Create SpriteBatch
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json")); // Load UI skin
        //player = new Player(3*64, 2*64, 19, 32, "John2.png");
        hearts = new Array<>();
        player = new Player();
        player.loadWalkAnimations();
        player.loadAttackAnimations();
        loadHearts();

        // Play some background music
        // Background sound
        Music backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("background.mp3"));
        backgroundMusic.setLooping(true);


        goToMenu(); // Navigate to the menu screen
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this)); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }



    /**
     * Switches to the game screen.
     */
    public void goToGame() {
        this.setScreen(new GameScreen(this)); // Set the current screen to GameScreen
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
    }

    /**
     * Loads the character animation from the character.png file.
     */
    private void loadWallTexture(){
        Texture wallSheet  = new Texture(Gdx.files.internal("basictiles.png"));
        int frameWidth = 16;
        int frameHeight = 17;
        wallRegion = new TextureRegion(wallSheet, 0, 0, frameWidth, frameHeight);
        bounds = new Rectangle(500, 500, 255, 255);
    }

    public void collisionCheck(float delta){
        if(player.getHitbox().overlaps(bounds)){
            player.move(delta, true);
        }
    }


    private void loadHearts() {
        fullhearts = new TextureRegion( new Texture(Gdx.files.internal("heart_full.png")));
        emptyhearts = new TextureRegion( new Texture(Gdx.files.internal("heart_empty.png")));
        healthCheck(0);
    }

    public void healthCheck(int delta){
        player.healthChange(delta);
        hearts.clear();
        for(int i = 0; i < 6; i++){
            if (i < player.getLives()) hearts.add(fullhearts);
            else hearts.add(emptyhearts);
        }
    }

    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        spriteBatch.dispose(); // Dispose the spriteBatch
        skin.dispose(); // Dispose the skin
    }

    // Getter methods
    public Skin getSkin() {
        return skin;
    }

    public Animation<TextureRegion> getCharacterDownAnimation() {
        return characterDownAnimation;
    }
    public TextureRegion getWallRegion() {
        loadWallTexture();
        return wallRegion;
    }

    public SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }

    public Player getPlayer() {
        return player;
    }
    public Rectangle getBounds() {
        return bounds;
    }
    public TextureRegion getHeartRegion(int index) {
        return hearts.get(index);
    }
}
