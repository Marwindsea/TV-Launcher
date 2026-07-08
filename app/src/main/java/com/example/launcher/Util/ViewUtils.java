package com.example.launcher.Util;

import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

public class ViewUtils {

    public static int dpToPx(int dp) {
        float density = android.content.res.Resources.getSystem().getDisplayMetrics().density;
        return (int) (dp * density);
    }

    /**
     * 给 FrameLayout 启用圆角裁剪（子 View 会被裁剪）
     */
    public static void setRoundClip(FrameLayout frameLayout, int radiusDp) {
        frameLayout.setClipToOutline(true);
        frameLayout.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (view.getWidth() == 0 || view.getHeight() == 0) {
                    view.post(new Runnable() {
                        @Override
                        public void run() {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(radiusDp));
                        }
                    });
                } else {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpToPx(radiusDp));
                }
            }
        });
    }

    /**
     * 给 FrameLayout 动态设置圆角背景（保留原有背景色）
     */
    public static void setRoundBackground(FrameLayout frameLayout, int radiusDp) {
        // ✅ 不改变背景色，只设置圆角
        GradientDrawable drawable = new GradientDrawable();
        // 获取当前背景色
        android.graphics.drawable.Drawable currentBg = frameLayout.getBackground();
        int currentColor = 0xFF1A1A2E; // 默认深色
        if (currentBg instanceof GradientDrawable) {
            // 如果已经是 GradientDrawable，尝试获取颜色
        } else if (currentBg instanceof android.graphics.drawable.ColorDrawable) {
            currentColor = ((android.graphics.drawable.ColorDrawable) currentBg).getColor();
        }
        drawable.setColor(currentColor);
        drawable.setCornerRadius(dpToPx(radiusDp));
        frameLayout.setBackground(drawable);
    }

    /**
     * 给 FrameLayout 动态设置圆角背景（可指定颜色）
     */
    public static void setRoundBackground(FrameLayout frameLayout, int radiusDp, int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dpToPx(radiusDp));
        frameLayout.setBackground(drawable);
    }
}