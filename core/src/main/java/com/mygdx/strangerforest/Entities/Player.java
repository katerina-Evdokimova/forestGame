package com.mygdx.strangerforest.Entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Player — сущность с физикой платформера.
 *
 * Координаты:
 *  - position.x = центр по X
 *  - position.y = низ по Y (ноги)
 *
 * Важно: Player НЕ читает клавиатуру. Вся обработка input должна быть снаружи (в GameScreen).
 *
 * Коллизии:
 *  - solids (например wall/grass) — полностью "твёрдые": земля + потолок + стены.
 *  - игрок не может войти в прямоугольники.
 */
public class Player {

    // Позиция (центр X, низ Y)
    private final Vector2 position = new Vector2();

    // Скорость (px/sec)
    private final Vector2 velocity = new Vector2();

    // Размеры (px)
    private final float width;
    private final float height;

    // Параметры движения
    private float runSpeed = 320f;       // px/sec
    private float jumpVelocity = 720f;   // px/sec
    private float gravity = -4000f;      // px/sec^2 (отрицательная => вниз)

    // Состояние
    private boolean grounded = false;

    // AABB для коллизий
    private final Rectangle bounds = new Rectangle();

    public Player(float startX, float startY, float width, float height) {
        this.position.set(startX, startY);
        this.width = width;
        this.height = height;
        updateBounds();
    }

    /**
     * Задает "желание" двигаться влево/вправо.
     * @param dir -1..1 (например -1 влево, +1 вправо)
     */
    public void setMoveDir(float dir) {
        dir = MathUtils.clamp(dir, -1f, 1f);
        velocity.x = dir * runSpeed;
    }

    /**
     * Попытка прыжка. Срабатывает только если игрок на земле.
     */
    public void requestJump() {
        if (!grounded) return;
        velocity.y = jumpVelocity;
        grounded = false;
    }

    /**
     * Физика кадра: гравитация, перемещения, коллизии.
     */
    public void update(float delta, float mapPixelW, float mapPixelH, Array<Rectangle> solids) {
        // 1) Гравитация
        velocity.y += gravity * delta;

        // 2) Движение + коллизии по X
        moveX(delta, solids);

        // 3) Движение + коллизии по Y
        moveY(delta, solids);

        // 4) Ограничение по границам карты (как крайний "предохранитель")
        clampToMap(mapPixelW, mapPixelH);

        updateBounds();
    }

    /**
     * Перемещение по X с "выталкиванием" из solid прямоугольников.
     */
    private void moveX(float delta, Array<Rectangle> solids) {
        float dx = velocity.x * delta;
        if (dx == 0f) return;

        position.x += dx;
        updateBounds();

        for (int i = 0; i < solids.size; i++) {
            Rectangle s = solids.get(i);
            if (!bounds.overlaps(s)) continue;

            if (dx > 0) {
                // Шли вправо => уперлись в левую грань s
                float playerRight = bounds.x + bounds.width;
                float penetration = playerRight - s.x;
                position.x -= penetration;
            } else {
                // Шли влево => уперлись в правую грань s
                float wallRight = s.x + s.width;
                float penetration = wallRight - bounds.x;
                position.x += penetration;
            }

            updateBounds();
            velocity.x = 0f;
        }
    }

    /**
     * Перемещение по Y с "выталкиванием" из solid прямоугольников.
     * Здесь же определяется grounded.
     */
    private void moveY(float delta, Array<Rectangle> solids) {
        float dy = velocity.y * delta;
        if (dy == 0f) return;

        grounded = false; // пересчитаем в процессе

        position.y += dy;
        updateBounds();

        for (int i = 0; i < solids.size; i++) {
            Rectangle s = solids.get(i);
            if (!bounds.overlaps(s)) continue;

            if (dy > 0) {
                // Вверх => удар головой о потолок
                float playerTop = bounds.y + bounds.height;
                float penetration = playerTop - s.y;
                position.y -= penetration;
                velocity.y = 0f;
            } else {
                // Вниз => приземление на землю
                float wallTop = s.y + s.height;
                float penetration = wallTop - bounds.y;
                position.y += penetration;
                velocity.y = 0f;
                grounded = true;
            }

            updateBounds();
        }
    }

    /**
     * Границы карты: не даем уйти за пределы.
     */
    private void clampToMap(float mapW, float mapH) {
        float halfW = width * 0.5f;

        position.x = MathUtils.clamp(position.x, halfW, Math.max(halfW, mapW - halfW));
        position.y = MathUtils.clamp(position.y, 0f, Math.max(0f, mapH - height));

        // Если прижались к нижнему краю карты — считаем, что на земле
        if (position.y <= 0.0001f) {
            grounded = true;
            if (velocity.y < 0f) velocity.y = 0f;
        }
    }

    private void updateBounds() {
        bounds.set(position.x - width / 2f, position.y, width, height);
    }

    public void render(ShapeRenderer sr) {
        sr.setColor(Color.CYAN);
        sr.ellipse(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    public float getX() { return position.x; }
    public float getY() { return position.y; }
    public Rectangle getBounds() { return bounds; }
    public boolean isGrounded() { return grounded; }
}
