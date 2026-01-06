package com.mygdx.strangerforest.World;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

/**
 * MapWorld отвечает за:
 *  - загрузку TMX
 *  - рендер карты через OrthogonalTiledMapRenderer
 *  - сбор прямоугольников коллизии из object-layer (например "wall")
 *  - поиск spawn-объектов (player и т.п.)
 */
public class MapWorld {

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;

    private final Array<Rectangle> solids = new Array<>();

    public MapWorld(String tmxPath) {
        map = new TmxMapLoader().load(tmxPath);
        renderer = new OrthogonalTiledMapRenderer(map, 1f);
    }

    public void render(com.badlogic.gdx.graphics.OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }

    public void dispose() {
        renderer.dispose();
        map.dispose();
    }

    public Array<Rectangle> getSolids() {
        return solids;
    }

    public int getTileWidth() {
        return map.getProperties().get("tilewidth", Integer.class);
    }

    public int getTileHeight() {
        return map.getProperties().get("tileheight", Integer.class);
    }

    public int getWidthInTiles() {
        return map.getProperties().get("width", Integer.class);
    }

    public int getHeightInTiles() {
        return map.getProperties().get("height", Integer.class);
    }

    public int getPixelWidth() {
        return getWidthInTiles() * getTileWidth();
    }

    public int getPixelHeight() {
        return getHeightInTiles() * getTileHeight();
    }

    /**
     * Считает прямоугольники коллизии из object-layer.
     * "grass" в слое "wall" будут и землей, и потолком, и стеной.
     */
    public void loadSolidsFromLayer(String objectLayerName) {
        solids.clear();

        MapLayer layer = map.getLayers().get(objectLayerName);
        if (layer == null) {
            Gdx.app.log("MAP", "Object layer not found: " + objectLayerName);
            return;
        }

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                solids.add(new Rectangle(r));
            }
        }

        Gdx.app.log("MAP", "solids loaded: " + solids.size);
    }

    /**
     * Ищет spawn объект по type/class в указанном object-layer.
     */
    public Vector3 findSpawn(String objectLayerName, String target) {
        MapLayer layer = map.getLayers().get(objectLayerName);
        if (layer == null) {
            Gdx.app.log("SPAWN", "Object layer not found: " + objectLayerName);
            return null;
        }

        for (MapObject obj : layer.getObjects()) {
            String type = obj.getProperties().get("type", String.class);
            String clazz = obj.getProperties().get("class", String.class);

            boolean match =
                target.equals(type) ||
                    target.equals(clazz) ||
                    target.equals(obj.getProperties().get("Class", String.class));

            if (!match) continue;

            Float x = obj.getProperties().get("x", Float.class);
            Float y = obj.getProperties().get("y", Float.class);
            if (x == null || y == null) continue;

            return new Vector3(x, y, 0);
        }

        return null;
    }
}
