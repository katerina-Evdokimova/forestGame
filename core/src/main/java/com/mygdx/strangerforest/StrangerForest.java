package com.mygdx.strangerforest;

import static com.mygdx.strangerforest.Game.GameSettings.SCREEN_HEIGHT;
import static com.mygdx.strangerforest.Game.GameSettings.SCREEN_WIDTH;
import static com.mygdx.strangerforest.Game.GameSettings.SKIN_PATH;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.mygdx.strangerforest.Game.Assets;
import com.mygdx.strangerforest.Screens.GameScreen;

public class StrangerForest extends Game {

    public Skin skin;
    public OrthographicCamera camera;

    public GameScreen gameScreen;

    public Assets assets;

    @Override
    public void create() {
        skin = new Skin(Gdx.files.internal(SKIN_PATH));

        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCREEN_WIDTH, SCREEN_HEIGHT);

        assets = new Assets();
        assets.load();

        gameScreen = new GameScreen(this);
        setScreen(gameScreen);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (skin != null) skin.dispose();
        if (assets != null) assets.dispose();
    }
}
