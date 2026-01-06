package com.mygdx.strangerforest.Game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

/**
 * Assets — простой менеджер текстур.

 */
public class Assets implements Disposable {

    private final ObjectMap<String, Texture> textures = new ObjectMap<>();

    /**
     * Загружает все текстуры, которые нужны в игре/экране.
     * Важно: вызывать один раз при старте (например в StrangerForest#create()).
     */
    public void load() {
        // Parallax
        loadTexture(GameResources.BG_LAYER_1);
        loadTexture(GameResources.BG_LAYER_2);
        loadTexture(GameResources.BG_LAYER_3);
        loadTexture(GameResources.BG_LAYER_4);

        // Пример: другие текстуры (пока не используются)
        // loadTexture(GameResources.PLAYER_TILESET_PATH);
        // loadTexture(GameResources.ENEMY_TILESET_PATH);
    }

    public Texture tex(String path) {
        Texture t = textures.get(path);
        if (t == null) {
            // Чтобы ошибка была сразу понятной
            throw new IllegalStateException("Texture not loaded: " + path);
        }
        return t;
    }

    private void loadTexture(String path) {
        if (textures.containsKey(path)) return;

        Texture t = new Texture(Gdx.files.internal(path));
        // Обычно для pixel-art:
        // t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        textures.put(path, t);
    }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) {
            t.dispose();
        }
        textures.clear();
    }
}
