package com.mygdx.strangerforest.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mygdx.strangerforest.Camera.CameraController;
import com.mygdx.strangerforest.Entities.Player;
import com.mygdx.strangerforest.Game.GameResources;
import com.mygdx.strangerforest.Render.ParallaxBackground;
import com.mygdx.strangerforest.Render.ParallaxLayer;
import com.mygdx.strangerforest.StrangerForest;
import com.mygdx.strangerforest.World.MapWorld;

public class GameScreen extends ScreenAdapter {

    private final StrangerForest game;

    private final OrthographicCamera camera;
    private final Viewport viewport;

    // Мир (карта+рендер+коллизии)
    private MapWorld world;

    // Камера
    private CameraController cameraController;

    // Игрок
    private Player player;

    // Рисование игрока (oval)
    private ShapeRenderer shapeRenderer;

    // Вспомогательное для клика по карте (оставляем)
    private final Vector3 tmpTouch = new Vector3();

    // --- Настройки ---
    private final float startZoom = 5.0f;

    private final float playerWidth = 16f;
    private final float playerHeight = 32f;

    // Игрок в нижней трети
    private final float playerScreenYNorm = 0.33f;
    private final float followLerpPerSecond = 8.0f;

    // Чтобы прыжок не "спамился" при удержании — ловим edge
    private boolean jumpWasDown = false;

    // Фон
    private SpriteBatch batch;
    private ParallaxBackground parallax;

    public GameScreen(StrangerForest game) {
        this.game = game;

        this.camera = game.camera;
        this.viewport = new FitViewport(camera.viewportWidth, camera.viewportHeight, camera);

        batch = new SpriteBatch();

        // Параллакс фон
                parallax = new ParallaxBackground(batch);

        // ВАЖНО: пути — это файлы в core/assets (например core/assets/backgrounds/...)
        //
        // - дальний слой: маленький parallaxX (едет медленно)
        // - ближний слой: больше parallaxX (едет быстрее)
        parallax.addLayer(new ParallaxLayer(
            game.assets.tex(GameResources.BG_LAYER_1),
            0.00f, 0.0f,
            true, false
        ));

        parallax.addLayer(new ParallaxLayer(
            game.assets.tex(GameResources.BG_LAYER_2),
            0.05f, 0.0f,
            true, false
        ));

        parallax.addLayer(new ParallaxLayer(
            game.assets.tex(GameResources.BG_LAYER_3),
            0.10f, 0.0f,
            true, false
        ));

        parallax.addLayer(new ParallaxLayer(
            game.assets.tex(GameResources.BG_LAYER_4),
            0.20f, 0.0f,
            true, false
        ));

        // 1) Загружаем мир
        world = new MapWorld(GameResources.MAP_FIRST);
        world.loadSolidsFromLayer("wall");

        // 2) Создаем игрока из spawn
        Vector3 spawn = world.findSpawn("Слой объектов 1", "player");
        if (spawn != null) {
            player = new Player(spawn.x, spawn.y, playerWidth, playerHeight);
            Gdx.app.log("PLAYER", "spawn x=" + spawn.x + " y=" + spawn.y);
        } else {
            Gdx.app.log("PLAYER", "No player spawn found (type/class=player).");
        }

        // 3) Камера и её контроллер
        camera.zoom = startZoom;
        cameraController = new CameraController(camera, viewport, playerScreenYNorm, followLerpPerSecond);

        // 4) Renderer для овала
        shapeRenderer = new ShapeRenderer();

        // 5) Input:
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (button != Input.Buttons.LEFT) return false;

                tmpTouch.set(screenX, screenY, 0);
                viewport.unproject(tmpTouch);

                int tileX = (int) (tmpTouch.x / world.getTileWidth());
                int tileY = (int) (tmpTouch.y / world.getTileHeight());

                Gdx.app.log("MAP_CLICK", "tile=(" + tileX + "," + tileY + ")");
                return true;
            }
        });
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        camera.zoom = startZoom;

        if (player != null) {
            cameraController.snapTo(player.getX(), player.getY(), world.getPixelWidth(), world.getPixelHeight());
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);

        if (player != null) {
            cameraController.snapTo(player.getX(), player.getY(), world.getPixelWidth(), world.getPixelHeight());
        }
    }

    @Override
    public void render(float delta) {
        // --- 1) INPUT---
        if (player != null) {
            // Движение влево/вправо
            float dir = 0f;
            if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT))  dir -= 1f;
            if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dir += 1f;
            player.setMoveDir(dir);

            // Прыжок: edge-trigger
            boolean jumpDown =
                Gdx.input.isKeyPressed(Input.Keys.SPACE) ||
                    Gdx.input.isKeyPressed(Input.Keys.W) ||
                    Gdx.input.isKeyPressed(Input.Keys.UP);

            if (jumpDown && !jumpWasDown) {
                player.requestJump();
            }
            jumpWasDown = jumpDown;

            // --- 2) UPDATE игрока (физика+коллизии) ---
            player.update(delta, world.getPixelWidth(), world.getPixelHeight(), world.getSolids());

            // --- 3) UPDATE камеры ---
            cameraController.follow(delta, player.getX(), player.getY(), world.getPixelWidth(), world.getPixelHeight());
        }

        // --- 4) Render pipeline ---
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        camera.update();

        float viewW = viewport.getWorldWidth() * camera.zoom;
        float viewH = viewport.getWorldHeight() * camera.zoom;

        // 0) Фон (до карты)
        if (parallax != null) {
            parallax.render(camera, viewW, viewH);
        }

        // 1) Карта
        world.render(camera);

        // 2) Игрок
        // Игрок поверх карты
        if (player != null) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            player.render(shapeRenderer);
            shapeRenderer.end();
        }
    }

    @Override
    public void dispose() {
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (world != null) world.dispose();
    }
}
