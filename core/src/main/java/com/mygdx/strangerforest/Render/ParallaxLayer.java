package com.mygdx.strangerforest.Render;

import com.badlogic.gdx.graphics.Texture;

/**
 * Один слой параллакса.
 *
 * texture      — картинка слоя
 * parallaxX/Y  — коэффициенты движения относительно камеры:
 *               0.0 = "прибит к экрану"
 *               1.0 = двигается как мир (как карта)
 *               0.2..0.6 обычно дают хороший эффект глубины
 * tileX/tileY  — нужно ли тайлить текстуру по X/Y
 */
public class ParallaxLayer {
    public final Texture texture;
    public final float parallaxX;
    public final float parallaxY;
    public final boolean tileX;
    public final boolean tileY;

    public ParallaxLayer(Texture texture, float parallaxX, float parallaxY, boolean tileX, boolean tileY) {
        this.texture = texture;
        this.parallaxX = parallaxX;
        this.parallaxY = parallaxY;
        this.tileX = tileX;
        this.tileY = tileY;
    }
}
