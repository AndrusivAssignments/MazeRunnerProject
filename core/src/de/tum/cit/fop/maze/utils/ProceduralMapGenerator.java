package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.entities.*;

import java.util.ArrayList;
import java.util.Random;

/**
 * Procedural map generator for endless survival mode.
 * Uses chunk-based infinite generation - the map never ends!
 * Generates new chunks dynamically as the player explores.
 */
public class ProceduralMapGenerator {

    private static final int TILE_SIZE = 16;
    private static final int CHUNK_SIZE = 30; // tiles per chunk

    // Difficulty scaling - significantly increased for more challenge
    // Base counts per chunk, multiplied by number of chunks for total
    private static final int[] ENEMY_COUNT = { 0, 25, 40, 60, 85, 120 };
    private static final int[] TRAP_COUNT = { 0, 12, 20, 30, 45, 65 };
    private static final int[] KEY_COUNT = { 0, 8, 12, 18, 25, 35 };
    private static final int[] POWERUP_COUNT = { 0, 10, 16, 24, 35, 50 };
    private static final int[] APPLE_COUNT = { 0, 15, 20, 25, 30, 40 };

    /**
     * Generate a procedural map for endless mode.
     * Creates an initial set of chunks and supports infinite expansion.
     */
    public static MapLoader.MapData generate(long seed, int difficulty) {
        Random rng = new Random(seed);
        int level = Math.max(1, Math.min(5, difficulty));

        // Initial map size - will expand infinitely as player moves
        int initialChunksX = 4 + difficulty;
        int initialChunksY = 4 + difficulty;
        int mapWidth = initialChunksX * CHUNK_SIZE;
        int mapHeight = initialChunksY * CHUNK_SIZE;

        Gdx.app.log("ProceduralMapGenerator", "Generating infinite map starting with "
                + mapWidth + "x" + mapHeight + " tiles, seed=" + seed + ", difficulty=" + difficulty);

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

        // Place enemies (not in spawn room) - significantly more enemies
        int enemyCount = ENEMY_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 15 : 0);
        placeEntities(mapData.enemies, tiles, rng, enemyCount, roomCenters, mapWidth, mapHeight, true);

        // Place traps - more traps for challenge
        int trapCount = TRAP_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 10 : 0);
        placeTraps(mapData.traps, tiles, rng, trapCount, roomCenters, mapWidth, mapHeight);

        // Place collectables (gems/coins) - more collectables
        int keyCount = KEY_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 8 : 0);
        placeKeys(mapData.keys, tiles, rng, keyCount, roomCenters, mapWidth, mapHeight);

        // Place powerups (good mushrooms) - significantly more powerups in endless
        int powerupCount = POWERUP_COUNT[level] * 2 + (difficulty > 5 ? (difficulty - 5) * 10 : 0);
        placePowerups(mapData.powerups, tiles, rng, powerupCount, roomCenters, mapWidth, mapHeight);

        // Place apples for level progression (endless mode)
        int appleCount = APPLE_COUNT[level] + (difficulty > 5 ? (difficulty - 5) * 5 : 0);
        placeApples(mapData.collectibles, tiles, rng, appleCount, roomCenters, mapWidth, mapHeight);

        Gdx.app.log("ProceduralMapGenerator", "Generated: " + mapData.walls.size() + " walls, "
                + mapData.enemies.size() + " enemies, " + mapData.keys.size() + " keys, "
                + mapData.powerups.size() + " powerups, " + mapData.collectibles.size() + " apples");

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
                // 20% chance to spawn a BirdEnemy instead of regular Enemy
                if (rng.nextFloat() < 0.2f) {
                    list.add(new BirdEnemy(x * TILE_SIZE, y * TILE_SIZE));
                } else {
                    list.add(new Enemy(x * TILE_SIZE, y * TILE_SIZE));
                }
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

    private static void placeApples(java.util.List<GameObject> list, int[][] tiles, Random rng,
            int count, ArrayList<int[]> rooms, int width, int height) {
        if (rooms.size() < 2)
            return;

        for (int i = 0; i < count; i++) {
            int roomIdx = 1 + rng.nextInt(rooms.size() - 1); // Skip spawn room
            int[] room = rooms.get(roomIdx);

            int x = room[0] + rng.nextInt(5) - 2;
            int y = room[1] + rng.nextInt(5) - 2;

            if (x > 2 && x < width - 2 && y > 2 && y < height - 2 && tiles[x][y] == 1) {
                list.add(new de.tum.cit.fop.maze.entities.Collectible(
                        x * TILE_SIZE, y * TILE_SIZE, de.tum.cit.fop.maze.entities.Collectible.Type.APPLE));
            }
        }
    }

    /**
     * Expand the map in a given direction.
     * Direction: 0=north, 1=east, 2=south, 3=west
     */
    public static void expandMap(MapLoader.MapData mapData, long seed, int difficulty, int direction) {
        Random rng = new Random(seed + direction * 1000 + System.currentTimeMillis());
        int level = Math.max(1, Math.min(5, difficulty));

        int expansionSize = CHUNK_SIZE * 2; // tiles to add
        int currentMaxX = 0, currentMaxY = 0;

        // Find current map bounds from walls
        for (GameObject wall : mapData.walls) {
            if (wall.getPosition().x > currentMaxX)
                currentMaxX = (int) wall.getPosition().x;
            if (wall.getPosition().y > currentMaxY)
                currentMaxY = (int) wall.getPosition().y;
        }
        currentMaxX = currentMaxX / TILE_SIZE + 1;
        currentMaxY = currentMaxY / TILE_SIZE + 1;

        int startX, startY, endX, endY;
        int newWidth = currentMaxX;
        int newHeight = currentMaxY;

        // Determine expansion region based on direction
        switch (direction) {
            case 0: // North (expand Y+)
                startX = 0;
                endX = currentMaxX;
                startY = currentMaxY;
                endY = currentMaxY + expansionSize;
                newHeight += expansionSize;
                break;
            case 1: // East (expand X+)
                startX = currentMaxX;
                endX = currentMaxX + expansionSize;
                startY = 0;
                endY = currentMaxY;
                newWidth += expansionSize;
                break;
            case 2: // South (expand Y-)
                startX = 0;
                endX = currentMaxX;
                startY = -expansionSize;
                endY = 0;
                // Shift existing elements up
                shiftAllEntities(mapData, 0, expansionSize * TILE_SIZE);
                startY = 0;
                endY = expansionSize;
                newHeight += expansionSize;
                break;
            case 3: // West (expand X-)
                startX = -expansionSize;
                endX = 0;
                startY = 0;
                endY = currentMaxY;
                // Shift existing elements right
                shiftAllEntities(mapData, expansionSize * TILE_SIZE, 0);
                startX = 0;
                endX = expansionSize;
                newWidth += expansionSize;
                break;
            default:
                return;
        }

        // Create new rooms in expansion area
        ArrayList<int[]> newRooms = new ArrayList<>();
        int roomSize = 10;
        int roomSpacing = 15;

        for (int rx = startX + roomSpacing / 2; rx < endX - roomSpacing / 2; rx += roomSpacing) {
            for (int ry = startY + roomSpacing / 2; ry < endY - roomSpacing / 2; ry += roomSpacing) {
                int ox = rng.nextInt(5) - 2;
                int oy = rng.nextInt(5) - 2;
                int cx = rx + ox;
                int cy = ry + oy;

                // Carve room (add floor space by not adding walls)
                int halfSize = roomSize / 2 + rng.nextInt(3);
                java.util.HashSet<String> floorTiles = new java.util.HashSet<>();

                for (int x = cx - halfSize; x <= cx + halfSize; x++) {
                    for (int y = cy - halfSize; y <= cy + halfSize; y++) {
                        floorTiles.add(x + "," + y);
                    }
                }

                // Add walls around the room
                for (int x = startX; x < endX; x++) {
                    for (int y = startY; y < endY; y++) {
                        if (!floorTiles.contains(x + "," + y)) {
                            // Only add wall if not already covered
                            boolean exists = false;
                            for (GameObject w : mapData.walls) {
                                if (Math.abs(w.getPosition().x - x * TILE_SIZE) < 1 &&
                                        Math.abs(w.getPosition().y - y * TILE_SIZE) < 1) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                mapData.walls.add(new Wall(x * TILE_SIZE, y * TILE_SIZE));
                            }
                        }
                    }
                }

                newRooms.add(new int[] { cx, cy });
            }
        }

        // Connect new rooms with corridors (remove walls along corridor path)
        for (int i = 0; i < newRooms.size() - 1; i++) {
            int[] from = newRooms.get(i);
            int[] to = newRooms.get(i + 1);
            carveCorridorRemoveWalls(mapData, from[0], from[1], to[0], to[1]);
        }

        // Connect new area to existing map
        if (!newRooms.isEmpty()) {
            int[] firstNewRoom = newRooms.get(0);
            int connectX = (direction == 1) ? startX - 5 : (direction == 3) ? endX + 5 : firstNewRoom[0];
            int connectY = (direction == 0) ? startY - 5 : (direction == 2) ? endY + 5 : firstNewRoom[1];
            carveCorridorRemoveWalls(mapData, connectX, connectY, firstNewRoom[0], firstNewRoom[1]);
        }

        // Add enemies, keys, powerups to new rooms
        int enemyCount = Math.max(5, ENEMY_COUNT[level] / 3);
        int keyCount = Math.max(2, KEY_COUNT[level] / 3);
        int powerupCount = Math.max(2, POWERUP_COUNT[level] / 3);

        for (int i = 0; i < enemyCount && !newRooms.isEmpty(); i++) {
            int[] room = newRooms.get(rng.nextInt(newRooms.size()));
            int x = room[0] + rng.nextInt(5) - 2;
            int y = room[1] + rng.nextInt(5) - 2;
            mapData.enemies.add(new Enemy(x * TILE_SIZE, y * TILE_SIZE));
        }

        for (int i = 0; i < keyCount && !newRooms.isEmpty(); i++) {
            int[] room = newRooms.get(rng.nextInt(newRooms.size()));
            int x = room[0] + rng.nextInt(3) - 1;
            int y = room[1] + rng.nextInt(3) - 1;
            mapData.keys.add(new Key(x * TILE_SIZE, y * TILE_SIZE));
        }

        for (int i = 0; i < powerupCount && !newRooms.isEmpty(); i++) {
            int[] room = newRooms.get(rng.nextInt(newRooms.size()));
            int x = room[0] + rng.nextInt(4) - 2;
            int y = room[1] + rng.nextInt(4) - 2;
            mapData.powerups.add(new PowerUp(x * TILE_SIZE, y * TILE_SIZE));
        }

        // Update map dimensions
        mapData.gridWidth = newWidth;
        mapData.gridHeight = newHeight;

        Gdx.app.log("ProceduralMapGenerator", "Expanded map in direction " + direction +
                ", new size: " + newWidth + "x" + newHeight +
                ", added " + newRooms.size() + " rooms");
    }

    private static void shiftAllEntities(MapLoader.MapData mapData, float dx, float dy) {
        for (GameObject obj : mapData.walls)
            obj.getPosition().add(dx, dy);
        for (GameObject obj : mapData.enemies)
            obj.getPosition().add(dx, dy);
        for (GameObject obj : mapData.keys)
            obj.getPosition().add(dx, dy);
        for (GameObject obj : mapData.powerups)
            obj.getPosition().add(dx, dy);
        for (GameObject obj : mapData.traps)
            obj.getPosition().add(dx, dy);
        for (GameObject obj : mapData.exits)
            obj.getPosition().add(dx, dy);
        for (GameObject obj : mapData.entries)
            obj.getPosition().add(dx, dy);
        mapData.entryPoint.add(dx, dy);
    }

    private static void carveCorridorRemoveWalls(MapLoader.MapData mapData, int x1, int y1, int x2, int y2) {
        int cx = x1, cy = y1;
        java.util.HashSet<String> corridorTiles = new java.util.HashSet<>();

        // Horizontal first
        while (cx != x2) {
            corridorTiles.add(cx + "," + cy);
            corridorTiles.add(cx + "," + (cy + 1));
            cx += (x2 > cx) ? 1 : -1;
        }
        // Then vertical
        while (cy != y2) {
            corridorTiles.add(cx + "," + cy);
            corridorTiles.add((cx + 1) + "," + cy);
            cy += (y2 > cy) ? 1 : -1;
        }

        // Remove walls in corridor path
        mapData.walls.removeIf(wall -> {
            int wx = (int) (wall.getPosition().x / TILE_SIZE);
            int wy = (int) (wall.getPosition().y / TILE_SIZE);
            return corridorTiles.contains(wx + "," + wy);
        });
    }
}
