package com.crossdesk.artifact

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle

class ArtifactProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        return when (method) {
            "list_tools" -> listTools()
            "execute"    -> execute(arg ?: "", extras ?: Bundle())
            else         -> Bundle().apply { putString("error", "Unknown method: $method") }
        }
    }

    private fun listTools(): Bundle {
        val tools = """
        [
          {
            "name": "crossdesk_connect",
            "title": "连接设备",
            "description": "通过 9 位设备 ID 和密码连接到远程 CrossDesk 主机，连接后才能执行其他操作",
            "params": [
              { "name": "device_id", "description": "9 位设备 ID，如 123456789", "required": true },
              { "name": "password",  "description": "设备密码", "required": true }
            ]
          },
          {
            "name": "crossdesk_disconnect",
            "title": "断开连接",
            "description": "断开当前 CrossDesk 连接",
            "params": []
          },
          {
            "name": "crossdesk_screenshot",
            "title": "截图",
            "description": "截取远程桌面当前画面，返回 base64 编码的 JPEG 图片，AI 可以分析屏幕内容",
            "params": []
          },
          {
            "name": "crossdesk_mouse_click",
            "title": "鼠标点击",
            "description": "在远程桌面指定位置点击鼠标。x/y 是归一化坐标（0.0~1.0），左上角为(0,0)，右下角为(1,1)",
            "params": [
              { "name": "x",      "description": "横向位置 0.0~1.0", "required": true },
              { "name": "y",      "description": "纵向位置 0.0~1.0", "required": true },
              { "name": "button", "description": "按键：left（默认）/ right / middle", "required": false },
              { "name": "double", "description": "是否双击：true / false（默认）", "required": false }
            ]
          },
          {
            "name": "crossdesk_mouse_move",
            "title": "鼠标移动",
            "description": "将鼠标移动到远程桌面指定位置，不点击。x/y 是归一化坐标（0.0~1.0）",
            "params": [
              { "name": "x", "description": "横向位置 0.0~1.0", "required": true },
              { "name": "y", "description": "纵向位置 0.0~1.0", "required": true }
            ]
          },
          {
            "name": "crossdesk_mouse_drag",
            "title": "鼠标拖拽",
            "description": "从起点拖拽到终点，用于拖动窗口或选择区域。坐标均为归一化坐标（0.0~1.0）",
            "params": [
              { "name": "from_x", "description": "起点横向位置 0.0~1.0", "required": true },
              { "name": "from_y", "description": "起点纵向位置 0.0~1.0", "required": true },
              { "name": "to_x",   "description": "终点横向位置 0.0~1.0", "required": true },
              { "name": "to_y",   "description": "终点纵向位置 0.0~1.0", "required": true }
            ]
          },
          {
            "name": "crossdesk_mouse_scroll",
            "title": "鼠标滚动",
            "description": "在远程桌面指定位置滚动鼠标滚轮。delta 正数向上滚，负数向下滚",
            "params": [
              { "name": "x",     "description": "横向位置 0.0~1.0", "required": true },
              { "name": "y",     "description": "纵向位置 0.0~1.0", "required": true },
              { "name": "delta", "description": "滚动量，正数向上，负数向下，通常 ±3~±10", "required": true }
            ]
          },
          {
            "name": "crossdesk_type_text",
            "title": "输入文字",
            "description": "在远程桌面当前焦点位置输入文字，支持中文和特殊字符",
            "params": [
              { "name": "text", "description": "要输入的文字", "required": true }
            ]
          },
          {
            "name": "crossdesk_key",
            "title": "发送按键",
            "description": "发送键盘按键到远程桌面，支持组合键。key_code 参考 Windows 虚拟键码，如 13=回车, 27=Esc, 65=A。modifier 可选 ctrl/alt/shift/win",
            "params": [
              { "name": "key_code",  "description": "虚拟键码，如 13=Enter, 27=Esc, 65=A, 9=Tab, 46=Delete", "required": true },
              { "name": "modifier",  "description": "修饰键：ctrl / alt / shift / win，可用加号组合如 ctrl+shift", "required": false }
            ]
          },
          {
            "name": "crossdesk_clipboard_get",
            "title": "读取剪贴板",
            "description": "读取远程主机剪贴板的文字内容",
            "params": []
          },
          {
            "name": "crossdesk_clipboard_set",
            "title": "设置剪贴板",
            "description": "将文字写入远程主机的剪贴板",
            "params": [
              { "name": "text", "description": "要写入剪贴板的文字", "required": true }
            ]
          },
          {
            "name": "crossdesk_desktop_tree",
            "title": "获取桌面元素树",
            "description": "获取远程桌面的 UI 元素树（Accessibility Tree），可以找到按钮、文本框等元素的位置和内容，用于精确点击",
            "params": [
              { "name": "max_depth", "description": "树的最大深度，默认 5", "required": false },
              { "name": "max_nodes", "description": "最大节点数，默认 200", "required": false }
            ]
          },
          {
            "name": "crossdesk_shell_start",
            "title": "打开远程 Shell",
            "description": "在已连接的 CrossDesk Windows 主机上打开 cmd.exe。主机用户需要在弹窗中确认才会开始。",
            "params": [
              { "name": "cols", "description": "终端列数，默认 120", "required": false },
              { "name": "rows", "description": "终端行数，默认 30",  "required": false }
            ]
          },
          {
            "name": "crossdesk_shell_input",
            "title": "发送 Shell 命令",
            "description": "向远程 Shell 发送文本。结尾加 \\r 才会执行命令（相当于回车）",
            "params": [
              { "name": "data", "description": "要发送的文本，结尾加 \\r 执行命令", "required": true }
            ]
          },
          {
            "name": "crossdesk_shell_output",
            "title": "读取 Shell 输出",
            "description": "读取远程 Shell 的输出。用 offset 继续读取（每次传上次返回的 next_offset）。status=running 表示还在运行，exited 表示已结束。",
            "params": [
              { "name": "offset", "description": "从哪个字节开始读，第一次传 0", "required": false }
            ]
          },
          {
            "name": "crossdesk_shell_close",
            "title": "关闭远程 Shell",
            "description": "关闭远程 cmd.exe 进程，结束 Shell 会话",
            "params": []
          }
        ]
        """.trimIndent()
        return Bundle().apply { putString("tools", tools) }
    }

    private fun execute(toolName: String, args: Bundle): Bundle {
        return try {
            val result = when (toolName) {
                "crossdesk_connect" -> {
                    val deviceId = args.getString("device_id")
                        ?: return Bundle().apply { putString("error", "缺少参数 device_id") }
                    val password = args.getString("password")
                        ?: return Bundle().apply { putString("error", "缺少参数 password") }
                    CrossDeskClient.connect(deviceId, password)
                }
                "crossdesk_disconnect" -> CrossDeskClient.disconnect()
                "crossdesk_screenshot" -> CrossDeskClient.screenshot()
                "crossdesk_mouse_click" -> {
                    val x = args.getString("x")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 x") }
                    val y = args.getString("y")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 y") }
                    val button = args.getString("button") ?: "left"
                    val double = args.getString("double")?.toBooleanStrictOrNull() ?: false
                    CrossDeskClient.mouseClick(x, y, button, double)
                }
                "crossdesk_mouse_move" -> {
                    val x = args.getString("x")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 x") }
                    val y = args.getString("y")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 y") }
                    CrossDeskClient.mouseMove(x, y)
                }
                "crossdesk_mouse_drag" -> {
                    val fx = args.getString("from_x")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 from_x") }
                    val fy = args.getString("from_y")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 from_y") }
                    val tx = args.getString("to_x")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 to_x") }
                    val ty = args.getString("to_y")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 to_y") }
                    CrossDeskClient.mouseDrag(fx, fy, tx, ty)
                }
                "crossdesk_mouse_scroll" -> {
                    val x = args.getString("x")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 x") }
                    val y = args.getString("y")?.toFloatOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 y") }
                    val delta = args.getString("delta")?.toIntOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 delta") }
                    CrossDeskClient.mouseScroll(x, y, delta)
                }
                "crossdesk_type_text" -> {
                    val text = args.getString("text")
                        ?: return Bundle().apply { putString("error", "缺少参数 text") }
                    CrossDeskClient.typeText(text)
                }
                "crossdesk_key" -> {
                    val keyCode = args.getString("key_code")?.toIntOrNull()
                        ?: return Bundle().apply { putString("error", "缺少参数 key_code") }
                    val modifier = args.getString("modifier") ?: ""
                    CrossDeskClient.sendKey(keyCode, modifier)
                }
                "crossdesk_clipboard_get" -> CrossDeskClient.clipboardGet()
                "crossdesk_clipboard_set" -> {
                    val text = args.getString("text")
                        ?: return Bundle().apply { putString("error", "缺少参数 text") }
                    CrossDeskClient.clipboardSet(text)
                }
                "crossdesk_desktop_tree" -> {
                    val maxDepth = args.getString("max_depth")?.toIntOrNull() ?: 5
                    val maxNodes = args.getString("max_nodes")?.toIntOrNull() ?: 200
                    CrossDeskClient.desktopTree(maxDepth, maxNodes)
                }
                "crossdesk_shell_start" -> {
                    val cols = args.getString("cols")?.toIntOrNull() ?: 120
                    val rows = args.getString("rows")?.toIntOrNull() ?: 30
                    CrossDeskClient.shellStart(cols, rows)
                }
                "crossdesk_shell_input" -> {
                    val data = args.getString("data")
                        ?: return Bundle().apply { putString("error", "缺少参数 data") }
                    CrossDeskClient.shellInput(data)
                }
                "crossdesk_shell_output" -> {
                    val offset = args.getString("offset")?.toLongOrNull() ?: 0L
                    CrossDeskClient.shellOutputText(offset)
                }
                "crossdesk_shell_close" -> CrossDeskClient.shellClose()
                else -> throw IllegalArgumentException("未知工具: $toolName")
            }
            Bundle().apply { putString("result", result) }
        } catch (e: Exception) {
            Bundle().apply { putString("error", e.message ?: "执行失败") }
        }
    }

    override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, v: ContentValues?): Uri? = null
    override fun delete(uri: Uri, s: String?, a: Array<out String>?): Int = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?): Int = 0
}
