package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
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
    private ShapeRenderer rectRenderer;
    private MazeObjects Wall;
    private MazeObjects Floor;
    private Trap trap;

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
    private TextureRegion trapRegion;
    private TextureRegion closedGateRegion;

    private Animation<TextureRegion>[] trapAnimation;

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
        hearts = new Array<>();
        player = new Player();

        player.loadWalkAnimations();
        player.loadAttackAnimations();
        objects = new ArrayList<>();
        characters = new ArrayList<>();
        rectRenderer = new ShapeRenderer();


        loadHearts();
        loadWallTextures();
        loadAnimatedTextures();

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




    //Initialization Methods
    //All of these methods are necesssary for the initial loading of all the textures, assets and the players


    /**
     * Loads the wall animation from the Jungle_Walls.png file.
     */
    private void loadWallTextures(){
        wallRegion = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 22*4, 44, 22, 22);
        floorRegion = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 22*5, 0, 22, 22);
        floorRegion2 = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 22*7, 22, 22, 22);
        closedGateRegion = new TextureRegion(new Texture(Gdx.files.internal("Jungle_walls.png")), 0, 22*3, 22, 22);
        trapRegion = new TextureRegion(new Texture(Gdx.files.internal("Spike_Traps.png")));
    }
    private void loadAnimatedTextures(){
        Array<TextureRegion> animatedTextures = new Array<>();
        int offset;
        for(int i = 0; i < 8; i++){
            if(i == 0) offset = 0;
            else offset = 4;
            animatedTextures.add(new TextureRegion(trapRegion, (i*32)+offset,0, 32, 32));
        }
        trapAnimation = new Animation[]{new Animation(0.1f, animatedTextures)};
    }

    //Loads all the maze following the matrix defined in level.properties
    //Each element of the maze is either saved into the objects Array if static (wall, trap), or into the characters Array if dynamic (Player, Enemy)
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
                    player.setPosition(column, row);
                    break;
                //Exit
                case 2:
                    objects.add(new MazeObjects(column, row, closedGateRegion));
                    break;
                case 3:
                    objects.add(new Trap(column, row, trapRegion, trapAnimation));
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

    //Renders all the elements created in loadAllMazeElements
    public void renderAllElements(SpriteBatch batch, float delta) {
        for(MazeObjects object : objects){
            if(object instanceof Trap) ((Trap) object).trigger(delta);
            object.render(batch);
        }
        for(Character character : characters) {
            if (character instanceof Player) character = player; //updates the player in the array to be aligned with the Mazerunnergame player
            character.move(delta);
            character.render(spriteBatch, delta);
        }
    }


    //Hitbox and Player behaviour related methods

    //applies collisionCheck to every character in the maze
    public void allCollisionCheck(float delta){
        for(Character character : characters){
            boolean check = true;
            for(MazeObjects object : objects){
                if((collisionCheck(character,object.getMazeRectangle()))){
                    if (object instanceof Trap && character instanceof Player) {
                        Trap trap = (Trap) object;

                        // Only activate the trap if it is not already triggered
                        if (!trap.isTriggered()) {
                            trap.activate();
                        }

                        // Check if the attack hitbox overlaps with the player
                        if (collisionCheck(character, trap.getAttackRectangle())) {
                            character.healthChange(-1); // Damage the player
                        }
                    } else check = false;
                }
            }
            character.moveSuccess(check);
        }

    }

    //Checks for collision between a character and a wall
    public static boolean collisionCheck(Character character, Rectangle wall){
        if(character.getHitbox().overlaps(wall)){
            return true;
        }
        return false;
    }

    //generalization: collision between two hitboxes
    public static boolean genericCollisionCheck(Rectangle character, Rectangle wall){
        if(character.overlaps(wall)){
            return true;
        }
        return false;
    }

    //checks for the health of the player and displays the corresponding amount of hearts to the UI (not yet implemented)
    public void healthCheck(int delta){
        player.healthChange(delta);
        hearts.clear();
        for(int i = 0; i < 6; i++){
            if (i < player.getLives()) hearts.add(fullhearts);
            else hearts.add(emptyhearts);
        }
    }


    //Checks if a player hits the enemy, and viceversa
    public void attackCheck(){
        for(Character enemy : characters){
            if (enemy instanceof Enemy){
                if(collisionCheck(enemy, player.getAttackHitbox())){
                        enemy.healthChange(-1);
                }
                if(collisionCheck(player, enemy.getHitbox())){
                        player.healthChange(-1);
                }
            }
        }
    }





    //Testing-related methods
    //Not important for final code, made to debug some stuff


    //represents hitboxes with red boxes
    public void hitboxTesting(SpriteBatch batch){
        rectRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        rectRenderer.begin(ShapeRenderer.ShapeType.Line);
        rectRenderer.setColor(255f, 0f, 0f, 0.5f);
        rectRenderer.rect(player.getAttackHitbox().x, player.getAttackHitbox().y, player.getAttackHitbox().width, player.getAttackHitbox().height);

        for(Character character : characters){
            rectRenderer.rect(character.getHitbox().x, character.getHitbox().y, character.getHitbox().width, character.getHitbox().height);
        }
        rectRenderer.end();
    }

    //also for testing hitbox stuff
    private void loadHearts() {
        fullhearts = new TextureRegion( new Texture(Gdx.files.internal("heart_full.png")));
        emptyhearts = new TextureRegion( new Texture(Gdx.files.internal("heart_empty.png")));
        healthCheck(0);
    }




    /**
     * Cleans up resources when the game is disposed.
     * Useful for switching out levels
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        spriteBatch.dispose(); // Dispose the spriteBatch
        skin.dispose(); // Dispose the skin
    }




    // All the getters and setters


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
