package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.entities.*;

import java.util.ArrayList;
import java.util.Random;

/**
 * Simple and reliable procedural map generator for endless survival mode.
 * Uses a straightforward room + corridor approach that always succeeds.
 */
public class ProceduralMapGenerator {

    private static final int TILE_SIZE = 16;

    // Difficulty scaling
    private static final int[] ENEMY_COUNT = { 0, 8, 12, 18, 25, 35 };
    private static final int[] TRAP_COUNT = { 0, 3, 5, 8, 12, 16 };
    private static final int[] KEY_COUNT = { 0, 4, 6, 8, 10, 12 };

    /**
     * Generate a procedural map for endless mode.
     * This version ALWAYS succeeds and creates a playable map.
     */
    public static MapLoader.MapData generate(long seed, int difficulty) {
        Random rng = new Random(seed);
        int level = Math.max(1, Math.min(5, difficulty));

        // Base size, grows with difficulty
        int mapWidth = 60 + difficulty * 10;
        int mapHeight = 60 + difficulty * 10;
        mapWidth = Math.min(mapWidth, 150);
        mapHeight = Math.min(mapHeight, 150);

        Gdx.app.log("ProceduralMapGenerator", "Generating " + mapWidth + "x" + mapHeight
                + " map with seed=" + seed + ", difficulty=" + difficulty);

        // Create tile grid (0 = wall, 1 = floor)
        int[][] tiles = new int[mapWidth][mapHeight];

        // Fill with walls
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                tiles[x][y] = 0;
            }
        }

        // Create rooms using simple grid layout
        int roomSize = 10;
        int roomSpacing = 15;
        ArrayList<int[]> roomCenters = new ArrayList<>();

        for (int rx = roomSpacing; rx < mapWidth - roomSpacing; rx += roomSpacing) {
            for (int ry = roomSpacing; ry < mapHeight - roomSpacing; ry += roomSpacing) {
                // Add some randomness to room positions
                int ox = rng.nextInt(5) - 2;
                int oy = rng.nextInt(5) - 2;
                int cx = rx + ox;
                int cy = ry + oy;

                // Carve room
                int halfSize = roomSize / 2 + rng.nextInt(3);
                for (int x = cx - halfSize; x <= cx + halfSize; x++) {
                    for (int y = cy - halfSize; y <= cy + halfSize; y++) {
                        if (x > 1 && x < mapWidth - 2 && y > 1 && y < mapHeight - 2) {
                            tiles[x][y] = 1;
                        }
                    }
                }
                roomCenters.add(new int[] { cx, cy });
            }
        }

        // Connect all rooms with corridors
        for (int i = 0; i < roomCenters.size() - 1; i++) {
            int[] from = roomCenters.get(i);
            int[] to = roomCenters.get(i + 1);
            carveCorridor(tiles, from[0], from[1], to[0], to[1], mapWidth, mapHeight);
        }

        // Also connect some random pairs for more connectivity
        for (int i = 0; i < roomCenters.size() / 2; i++) {
            int a = rng.nextInt(roomCenters.size());
            int b = rng.nextInt(roomCenters.size());
            if (a != b) {
                int[] from = roomCenters.get(a);
                int[] to = roomCenters.get(b);
                carveCorridor(tiles, from[0], from[1], to[0], to[1], mapWidth, mapHeight);
            }
        }

        // Convert to MapData
        MapLoader.MapData mapData = new MapLoader.MapData();
        mapData.gridWidth = mapWidth;
        mapData.gridHeight = mapHeight;

        // Create walls
        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                if (tiles[x][y] == 0) {
                    mapData.walls.add(new Wall(x * TILE_SIZE, y * TILE_SIZE));
                }
            }
        }

        // Set spawn point (first room center)
        if (!roomCenters.isEmpty()) {
            int[] spawn = roomCenters.get(0);
            mapData.entryPoint = new Vector2(spawn[0] * TILE_SIZE, spawn[1] * TILE_SIZE);
            mapData.entries.add(new Entry(spawn[0] * TILE_SIZE, spawn[1] * TILE_SIZE));
        } else {
            mapData.entryPoint = new Vector2(mapWidth / 2 * TILE_SIZE, mapHeight / 2 * TILE_SIZE);
        }

        // Place enemies (not in spawn room)
        int enemyCount = ENEMY_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 5 : 0);
        placeEntities(mapData.enemies, tiles, rng, enemyCount, roomCenters, mapWidth, mapHeight, true);

        // Place traps
        int trapCount = TRAP_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 3 : 0);
        placeTraps(mapData.traps, tiles, rng, trapCount, roomCenters, mapWidth, mapHeight);

        // Place keys
        int keyCount = KEY_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 2 : 0);
        placeKeys(mapData.keys, tiles, rng, keyCount, roomCenters, mapWidth, mapHeight);

        // Place powerups (good mushrooms)
        int powerupCount = 2 + level; // More powerups at higher difficulty
        placePowerups(mapData.powerups, tiles, rng, powerupCount, roomCenters, mapWidth, mapHeight);

        Gdx.app.log("ProceduralMapGenerator", "Generated: " + mapData.walls.size() + " walls, "
                + mapData.enemies.size() + " enemies, " + mapData.keys.size() + " keys, "
                + mapData.powerups.size() + " powerups");

        return mapData;
    }

    private static void carveCorridor(int[][] tiles, int x1, int y1, int x2, int y2, int width, int height) {
        // L-shaped corridor
        int cx = x1;
        int cy = y1;

        // Horizontal first
        while (cx != x2) {
            if (cx > 1 && cx < width - 2 && cy > 1 && cy < height - 2) {
                tiles[cx][cy] = 1;
                if (cy + 1 < height - 2)
                    tiles[cx][cy + 1] = 1; // 2-wide corridor
            }
            cx += (x2 > cx) ? 1 : -1;
        }

        // Then vertical
        while (cy != y2) {
            if (cx > 1 && cx < width - 2 && cy > 1 && cy < height - 2) {
                tiles[cx][cy] = 1;
                if (cx + 1 < width - 2)
                    tiles[cx + 1][cy] = 1; // 2-wide corridor
            }
            cy += (y2 > cy) ? 1 : -1;
        }
    }

    private static void placeEntities(java.util.List<GameObject> list, int[][] tiles, Random rng,
            int count, ArrayList<int[]> rooms, int width, int height, boolean skipFirst) {
        int startRoom = skipFirst ? 1 : 0;
        if (rooms.size() <= startRoom)
            return;

        for (int i = 0; i < count && i < rooms.size() * 3; i++) {
            int roomIdx = startRoom + rng.nextInt(rooms.size() - startRoom);
            int[] room = rooms.get(roomIdx);

            int x = room[0] + rng.nextInt(5) - 2;
            int y = room[1] + rng.nextInt(5) - 2;

            if (x > 2 && x < width - 2 && y > 2 && y < height - 2 && tiles[x][y] == 1) {
                list.add(new Enemy(x * TILE_SIZE, y * TILE_SIZE));
            }
        }
    }

    private static void placeTraps(java.util.List<GameObject> list, int[][] tiles, Random rng,
            int count, ArrayList<int[]> rooms, int width, int height) {
        if (rooms.size() < 2)
            return;

        for (int i = 0; i < count; i++) {
            int roomIdx = 1 + rng.nextInt(rooms.size() - 1); // Skip spawn room
            int[] room = rooms.get(roomIdx);

            int x = room[0] + rng.nextInt(5) - 2;
            int y = room[1] + rng.nextInt(5) - 2;

            if (x > 2 && x < width - 2 && y > 2 && y < height - 2 && tiles[x][y] == 1) {
                list.add(new Trap(x * TILE_SIZE, y * TILE_SIZE));
            }
        }
    }

    private static void placeKeys(java.util.List<GameObject> list, int[][] tiles, Random rng,
            int count, ArrayList<int[]> rooms, int width, int height) {
        if (rooms.size() < 2)
            return;

        for (int i = 0; i < count; i++) {
            int roomIdx = 1 + rng.nextInt(rooms.size() - 1); // Skip spawn room
            int[] room = rooms.get(roomIdx);

            int x = room[0] + rng.nextInt(3) - 1;
            int y = room[1] + rng.nextInt(3) - 1;

            if (x > 2 && x < width - 2 && y > 2 && y < height - 2 && tiles[x][y] == 1) {
                list.add(new Key(x * TILE_SIZE, y * TILE_SIZE));
            }
        }
    }

    private static void placePowerups(java.util.List<GameObject> list, int[][] tiles, Random rng,
            int count, ArrayList<int[]> rooms, int width, int height) {
        if (rooms.size() < 2)
            return;

        for (int i = 0; i < count; i++) {
            int roomIdx = 1 + rng.nextInt(rooms.size() - 1); // Skip spawn room
            int[] room = rooms.get(roomIdx);

            int x = room[0] + rng.nextInt(4) - 2;
            int y = room[1] + rng.nextInt(4) - 2;

            if (x > 2 && x < width - 2 && y > 2 && y < height - 2 && tiles[x][y] == 1) {
                list.add(new PowerUp(x * TILE_SIZE, y * TILE_SIZE));
            }
        }
    }
}
