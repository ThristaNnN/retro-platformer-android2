package com.retro.platformer.game;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GameEngineTest {
    @Test
    public void defaultGameContainsTwentyLevels() {
        GameEngine engine = new GameEngine();
        assertEquals(20, engine.getLevelCount());
        assertEquals(GameEngine.State.MENU, engine.getState());
        engine.startNewRun();
        assertEquals(GameEngine.State.PLAYING, engine.getState());
        assertEquals(1, engine.getLevelNumber());
    }

    @Test
    public void playerMovesAndJumps() {
        GameEngine engine = new GameEngine(Collections.singletonList(flatLevel(1, 30)));
        engine.startNewRun();
        float startX = engine.getPlayerX();
        engine.setRight(true);
        for (int index = 0; index < 30; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertTrue(engine.getPlayerX() > startX);
        engine.setRight(false);
        for (int index = 0; index < 5; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        float groundY = engine.getPlayerY();
        engine.pressJump();
        engine.update(GameEngine.FIXED_STEP);
        assertTrue(engine.getPlayerY() < groundY);
        assertTrue(engine.getPlayerVelocityY() < 0f);
        engine.releaseJump();
    }

    @Test
    public void collectsCoinsAndAwardsPoints() {
        Level level = flatLevelWithFeature(1, 20, Level.COIN, 4);
        GameEngine engine = new GameEngine(Collections.singletonList(level));
        engine.startNewRun();
        engine.setRight(true);
        for (int index = 0; index < 240 && engine.getCoins() == 0; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(1, engine.getCoins());
        assertEquals(100, engine.getScore());
    }

    @Test
    public void pauseStopsSimulation() {
        GameEngine engine = new GameEngine(Collections.singletonList(flatLevel(1, 30)));
        engine.startNewRun();
        engine.setRight(true);
        for (int index = 0; index < 10; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        engine.togglePause();
        float x = engine.getPlayerX();
        float y = engine.getPlayerY();
        for (int index = 0; index < 60; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(GameEngine.State.PAUSED, engine.getState());
        assertEquals(x, engine.getPlayerX(), 0.001f);
        assertEquals(y, engine.getPlayerY(), 0.001f);
        engine.primaryAction();
        assertEquals(GameEngine.State.PLAYING, engine.getState());
    }

    @Test
    public void reachingGoalAdvancesToNextLevel() {
        GameEngine engine = new GameEngine(Arrays.asList(flatLevel(1, 20), flatLevel(2, 20)));
        engine.startNewRun();
        engine.setRight(true);
        for (int index = 0; index < 600 && engine.getCurrentLevelIndex() == 0; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(1, engine.getCurrentLevelIndex());
        assertEquals(GameEngine.State.PLAYING, engine.getState());
        assertEquals(500, engine.getScore());
    }

    @Test
    public void deathReturnsToLevelOneAndResetsRun() {
        Level first = flatLevelWithFeature(1, 20, Level.COIN, 4);
        Level second = flatLevelWithFeature(2, 20, Level.SPIKES, 5);
        GameEngine engine = new GameEngine(Arrays.asList(first, second));
        engine.startNewRun();
        engine.setRight(true);
        for (int index = 0; index < 600 && engine.getCurrentLevelIndex() == 0; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(1, engine.getCurrentLevelIndex());
        engine.setRight(true);
        for (int index = 0; index < 240 && engine.getState() != GameEngine.State.DYING; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(GameEngine.State.DYING, engine.getState());
        for (int index = 0; index < 120; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(GameEngine.State.PLAYING, engine.getState());
        assertEquals(0, engine.getCurrentLevelIndex());
        assertEquals(0, engine.getScore());
        assertEquals(0, engine.getCoins());
        assertEquals(1, engine.getDeaths());
        assertEquals(Level.COIN, first.tileAt(4, 9));
    }

    @Test
    public void enemyContactKillsPlayer() {
        GameEngine engine = new GameEngine(Collections.singletonList(
                flatLevelWithFeature(1, 24, Level.ENEMY, 6)));
        engine.startNewRun();
        engine.setRight(true);
        for (int index = 0; index < 240 && engine.getState() != GameEngine.State.DYING; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(GameEngine.State.DYING, engine.getState());
        assertEquals(1, engine.getDeaths());
    }

    @Test
    public void fallingOutOfWorldKillsPlayer() {
        Level level = buildLevel(1, 20, Level.EMPTY, 0, false);
        GameEngine engine = new GameEngine(Collections.singletonList(level));
        engine.startNewRun();
        for (int index = 0; index < 240 && engine.getState() != GameEngine.State.DYING; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(GameEngine.State.DYING, engine.getState());
    }

    @Test
    public void completingFinalLevelWinsGame() {
        GameEngine engine = new GameEngine(Collections.singletonList(flatLevel(1, 16)));
        engine.startNewRun();
        engine.setRight(true);
        for (int index = 0; index < 600 && engine.getState() != GameEngine.State.WON; index++) {
            engine.update(GameEngine.FIXED_STEP);
        }
        assertEquals(GameEngine.State.WON, engine.getState());
        assertEquals(500, engine.getScore());
    }

    private static Level flatLevel(int number, int width) {
        return buildLevel(number, width, Level.EMPTY, 0, true);
    }

    private static Level flatLevelWithFeature(int number, int width, char feature, int featureColumn) {
        return buildLevel(number, width, feature, featureColumn, true);
    }

    private static Level buildLevel(int number, int width, char feature, int featureColumn,
                                    boolean withGround) {
        char[][] tiles = new char[Level.ROW_COUNT][width];
        for (int row = 0; row < Level.ROW_COUNT; row++) {
            for (int column = 0; column < width; column++) {
                tiles[row][column] = Level.EMPTY;
            }
        }
        if (withGround) {
            for (int column = 0; column < width; column++) {
                tiles[10][column] = Level.SOLID;
                tiles[11][column] = Level.SOLID;
            }
        }
        tiles[9][1] = Level.PLAYER;
        tiles[9][width - 2] = Level.GOAL;
        if (feature != Level.EMPTY) {
            tiles[9][featureColumn] = feature;
        }
        String[] rows = new String[Level.ROW_COUNT];
        for (int row = 0; row < Level.ROW_COUNT; row++) {
            rows[row] = new String(tiles[row]);
        }
        return Level.parse(number, "test", rows);
    }
}
