package com.mygdx.strangerforest.Camera;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * CameraController отвечает только за:
 *  - позиционирование камеры (follow)
 *  - удержание игрока в нижней трети
 *  - clamp по границам карты
 */
public class CameraController {

    private final OrthographicCamera camera;
    private final Viewport viewport;

    // Игрок в нижней трети (0.33 ≈ нижняя треть)
    private final float playerScreenYNorm;

    // Плавность слежения (чем больше — тем быстрее догоняет)
    private final float followLerpPerSecond;

    public CameraController(OrthographicCamera camera, Viewport viewport,
                            float playerScreenYNorm, float followLerpPerSecond) {
        this.camera = camera;
        this.viewport = viewport;
        this.playerScreenYNorm = playerScreenYNorm;
        this.followLerpPerSecond = followLerpPerSecond;
    }

    /**
     * Мягкое слежение за точкой (playerX, playerYBottom).
     * playerYBottom — Y ног игрока (как у Player.getY()).
     */
    public void follow(float delta, float playerX, float playerYBottom,
                       int mapPixelW, int mapPixelH) {

        float targetX = playerX;
        float targetY = desiredCameraYForPlayer(playerYBottom);

        // FPS-независимое сглаживание
        float alpha = 1f - (float) Math.exp(-followLerpPerSecond * delta);

        camera.position.x = MathUtils.lerp(camera.position.x, targetX, alpha);
        camera.position.y = MathUtils.lerp(camera.position.y, targetY, alpha);

        clampToMap(mapPixelW, mapPixelH);
    }

    /**
     * Мгновенно поставить камеру на игрока (без lerp).
     */
    public void snapTo(float playerX, float playerYBottom, int mapPixelW, int mapPixelH) {
        camera.position.x = playerX;
        camera.position.y = desiredCameraYForPlayer(playerYBottom);
        clampToMap(mapPixelW, mapPixelH);
        camera.update();
    }

    private float desiredCameraYForPlayer(float playerYBottom) {
        float visibleH = viewport.getWorldHeight() * camera.zoom;
        // bottom = cameraY - visibleH/2
        // playerY должен быть на bottom + visibleH * norm
        // => cameraY = playerY + visibleH/2 - visibleH*norm
        return playerYBottom + (visibleH * 0.5f) - (visibleH * playerScreenYNorm);
    }

    private void clampToMap(int mapPixelW, int mapPixelH) {
        float halfW = (viewport.getWorldWidth() * camera.zoom) * 0.5f;
        float halfH = (viewport.getWorldHeight() * camera.zoom) * 0.5f;

        camera.position.x = MathUtils.clamp(camera.position.x, halfW, Math.max(halfW, mapPixelW - halfW));
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, Math.max(halfH, mapPixelH - halfH));
    }
}
