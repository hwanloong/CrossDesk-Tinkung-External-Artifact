# CrossDesk Tinkung External Artifact

让 Tinkung AI 通过 External Artifact 协议控制远程 CrossDesk 桌面。

## 支持的工具

| 工具 | 说明 |
|------|------|
| `crossdesk_connect` | 连接到指定设备 |
| `crossdesk_disconnect` | 断开连接 |
| `crossdesk_screenshot` | 截取远程桌面 |
| `crossdesk_mouse_click` | 鼠标点击 |
| `crossdesk_mouse_move` | 移动鼠标 |
| `crossdesk_mouse_drag` | 拖拽 |
| `crossdesk_mouse_scroll` | 滚动 |
| `crossdesk_type_text` | 输入文字 |
| `crossdesk_key` | 发送按键 |
| `crossdesk_clipboard_get` | 读取剪贴板 |
| `crossdesk_clipboard_set` | 设置剪贴板 |
| `crossdesk_desktop_tree` | 获取 UI 元素树 |
| `crossdesk_shell_start` | 打开远程 Shell |
| `crossdesk_shell_input` | 发送 Shell 命令 |
| `crossdesk_shell_output` | 读取 Shell 输出 |
| `crossdesk_shell_close` | 关闭 Shell |

## 使用方法

1. 被控电脑安装并运行 CrossDesk 桌面端
2. 手机上运行 CrossDesk CLI（automation 模式，监听 19876 端口）
3. 安装此 App
4. 打开 Tinkung → 设置 → External Artifact → 刷新
5. 启用 CrossDesk Artifact
6. 在 Tinkung 对话框里说"连接设备 123456789"即可开始

## 编译

用 Android Studio 打开此项目，或命令行：

```bash
./gradlew assembleDebug
```

APK 在 `app/build/outputs/apk/debug/`。
