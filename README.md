# TV Launcher

一个基于 Android TV 的轻量级桌面启动器（Launcher）应用，专为电视盒子设计。

---

## 📱 功能特性

- ✅ 状态栏显示（时间 / 日期 / WiFi / USB）
- ✅ 应用图标横向列表（带倒影效果）
- ✅ 应用卡片圆角 + 焦点边框
- ✅ 显示所有第三方应用
- ✅ 白名单系统应用（Play Store + YouTube）
- ✅ 自动过滤 Launcher 自身
- ✅ 完整的焦点控制（左右循环 + 上下导航）
- ✅ My Apps 全部应用网格列表
- ✅ 底部功能按钮（Keystone / Miracast / Signal Source / My Apps / Settings）
- ✅ 可设置为默认 Launcher

---

## 🛠 技术栈

| 技术 | 说明 |
|------|------|
| 语言 | Java |
| UI 框架 | AndroidX + Fragment |
| 布局 | RecyclerView + GridLayoutManager |
| 最低 SDK | Android 7.0 (API 24) |
| 目标 SDK | Android 15 (API 36) |

---

## 📁 项目结构
app/src/main/
├── java/com/example/launcher/
│   ├── MainActivity.java              # 主界面
│   ├── CenterFragment.java            # 中间应用列表
│   ├── BottomActionBarFragment.java   # 底部功能栏
│   ├── AllAppsFragment.java           # 全部应用列表
│   ├── AllAppsAdapter.java            # 全部应用适配器
│   ├── BannerAdapter.java             # 主界面适配器
│   ├── AppItem.java                   # 应用数据模型
│   ├── StatusBarManager.java          # 状态栏管理
│   └── Util/
│       ├── ReflectionUtil.java        # 倒影工具
│       └── ViewUtils.java             # 视图工具
├── res/
│   ├── layout/                        # 布局文件
│   ├── drawable/                      # 图形资源
│   └── values/                        # 颜色/字符串
└── AndroidManifest.xml                # 清单文件


##设置为默认 Launcher
安装后按遥控器 Home 键，选择 "始终" 使用此应用

## APK 位置

app/build/outputs/apk/debug/app-debug.apk

## 自定义配置
1.修改白名单系统应用
2.修改焦点缩放比例
3.修改列数（全部应用界面）

## 📝 权限说明
权限/用途
QUERY_ALL_PACKAGES	查询所有已安装应用
ACCESS_WIFI_STATE	获取 WiFi 状态
ACCESS_NETWORK_STATE	获取网络状态
USB_PERMISSION	USB 设备检测
INTERNET	网络访问
BLUETOOTH	蓝牙功能
BLUETOOTH_CONNECT	蓝牙连接（Android 12+）

## ⚠️ 注意事项
1.Android 11+ 需要在 AndroidManifest.xml 中声明 <queries> 查询包名
2.Google Play 上架需要声明 QUERY_ALL_PACKAGES 权限的使用原因
3.部分 TV 设备可能不支持投屏 / 信号源切换功能
4.此应用为 TV Launcher，不支持手机竖屏使用

## 🐛 常见问题
Q: 应用列表不显示任何应用？
A: 检查 AndroidManifest.xml 中是否添加了 QUERY_ALL_PACKAGES 权限和 <queries> 标签。

Q: 无法设置为默认 Launcher？
A: 在 TV 设置 → 应用 → 默认应用 → 主页应用中手动选择。

Q: 焦点移动异常？
A: 检查 BannerAdapter.java 中的 setNextFocusXxxId 设置是否正确。

Q: My Apps 列表为空？
A: 确保 AllAppsFragment.java 和 AllAppsAdapter.java 已正确创建。

## 📄 开源协议

MIT License

Copyright (c) 2026 Your Company

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
## 👨‍💻 作者 
  
  liao123

## 📞 联系方式

邮箱：1556260250@qq.com
电话号码：15016094912
