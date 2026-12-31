/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.launcher3.settings;

import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Pixel-style live preview of the home screen grid: the current wallpaper with
 * a schematic icon grid (plus a hotseat row) drawn over it. The cell count
 * follows the custom grid size chosen in settings.
 */
public class GridPreviewView extends View {

    private int mRows = 5;
    private int mColumns = 5;

    private final Paint mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mClipPath = new Path();

    @Nullable private Bitmap mWallpaper;
    @Nullable private Shader mFallbackGradient;
    private float mGradientWidth;
    private float mGradientHeight;

    public GridPreviewView(Context context) {
        super(context);
        init(context);
    }

    public GridPreviewView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GridPreviewView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setWillNotDraw(false);
        mStrokePaint.setStyle(Paint.Style.STROKE);
        mStrokePaint.setStrokeWidth(dp(1));
        mFillPaint.setStyle(Paint.Style.FILL);
        post(this::loadWallpaper);
    }

    public void setGridSize(int rows, int columns) {
        rows = Math.max(1, rows);
        columns = Math.max(1, columns);
        if (rows != mRows || columns != mColumns) {
            mRows = rows;
            mColumns = columns;
            setContentDescription(rows + " x " + columns);
            invalidate();
        }
    }

    private void loadWallpaper() {
        try {
            Drawable drawable = WallpaperManager.getInstance(getContext()).getDrawable();
            Bitmap bitmap = drawableToBitmap(drawable);
            if (bitmap != null && (bitmap.getWidth() > 720 || bitmap.getHeight() > 720)) {
                float scale = Math.min(720f / bitmap.getWidth(), 720f / bitmap.getHeight());
                bitmap = Bitmap.createScaledBitmap(bitmap,
                        Math.max(1, Math.round(bitmap.getWidth() * scale)),
                        Math.max(1, Math.round(bitmap.getHeight() * scale)), true);
            }
            mWallpaper = bitmap;
        } catch (Exception e) {
            mWallpaper = null;
        }
        invalidate();
    }

    @Nullable
    private static Bitmap drawableToBitmap(@Nullable Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        int width = Math.max(1, drawable.getIntrinsicWidth());
        int height = Math.max(1, drawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        float pad = dp(8);
        RectF bounds = new RectF(pad, pad, w - pad, h - pad);
        float radius = dp(28);
        mClipPath.reset();
        mClipPath.addRoundRect(bounds, radius, radius, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(mClipPath);
        drawWallpaper(canvas, bounds);

        // Fake At a Glance widget at the top, like the Pixel preview.
        float glanceTop = bounds.top + dp(16);
        float glanceHeight = Math.min(dp(30), bounds.height() * 0.14f);
        RectF glance = new RectF(bounds.left + dp(16), glanceTop,
                bounds.left + bounds.width() * 0.45f, glanceTop + glanceHeight);
        mFillPaint.setColor(0xB3FFFFFF);
        canvas.drawRoundRect(glance, glanceHeight / 2, glanceHeight / 2, mFillPaint);
        mFillPaint.setColor(0x80000000);
        float barHeight = dp(3);
        canvas.drawRoundRect(glance.left + dp(12), glance.centerY() - barHeight * 1.8f,
                glance.centerX() + dp(10), glance.centerY() - barHeight * 0.8f,
                barHeight / 2, barHeight / 2, mFillPaint);
        canvas.drawRoundRect(glance.left + dp(12), glance.centerY() + barHeight * 0.8f,
                glance.centerX() - dp(6), glance.centerY() + barHeight * 1.8f,
                barHeight / 2, barHeight / 2, mFillPaint);

        drawWorkspaceGrid(canvas, bounds);
        drawHotseat(canvas, bounds);
        canvas.restore();

        mStrokePaint.setColor(0x1F000000);
        canvas.drawPath(mClipPath, mStrokePaint);
    }

    private void drawWallpaper(Canvas canvas, RectF bounds) {
        if (mWallpaper != null) {
            float scale = Math.max(bounds.width() / mWallpaper.getWidth(),
                    bounds.height() / mWallpaper.getHeight());
            float scaledWidth = mWallpaper.getWidth() * scale;
            float scaledHeight = mWallpaper.getHeight() * scale;
            RectF dest = new RectF(
                    bounds.centerX() - scaledWidth / 2,
                    bounds.centerY() - scaledHeight / 2,
                    bounds.centerX() + scaledWidth / 2,
                    bounds.centerY() + scaledHeight / 2);
            canvas.drawBitmap(mWallpaper, null, dest, mFillPaint);
            return;
        }
        if (mFallbackGradient == null
                || mGradientWidth != bounds.width() || mGradientHeight != bounds.height()) {
            mFallbackGradient = new LinearGradient(bounds.left, bounds.top,
                    bounds.right, bounds.bottom, 0xFF1565C0, 0xFF00897B, Shader.TileMode.CLAMP);
            mGradientWidth = bounds.width();
            mGradientHeight = bounds.height();
        }
        mFillPaint.setShader(mFallbackGradient);
        canvas.drawRect(bounds, mFillPaint);
        mFillPaint.setShader(null);
    }

    private void drawWorkspaceGrid(Canvas canvas, RectF bounds) {
        float left = bounds.left + dp(14);
        float right = bounds.right - dp(14);
        float top = bounds.top + bounds.height() * 0.20f;
        float bottom = bounds.bottom - bounds.height() * 0.20f;
        float cellWidth = (right - left) / mColumns;
        float cellHeight = (bottom - top) / mRows;
        float iconRadius = Math.max(dp(2.5f), Math.min(cellWidth, cellHeight) * 0.26f);

        mFillPaint.setColor(0xE6FFFFFF);
        for (int row = 0; row < mRows; row++) {
            for (int col = 0; col < mColumns; col++) {
                float cx = left + cellWidth * (col + 0.5f);
                float cy = top + cellHeight * (row + 0.5f);
                canvas.drawCircle(cx, cy - cellHeight * 0.06f, iconRadius, mFillPaint);
                if (cellHeight >= dp(18)) {
                    float labelWidth = iconRadius * 1.5f;
                    float labelHeight = dp(2.5f);
                    float labelTop = cy + iconRadius + dp(3);
                    mFillPaint.setColor(0xB3FFFFFF);
                    RectF label = new RectF(cx - labelWidth / 2, labelTop,
                            cx + labelWidth / 2, labelTop + labelHeight);
                    canvas.drawRoundRect(label, labelHeight / 2, labelHeight / 2, mFillPaint);
                    mFillPaint.setColor(0xE6FFFFFF);
                }
            }
        }
    }

    private void drawHotseat(Canvas canvas, RectF bounds) {
        float pillHeight = Math.max(dp(34), bounds.height() * 0.13f);
        RectF pill = new RectF(bounds.left + dp(14), bounds.bottom - pillHeight - dp(12),
                bounds.right - dp(14), bounds.bottom - dp(12));
        mFillPaint.setColor(0x59FFFFFF);
        canvas.drawRoundRect(pill, pillHeight / 2, pillHeight / 2, mFillPaint);

        float cellWidth = pill.width() / mColumns;
        float iconRadius = Math.max(dp(2.5f), Math.min(cellWidth, pillHeight) * 0.30f);
        mFillPaint.setColor(0xE6FFFFFF);
        for (int col = 0; col < mColumns; col++) {
            float cx = pill.left + cellWidth * (col + 0.5f);
            canvas.drawCircle(cx, pill.centerY(), iconRadius, mFillPaint);
        }
    }
}
