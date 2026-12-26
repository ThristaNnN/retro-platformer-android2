package com.retro.platformer.game;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LevelsTest {
    @Test
    public void createsTwentyDistinctValidLevels() {
        List<Level> levels = Levels.createAll();
        assertEquals(20, levels.size());
        assertEquals(20, Levels.COUNT);
        Set<String> names = new HashSet<>();
        for (int index = 0; index < levels.size(); index++) {
            Level level = levels.get(index);
            assertEquals(index + 1, level.getNumber());
            assertTrue(level.getWidth() >= 60);
            assertTrue(level.getPixelWidth() > 320);
            assertTrue(level.getCoinCount() > 0);
            assertFalse(level.getEnemySpawns().isEmpty());
            assertTrue(names.add(level.getName()));

            int spawnColumn = (int) (level.getSpawnX() / Level.TILE_SIZE);
            int spawnRow = (int) (level.getSpawnY() / Level.TILE_SIZE);
            assertTrue(level.isSolidAt(spawnColumn, spawnRow + 1));
            int[] goal = findTile(level, Level.GOAL);
            assertNotNull(goal);
            assertTrue(level.isSolidAt(goal[0], goal[1] + 1));
            for (Level.EnemySpawn spawn : level.getEnemySpawns()) {
                assertTrue(spawn.getX() >= 0f);
                assertTrue(spawn.getX() < level.getPixelWidth());
                assertTrue(spawn.getY() >= 0f);
                assertTrue(spawn.getY() < level.getPixelHeight());
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsRaggedRows() {
        String[] rows = validRows();
        rows[1] = ".";
        Level.parse(1, "invalid", rows);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingGoal() {
        String[] rows = validRows();
        rows[9] = rows[9].replace('G', '.');
        Level.parse(1, "invalid", rows);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicatePlayer() {
        String[] rows = validRows();
        rows[8] = rows[8].substring(0, 4) + "P" + rows[8].substring(5);
        Level.parse(1, "invalid", rows);
    }

    private static String[] validRows() {
        int width = 24;
        char[][] tiles = new char[Level.ROW_COUNT][width];
        for (int row = 0; row < Level.ROW_COUNT; row++) {
            for (int column = 0; column < width; column++) {
                tiles[row][column] = Level.EMPTY;
            }
        }
        for (int column = 0; column < width; column++) {
            tiles[10][column] = Level.SOLID;
            tiles[11][column] = Level.SOLID;
        }
        tiles[9][1] = Level.PLAYER;
        tiles[9][22] = Level.GOAL;
        String[] rows = new String[Level.ROW_COUNT];
        for (int row = 0; row < Level.ROW_COUNT; row++) {
            rows[row] = new String(tiles[row]);
        }
        return rows;
    }

    private static int[] findTile(Level level, char tile) {
        for (int row = 0; row < Level.ROW_COUNT; row++) {
            for (int column = 0; column < level.getWidth(); column++) {
                if (level.tileAt(column, row) == tile) {
                    return new int[]{column, row};
                }
            }
        }
        return null;
    }
}
