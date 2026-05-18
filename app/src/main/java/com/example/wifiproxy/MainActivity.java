package com.example.wifiproxy;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView statusView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void buildUi() {
        int padding = dp(20);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, padding, padding, padding);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(root);

        TextView title = new TextView(this);
        title.setText("WiFi代理助手");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(20, 20, 20));
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        statusView = new TextView(this);
        statusView.setTextSize(16);
        statusView.setTextColor(Color.rgb(60, 60, 60));
        statusView.setPadding(0, dp(18), 0, dp(18));
        root.addView(statusView, matchWrap());

        TextView help = new TextView(this);
        help.setText("适用于小米 Redmi K20 Pro Premium Edition / Android 11 / MIUI 12.5.6。\n\n" +
                "操作流程：\n" +
                "1. 点下面按钮，应用会尽量自动打开 WiFi；如果系统拦截，会弹出系统 WiFi 面板。\n" +
                "2. 在系统界面里人工选择并连接网络。\n" +
                "3. 需要代理时，回到 WiFi 设置，点已连接网络的详情/修改网络，将代理改为“手动”，填写主机名和端口。\n\n" +
                "说明：Android 10/11 限制普通应用直接修改已连接 WiFi 的代理，所以代理部分必须在系统设置里手动完成。");
        help.setTextSize(16);
        help.setLineSpacing(4, 1.0f);
        root.addView(help, matchWrap());

        Button connectButton = button("打开 WiFi 并选择网络");
        connectButton.setOnClickListener(v -> openWifiAndChooseNetwork());
        root.addView(connectButton, matchWrapTop());

        Button proxyButton = button("打开 WiFi 设置，手动修改代理");
        proxyButton.setOnClickListener(v -> openWifiSettings());
        root.addView(proxyButton, matchWrapTop());

        Button refreshButton = button("刷新 WiFi 状态");
        refreshButton.setOnClickListener(v -> refreshStatus());
        root.addView(refreshButton, matchWrapTop());

        setContentView(scrollView);
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setAllCaps(false);
        return button;
    }

    private void openWifiAndChooseNetwork() {
        boolean enableRequested = tryEnableWifi();
        if (enableRequested) {
            toast("已请求打开 WiFi，请在系统界面选择网络");
        } else {
            toast("系统不允许应用直接打开 WiFi，请在面板中打开并连接");
        }
        openWifiPanelOrSettings();
    }

    private boolean tryEnableWifi() {
        try {
            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager == null) {
                return false;
            }
            if (wifiManager.isWifiEnabled()) {
                return true;
            }
            return wifiManager.setWifiEnabled(true);
        } catch (SecurityException | RuntimeException ignored) {
            return false;
        }
    }

    private void openWifiPanelOrSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                startActivity(new Intent(Settings.Panel.ACTION_WIFI));
                return;
            } catch (RuntimeException ignored) {
                // Fall back to full settings below.
            }
        }
        openWifiSettings();
    }

    private void openWifiSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } catch (RuntimeException ignored) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private void refreshStatus() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        String status = "WiFi 状态：未知";
        if (wifiManager != null) {
            status = "WiFi 状态：" + (wifiManager.isWifiEnabled() ? "已打开" : "未打开");
        }
        statusView.setText(status);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private LinearLayout.LayoutParams matchWrapTop() {
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(12);
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
