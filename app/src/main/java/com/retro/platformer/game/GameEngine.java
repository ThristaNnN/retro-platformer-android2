package com.retro.platformer.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GameEngine {
    public static final float FIXED_STEP = 1f / 60f;
    public static final float PLAYER_WIDTH = 10f;
    public static final float PLAYER_HEIGHT = 14f;
    public static final float ENEMY_WIDTH = 12f;
    public static final float ENEMY_HEIGHT = 12f;

    private static final float MOVE_SPEED = 82f;
    private static final float GRAVITY = 540f;
    private static final float JUMP_SPEED = 240f;
    private static final float MAX_FALL_SPEED = 300f;
    private static final float WALKER_SPEED = 26f;
    private static final float SPIKER_SPEED = 32f;
    private static final float COYOTE_TIME = 0.10f;
    private static final float JUMP_BUFFER_TIME = 0.12f;
    private static final float DEATH_DELAY = 1.6f;
    private static final float LEVEL_CLEAR_DELAY = 1.5f;

    public enum State {
        MENU,
        PLAYING,
        PAUSED,
        DYING,
        LEVEL_CLEAR,
        WON
    }

    public enum Event {
        JUMP,
        COIN,
        BLOCK,
        STOMP,
        DEATH,
        LEVEL_CLEAR,
        GAME_WON
    }

    private final List<Level> levels;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();
    private final Player player = new Player();
    private Level level;
    private State state;
    private int currentLevelIndex;
    private int score;
    private int coins;
    private int deaths;
    private float stateTimer;
    private float animationTime;
    private float jumpBuffer;
    private float coyoteTimer;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean jumpHeld;

    public GameEngine() {
        this(Levels.createAll());
    }

    GameEngine(List<Level> levels) {
        if (levels == null || levels.isEmpty()) {
            throw new IllegalArgumentException("At least one level is required");
        }
        this.levels = new ArrayList<>(levels);
        loadLevel(0);
        state = State.MENU;
    }

    public void startNewRun() {
        currentLevelIndex = 0;
        score = 0;
        coins = 0;
        deaths = 0;
        events.clear();
        loadLevel(0);
        state = State.PLAYING;
        clearInputs();
    }

    public void primaryAction() {
        switch (state) {
            case MENU:
            case WON:
                startNewRun();
                break;
            case PAUSED:
                togglePause();
                break;
            case LEVEL_CLEAR:
                advanceLevel();
                break;
            default:
                break;
        }
    }

    public void togglePause() {
        if (state == State.PLAYING) {
            state = State.PAUSED;
            clearInputs();
        } else if (state == State.PAUSED) {
            state = State.PLAYING;
            clearInputs();
        }
    }

    public void pause() {
        if (state == State.PLAYING) {
            togglePause();
        }
    }

    public void setLeft(boolean pressed) {
        leftPressed = pressed && state == State.PLAYING;
    }

    public void setRight(boolean pressed) {
        rightPressed = pressed && state == State.PLAYING;
    }

    public void pressJump() {
        if (state == State.PLAYING) {
            jumpHeld = true;
            jumpBuffer = JUMP_BUFFER_TIME;
        }
    }

    public void releaseJump() {
        jumpHeld = false;
        if (player.velocityY < -90f) {
            player.velocityY = -90f;
        }
    }

    public void update(float deltaSeconds) {
        if (deltaSeconds <= 0f) {
            return;
        }
        animationTime += deltaSeconds;
        if (state == State.DYING) {
            stateTimer -= deltaSeconds;
            if (stateTimer <= 0f) {
                resetAfterDeath();
            }
            return;
        }
        if (state == State.LEVEL_CLEAR) {
            stateTimer -= deltaSeconds;
            if (stateTimer <= 0f) {
                advanceLevel();
            }
            return;
        }
        if (state != State.PLAYING) {
            return;
        }

        updatePlayer(deltaSeconds);
        if (state != State.PLAYING) {
            return;
        }
        updateEnemies(deltaSeconds);
        handleEnemyCollisions();
    }

    private void updatePlayer(float deltaSeconds) {
        player.previousY = player.y;
        jumpBuffer = Math.max(0f, jumpBuffer - deltaSeconds);
        coyoteTimer = Math.max(0f, coyoteTimer - deltaSeconds);

        if (jumpBuffer > 0f && coyoteTimer > 0f) {
            player.velocityY = -JUMP_SPEED;
            player.onGround = false;
            coyoteTimer = 0f;
            jumpBuffer = 0f;
            events.add(Event.JUMP);
        }

        float direction = (rightPressed ? 1f : 0f) - (leftPressed ? 1f : 0f);
        player.velocityX = direction * MOVE_SPEED;
        if (direction != 0f) {
            player.facingRight = direction > 0f;
        }
        if (!jumpHeld && player.velocityY < -90f) {
            player.velocityY = -90f;
        }
        player.velocityY = Math.min(MAX_FALL_SPEED, player.velocityY + GRAVITY * deltaSeconds);

        movePlayerHorizontally(player.velocityX * deltaSeconds);
        movePlayerVertically(player.velocityY * deltaSeconds);
        if (player.onGround) {
            coyoteTimer = COYOTE_TIME;
        }

        if (player.y > level.getPixelHeight() + 24f) {
            killPlayer();
            return;
        }
        handleTileInteractions();
    }

    private void movePlayerHorizontally(float distance) {
        player.x += distance;
        int top = floor(player.y);
        int bottom = floor(player.y + PLAYER_HEIGHT - 0.001f);
        if (distance > 0f) {
            int column = floor(player.x + PLAYER_WIDTH);
            for (int row = top; row <= bottom; row++) {
                if (level.isSolidAt(column, row)) {
                    player.x = column * Level.TILE_SIZE - PLAYER_WIDTH;
                    player.velocityX = 0f;
                    break;
                }
            }
        } else if (distance < 0f) {
            int column = floor(player.x);
            for (int row = top; row <= bottom; row++) {
                if (level.isSolidAt(column, row)) {
                    player.x = (column + 1) * Level.TILE_SIZE;
                    player.velocityX = 0f;
                    break;
                }
            }
        }
    }

    private void movePlayerVertically(float distance) {
        player.y += distance;
        player.onGround = false;
        int left = floor(player.x);
        int right = floor(player.x + PLAYER_WIDTH - 0.001f);
        if (distance > 0f) {
            int row = floor(player.y + PLAYER_HEIGHT);
            for (int column = left; column <= right; column++) {
                if (level.isSolidAt(column, row)) {
                    player.y = row * Level.TILE_SIZE - PLAYER_HEIGHT;
                    player.velocityY = 0f;
                    player.onGround = true;
                    break;
                }
            }
        } else if (distance < 0f) {
            int row = floor(player.y);
            for (int column = left; column <= right; column++) {
                if (level.isSolidAt(column, row)) {
                    player.y = (row + 1) * Level.TILE_SIZE;
                    player.velocityY = 0f;
                    hitBlock(column, row);
                    break;
                }
            }
        }
    }

    private void hitBlock(int column, int row) {
        char tile = level.tileAt(column, row);
        if (tile == Level.BONUS) {
            level.setTile(column, row, Level.USED);
            collectCoin();
        } else if (tile == Level.BRICK) {
            level.setTile(column, row, Level.EMPTY);
            score += 50;
            events.add(Event.BLOCK);
        }
    }

    private void handleTileInteractions() {
        int left = floor(player.x);
        int right = floor(player.x + PLAYER_WIDTH - 0.001f);
        int top = floor(player.y);
        int bottom = floor(player.y + PLAYER_HEIGHT - 0.001f);
        for (int row = top; row <= bottom; row++) {
            for (int column = left; column <= right; column++) {
                char tile = level.tileAt(column, row);
                if (tile == Level.COIN) {
                    level.setTile(column, row, Level.EMPTY);
                    collectCoin();
                } else if (tile == Level.GOAL) {
                    completeLevel();
                    return;
                } else if (tile == Level.SPIKES && intersects(
                        player.x, player.y, PLAYER_WIDTH, PLAYER_HEIGHT,
                        column * Level.TILE_SIZE + 2, row * Level.TILE_SIZE + 8, 12, 8)) {
                    killPlayer();
                    return;
                }
            }
        }
    }

    private void collectCoin() {
        coins++;
        score += 100;
        events.add(Event.COIN);
    }

    private void updateEnemies(float deltaSeconds) {
        for (Enemy enemy : enemies) {
            if (!enemy.alive) {
                continue;
            }
            float speed = enemy.kind == Level.EnemySpawn.Kind.SPIKER ? SPIKER_SPEED : WALKER_SPEED;
            float distance = enemy.direction * speed * deltaSeconds;
            enemy.x += distance;
            int top = floor(enemy.y);
            int bottom = floor(enemy.y + ENEMY_HEIGHT - 0.001f);
            if (distance > 0f) {
                int column = floor(enemy.x + ENEMY_WIDTH);
                for (int row = top; row <= bottom; row++) {
                    if (level.isSolidAt(column, row)) {
                        enemy.x = column * Level.TILE_SIZE - ENEMY_WIDTH;
                        enemy.direction = -1;
                        break;
                    }
                }
            } else {
                int column = floor(enemy.x);
                for (int row = top; row <= bottom; row++) {
                    if (level.isSolidAt(column, row)) {
                        enemy.x = (column + 1) * Level.TILE_SIZE;
                        enemy.direction = 1;
                        break;
                    }
                }
            }

            enemy.velocityY = Math.min(MAX_FALL_SPEED, enemy.velocityY + GRAVITY * deltaSeconds);
            enemy.y += enemy.velocityY * deltaSeconds;
            enemy.onGround = false;
            int left = floor(enemy.x);
            int right = floor(enemy.x + ENEMY_WIDTH - 0.001f);
            if (enemy.velocityY > 0f) {
                int row = floor(enemy.y + ENEMY_HEIGHT);
                for (int column = left; column <= right; column++) {
                    if (level.isSolidAt(column, row)) {
                        enemy.y = row * Level.TILE_SIZE - ENEMY_HEIGHT;
                        enemy.velocityY = 0f;
                        enemy.onGround = true;
                        break;
                    }
                }
            } else if (enemy.velocityY < 0f) {
                int row = floor(enemy.y);
                for (int column = left; column <= right; column++) {
                    if (level.isSolidAt(column, row)) {
                        enemy.y = (row + 1) * Level.TILE_SIZE;
                        enemy.velocityY = 0f;
                        break;
                    }
                }
            }

            if (enemy.onGround) {
                float aheadX = enemy.direction > 0 ? enemy.x + ENEMY_WIDTH + 1f : enemy.x - 1f;
                int aheadColumn = floor(aheadX);
                int belowRow = floor(enemy.y + ENEMY_HEIGHT + 1f);
                if (!level.isSolidAt(aheadColumn, belowRow)) {
                    enemy.direction *= -1;
                }
            }
            if (enemy.y > level.getPixelHeight() + 24f) {
                enemy.alive = false;
            }
        }
    }

    private void handleEnemyCollisions() {
        float previousBottom = player.previousY + PLAYER_HEIGHT;
        for (Enemy enemy : enemies) {
            if (!enemy.alive || !intersects(player.x, player.y, PLAYER_WIDTH, PLAYER_HEIGHT,
                    enemy.x, enemy.y, ENEMY_WIDTH, ENEMY_HEIGHT)) {
                continue;
            }
            boolean stomp = player.velocityY > 0f && previousBottom <= enemy.y + 6f;
            if (stomp && enemy.kind == Level.EnemySpawn.Kind.WALKER) {
                enemy.alive = false;
                player.y = enemy.y - PLAYER_HEIGHT;
                player.velocityY = -150f;
                player.onGround = false;
                score += 200;
                events.add(Event.STOMP);
            } else {
                killPlayer();
                return;
            }
        }
    }

    private void completeLevel() {
        if (state != State.PLAYING) {
            return;
        }
        score += 500;
        state = State.LEVEL_CLEAR;
        stateTimer = LEVEL_CLEAR_DELAY;
        clearInputs();
        events.add(Event.LEVEL_CLEAR);
    }

    private void killPlayer() {
        if (state != State.PLAYING) {
            return;
        }
        deaths++;
        state = State.DYING;
        stateTimer = DEATH_DELAY;
        player.velocityX = 0f;
        player.velocityY = 0f;
        clearInputs();
        events.add(Event.DEATH);
    }

    private void resetAfterDeath() {
        currentLevelIndex = 0;
        score = 0;
        coins = 0;
        loadLevel(0);
        state = State.PLAYING;
        clearInputs();
    }

    private void advanceLevel() {
        clearInputs();
        if (currentLevelIndex >= levels.size() - 1) {
            state = State.WON;
            events.add(Event.GAME_WON);
            return;
        }
        currentLevelIndex++;
        loadLevel(currentLevelIndex);
        state = State.PLAYING;
    }

    private void loadLevel(int index) {
        level = levels.get(index);
        level.reset();
        player.x = level.getSpawnX();
        player.y = level.getSpawnY();
        player.previousY = player.y;
        player.velocityX = 0f;
        player.velocityY = 0f;
        player.onGround = false;
        player.facingRight = true;
        enemies.clear();
        for (Level.EnemySpawn spawn : level.getEnemySpawns()) {
            enemies.add(new Enemy(spawn.getX(), spawn.getY(), spawn.getKind()));
        }
        jumpBuffer = 0f;
        coyoteTimer = COYOTE_TIME;
        stateTimer = 0f;
    }

    private void clearInputs() {
        leftPressed = false;
        rightPressed = false;
        jumpHeld = false;
        jumpBuffer = 0f;
    }

    public List<Event> pollEvents() {
        List<Event> result = new ArrayList<>(events);
        events.clear();
        return result;
    }

    public Level getLevel() {
        return level;
    }

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public State getState() {
        return state;
    }

    public int getCurrentLevelIndex() {
        return currentLevelIndex;
    }

    public int getLevelNumber() {
        return currentLevelIndex + 1;
    }

    public int getLevelCount() {
        return levels.size();
    }

    public int getScore() {
        return score;
    }

    public int getCoins() {
        return coins;
    }

    public int getDeaths() {
        return deaths;
    }

    public float getStateTimer() {
        return stateTimer;
    }

    public float getAnimationTime() {
        return animationTime;
    }

    public float getPlayerX() {
        return player.x;
    }

    public float getPlayerY() {
        return player.y;
    }

    public float getPlayerVelocityY() {
        return player.velocityY;
    }

    public boolean isOnGround() {
        return player.onGround;
    }

    public boolean isFacingRight() {
        return player.facingRight;
    }

    private static int floor(float value) {
        return (int) Math.floor(value / Level.TILE_SIZE);
    }

    private static boolean intersects(float firstX, float firstY, float firstWidth, float firstHeight,
                                      float secondX, float secondY, float secondWidth, float secondHeight) {
        return firstX < secondX + secondWidth && firstX + firstWidth > secondX
                && firstY < secondY + secondHeight && firstY + firstHeight > secondY;
    }

    private static final class Player {
        private float x;
        private float y;
        private float previousY;
        private float velocityX;
        private float velocityY;
        private boolean onGround;
        private boolean facingRight = true;
    }

    public static final class Enemy {
        private float x;
        private float y;
        private float velocityY;
        private int direction = -1;
        private boolean onGround;
        private boolean alive = true;
        private final Level.EnemySpawn.Kind kind;

        private Enemy(float x, float y, Level.EnemySpawn.Kind kind) {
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

        public boolean isAlive() {
            return alive;
        }

        public Level.EnemySpawn.Kind getKind() {
            return kind;
        }
    }
}
