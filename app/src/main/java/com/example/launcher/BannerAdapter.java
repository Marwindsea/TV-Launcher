package com.example.launcher;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.launcher.Util.ReflectionUtil;
import com.example.launcher.Util.ViewUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.ViewHolder> {

    private List<AppItem> bannerList;
    private OnItemClickListener listener;
    private final Map<String, Bitmap> reflectionCache = new HashMap<>();

    public interface OnItemClickListener {
        void onItemClick(AppItem item);
    }

    public BannerAdapter(List<AppItem> bannerList, OnItemClickListener listener) {
        this.bannerList = bannerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_banner, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppItem item = bannerList.get(position);
        String name = item.getName();
        Drawable icon = item.getIcon();
        String pkg = item.getPackageName();

        String displayName = name != null ? name : "未知";
        holder.tvAppName.setText(displayName);
        holder.tvReflection.setText(displayName);
        holder.tvAppName.setVisibility(View.VISIBLE);
        holder.tvReflection.setVisibility(View.VISIBLE);

        final String cacheKey = pkg != null ? pkg : ("name_" + displayName);

        // 设置图标
        int bgColor = 0xFF1A1A2E;
        if (icon != null) {
            holder.ivBannerIcon.setImageDrawable(icon);
            holder.ivBannerIcon.setVisibility(View.VISIBLE);
            holder.tvBannerTitle.setVisibility(View.GONE);
        } else {
            holder.ivBannerIcon.setVisibility(View.GONE);
            holder.tvBannerTitle.setVisibility(View.VISIBLE);
            holder.tvBannerTitle.setText(displayName);
        }

        holder.flBanner.setBackgroundColor(bgColor);
        holder.itemBgColor = bgColor;

        // ========== ✅ 完整焦点控制 ==========
        // 向下：所有 item 都指向 Keystone
        holder.itemView.setNextFocusDownId(R.id.btn_keystone);

        // 向上：阻止向上越界
        holder.itemView.setNextFocusUpId(holder.itemView.getId());

        // 左右：边界控制
        if (position == 0) {
            // 第一个 item：左键指向自己，右键正常（让系统处理）
            holder.itemView.setNextFocusLeftId(holder.itemView.getId());
            holder.itemView.setNextFocusRightId(View.NO_ID);
        } else if (position == getItemCount() - 1) {
            // 最后一个 item：右键指向自己，左键正常（让系统处理）
            holder.itemView.setNextFocusRightId(holder.itemView.getId());
            holder.itemView.setNextFocusLeftId(View.NO_ID);
        } else {
            // 中间 item：左右正常（让系统处理）
            holder.itemView.setNextFocusLeftId(View.NO_ID);
            holder.itemView.setNextFocusRightId(View.NO_ID);
        }

        // 焦点监听
        holder.itemView.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                int radius = hasFocus ? 20 : 16;
                ViewUtils.setRoundBackground(holder.flBanner, radius, holder.itemBgColor);
                ViewUtils.setRoundClip(holder.flBanner, radius);

                if (hasFocus) {
                    v.animate().scaleX(1.02f).scaleY(1.02f).setDuration(150).start();
                } else {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                }
            }
        });

        // 初始化圆角
        holder.flBanner.post(new Runnable() {
            @Override
            public void run() {
                ViewUtils.setRoundBackground(holder.flBanner, 16, holder.itemBgColor);
                ViewUtils.setRoundClip(holder.flBanner, 16);
            }
        });

        // 倒影处理
        Bitmap cached = reflectionCache.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            holder.ivReflection.setImageBitmap(cached);
            holder.ivReflection.setVisibility(View.VISIBLE);
        } else {
            holder.ivReflection.setVisibility(View.INVISIBLE);
            holder.pendingIcon = icon;
            holder.pendingCacheKey = cacheKey;
            holder.pendingBgColor = bgColor;
            holder.needsReflection = true;
        }

        holder.itemView.post(new Runnable() {
            @Override
            public void run() {
                if (holder.needsReflection && holder.flBanner.getWidth() > 0 && holder.flBanner.getHeight() > 0) {
                    generateAndSetReflection(holder);
                } else if (holder.needsReflection) {
                    holder.flBanner.getViewTreeObserver().addOnGlobalLayoutListener(
                            new ViewTreeObserver.OnGlobalLayoutListener() {
                                @Override
                                public void onGlobalLayout() {
                                    holder.flBanner.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                    if (holder.needsReflection) {
                                        generateAndSetReflection(holder);
                                    }
                                }
                            });
                }
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            }
        });
    }

    private void generateAndSetReflection(ViewHolder holder) {
        int cardW = holder.flBanner.getWidth();
        int cardH = holder.flBanner.getHeight();
        if (cardW <= 0 || cardH <= 0) return;

        int refHeight = cardH / 3;
        int gap = 4;

        Bitmap reflection;
        if (holder.pendingIcon != null) {
            reflection = ReflectionUtil.createReflectionFromDrawable(
                    holder.pendingIcon,
                    holder.pendingBgColor,
                    cardW, cardH,
                    refHeight, gap
            );
        } else {
            reflection = null;
        }

        if (reflection != null) {
            Bitmap old = reflectionCache.put(holder.pendingCacheKey, reflection);
            if (old != null && !old.isRecycled()) {
                old.recycle();
            }
            holder.ivReflection.setImageBitmap(reflection);
            holder.ivReflection.setVisibility(View.VISIBLE);
        }
        holder.needsReflection = false;
    }

    @Override
    public int getItemCount() {
        return bannerList != null ? bannerList.size() : 0;
    }

    public void clearReflectionCache() {
        for (Bitmap bmp : reflectionCache.values()) {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
        reflectionCache.clear();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        FrameLayout flBanner;
        ImageView ivBannerIcon;
        TextView tvBannerTitle;
        ImageView ivReflection;
        TextView tvAppName;
        TextView tvReflection;

        Drawable pendingIcon;
        String pendingCacheKey;
        int pendingBgColor;
        boolean needsReflection;
        int itemBgColor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            flBanner = itemView.findViewById(R.id.fl_banner);
            ivBannerIcon = itemView.findViewById(R.id.iv_banner_icon);
            tvBannerTitle = itemView.findViewById(R.id.tv_banner_title);
            ivReflection = itemView.findViewById(R.id.iv_reflection);
            tvAppName = itemView.findViewById(R.id.tv_app_name);
            tvReflection = itemView.findViewById(R.id.tv_reflection);
        }
    }
}