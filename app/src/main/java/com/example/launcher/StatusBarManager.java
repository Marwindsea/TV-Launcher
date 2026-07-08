package com.example.launcher;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class StatusBarManager {

    private TextView tvDate;
    private TextView tvTime;
    private ImageView ivWifi;
    private ImageView ivUsb;
    private Handler handler;
    private Runnable updater;

    // ✅ 构造器（包含 WiFi 和 USB 图标）
    public StatusBarManager(TextView tvDate, TextView tvTime, ImageView ivWifi, ImageView ivUsb) {
        this.tvDate = tvDate;
        this.tvTime = tvTime;
        this.ivWifi = ivWifi;
        this.ivUsb = ivUsb;
        this.handler = new Handler(Looper.getMainLooper());
    }

    public void start() {
        updateTimeAndDate();
        updater = new Runnable() {
            @Override
            public void run() {
                updateTimeAndDate();
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(updater);

        // ✅ 设置 WiFi 和 USB 图标可获取焦点
        setupFocusableIcons();
    }

    public void stop() {
        if (handler != null && updater != null) {
            handler.removeCallbacks(updater);
        }
    }

    private void updateTimeAndDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.US);
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM d", Locale.US);
        if (tvTime != null) {
            tvTime.setText(timeFormat.format(calendar.getTime()));
        }
        if (tvDate != null) {
            tvDate.setText(dateFormat.format(calendar.getTime()));
        }
    }

    /**
     * ✅ 设置 WiFi 和 USB 图标可获取焦点
     */
    private void setupFocusableIcons() {
        // WiFi 图标
        if (ivWifi != null) {
            ivWifi.setFocusable(true);
            ivWifi.setFocusableInTouchMode(true);
            ivWifi.setClickable(true);
            // ✅ 设置焦点监听：缩放效果
            ivWifi.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(150).start();
                    } else {
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                    }
                }
            });
            // ✅ WiFi 图标点击事件
            ivWifi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 点击 WiFi 图标可以打开 WiFi 设置或显示状态
                    // 这里简单处理，实际可以跳转到 WiFi 设置页面
                    if (tvTime != null) {
                        TextView tv = tvTime;
                        // 可以在这里添加打开 WiFi 设置的逻辑
                        // 或者 Toast 提示
                    }
                }
            });
        }

        // USB 图标
        if (ivUsb != null) {
            ivUsb.setFocusable(true);
            ivUsb.setFocusableInTouchMode(true);
            ivUsb.setClickable(true);
            // ✅ 设置焦点监听：缩放效果
            ivUsb.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(150).start();
                    } else {
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                    }
                }
            });
            // ✅ USB 图标点击事件
            ivUsb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 点击 USB 图标显示 USB 设备列表
                }
            });
        }
    }

    /**
     * ✅ 刷新状态栏显示（可外部调用更新图标状态）
     */
    public void refresh() {
        updateTimeAndDate();
    }
}