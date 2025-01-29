package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.*;

/**
 * Given the properties of a map, the Levelloader class outputs a Matrix, where every box has a defined value.
 * @author Arihan Gupta
 * @since 2.0
 */


/**
 * The {@code LevelLoader} class is responsible for loading a level from a properties file.
 * It parses the file and converts it into a map representation where each tile in the maze is assigned a value.
 *
 * <p>The level file should be formatted with coordinates as keys (e.g., "x,y") and integer values
 * representing different types of tiles.</p>
 *
 * @author Arihan Gupta
 * @version 2.0
 */

public class LevelLoader {
    public static Map<Map.Entry<Integer,Integer>, Integer>


    /**
     * Loads a level from a given file path and returns a map representation of the maze layout.
     *
     * <p>The map's keys are {@code Map.Entry<Integer, Integer>} representing tile coordinates (x, y),
     * and the values are integers representing the type of tile (e.g., wall, floor, trap, etc.).</p>
     *
     * @param filePath the file path of the level properties file.
     * @return a {@code Map} where the keys are tile coordinates and the values represent tile types.
     */
    loadLevel(String filePath) {
        Map<Map.Entry<Integer,Integer>, Integer> levelData = new HashMap<>();
        try {
            FileHandle file = Gdx.files.internal(filePath);
            Properties properties = new Properties();
            properties.load(file.reader());

            for (String key : properties.stringPropertyNames()) {
                try {
                    String[] coords = key.split(",");
                    int tileX = Integer.parseInt(coords[0]);
                    int tileY = Integer.parseInt(coords[1]);
                    int tileType = Integer.parseInt(properties.getProperty(key));
                    levelData.put(new AbstractMap.SimpleEntry<>(tileX, tileY), tileType);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    System.err.println("Invalid level data for key: " + key);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return levelData;
    }

}
