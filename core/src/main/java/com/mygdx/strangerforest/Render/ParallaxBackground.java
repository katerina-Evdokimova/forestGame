package com.mygdx.strangerforest.Render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

/**
 * ParallaxBackground — рисует набор слоёв параллакса.
 *
 * Важно:
 * - Рисуем в "мировых" единицах (у вас это пиксели карты), используя camera.combined.
 * - Слой с tileX/tileY будет повторяться, чтобы закрывать весь видимый экран.
 */
public class ParallaxBackground {

    private final Array<ParallaxLayer> layers = new Array<>();
    private final SpriteBatch batch;

    public ParallaxBackground(SpriteBatch batch) {
        this.batch = batch;
    }

    public void addLayer(ParallaxLayer layer) {
        layers.add(layer);
    }

    /**
     * Рисует фон, привязанный к камере с параллаксом.
     *
     * @param camera   камера мира (та же, что и у карты)
     * @param viewW    ширина видимой области в мировых единицах (viewport.worldWidth * zoom)
     * @param viewH    высота видимой области в мировых единицах (viewport.worldHeight * zoom)
     */
    public void render(OrthographicCamera camera, float viewW, float viewH) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float viewLeft = camera.position.x - viewW * 0.5f;
        float viewBottom = camera.position.y - viewH * 0.5f;

        for (int i = 0; i < layers.size; i++) {
            ParallaxLayer layer = layers.get(i);

            float texW = layer.texture.getWidth();
            float texH = layer.texture.getHeight();

            // 🔹 Масштаб: растягиваем текстуру на всю высоту экрана
            float scale = viewH / texH;
            float drawTexW = texW * scale;
            float drawTexH = viewH; // ровно вся высота

            // 🔹 Параллакс-смещение ТОЛЬКО по X
            float parallaxX = viewLeft * layer.parallaxX;

            // 🔹 Выравниваем старт к тайлу (чтобы не "ползло")
            float startX = floorToTile(parallaxX, drawTexW);

            // 🔹 Сколько тайлов нужно, чтобы закрыть экран по X
            int tilesX = (int) Math.ceil(viewW / drawTexW) + 2;

            for (int x = 0; x < tilesX; x++) {
                float drawX = startX + x * drawTexW;

                batch.draw(
                    layer.texture,
                    drawX,
                    viewBottom,          // 🔹 всегда от низа экрана
                    drawTexW,
                    drawTexH
                );
            }
        }

        batch.end();
    }
    private float floorToTile(float value, float tileSize) {
        // floor(value / tileSize) * tileSize
        float k = (float) Math.floor(value / tileSize);
        return k * tileSize;
    }

    public void dispose() {
        layers.clear();
    }
}
