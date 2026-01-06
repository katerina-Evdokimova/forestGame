package com.mygdx.strangerforest.Game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.I18NBundle;

public class GameSettings {
    public static final float PPM = 16f; // 16 px = 1 метр
    private static final float baseHeight = 560;
    private static final float baseRatio = 700 / baseHeight;

    public static final float UI_WIDTH = 1280;
    public static final float UI_HEIGHT = 700;


    public static final float SCREEN_WIDTH = 1280 / PPM;
    public static final float SCREEN_HEIGHT = 700 / PPM;

    public static final String SKIN_PATH = "skin/skin.json";
}
