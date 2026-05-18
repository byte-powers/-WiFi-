# WiFi代理助手

一个面向小米 Redmi K20 Pro Premium Edition（Android 11 / MIUI 12.5.6）的简单 Android 安装包项目。

功能：

- 尝试自动打开 WiFi。
- 如果 Android/MIUI 限制应用直接打开 WiFi，则自动跳转到系统 WiFi 面板/设置，由用户手动打开并选择网络。
- 提供按钮跳转到 WiFi 设置，方便用户进入已连接网络详情，手动设置代理。

> 注意：Android 10/11 开始限制普通第三方应用直接启用 WiFi 和修改已保存 WiFi 的代理。本应用会尽量请求打开 WiFi，但代理修改需要在系统设置中手动完成。

## 构建

```bash
gradle assembleDebug
```

构建完成后，安装包位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```
