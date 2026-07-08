package com.example.launcher;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

public class BottomActionBarFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_action_bar, container, false);

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            group.setClipChildren(false);
            group.setClipToPadding(false);
            group.setFocusable(true);
            group.setFocusableInTouchMode(true);
        }

        if (container != null) {
            container.setClipChildren(false);
            container.setClipToPadding(false);
        }

        setupButtons(view);

        // 延迟请求焦点给中间应用列表
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (getActivity() != null) {
                    Fragment centerFragment = getActivity().getSupportFragmentManager()
                            .findFragmentById(R.id.center_container);
                    if (centerFragment != null && centerFragment.getView() != null) {
                        RecyclerView rvBanners = centerFragment.getView().findViewById(R.id.rv_banners);
                        if (rvBanners != null) {
                            rvBanners.requestFocus();
                            rvBanners.requestFocusFromTouch();
                        }
                    }
                }
            }
        }, 300);

        return view;
    }

    private void setupButtons(View view) {
        View btnKeystone = view.findViewById(R.id.btn_keystone);
        View btnMiracast = view.findViewById(R.id.btn_miracast);
        View btnSignal = view.findViewById(R.id.btn_signal);
        View btnMyApps = view.findViewById(R.id.btn_myapps);
        View btnSettings = view.findViewById(R.id.btn_settings);

        View[] buttons = {btnKeystone, btnMiracast, btnSignal, btnMyApps, btnSettings};
        for (View btn : buttons) {
            if (btn != null) {
                btn.setFocusable(true);
                btn.setFocusableInTouchMode(true);
                btn.setClickable(true);
                btn.setEnabled(true);
            }
        }

        // ========== 点击事件 ==========

        if (btnKeystone != null) {
            btnKeystone.setOnClickListener(v -> openKeystone());
        }

        if (btnMiracast != null) {
            btnMiracast.setOnClickListener(v -> openMiracast());
        }

        if (btnSignal != null) {
            btnSignal.setOnClickListener(v -> openSignalSource());
        }

        if (btnMyApps != null) {
            btnMyApps.setOnClickListener(v -> openMyApps());
        }

        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> openSettings());
        }

        // ========== 左右焦点导航（循环） ==========
        if (btnKeystone != null) {
            btnKeystone.setNextFocusRightId(R.id.btn_miracast);
            btnKeystone.setNextFocusLeftId(R.id.btn_settings);
        }
        if (btnMiracast != null) {
            btnMiracast.setNextFocusLeftId(R.id.btn_keystone);
            btnMiracast.setNextFocusRightId(R.id.btn_signal);
        }
        if (btnSignal != null) {
            btnSignal.setNextFocusLeftId(R.id.btn_miracast);
            btnSignal.setNextFocusRightId(R.id.btn_myapps);
        }
        if (btnMyApps != null) {
            btnMyApps.setNextFocusLeftId(R.id.btn_signal);
            btnMyApps.setNextFocusRightId(R.id.btn_settings);
        }
        if (btnSettings != null) {
            btnSettings.setNextFocusLeftId(R.id.btn_myapps);
            btnSettings.setNextFocusRightId(R.id.btn_keystone);
        }

        // ========== 向上导航到 RecyclerView ==========
        for (View btn : buttons) {
            if (btn != null) {
                btn.setNextFocusUpId(R.id.rv_banners);
            }
        }

        // 焦点缩放动画
        for (View btn : buttons) {
            if (btn != null) {
                btn.setOnFocusChangeListener((v, hasFocus) -> {
                    if (hasFocus) {
                        v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).start();
                    } else {
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                    }
                });
            }
        }
    }

    // ========== ✅ 按钮功能实现 ==========

    private void openKeystone() {
        Toast.makeText(getActivity(), "Launcher v1.0\nKeystone 功能开发中", Toast.LENGTH_LONG).show();
    }

    private void openMiracast() {
        String[] actions = {
                Settings.ACTION_CAST_SETTINGS,
                Settings.ACTION_DISPLAY_SETTINGS,
                "android.settings.WIFI_DISPLAY_SETTINGS",
                "com.android.tv.settings.action.HDMI_SETTINGS"
        };

        for (String action : actions) {
            try {
                Intent intent = new Intent(action);
                startActivity(intent);
                return;
            } catch (Exception e) {
                // 继续尝试下一个
            }
        }

        Toast.makeText(getActivity(), "当前设备不支持投屏功能", Toast.LENGTH_SHORT).show();
    }

    private void openSignalSource() {
        String[] actions = {
                Settings.ACTION_DISPLAY_SETTINGS,
                "com.android.tv.settings.action.HDMI_SETTINGS",
                "android.settings.DISPLAY_SETTINGS",
                "com.android.tv.settings.action.INPUT_SETTINGS"
        };

        for (String action : actions) {
            try {
                Intent intent = new Intent(action);
                startActivity(intent);
                return;
            } catch (Exception e) {
                // 继续尝试下一个
            }
        }

        Toast.makeText(getActivity(), "信号源设置开发中", Toast.LENGTH_SHORT).show();
    }

    /**
     * ✅ My Apps - 显示所有已安装应用列表
     */
    private void openMyApps() {
        if (getActivity() == null) return;

        // 替换中间层为 AllAppsFragment
        getActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.center_container, new AllAppsFragment())
                .addToBackStack(null)
                .commit();
    }

    private void openSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_SETTINGS);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getActivity(), "无法打开设置", Toast.LENGTH_SHORT).show();
        }
    }
}