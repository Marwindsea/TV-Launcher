package com.example.launcher;

import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AllAppsFragment extends Fragment {

    private RecyclerView rvAllApps;
    private AllAppsAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_all_apps, container, false);

        rvAllApps = view.findViewById(R.id.rv_all_apps);
        rvAllApps.setLayoutManager(new GridLayoutManager(getContext(), 4));
        rvAllApps.setHasFixedSize(true);
        rvAllApps.setFocusable(true);
        rvAllApps.setFocusableInTouchMode(true);

        // 获取所有已安装应用
        List<AppItem> appList = getAllApps();

        adapter = new AllAppsAdapter(appList, new AllAppsAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(AppItem item) {
                String pkg = item.getPackageName();
                if (pkg != null && !pkg.isEmpty()) {
                    launchApp(pkg);
                }
            }
        });
        rvAllApps.setAdapter(adapter);

        // 延迟请求焦点
        rvAllApps.post(new Runnable() {
            @Override
            public void run() {
                if (rvAllApps.getChildCount() > 0) {
                    View firstChild = rvAllApps.getChildAt(0);
                    if (firstChild != null) {
                        firstChild.requestFocus();
                    }
                }
            }
        });

        return view;
    }

    /**
     * ✅ 获取所有已安装的应用
     */
    private List<AppItem> getAllApps() {
        List<AppItem> result = new ArrayList<>();
        if (getContext() == null) return result;

        PackageManager pm = getContext().getPackageManager();
        String myPackageName = getContext().getPackageName();

        // 查询所有有启动入口的应用
        android.content.Intent mainIntent = new android.content.Intent(android.content.Intent.ACTION_MAIN);
        mainIntent.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo resolveInfo : resolveInfos) {
            String packageName = resolveInfo.activityInfo.packageName;
            if (packageName == null || packageName.isEmpty()) continue;
            if (packageName.equals(myPackageName)) continue;

            try {
                String name = resolveInfo.loadLabel(pm).toString();
                Drawable icon = resolveInfo.loadIcon(pm);
                result.add(new AppItem(name, icon, packageName));
            } catch (Exception e) {
                // 忽略
            }
        }

        // 按名称排序
        Collections.sort(result, new Comparator<AppItem>() {
            @Override
            public int compare(AppItem o1, AppItem o2) {
                return o1.getName().compareToIgnoreCase(o2.getName());
            }
        });

        return result;
    }

    /**
     * 启动应用
     */
    private void launchApp(String packageName) {
        if (getContext() == null) return;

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
        if (adapter != null) {
            adapter.clearCache();
        }
    }
}