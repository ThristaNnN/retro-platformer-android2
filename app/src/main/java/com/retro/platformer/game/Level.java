package com.retro.platformer.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Level {
    public static final int TILE_SIZE = 16;
    public static final int ROW_COUNT = 12;
    public static final char EMPTY = '.';
    public static final char SOLID = '#';
    public static final char BRICK = 'B';
    public static final char BONUS = '?';
    public static final char USED = 'o';
    public static final char COIN = 'C';
    public static final char SPIKES = '^';
    public static final char ENEMY = 'E';
    public static final char SPIKER = 'S';
    public static final char PLAYER = 'P';
    public static final char GOAL = 'G';

    private final int number;
    private final String name;
    private final char[][] tiles;
    private final char[][] initialTiles;
    private final int width;
    private final float spawnX;
    private final float spawnY;
    private final List<EnemySpawn> enemySpawns;
    private final int coinCount;

    private Level(int number, String name, char[][] tiles, int width, float spawnX, float spawnY,
                  List<EnemySpawn> enemySpawns, int coinCount) {
        this.number = number;
        this.name = name;
        this.tiles = tiles;
        this.initialTiles = new char[ROW_COUNT][width];
        for (int row = 0; row < ROW_COUNT; row++) {
            this.initialTiles[row] = tiles[row].clone();
        }
        this.width = width;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.enemySpawns = Collections.unmodifiableList(enemySpawns);
        this.coinCount = coinCount;
    }

    public static Level parse(int number, String name, String[] rows) {
        if (rows.length != ROW_COUNT) {
            throw new IllegalArgumentException("A level must contain exactly 12 rows");
        }
        if (rows[0].isEmpty()) {
            throw new IllegalArgumentException("A level cannot be empty");
        }
        int width = rows[0].length();
        char[][] tiles = new char[ROW_COUNT][width];
        List<EnemySpawn> enemySpawns = new ArrayList<>();
        int players = 0;
        int goals = 0;
        int coins = 0;
        float spawnX = 0;
        float spawnY = 0;

        for (int row = 0; row < ROW_COUNT; row++) {
            if (rows[row].length() != width) {
                throw new IllegalArgumentException("All level rows must have the same length");
            }
            for (int column = 0; column < width; column++) {
                char tile = rows[row].charAt(column);
                switch (tile) {
                    case EMPTY:
                    case SOLID:
                    case BRICK:
                    case BONUS:
                    case USED:
                    case SPIKES:
                    case GOAL:
                        tiles[row][column] = tile;
                        if (tile == GOAL) {
                            goals++;
                        }
                        break;
                    case COIN:
                        tiles[row][column] = tile;
                        coins++;
                        break;
                    case PLAYER:
                        players++;
                        spawnX = column * TILE_SIZE + 3;
                        spawnY = row * TILE_SIZE + 2;
                        tiles[row][column] = EMPTY;
                        break;
                    case ENEMY:
                        enemySpawns.add(new EnemySpawn(column * TILE_SIZE + 2,
                                row * TILE_SIZE + 4, EnemySpawn.Kind.WALKER));
                        tiles[row][column] = EMPTY;
                        break;
                    case SPIKER:
                        enemySpawns.add(new EnemySpawn(column * TILE_SIZE + 2,
                                row * TILE_SIZE + 4, EnemySpawn.Kind.SPIKER));
                        tiles[row][column] = EMPTY;
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown tile: " + tile);
                }
            }
        }

        if (players != 1) {
            throw new IllegalArgumentException("A level must contain exactly one player spawn");
        }
        if (goals != 1) {
            throw new IllegalArgumentException("A level must contain exactly one goal");
        }
        return new Level(number, name, tiles, width, spawnX, spawnY, enemySpawns, coins);
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public int getWidth() {
        return width;
    }

    public int getPixelWidth() {
        return width * TILE_SIZE;
    }

    public int getPixelHeight() {
        return ROW_COUNT * TILE_SIZE;
    }

    public float getSpawnX() {
        return spawnX;
    }

    public float getSpawnY() {
        return spawnY;
    }

    public int getCoinCount() {
        return coinCount;
    }

    public List<EnemySpawn> getEnemySpawns() {
        return enemySpawns;
    }

    public char tileAt(int column, int row) {
        if (row < 0) {
            return EMPTY;
        }
        if (column < 0 || column >= width) {
            return SOLID;
        }
        if (row >= ROW_COUNT) {
            return EMPTY;
        }
        return tiles[row][column];
    }

    public void setTile(int column, int row, char tile) {
        if (column < 0 || column >= width || row < 0 || row >= ROW_COUNT) {
            throw new IndexOutOfBoundsException("Tile outside level");
        }
        tiles[row][column] = tile;
    }

    public void reset() {
        for (int row = 0; row < ROW_COUNT; row++) {
            System.arraycopy(initialTiles[row], 0, tiles[row], 0, width);
        }
    }

    public boolean isSolidAt(int column, int row) {
        return isSolid(tileAt(column, row));
    }

    public static boolean isSolid(char tile) {
        return tile == SOLID || tile == BRICK || tile == BONUS || tile == USED;
    }

    public static final class EnemySpawn {
        public enum Kind {
            WALKER,
            SPIKER
        }

        private final float x;
        private final float y;
        private final Kind kind;

        private EnemySpawn(float x, float y, Kind kind) {
            this.x = x;
            this.y = y;
            this.kind = kind;
        }

        public float getX() {
            return x;
        }

        public float getY() {
            return y;
        }

        public Kind getKind() {
            return kind;
        }
    }
}
