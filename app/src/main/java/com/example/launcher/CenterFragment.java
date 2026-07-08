package com.example.launcher;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.launcher.Util.ViewUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CenterFragment extends Fragment {

    private RecyclerView rvBanners;
    private BannerAdapter bannerAdapter;

    private static final Set<String> SYSTEM_APP_WHITELIST = new HashSet<String>() {{
        add("com.android.vending");
        add("com.google.android.youtube.tv");
        add("com.google.android.youtube");
    }};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_center, container, false);

        rvBanners = view.findViewById(R.id.rv_banners);

        // ✅ 自定义 LayoutManager：拦截焦点搜索，第一个/最后一个循环
        rvBanners.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false) {
            @Override
            public View onInterceptFocusSearch(View focused, int direction) {
                int count = getItemCount();
                if (focused == null || count == 0) {
                    return super.onInterceptFocusSearch(focused, direction);
                }
                int pos = getPosition(focused);
                if (direction == View.FOCUS_RIGHT && pos == count - 1) {
                    return cycleTo(0, focused);
                }
                if (direction == View.FOCUS_LEFT && pos == 0) {
                    return cycleTo(count - 1, focused);
                }
                // 不用系统默认的"最近焦点搜索"，交给正常相邻移动
                return super.onInterceptFocusSearch(focused, direction);
            }

            private View cycleTo(int target, View focused) {
                View targetView = findViewByPosition(target);
                if (targetView != null) {
                    return targetView;
                }
                // 目标不在屏幕上：先滚动，布局完成后再请求焦点
                scrollToPosition(target);
                rvBanners.post(new Runnable() {
                    @Override
                    public void run() {
                        View v = findViewByPosition(target);
                        if (v != null) v.requestFocus();
                    }
                });
                // 本轮保持当前焦点，避免系统"最近焦点搜索"接管
                return focused;
            }
        });
        rvBanners.setHasFixedSize(true);
        rvBanners.setFocusable(true);
        rvBanners.setFocusableInTouchMode(true);
        rvBanners.setClipChildren(false);
        rvBanners.setClipToPadding(false);
        if (view instanceof ViewGroup) {
            ((ViewGroup) view).setClipChildren(false);
            ((ViewGroup) view).setClipToPadding(false);
        }

        List<AppItem> appList = getInstalledApps();

        if (getContext() != null) {
            Toast.makeText(getContext(), "共找到 " + appList.size() + " 个应用", Toast.LENGTH_SHORT).show();
        }

        bannerAdapter = new BannerAdapter(appList, new BannerAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(AppItem item) {
                String pkg = item.getPackageName();
                if (pkg != null && !pkg.isEmpty()) {
                    launchApp(pkg);
                }
            }
        });
        rvBanners.setAdapter(bannerAdapter);

        // ✅ 核心：重写 focusSearch，完全控制焦点
        rvBanners.setFocusable(true);
        rvBanners.setFocusableInTouchMode(true);
        rvBanners.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN) return false;

                View focusedChild = rvBanners.getFocusedChild();
                if (focusedChild == null) return false;

                int itemCount = bannerAdapter.getItemCount();

                if (itemCount <= 1) {
                    if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                        return true;
                    }
                    if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                        View target = getActivity().findViewById(R.id.btn_keystone);
                        if (target != null) target.requestFocus();
                        return true;
                    }
                    return false;
                }

                // ✅ 向下到 Keystone（强制拦截，不让系统处理）
                if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    View target = getActivity().findViewById(R.id.btn_keystone);
                    if (target != null && target.isFocusable()) {
                        target.requestFocus();
                        return true;
                    }
                    return true;
                }

                // ✅ 向上拦截（防止焦点丢失）
                if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                    return true;
                }

                return false;
            }
        });

        rvBanners.post(new Runnable() {
            @Override
            public void run() {
                if (rvBanners.getChildCount() > 0) {
                    View firstChild = rvBanners.getChildAt(0);
                    if (firstChild != null) {
                        firstChild.requestFocus();
                        applyRoundCornerToItem(firstChild, 20);
                    }
                }
            }
        });

        return view;
    }

    private List<AppItem> getInstalledApps() {
        List<AppItem> result = new ArrayList<>();
        if (getContext() == null) return result;

        PackageManager pm = getContext().getPackageManager();
        String myPackageName = getContext().getPackageName();

        Set<String> addedPackages = new HashSet<>();

        android.content.Intent mainIntent = new android.content.Intent(android.content.Intent.ACTION_MAIN);
        mainIntent.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo resolveInfo : resolveInfos) {
            String packageName = resolveInfo.activityInfo.packageName;
            if (packageName == null || packageName.isEmpty()) continue;
            if (packageName.equals(myPackageName)) continue;
            if (addedPackages.contains(packageName)) continue;

            try {
                ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
                boolean isSystemApp = (appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;

                if (!isSystemApp || SYSTEM_APP_WHITELIST.contains(packageName)) {
                    String name = resolveInfo.loadLabel(pm).toString();
                    Drawable icon = resolveInfo.loadIcon(pm);
                    result.add(new AppItem(name, icon, packageName));
                    addedPackages.add(packageName);
                }
            } catch (Exception e) {
                // 忽略
            }
        }

        Collections.sort(result, new Comparator<AppItem>() {
            @Override
            public int compare(AppItem o1, AppItem o2) {
                return o1.getName().compareToIgnoreCase(o2.getName());
            }
        });

        return result;
    }

    private void applyRoundCornerToCurrentItem(int radiusDp) {
        if (rvBanners == null) return;
        int childCount = rvBanners.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = rvBanners.getChildAt(i);
            if (child != null && child.hasFocus()) {
                applyRoundCornerToItem(child, radiusDp);
                return;
            }
        }
    }

    private void applyRoundCornerToItem(View itemView, int radiusDp) {
        if (itemView == null) return;

        FrameLayout flBanner = itemView.findViewById(R.id.fl_banner);
        if (flBanner != null) {
            ViewUtils.setRoundBackground(flBanner, radiusDp);
            ViewUtils.setRoundClip(flBanner, radiusDp);
        }
    }

    private void launchApp(String packageName) {
        if (getContext() == null) return;
        if (packageName == null || packageName.isEmpty()) return;

        try {
            PackageManager pm = getContext().getPackageManager();
            android.content.Intent intent = pm.getLaunchIntentForPackage(packageName);
            if (intent != null) {
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "无法启动该应用", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "启动失败", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (bannerAdapter != null) {
            bannerAdapter.clearReflectionCache();
        }
    }
}