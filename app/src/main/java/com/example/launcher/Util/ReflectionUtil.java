package com.example.launcher.Util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class ReflectionUtil {

    private static final float CORNER_RADIUS_DP = 16f;

    private static float dpToPx(float dp) {
        return dp * android.content.res.Resources.getSystem().getDisplayMetrics().density;
    }

    public static Bitmap createReflection(Bitmap original, int reflectionHeight, int gap) {
        if (original == null) return null;

        int width = original.getWidth();
        int height = original.getHeight();

        if (width <= 0 || height <= 0 || reflectionHeight <= 0) {
            return null;
        }

        int refHeight = Math.min(reflectionHeight, height);
        int totalHeight = gap + refHeight;

        Matrix matrix = new Matrix();
        matrix.setScale(1f, -1f);
        Bitmap flipped = Bitmap.createBitmap(
                original,
                0,
                height - refHeight,
                width,
                refHeight,
                matrix,
                false
        );

        Bitmap result = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        canvas.drawBitmap(flipped, 0, gap, null);
        flipped.recycle();

        Paint paint = new Paint();
        paint.setAntiAlias(true);
        LinearGradient gradient = new LinearGradient(
                0, totalHeight,
                0, 0,
                new int[]{0x00FFFFFF, 0x55FFFFFF, 0xFFFFFFFF},
                new float[]{0f, 0.4f, 1f},
                Shader.TileMode.CLAMP
        );
        paint.setShader(gradient);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        canvas.drawRect(0, 0, width, totalHeight, paint);

        return result;
    }

    public static Bitmap createReflectionFromDrawable(Drawable drawable, int bgColor,
                                                      int cardWidth, int cardHeight,
                                                      int refHeight, int gap) {
        if (drawable == null || cardWidth <= 0 || cardHeight <= 0 || refHeight <= 0) {
            return null;
        }

        float cornerRadius = dpToPx(CORNER_RADIUS_DP);

        Bitmap cardBitmap = Bitmap.createBitmap(cardWidth, cardHeight, Bitmap.Config.ARGB_8888);
        Canvas cardCanvas = new Canvas(cardBitmap);

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(bgColor);
        RectF rect = new RectF(0, 0, cardWidth, cardHeight);
        cardCanvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint);

        android.graphics.Rect origBounds = drawable.copyBounds();

        int iconW = drawable.getIntrinsicWidth();
        int iconH = drawable.getIntrinsicHeight();
        if (iconW <= 0) iconW = cardWidth / 2;
        if (iconH <= 0) iconH = cardHeight / 2;

        float scale = Math.min(
                (cardWidth * 0.5f) / iconW,
                (cardHeight * 0.5f) / iconH

        );
        int drawW = (int) (iconW * scale);
        int drawH = (int) (iconH * scale);
        int left = (cardWidth - drawW) / 2;
        int top = (cardHeight - drawH) / 2;

        cardCanvas.save();
        android.graphics.Path clipPath = new android.graphics.Path();
        clipPath.addRoundRect(rect, cornerRadius, cornerRadius, android.graphics.Path.Direction.CW);
        cardCanvas.clipPath(clipPath);

        drawable.setBounds(left, top, left + drawW, top + drawH);
        drawable.draw(cardCanvas);
        cardCanvas.restore();

        drawable.setBounds(origBounds);

        Bitmap reflection = createReflection(cardBitmap, refHeight, gap);
        cardBitmap.recycle();

        return reflection;
    }
}