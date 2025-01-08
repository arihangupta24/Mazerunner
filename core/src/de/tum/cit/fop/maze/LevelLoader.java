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

public class LevelLoader {
    public static Map<Map.Entry<Integer,Integer>, Integer>


    /**
     * @param filePath - filepath of the level.properties file
     *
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
