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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    private MazeObjects Wall;
    private MazeObjects Floor;

    // UI Skin
    private Skin skin;
    private Player player;
    private Rectangle bounds;
    private Array<TextureRegion> hearts;
    private TextureRegion fullhearts;
    private TextureRegion emptyhearts;
    private Map<Map.Entry<Integer,Integer>, Integer> mazeLayout;
    private List<Character> characters;
    private List<MazeObjects> objects;


    // Character animation downwards
    private TextureRegion wallRegion;
    private TextureRegion floorRegion;
    private TextureRegion floorRegion2;
    private TextureRegion closedGateRegion;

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
        objects = new ArrayList<>();
        characters = new ArrayList<>();
        loadHearts();
        loadWallTextures();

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
    private void loadWallTextures(){
        wallRegion = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 22*4, 44, 22, 22);
        floorRegion = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 22*5, 0, 22, 22);
        floorRegion2 = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 22*7, 22, 22, 22);
        closedGateRegion = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 0, 22*3, 22, 22);
    }

    public boolean collisionCheck(Character character, Rectangle wall){
        if(character.getHitbox().overlaps(wall)){
            return true;
        }
        return false;
    }

    public void loadAllMazeElements() {
        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            Map.Entry<Integer, Integer> position = entry.getKey();
            int value = (int) entry.getValue();

            int column = position.getKey()*64;
            int row = position.getValue()*64;
            switch (value) {
                //Wall
                case 0:
                    objects.add(new MazeObjects(column, row, wallRegion));
                    break;
                //Entry Point
                case 1:
                    break;
                //Exit
                case 2:
                    objects.add(new MazeObjects(column, row, closedGateRegion));
                    break;
                case 4:
                    characters.add(new Enemy(player, column, row));
                    break;
                default:
                    objects.add(new MazeObjects(column, row, floorRegion2));
            }
        }
        characters.add(player);
    }

    public void allCollisionCheck(){
        for(Character character : characters){
            boolean check = true;
            for(MazeObjects object : objects){
                if((collisionCheck(character,object.getMazeRectangle()))) check = false;
            }
            character.moveSuccess(check);
        }

    }
    public void renderAllElements(SpriteBatch batch, float delta) {
        for(MazeObjects object : objects){
            object.render(batch);
        }
        for(Character character : characters){
            if(character instanceof Player){
                ((Player) character).move(delta);
                ((Player) character).render(batch, delta);

            } else if (character instanceof  Enemy) {
                ((Enemy) character).move(delta);
                ((Enemy) character).render(batch, delta);
            }
        }
    }

    public void check() {
        boolean collisionDetected;
    for (Map.Entry<Map.Entry<Integer,Integer>, Integer> entry : mazeLayout.entrySet()){
        Map.Entry<Integer, Integer> position = entry.getKey();
        int value = (int) entry.getValue();

        int column = position.getKey();
        int row = position.getValue();

            MazeObjects wallBounds = new MazeObjects(0, 0,wallRegion);
            if (getPlayer().getHitbox().overlaps(wallBounds.getMazeRectangle())) {
                collisionDetected = true;
                break;
            }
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


    public MazeObjects getJungleWall() {
        return this.Wall;
    }

    public MazeObjects getJungleFloor() {
        return Floor;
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
    public void setMazeLayout(Map<Map.Entry<Integer,Integer>, Integer> mazeLayout) {
        this.mazeLayout = mazeLayout;
    }
    public TextureRegion getFloorRegion() {
        return floorRegion;
    }
    public TextureRegion getFloorRegion2(){
        return floorRegion2;
    }
}
