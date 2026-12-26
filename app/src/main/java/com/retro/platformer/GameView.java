package com.retro.platformer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.SparseIntArray;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import com.retro.platformer.game.GameEngine;
import com.retro.platformer.game.Level;

import java.util.List;
import java.util.Locale;

public final class GameView extends View {
    private static final float CONTROL_HEIGHT = 48f;
    private static final int CONTROL_NONE = 0;
    private static final int CONTROL_LEFT = 1;
    private static final int CONTROL_RIGHT = 2;
    private static final int CONTROL_JUMP = 3;

    private final GameEngine engine = new GameEngine();
    private final Paint paint = new Paint();
    private final Path path = new Path();
    private final SparseIntArray pointerControls = new SparseIntArray();
    private final RectF leftRect = new RectF();
    private final RectF rightRect = new RectF();
    private final RectF jumpRect = new RectF();
    private final RectF pauseRect = new RectF();
    private float scale = 1f;
    private float virtualWidth = 320f;
    private float virtualHeight = 240f;
    private float cameraX;
    private float accumulator;
    private long lastFrameNanos;

    public GameView(Context context) {
        super(context);
        setFocusable(true);
        setKeepScreenOn(true);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        scale = Math.min(height / 240f, width / 320f);
        if (scale <= 0f) {
            scale = 1f;
        }
        virtualWidth = width / scale;
        virtualHeight = height / scale;
        lastFrameNanos = 0L;
        updateControlRects();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long now = System.nanoTime();
        if (lastFrameNanos == 0L) {
            lastFrameNanos = now;
        }
        float frameSeconds = Math.min(0.05f, (now - lastFrameNanos) / 1_000_000_000f);
        lastFrameNanos = now;
        accumulator += frameSeconds;
        int steps = 0;
        while (accumulator >= GameEngine.FIXED_STEP && steps < 5) {
            engine.update(GameEngine.FIXED_STEP);
            accumulator -= GameEngine.FIXED_STEP;
            steps++;
        }
        if (steps == 5) {
            accumulator = 0f;
        }
        handleEvents();

        canvas.drawColor(Color.rgb(16, 24, 40));
        canvas.save();
        canvas.scale(scale, scale);
        updateControlRects();
        drawBackground(canvas);
        canvas.save();
        canvas.clipRect(0f, 0f, virtualWidth, virtualHeight - CONTROL_HEIGHT);
        updateCamera();
        drawWorld(canvas);
        canvas.restore();
        drawHud(canvas);
        if (engine.getState() != GameEngine.State.MENU && engine.getState() != GameEngine.State.WON) {
            drawControls(canvas);
        }
        drawOverlay(canvas);
        canvas.restore();
        postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_CANCEL) {
            clearInputs();
            return true;
        }
        if (action == MotionEvent.ACTION_POINTER_UP) {
            int index = event.getActionIndex();
            handleRelease(event.getPointerId(index));
            return true;
        }
        if (action == MotionEvent.ACTION_UP) {
            handleRelease(event.getPointerId(event.getActionIndex()));
            performClick();
            return true;
        }
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            int index = event.getActionIndex();
            handlePress(event.getPointerId(index), event.getX(index) / scale, event.getY(index) / scale);
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        GameEngine.State state = engine.getState();
        if (state == GameEngine.State.MENU || state == GameEngine.State.WON
                || state == GameEngine.State.PAUSED || state == GameEngine.State.LEVEL_CLEAR) {
            engine.primaryAction();
            clearInputs();
        }
        return true;
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        lastFrameNanos = 0L;
    }

    public void pauseGame() {
        engine.pause();
        clearInputs();
        lastFrameNanos = 0L;
    }

    private void handlePress(int pointerId, float x, float y) {
        GameEngine.State state = engine.getState();
        if (state == GameEngine.State.MENU || state == GameEngine.State.WON
                || state == GameEngine.State.PAUSED || state == GameEngine.State.LEVEL_CLEAR) {
            performClick();
            return;
        }
        if (state != GameEngine.State.PLAYING) {
            return;
        }
        updateControlRects();
        if (pauseRect.contains(x, y)) {
            engine.togglePause();
            clearInputs();
            return;
        }
        int control = CONTROL_NONE;
        if (leftRect.contains(x, y)) {
            control = CONTROL_LEFT;
        } else if (rightRect.contains(x, y)) {
            control = CONTROL_RIGHT;
        } else if (jumpRect.contains(x, y)) {
            control = CONTROL_JUMP;
        }
        if (control != CONTROL_NONE) {
            pointerControls.put(pointerId, control);
            applyControl(control, true);
        }
    }

    private void handleRelease(int pointerId) {
        int index = pointerControls.indexOfKey(pointerId);
        if (index < 0) {
            return;
        }
        int control = pointerControls.valueAt(index);
        pointerControls.removeAt(index);
        applyControl(control, false);
    }

    private void applyControl(int control, boolean pressed) {
        switch (control) {
            case CONTROL_LEFT:
                engine.setLeft(pressed);
                break;
            case CONTROL_RIGHT:
                engine.setRight(pressed);
                break;
            case CONTROL_JUMP:
                if (pressed) {
                    engine.pressJump();
                } else {
                    engine.releaseJump();
                }
                break;
            default:
                break;
        }
    }

    private void clearInputs() {
        engine.setLeft(false);
        engine.setRight(false);
        engine.releaseJump();
        pointerControls.clear();
    }

    private boolean isControlPressed(int control) {
        for (int index = 0; index < pointerControls.size(); index++) {
            if (pointerControls.valueAt(index) == control) {
                return true;
            }
        }
        return false;
    }

    private void handleEvents() {
        List<GameEngine.Event> events = engine.pollEvents();
        for (GameEngine.Event event : events) {
            switch (event) {
                case COIN:
                case BLOCK:
                case STOMP:
                case JUMP:
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    break;
                case DEATH:
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    clearInputs();
                    break;
                case LEVEL_CLEAR:
                case GAME_WON:
                    clearInputs();
                    break;
                default:
                    break;
            }
        }
    }

    private void updateControlRects() {
        float bottom = virtualHeight - 6f;
        leftRect.set(10f, virtualHeight - 42f, 52f, bottom);
        rightRect.set(58f, virtualHeight - 42f, 100f, bottom);
        jumpRect.set(virtualWidth - 72f, virtualHeight - 44f, virtualWidth - 10f, bottom);
        pauseRect.set(virtualWidth - 34f, 4f, virtualWidth - 8f, 25f);
    }

    private void updateCamera() {
        float maximum = Math.max(0f, engine.getLevel().getPixelWidth() - virtualWidth);
        float target = engine.getPlayerX() - virtualWidth * 0.35f;
        cameraX = Math.max(0f, Math.min(target, maximum));
    }

    private void drawBackground(Canvas canvas) {
        int theme = (engine.getLevel().getNumber() - 1) % 4;
        int[] skyColors = {0xFF5C94FC, 0xFF70C5CE, 0xFF17213B, 0xFF9B5DE5};
        rect(canvas, 0f, 0f, virtualWidth, virtualHeight, skyColors[theme]);
        if (theme == 2) {
            for (int index = 0; index < 24; index++) {
                float x = (index * 47f + 19f) % Math.max(1f, virtualWidth);
                float y = 20f + (index * 29f) % 105f;
                rect(canvas, x, y, 1.5f, 1.5f, 0xFFECEFF1);
            }
        } else {
            rect(canvas, virtualWidth - 48f, 24f, 16f, 16f, 0xFFFFE066);
            rect(canvas, virtualWidth - 52f, 28f, 24f, 8f, 0xFFFFE066);
        }
        for (int index = 0; index < 6; index++) {
            float span = virtualWidth + 100f;
            float x = (index * 89f - cameraX * 0.16f) % span;
            if (x < 0f) {
                x += span;
            }
            x -= 45f;
            float y = 28f + (index % 3) * 19f;
            drawCloud(canvas, x, y);
        }
        float hillOffset = -(cameraX * 0.28f) % 150f;
        for (int index = -1; index < 5; index++) {
            float x = hillOffset + index * 150f;
            path.reset();
            path.moveTo(x, 160f);
            path.lineTo(x + 55f, 112f);
            path.lineTo(x + 110f, 160f);
            path.close();
            paint.setAntiAlias(false);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(theme == 2 ? 0xFF243B53 : 0xFF3E8E5A);
            canvas.drawPath(path, paint);
        }
    }

    private void drawCloud(Canvas canvas, float x, float y) {
        rect(canvas, x, y + 5f, 34f, 8f, 0xDDFFFFFF);
        rect(canvas, x + 7f, y, 12f, 13f, 0xDDFFFFFF);
        rect(canvas, x + 19f, y + 2f, 10f, 11f, 0xDDFFFFFF);
    }

    private void drawWorld(Canvas canvas) {
        Level level = engine.getLevel();
        int firstColumn = Math.max(0, (int) Math.floor(cameraX / Level.TILE_SIZE) - 1);
        int lastColumn = Math.min(level.getWidth() - 1,
                (int) Math.floor((cameraX + virtualWidth) / Level.TILE_SIZE) + 1);
        for (int row = 0; row < Level.ROW_COUNT; row++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                char tile = level.tileAt(column, row);
                if (tile != Level.EMPTY) {
                    drawTile(canvas, tile, column * Level.TILE_SIZE - cameraX,
                            row * Level.TILE_SIZE, column, row);
                }
            }
        }
        for (GameEngine.Enemy enemy : engine.getEnemies()) {
            if (enemy.isAlive()) {
                drawEnemy(canvas, enemy);
            }
        }
        drawPlayer(canvas);
    }

    private void drawTile(Canvas canvas, char tile, float x, float y, int column, int row) {
        switch (tile) {
            case Level.SOLID:
                drawSolid(canvas, x, y, column, row);
                break;
            case Level.BRICK:
                drawBrick(canvas, x, y);
                break;
            case Level.BONUS:
                drawBonus(canvas, x, y);
                break;
            case Level.USED:
                drawUsed(canvas, x, y);
                break;
            case Level.COIN:
                drawCoin(canvas, x, y);
                break;
            case Level.SPIKES:
                drawSpikes(canvas, x, y);
                break;
            case Level.GOAL:
                drawGoal(canvas, x, y);
                break;
            default:
                break;
        }
    }

    private void drawSolid(Canvas canvas, float x, float y, int column, int row) {
        int theme = (engine.getLevel().getNumber() - 1) % 4;
        int[] colors = {0xFFB85C38, 0xFF795548, 0xFF4A5568, 0xFF72509A};
        rect(canvas, x, y, 16f, 16f, colors[theme]);
        rect(canvas, x, y + 15f, 16f, 1f, 0x55000000);
        rect(canvas, x + 15f, y, 1f, 16f, 0x33000000);
        boolean exposedTop = row == 0 || !Level.isSolid(engine.getLevel().tileAt(column, row - 1));
        if (exposedTop) {
            int[] topColors = {0xFF72C472, 0xFF9CCC65, 0xFF718096, 0xFFB388EB};
            rect(canvas, x, y, 16f, 3f, topColors[theme]);
        } else {
            rect(canvas, x, y + 7f, 16f, 1f, 0x44000000);
            rect(canvas, x + 7f, y, 1f, 7f, 0x33000000);
            rect(canvas, x + 3f, y + 8f, 1f, 7f, 0x33000000);
            rect(canvas, x + 12f, y + 8f, 1f, 7f, 0x33000000);
        }
    }

    private void drawBrick(Canvas canvas, float x, float y) {
        rect(canvas, x, y, 16f, 16f, 0xFFC96B3C);
        rect(canvas, x, y, 16f, 2f, 0xFFFFB074);
        rect(canvas, x, y + 7f, 16f, 1f, 0xFF6E3B2A);
        rect(canvas, x, y + 15f, 16f, 1f, 0xFF6E3B2A);
        rect(canvas, x + 7f, y + 2f, 1f, 5f, 0xFF6E3B2A);
        rect(canvas, x + 3f, y + 8f, 1f, 7f, 0xFF6E3B2A);
        rect(canvas, x + 12f, y + 8f, 1f, 7f, 0xFF6E3B2A);
    }

    private void drawBonus(Canvas canvas, float x, float y) {
        rect(canvas, x, y, 16f, 16f, 0xFFF2B134);
        rect(canvas, x + 1f, y + 1f, 14f, 2f, 0xFFFFE29A);
        rect(canvas, x + 1f, y + 13f, 14f, 2f, 0xFF9C6644);
        drawCentered(canvas, "?", x + 8f, y + 12f, 11f, 0xFFFFFFFF);
    }

    private void drawUsed(Canvas canvas, float x, float y) {
        rect(canvas, x, y, 16f, 16f, 0xFF8D6E63);
        rect(canvas, x + 1f, y + 1f, 14f, 14f, 0xFF6D4C41);
        rect(canvas, x + 3f, y + 3f, 2f, 2f, 0xFFD7CCC8);
        rect(canvas, x + 11f, y + 3f, 2f, 2f, 0xFFD7CCC8);
        rect(canvas, x + 3f, y + 11f, 2f, 2f, 0xFFD7CCC8);
        rect(canvas, x + 11f, y + 11f, 2f, 2f, 0xFFD7CCC8);
    }

    private void drawCoin(Canvas canvas, float x, float y) {
        float offset = (float) Math.sin(engine.getAnimationTime() * 5f) * 1.5f;
        rect(canvas, x + 5f, y + 3f + offset, 6f, 10f, 0xFFFFC928);
        rect(canvas, x + 6f, y + 4f + offset, 2f, 8f, 0xFFFFF3B0);
        rect(canvas, x + 10f, y + 4f + offset, 1f, 8f, 0xFFD88C00);
    }

    private void drawSpikes(Canvas canvas, float x, float y) {
        paint.setAntiAlias(false);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFD9E2EC);
        for (int index = 0; index < 2; index++) {
            float left = x + index * 8f;
            path.reset();
            path.moveTo(left, y + 16f);
            path.lineTo(left + 4f, y + 5f);
            path.lineTo(left + 8f, y + 16f);
            path.close();
            canvas.drawPath(path, paint);
        }
        rect(canvas, x, y + 14f, 16f, 2f, 0xFF6B7C93);
    }

    private void drawGoal(Canvas canvas, float x, float y) {
        rect(canvas, x + 3f, y - 27f, 2f, 43f, 0xFFF5F7FA);
        rect(canvas, x + 1f, y + 14f, 7f, 2f, 0xFF2F855A);
        paint.setAntiAlias(false);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF38A169);
        path.reset();
        path.moveTo(x + 5f, y - 27f);
        path.lineTo(x + 16f, y - 21f);
        path.lineTo(x + 5f, y - 14f);
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawPlayer(Canvas canvas) {
        if (engine.getState() == GameEngine.State.DYING
                && ((int) (engine.getAnimationTime() * 12f) % 2 == 0)) {
            return;
        }
        float x = engine.getPlayerX() - cameraX;
        float y = engine.getPlayerY();
        boolean step = (int) (engine.getAnimationTime() * 12f) % 2 == 0;
        rect(canvas, x + 1f, y, 8f, 3f, 0xFFF6AD55);
        rect(canvas, x + 2f, y + 3f, 6f, 4f, 0xFFF6C89F);
        rect(canvas, x + (engine.isFacingRight() ? 7f : 2f), y + 4f, 1f, 1f, 0xFF1A202C);
        rect(canvas, x + 1f, y + 7f, 8f, 4f, 0xFF319795);
        rect(canvas, x + 2f, y + 10f, 6f, 3f, 0xFF2B6CB0);
        if (engine.isOnGround() && step) {
            rect(canvas, x + 1f, y + 12f, 3f, 2f, 0xFF1A202C);
            rect(canvas, x + 7f, y + 12f, 3f, 2f, 0xFF1A202C);
        } else {
            rect(canvas, x, y + 12f, 4f, 2f, 0xFF1A202C);
            rect(canvas, x + 7f, y + 11f, 3f, 2f, 0xFF1A202C);
        }
    }

    private void drawEnemy(Canvas canvas, GameEngine.Enemy enemy) {
        float x = enemy.getX() - cameraX;
        float y = enemy.getY();
        boolean spiker = enemy.getKind() == Level.EnemySpawn.Kind.SPIKER;
        if (spiker) {
            paint.setAntiAlias(false);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFF6E05E);
            for (int index = 0; index < 3; index++) {
                path.reset();
                path.moveTo(x + index * 4f, y + 4f);
                path.lineTo(x + 2f + index * 4f, y);
                path.lineTo(x + 4f + index * 4f, y + 4f);
                path.close();
                canvas.drawPath(path, paint);
            }
        }
        rect(canvas, x + 1f, y + 3f, 10f, 7f, spiker ? 0xFFE53E3E : 0xFF805AD5);
        rect(canvas, x + 3f, y + 4f, 2f, 2f, 0xFFFFFFFF);
        rect(canvas, x + 8f, y + 4f, 2f, 2f, 0xFFFFFFFF);
        rect(canvas, x + 4f, y + 5f, 1f, 1f, 0xFF1A202C);
        rect(canvas, x + 8f, y + 5f, 1f, 1f, 0xFF1A202C);
        boolean step = (int) (engine.getAnimationTime() * 10f) % 2 == 0;
        rect(canvas, x + (step ? 0f : 2f), y + 10f, 4f, 2f, 0xFF1A202C);
        rect(canvas, x + (step ? 8f : 6f), y + 10f, 4f, 2f, 0xFF1A202C);
    }

    private void drawHud(Canvas canvas) {
        rect(canvas, 0f, 0f, virtualWidth, 17f, 0x99000000);
        String level = String.format(Locale.FRANCE, "NIVEAU %02d/%02d",
                engine.getLevelNumber(), engine.getLevelCount());
        String coins = String.format(Locale.FRANCE, "PIÈCES %03d", engine.getCoins());
        String score = String.format(Locale.FRANCE, "SCORE %06d", engine.getScore());
        drawLeft(canvas, level, 6f, 12f, 8f, 0xFFFFFFFF);
        drawLeft(canvas, coins, virtualWidth * 0.34f, 12f, 8f, 0xFFFFE066);
        drawLeft(canvas, score, virtualWidth * 0.62f, 12f, 8f, 0xFFFFFFFF);
        drawLeft(canvas, engine.getLevel().getName(), 6f, 27f, 7f, 0xCCFFFFFF);
        drawButton(canvas, pauseRect, "II", CONTROL_NONE, 8f);
    }

    private void drawControls(Canvas canvas) {
        rect(canvas, 0f, virtualHeight - CONTROL_HEIGHT, virtualWidth, CONTROL_HEIGHT, 0x66000000);
        drawButton(canvas, leftRect, "<", CONTROL_LEFT, 18f);
        drawButton(canvas, rightRect, ">", CONTROL_RIGHT, 18f);
        drawButton(canvas, jumpRect, "SAUT", CONTROL_JUMP, 11f);
    }

    private void drawButton(Canvas canvas, RectF bounds, String label, int control, float textSize) {
        int color = isControlPressed(control) ? 0xCCFFD166 : 0x88101828;
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRoundRect(bounds, 6f, 6f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        paint.setColor(0xCCFFFFFF);
        canvas.drawRoundRect(bounds, 6f, 6f, paint);
        drawCentered(canvas, label, bounds.centerX(), bounds.centerY() + textSize * 0.35f,
                textSize, 0xFFFFFFFF);
    }

    private void drawOverlay(Canvas canvas) {
        GameEngine.State state = engine.getState();
        if (state == GameEngine.State.PLAYING) {
            return;
        }
        float centerX = virtualWidth / 2f;
        if (state == GameEngine.State.MENU) {
            rect(canvas, 0f, 0f, virtualWidth, virtualHeight, 0xDD101828);
            drawCentered(canvas, "PIXEL ADVENTURE", centerX, virtualHeight * 0.25f, 25f, 0xFFFFD166);
            drawCentered(canvas, "20 NIVEAUX  •  1 SEULE VIE", centerX, virtualHeight * 0.36f,
                    10f, 0xFFFFFFFF);
            drawCentered(canvas, "COUREZ, SAUTEZ ET ATTEIGNEZ LE DRAPEAU", centerX,
                    virtualHeight * 0.49f, 8f, 0xFFE2E8F0);
            drawCentered(canvas, "UNE MORT RAMÈNE AU NIVEAU 1", centerX,
                    virtualHeight * 0.58f, 9f, 0xFFF6AD55);
            if ((int) (engine.getAnimationTime() * 2f) % 2 == 0) {
                drawCentered(canvas, "TOUCHER POUR COMMENCER", centerX,
                        virtualHeight * 0.76f, 11f, 0xFFFFFFFF);
            }
            return;
        }
        if (state == GameEngine.State.WON) {
            rect(canvas, 0f, 0f, virtualWidth, virtualHeight, 0xEE101828);
            drawCentered(canvas, "VICTOIRE !", centerX, virtualHeight * 0.28f, 28f, 0xFFFFD166);
            drawCentered(canvas, "LES 20 NIVEAUX SONT TERMINÉS", centerX,
                    virtualHeight * 0.43f, 10f, 0xFFFFFFFF);
            drawCentered(canvas, String.format(Locale.FRANCE, "SCORE : %06d", engine.getScore()),
                    centerX, virtualHeight * 0.55f, 12f, 0xFFFFFFFF);
            drawCentered(canvas, "TOUCHER POUR REJOUER", centerX, virtualHeight * 0.72f,
                    11f, 0xFF72C472);
            return;
        }
        int overlayColor = state == GameEngine.State.DYING ? 0x88000000 : 0x66000000;
        rect(canvas, 0f, 0f, virtualWidth, virtualHeight, overlayColor);
        if (state == GameEngine.State.PAUSED) {
            drawCentered(canvas, "PAUSE", centerX, virtualHeight * 0.42f, 26f, 0xFFFFFFFF);
            drawCentered(canvas, "TOUCHER POUR REPRENDRE", centerX, virtualHeight * 0.58f,
                    10f, 0xFFFFD166);
        } else if (state == GameEngine.State.DYING) {
            drawCentered(canvas, "OUPS !", centerX, virtualHeight * 0.40f, 28f, 0xFFF6AD55);
            drawCentered(canvas, "RETOUR AU NIVEAU 1...", centerX, virtualHeight * 0.56f,
                    11f, 0xFFFFFFFF);
        } else if (state == GameEngine.State.LEVEL_CLEAR) {
            drawCentered(canvas, "NIVEAU TERMINÉ !", centerX, virtualHeight * 0.40f,
                    22f, 0xFF72C472);
            drawCentered(canvas, "+500 POINTS", centerX, virtualHeight * 0.55f,
                    12f, 0xFFFFD166);
        }
    }

    private void rect(Canvas canvas, float x, float y, float width, float height, int color) {
        paint.setAntiAlias(false);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    private void drawCentered(Canvas canvas, String text, float x, float y, float size, int color) {
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(text, x, y, paint);
    }

    private void drawLeft(Canvas canvas, String text, float x, float y, float size, int color) {
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(text, x, y, paint);
    }
}
