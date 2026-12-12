package com.nexaplay.video;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Custom folder-tab silhouette inspired by Neo-Bento folder cards:
 * raised top-left rounded tab, smooth S-curve fillet drop, and crisp rounded body.
 */
final class FolderTabDrawable extends Drawable {
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float cornerRadiusPx;
    private final float tabHeightPx;
    private final float tabWidthRatio;
    private boolean hasStroke = false;

    FolderTabDrawable(int fillColor, int strokeColor, float strokeWidthPx) {
        this(
                fillColor,
                strokeColor,
                strokeWidthPx,
                android.content.res.Resources.getSystem().getDisplayMetrics().density * 18f,
                android.content.res.Resources.getSystem().getDisplayMetrics().density * 11f,
                0.44f
        );
    }

    FolderTabDrawable(int fillColor, int strokeColor, float strokeWidthPx, float cornerRadiusPx, float tabHeightPx, float tabWidthRatio) {
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(fillColor);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(strokeColor);
        strokePaint.setStrokeWidth(strokeWidthPx);
        this.hasStroke = strokeWidthPx > 0f && strokeColor != 0;
        this.cornerRadiusPx = cornerRadiusPx;
        this.tabHeightPx = tabHeightPx;
        this.tabWidthRatio = tabWidthRatio;
    }

    @Override
    protected void onBoundsChange(@NonNull Rect b) {
        super.onBoundsChange(b);
        rebuildPath(b);
    }

    private void rebuildPath(Rect b) {
        path.reset();
        float w = b.width();
        float h = b.height();
        if (w <= 4f || h <= 4f) return;

        float l = b.left;
        float t = b.top;
        float r = b.right;
        float bt = b.bottom;

        float cr = Math.min(cornerRadiusPx, Math.min(w, h) * 0.28f);
        float th = Math.min(tabHeightPx, h * 0.25f);
        float tabRight = l + Math.max(cr * 1.8f, w * tabWidthRatio);
        float slope = Math.min(th * 1.15f, (r - tabRight) * 0.35f);
        float bodyTop = t + th;

        // Start bottom-left above corner
        path.moveTo(l, bt - cr);
        // Left edge up to top-left corner
        path.lineTo(l, t + cr);
        path.quadTo(l, t, l + cr, t);
        // Tab top edge
        path.lineTo(tabRight - cr * 0.45f, t);
        // Smooth S-curve drop from raised tab down to right body shoulder
        path.cubicTo(
                tabRight + slope * 0.2f, t,
                tabRight + slope * 0.45f, bodyTop,
                tabRight + slope, bodyTop
        );
        // Top-right body edge
        path.lineTo(r - cr, bodyTop);
        path.quadTo(r, bodyTop, r, bodyTop + cr);
        // Right edge down
        path.lineTo(r, bt - cr);
        path.quadTo(r, bt, r - cr, bt);
        // Bottom edge
        path.lineTo(l + cr, bt);
        path.quadTo(l, bt, l, bt - cr);
        path.close();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (path.isEmpty()) rebuildPath(getBounds());
        canvas.drawPath(path, fillPaint);
        if (hasStroke) {
            canvas.drawPath(path, strokePaint);
        }
    }

    @Override public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        strokePaint.setAlpha(alpha);
    }

    @Override public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        strokePaint.setColorFilter(colorFilter);
    }

    @Override public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
