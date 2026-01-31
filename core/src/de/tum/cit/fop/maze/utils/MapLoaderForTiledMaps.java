package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Polyline;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public final class MapLoaderForTiledMaps {

    private MapLoaderForTiledMaps() {
    }

    /** Result of parsing a TMX. */
    public static class TiledMapData {
        public final TiledMap map;

        /** Collision shapes converted to rectangles (scaled into your WORLD PIXELS). */
        public final Array<Rectangle> collisionRects = new Array<>();

        /** Player spawn in WORLD PIXELS (already scaled). Nullable if not found. */
        public Vector2 playerSpawn;

        /** Enemy spawns in WORLD PIXELS (already scaled). */
        public final Array<Vector2> enemySpawns = new Array<>();

        /** Scale applied from TMX pixels to your game pixels. */
        public final float scale;

        /** TMX tile size (pixels). */
        public final int tmxTileSize;

        /** Collectibles found in the map (Object, Type). */
        public final Array<Object> rawCollectibles = new Array<>();

        public TiledMapData(TiledMap map, float scale, int tmxTileSize) {
            this.map = map;
            this.scale = scale;
            this.tmxTileSize = tmxTileSize;
        }

        public void dispose() {
            if (map != null)
                map.dispose();
        }
    }

    /**
     * @param tmxPath            path relative to assets root, e.g.
     *                           "maps/tiledMaps/Level_1.tmx"
     * @param gameTileSize       your game tile size in pixels (you use 16)
     * @param collisionLayerName object layer name that contains collisions (your
     *                           TMX uses "Collision")
     */
    public static TiledMapData load(String tmxPath, int gameTileSize, String collisionLayerName) {
        // ✅ CHANGED: verify TMX exists
        FileHandle fh = Gdx.files.internal(tmxPath);
        if (!fh.exists()) {
            throw new IllegalArgumentException("TMX not found in assets: " + tmxPath);
        }

        // Load tiled map
        TiledMap map = new TmxMapLoader().load(tmxPath);

        int tmxTileW = map.getProperties().get("tilewidth", Integer.class);
        float scale = (float) gameTileSize / (float) tmxTileW;

        TiledMapData out = new TiledMapData(map, scale, tmxTileW);

        // -------------------- COLLISION --------------------
        String layerToUse = collisionLayerName;
        MapLayer collisionLayer = null;

        if (layerToUse != null && !layerToUse.isEmpty()) {
            // Explicit name provided: check for Object Layer first, then any layer
            for (MapLayer layer : map.getLayers()) {
                if (layer.getName().equalsIgnoreCase(layerToUse) && !(layer instanceof TiledMapTileLayer)) {
                    collisionLayer = layer;
                    break;
                }
            }
            if (collisionLayer == null) {
                collisionLayer = map.getLayers().get(layerToUse);
            }
        } else {
            // No name provided: search for candidates
            String[] candidates = { "Collision", "Collisions", "Walls", "Wall", "Solid", "solids" };
            // 1. Prefer Object Layer
            for (String c : candidates) {
                for (MapLayer layer : map.getLayers()) {
                    if (layer.getName().equalsIgnoreCase(c) && !(layer instanceof TiledMapTileLayer)) {
                        collisionLayer = layer;
                        break;
                    }
                }
                if (collisionLayer != null)
                    break;
            }
            // 2. Fallback to any layer
            if (collisionLayer == null) {
                for (String c : candidates) {
                    collisionLayer = map.getLayers().get(c);
                    if (collisionLayer != null)
                        break;
                }
            }
        }

        if (collisionLayer != null) {
            if (collisionLayer instanceof TiledMapTileLayer) {
                extractTileCollision((TiledMapTileLayer) collisionLayer, out.collisionRects, scale, out.tmxTileSize);
            } else {
                extractCollisionRects(collisionLayer.getObjects(), out.collisionRects, scale);
            }
        }

        // -------------------- SPAWNS --------------------
        // ✅ CHANGED: your TMX has TWO spawn layers: "Player Spawn" and "Enemy Spawn"
        MapLayer playerLayer = map.getLayers().get("Player Spawn");
        if (playerLayer != null)
            extractSpawns(playerLayer.getObjects(), out, scale);

        MapLayer enemyLayer = map.getLayers().get("Enemy Spawn");
        if (enemyLayer != null)
            extractSpawns(enemyLayer.getObjects(), out, scale);

        // Optional combined layer support
        MapLayer spawnsLayer = map.getLayers().get("Spawns");
        if (spawnsLayer != null)
            extractSpawns(spawnsLayer.getObjects(), out, scale);

        // -------------------- COLLECTIBLES --------------------
        String[] collectibleLayers = { "Objects", "Collectibles", "Items", "Object Layer 1", "Apples" };
        for (String layerName : collectibleLayers) {
            MapLayer layer = map.getLayers().get(layerName);
            if (layer != null) {
                extractCollectibles(layer.getObjects(), out, scale);
            }
        }

        return out;
    }

    // -------------------- helpers --------------------

    private static void extractTileCollision(TiledMapTileLayer layer, Array<Rectangle> out, float scale, int tileSize) {
        for (int x = 0; x < layer.getWidth(); x++) {
            for (int y = 0; y < layer.getHeight(); y++) {
                TiledMapTileLayer.Cell cell = layer.getCell(x, y);
                if (cell != null && cell.getTile() != null) {
                    // Create a rectangle for this tile
                    // In LibGDX Tiled maps, (0,0) is bottom-left.
                    float rectX = x * tileSize * scale;
                    float rectY = y * tileSize * scale;
                    float rectW = tileSize * scale;
                    float rectH = tileSize * scale;
                    out.add(new Rectangle(rectX, rectY, rectW, rectH));
                }
            }
        }
    }

    private static void extractCollisionRects(MapObjects objects, Array<Rectangle> out, float scale) {
        for (MapObject obj : objects) {
            // allow disabling collisions per object
            if (obj.getProperties().containsKey("disabled") &&
                    Boolean.TRUE.equals(obj.getProperties().get("disabled", Boolean.class))) {
                continue;
            }

            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                out.add(scaleRect(r, scale));
            } else if (obj instanceof PolygonMapObject) {
                Polygon p = ((PolygonMapObject) obj).getPolygon();
                out.add(boundingRectOfPolygon(p, scale));
            } else if (obj instanceof PolylineMapObject) {
                Polyline pl = ((PolylineMapObject) obj).getPolyline();
                out.add(boundingRectOfPolyline(pl, scale));
            } else if (obj instanceof EllipseMapObject) {
                Ellipse e = ((EllipseMapObject) obj).getEllipse();
                out.add(scaleRect(new Rectangle(e.x, e.y, e.width, e.height), scale));
            }
        }
    }

    private static void extractSpawns(MapObjects objects, TiledMapData out, float scale) {
        for (MapObject obj : objects) {
            // ✅ CHANGED: this is the correct way to read the Tiled "type" field:
            // DO NOT use obj.getName() as "type".
            String name = obj.getName() != null ? obj.getName() : "";
            String type = obj.getProperties().get("type", String.class);
            String kind = obj.getProperties().get("kind", String.class);

            if (type == null)
                type = "";
            if (kind == null)
                kind = "";

            boolean isPlayer =

                    "Player Spawn".equalsIgnoreCase(type)
                            || "PlayerSpawn".equalsIgnoreCase(name)
                            || "player".equalsIgnoreCase(type)
                            || "player".equalsIgnoreCase(kind);

            boolean isEnemy = "Enemy Spawn".equalsIgnoreCase(type)
                    || "EnemySpawn".equalsIgnoreCase(name)
                    || "enemy".equalsIgnoreCase(type)
                    || "enemy".equalsIgnoreCase(kind);
            Vector2 pos = getObjectPosition(obj, scale);
            if (pos == null)
                continue;

            if (isPlayer && out.playerSpawn == null)
                out.playerSpawn = pos;
            else if (isEnemy)
                out.enemySpawns.add(pos);
        }
    }

    private static void extractCollectibles(MapObjects objects, TiledMapData out, float scale) {
        for (MapObject obj : objects) {
            Vector2 pos = getObjectPosition(obj, scale);
            if (pos == null)
                continue;

            // Check properties for type
            String name = obj.getName() != null ? obj.getName() : "";
            String type = obj.getProperties().get("type", String.class);
            if (type == null)
                type = name;

            if (type != null && !type.isEmpty()) {
                // Store as Object pair or custom class?
                // For now, simpler to just store raw data to be processed by GameScreen
                // using a simple wrapper or just MapObject properties
                out.rawCollectibles.add(type); // Store type
                out.rawCollectibles.add(pos); // Store position
            }
        }
    }

    private static Vector2 getObjectPosition(MapObject obj, float scale) {
        if (obj instanceof RectangleMapObject) {
            Rectangle r = ((RectangleMapObject) obj).getRectangle();
            return new Vector2(r.x * scale, r.y * scale);
        }
        if (obj instanceof EllipseMapObject) {
            Ellipse e = ((EllipseMapObject) obj).getEllipse();
            return new Vector2(e.x * scale, e.y * scale);
        }
        if (obj instanceof PolygonMapObject) {
            Polygon p = ((PolygonMapObject) obj).getPolygon();
            return new Vector2(p.getX() * scale, p.getY() * scale);
        }
        if (obj instanceof PolylineMapObject) {
            Polyline pl = ((PolylineMapObject) obj).getPolyline();
            return new Vector2(pl.getX() * scale, pl.getY() * scale);
        }

        // fallback for Point objects
        Float x = obj.getProperties().get("x", Float.class);
        Float y = obj.getProperties().get("y", Float.class);
        if (x != null && y != null)
            return new Vector2(x * scale, y * scale);

        return null;
    }

    private static Rectangle scaleRect(Rectangle r, float scale) {
        return new Rectangle(r.x * scale, r.y * scale, r.width * scale, r.height * scale);
    }

    private static Rectangle boundingRectOfPolygon(Polygon p, float scale) {
        float[] v = p.getTransformedVertices();
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;

        for (int i = 0; i < v.length; i += 2) {
            float x = v[i];
            float y = v[i + 1];
            if (x < minX)
                minX = x;
            if (y < minY)
                minY = y;
            if (x > maxX)
                maxX = x;
            if (y > maxY)
                maxY = y;
        }
        return new Rectangle(minX * scale, minY * scale, (maxX - minX) * scale, (maxY - minY) * scale);
    }

    private static Rectangle boundingRectOfPolyline(Polyline pl, float scale) {
        float[] v = pl.getTransformedVertices();
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;

        for (int i = 0; i < v.length; i += 2) {
            float x = v[i];
            float y = v[i + 1];
            if (x < minX)
                minX = x;
            if (y < minY)
                minY = y;
            if (x > maxX)
                maxX = x;
            if (y > maxY)
                maxY = y;
        }
        return new Rectangle(minX * scale, minY * scale, (maxX - minX) * scale, (maxY - minY) * scale);
    }
}
