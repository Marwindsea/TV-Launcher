package com.example.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.example.launcher.CenterFragment;
import com.example.launcher.BottomActionBarFragment;

public class MainActivity extends FragmentActivity {

    private StatusBarManager statusBarManager;
    private ImageView ivWifi;
    private ImageView ivUsb;
    private BroadcastReceiver statusReceiver;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 让根布局允许子视图超出边界
        ViewGroup root = findViewById(android.R.id.content);
        if (root != null) {
            root.setClipChildren(false);
            root.setClipToPadding(false);
            root.setFocusable(true);
            root.setFocusableInTouchMode(true);
        }

        // ===== 顶部状态栏控件 =====
        TextView tvDate = findViewById(R.id.tv_date);
        TextView tvTime = findViewById(R.id.tv_time);
        ivWifi = findViewById(R.id.iv_wifi);
        ivUsb = findViewById(R.id.iv_usb);

        setupStatusIconsFocus();

        statusBarManager = new StatusBarManager(tvDate, tvTime, ivWifi, ivUsb);
        statusBarManager.start();

        updateWifiStatus();
        updateUsbStatus();
        registerStatusReceiver();

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.center_container, new CenterFragment())
                    .commit();

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.bottom_container, new BottomActionBarFragment())
                    .commit();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    private void setupStatusIconsFocus() {
        if (ivWifi != null) {
            ivWifi.setFocusable(true);
            ivWifi.setFocusableInTouchMode(true);
            ivWifi.setClickable(true);
            ivWifi.setBackgroundResource(R.drawable.status_icon_focus_bg);
            ivWifi.setNextFocusLeftId(R.id.iv_usb);
            ivWifi.setNextFocusRightId(R.id.iv_usb);

            ivWifi.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        v.animate().scaleX(1.15f).scaleY(1.15f).setDuration(150).start();
                        v.setElevation(8f);
                    } else {
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                        v.setElevation(0f);
                    }
                }
            });

            ivWifi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "无法打开WiFi设置", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if (ivUsb != null) {
            ivUsb.setFocusable(true);
            ivUsb.setFocusableInTouchMode(true);
            ivUsb.setClickable(true);
            ivUsb.setBackgroundResource(R.drawable.status_icon_focus_bg);
            ivUsb.setNextFocusLeftId(R.id.iv_wifi);
            ivUsb.setNextFocusRightId(R.id.iv_wifi);

            ivUsb.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        v.animate().scaleX(1.15f).scaleY(1.15f).setDuration(150).start();
                        v.setElevation(8f);
                    } else {
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                        v.setElevation(0f);
                    }
                }
            });

            ivUsb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    android.hardware.usb.UsbManager usbManager =
                            (android.hardware.usb.UsbManager) getSystemService(Context.USB_SERVICE);
                    if (usbManager != null) {
                        java.util.HashMap<String, android.hardware.usb.UsbDevice> deviceList =
                                usbManager.getDeviceList();
                        if (!deviceList.isEmpty()) {
                            StringBuilder sb = new StringBuilder("USB 设备:\n");
                            for (String key : deviceList.keySet()) {
                                android.hardware.usb.UsbDevice device = deviceList.get(key);
                                String name = device.getProductName();
                                if (name == null) name = "未知设备";
                                sb.append("- ").append(name).append("\n");
                            }
                            Toast.makeText(MainActivity.this, sb.toString(), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(MainActivity.this, "未检测到 USB 设备", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }
    }

    private void updateWifiStatus() {
        WifiManager wifiManager = (WifiManager) getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null && wifiManager.isWifiEnabled()) {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                android.net.Network[] networks = cm.getAllNetworks();
                boolean isWifiConnected = false;
                for (android.net.Network network : networks) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                    if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        isWifiConnected = true;
                        break;
                    }
                }
                if (isWifiConnected) {
                    ivWifi.setImageResource(R.drawable.ic_wifi_on);
                    ivWifi.setColorFilter(0xFFFFFFFF);
                    return;
                }
            }
            ivWifi.setImageResource(R.drawable.ic_wifi_off);
            ivWifi.setColorFilter(0x66FFFFFF);
        } else {
            ivWifi.setImageResource(R.drawable.ic_wifi_off);
            ivWifi.setColorFilter(0x33FFFFFF);
        }
    }

    private void updateUsbStatus() {
        android.hardware.usb.UsbManager usbManager =
                (android.hardware.usb.UsbManager) getSystemService(Context.USB_SERVICE);
        if (usbManager != null) {
            java.util.HashMap<String, android.hardware.usb.UsbDevice> deviceList =
                    usbManager.getDeviceList();
            if (!deviceList.isEmpty()) {
                ivUsb.setImageResource(R.drawable.ic_usb_on);
                ivUsb.setColorFilter(0xFFFFFFFF);
            } else {
                ivUsb.setImageResource(R.drawable.ic_usb_off);
                ivUsb.setColorFilter(0x33FFFFFF);
            }
        } else {
            ivUsb.setImageResource(R.drawable.ic_usb_off);
            ivUsb.setColorFilter(0x33FFFFFF);
        }
    }

    private void registerStatusReceiver() {
        statusReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action) ||
                        ConnectivityManager.CONNECTIVITY_ACTION.equals(action)) {
                    updateWifiStatus();
                } else if (android.hardware.usb.UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action) ||
                        android.hardware.usb.UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                    updateUsbStatus();
                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        filter.addAction(android.hardware.usb.UsbManager.ACTION_USB_DEVICE_ATTACHED);
        filter.addAction(android.hardware.usb.UsbManager.ACTION_USB_DEVICE_DETACHED);
        registerReceiver(statusReceiver, filter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWifiStatus();
        updateUsbStatus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (statusBarManager != null) {
            statusBarManager.stop();
        }
        if (statusReceiver != null) {
            try {
                unregisterReceiver(statusReceiver);
            } catch (Exception e) {
                // 忽略
            }
        }
    }
}