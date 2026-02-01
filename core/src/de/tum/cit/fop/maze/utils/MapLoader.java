package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.game.MazeObjectType; // Ensure you created this Enum
import de.tum.cit.fop.maze.entities.*; // Imports Wall, Enemy, Key, etc.

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Utility class to load maze levels from .properties files.
 * Parses the "x,y=type" format and converts it into GameObjects.
 */
public class MapLoader {

    // Helper class to hold all data for a single level
    // This allows you to retrieve specific lists (e.g., just enemies) easily
    public static class MapData {
        public List<GameObject> walls = new ArrayList<>();
        public List<GameObject> enemies = new ArrayList<>();
        public List<GameObject> traps = new ArrayList<>();
        public List<GameObject> keys = new ArrayList<>();
        public List<GameObject> exits = new ArrayList<>();
        public List<GameObject> entries = new ArrayList<>();
        public List<GameObject> powerups = new ArrayList<>();
        public List<GameObject> teleports = new ArrayList<>();
        public List<GameObject> collectibles = new ArrayList<>();
        public List<GameObject> doors = new ArrayList<>();
        public List<com.badlogic.gdx.math.Rectangle> disappearZones = new ArrayList<>();
        public Vector2 entryPoint = new Vector2(0, 0); // Default start position

        // Dimensions of the maze in grid units (useful for camera boundaries)
        public int gridWidth = 0;
        public int gridHeight = 0;

        // Helper to get ALL objects for rendering
        public List<GameObject> getAllObjects() {
            List<GameObject> all = new ArrayList<>();
            all.addAll(walls);
            all.addAll(traps);
            all.addAll(enemies);
            all.addAll(keys);
            all.addAll(exits);
            all.addAll(entries);
            all.addAll(powerups);
            all.addAll(teleports);
            all.addAll(collectibles);
            all.addAll(doors);
            return all;
        }
    }

    /**
     * Parses a map file and creates the corresponding GameObjects.
     * * @param mapPath internal path to the .properties file (e.g.
     * "maps/level-1.properties")
     * 
     * @return MapData object containing all entities and level info
     */
    public static MapData loadMap(String mapPath) {
        MapData mapData = new MapData();
        Properties properties = new Properties();
        FileHandle fileHandle = Gdx.files.internal(mapPath);

        // 1. Load the Properties file
        try (InputStream input = fileHandle.read()) {
            properties.load(input);
        } catch (IOException e) {
            Gdx.app.error("MapLoader", "Failed to load map file: " + mapPath, e);
            return mapData; // Return empty map rather than crashing
        }

        // 2. Iterate through every key in the file
        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);

            try {
                // Parse coordinates "x,y"
                String[] coords = key.split(",");
                if (coords.length != 2) {
                    Gdx.app.log("MapLoader", "Skipping invalid key format: " + key);
                    continue;
                }

                int gridX = Integer.parseInt(coords[0].trim());
                int gridY = Integer.parseInt(coords[1].trim());
                int typeId = Integer.parseInt(value.trim());

                // Update Map Boundaries (used for Camera clamping later)
                if (gridX > mapData.gridWidth)
                    mapData.gridWidth = gridX;
                if (gridY > mapData.gridHeight)
                    mapData.gridHeight = gridY;

                // Convert Grid Coordinate to World Pixel Coordinate
                // SCALE FACTOR: Assuming 16x16 pixel tiles. Change 16f if your assets are
                // larger.
                float pixelX = gridX * 16f;
                float pixelY = gridY * 16f;

                // Determine Type using the Enum
                MazeObjectType type = MazeObjectType.fromId(typeId);

                // Create the specific GameObject based on type
                switch (type) {
                    case WALL:
                        mapData.walls.add(new Wall(pixelX, pixelY));
                        break;

                    case ENTRY:
                        mapData.entryPoint.set(pixelX, pixelY);
                        mapData.entries.add(new Entry(pixelX, pixelY));
                        break;

                    case EXIT:
                        mapData.exits.add(new Exit(pixelX, pixelY));
                        break;

                    case TRAP:
                        mapData.traps.add(new Trap(pixelX, pixelY));
                        break;

                    case ENEMY:
                        mapData.enemies.add(new ChickenEnemy(pixelX, pixelY));
                        break;

                    case KEY:
                        mapData.keys.add(new Key(pixelX, pixelY));
                        break;

                    case POWERUP:
                        mapData.powerups.add(new PowerUp(pixelX, pixelY));
                        break;

                    default:
                        Gdx.app.log("MapLoader", "Unrecognized object type ID: " + typeId);
                        break;
                }

            } catch (NumberFormatException e) {
                Gdx.app.error("MapLoader", "Error parsing coordinate/value: " + key + "=" + value);
            }
        }

        // Adjust dimensions to be size, not index (max index + 1)
        mapData.gridWidth++;
        mapData.gridHeight++;

        Gdx.app.log("MapLoader", "Map loaded: " + mapPath + " (" + mapData.gridWidth + "x" + mapData.gridHeight + ")");
        return mapData;
    }
}
