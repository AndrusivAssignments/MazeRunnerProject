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
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Polyline;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public final class MapLoaderForTiledMaps {

    private MapLoaderForTiledMaps() {}

    /** Result of parsing a TMX. */
    public static class TiledMapData {
        public final TiledMap map;

        /** Collision shapes converted to rectangles (good enough for most maze games). */
        public final Array<Rectangle> collisionRects = new Array<>();

        /** Player spawn in WORLD PIXELS (already scaled). Nullable if not found. */
        public Vector2 playerSpawn;

        /** Optional enemy spawns in WORLD PIXELS (already scaled). */
        public final Array<Vector2> enemySpawns = new Array<>();

        /** Scale applied from TMX pixels to game pixels. */
        public final float scale;

        /** TMX tile size (pixels). */
        public final int tmxTileSize;

        public TiledMapData(TiledMap map, float scale, int tmxTileSize) {
            this.map = map;
            this.scale = scale;
            this.tmxTileSize = tmxTileSize;
        }

        public void dispose() {
            if (map != null) map.dispose();
        }
    }

    /**
     * Load a TMX from the assets folder (e.g. "textures/bedroom.tmx" or "maps/bedroom.tmx").
     *
     * @param tmxPath path relative to assets root
     * @param gameTileSize your game tile size in pixels (e.g. 32)
     * @param collisionLayerName object layer that contains collision objects (recommended: "Collision")
     */
    public static TiledMapData load(String tmxPath, int gameTileSize, String collisionLayerName) {
        // Ensure file exists in assets
        FileHandle fh = Gdx.files.internal(tmxPath);

        if (!fh.exists()) {
            throw new IllegalArgumentException("TMX not found in assets: " + tmxPath);
        }

        // Load tiled map
        TiledMap map = new TmxMapLoader().load(tmxPath);

        int tmxTileW = map.getProperties().get("tilewidth", Integer.class);
        // Most of the time tilewidth == tileheight, but if not, still fine for scaling
        float scale = (float) gameTileSize / (float) tmxTileW;

        TiledMapData out = new TiledMapData(map, scale, tmxTileW);

        // --- Collision layer parsing ---
        // If caller passes null/empty, try common layer names
        String layerToUse = collisionLayerName;
        if (layerToUse == null || layerToUse.isEmpty()) {
            layerToUse = firstExistingLayerName(map, "Collision", "Collisions", "Walls", "Wall", "Solid", "solids");
        }

        if (layerToUse != null) {
            MapLayer collisionLayer = map.getLayers().get(layerToUse);
            if (collisionLayer != null) {
                extractCollisionRects(collisionLayer.getObjects(), out.collisionRects, scale);
            }
        }

        // --- Spawn points parsing (optional but super useful) ---
        // Put spawn objects into an Object Layer called "Spawns" (recommended)
        MapLayer spawnsLayer = map.getLayers().get("Spawns");
        if (spawnsLayer != null) {
            extractSpawns(spawnsLayer.getObjects(), out, scale);
        }
        return out;
    }

    // -------------------- helpers --------------------

    private static String firstExistingLayerName(TiledMap map, String... names) {
        for (String n : names) {
            if (map.getLayers().get(n) != null) return n;
        }
        return null;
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
            String name = obj.getName() != null ? obj.getName() : "";
            String type = obj.getProperties().get("type", String.class);
            String kind = obj.getProperties().get("kind", String.class);

            boolean isPlayer =
                    "PlayerSpawn".equalsIgnoreCase(name)
                            || "player".equalsIgnoreCase(type)
                            || "player".equalsIgnoreCase(kind);

            boolean isEnemy =
                    "EnemySpawn".equalsIgnoreCase(name)
                            || "enemy".equalsIgnoreCase(type)
                            || "enemy".equalsIgnoreCase(kind);

            Vector2 pos = getObjectPosition(obj, scale);
            if (pos == null) continue;

            if (isPlayer && out.playerSpawn == null) out.playerSpawn = pos;
            else if (isEnemy) out.enemySpawns.add(pos);
        }
    }


    private static Vector2 getObjectPosition(MapObject obj, float scale) {
        // For rectangles: use bottom-left (Tiled) as position.
        if (obj instanceof RectangleMapObject) {
            Rectangle r = ((RectangleMapObject) obj).getRectangle();
            return new Vector2(r.x * scale, r.y * scale);
        }
        // For ellipses: same, bottom-left of bounds
        if (obj instanceof EllipseMapObject) {
            Ellipse e = ((EllipseMapObject) obj).getEllipse();
            return new Vector2(e.x * scale, e.y * scale);
        }

        // For polygon/polyline: Tiled stores vertices + a base x/y
        if (obj instanceof PolygonMapObject) {
            Polygon p = ((PolygonMapObject) obj).getPolygon();
            float x = p.getX() * scale;
            float y = p.getY() * scale;
            return new Vector2(x, y);
        }
        if (obj instanceof PolylineMapObject) {
            Polyline pl = ((PolylineMapObject) obj).getPolyline();
            float x = pl.getX() * scale;
            float y = pl.getY() * scale;
            return new Vector2(x, y);
        }

        // As fallback, check generic properties
        Float x = obj.getProperties().get("x", Float.class);
        Float y = obj.getProperties().get("y", Float.class);
        if (x != null && y != null) return new Vector2(x * scale, y * scale);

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
            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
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
            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
        }
        return new Rectangle(minX * scale, minY * scale, (maxX - minX) * scale, (maxY - minY) * scale);
    }
}
