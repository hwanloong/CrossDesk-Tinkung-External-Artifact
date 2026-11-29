package com.crossdesk.artifact

import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger

/**
 * CrossDesk CLI 客户端
 *
 * CrossDesk CLI 以 automation 模式运行时监听本地 HTTP 端口（默认 19876）。
 * 本文件封装了全部远程操作：连接、截图、鼠标、键盘、剪贴板、设备树、Shell。
 */
object CrossDeskClient {

    private const val TAG = "CrossDeskClient"
    private const val BASE_URL = "http://127.0.0.1:19876"
    private val seq = AtomicInteger(0)

    var sessionId: String = ""
    var deviceId: String = ""

    // ─── 连接管理 ──────────────────────────────────────────────────────────────

    fun connect(device: String, password: String): String {
        deviceId = device
        val reply = request("connect", mapOf("device" to device, "password" to password))
        sessionId = reply.optString("session_id", "")
        return if (sessionId.isNotEmpty())
            "已连接到设备 $device，session_id=$sessionId"
        else
            "连接失败：${reply.optString("error", "未知错误")}"
    }

    fun disconnect(): String {
        if (sessionId.isEmpty()) return "当前没有活跃连接"
        val reply = request("disconnect", mapOf("session_id" to sessionId))
        sessionId = ""
        deviceId = ""
        return reply.optString("result", "已断开连接")
    }

    // ─── 截图 ──────────────────────────────────────────────────────────────────

    fun screenshot(): String {
        requireSession()
        val reply = request("screenshot", mapOf(
            "session_id" to sessionId,
            "format" to "jpeg",
            "quality" to 70
        ))
        return if (reply.has("error"))
            "截图失败：${reply.getString("error")}"
        else
            "[image/jpeg;base64] ${reply.optString("data", "")}"
    }

    // ─── 鼠标 ──────────────────────────────────────────────────────────────────

    fun mouseClick(x: Float, y: Float, button: String = "left", double: Boolean = false): String {
        requireSession()
        val flag = when (button) {
            "right"  -> if (double) 4 else 3   // right_down=3, right_up=4
            "middle" -> if (double) 6 else 5
            else     -> if (double) 2 else 0    // left; 0=move used as placeholder; use action
        }
        // CrossDesk automation action: type=mouse_down + mouse_up, or double_click
        val actionType = when {
            double      -> "double_click"
            button == "right" -> "right_click"
            else        -> "left_click"
        }
        val reply = request("action", mapOf(
            "session_id" to sessionId,
            "action" to mapOf(
                "type" to actionType,
                "x" to x,
                "y" to y
            )
        ))
        return if (reply.has("error")) "点击失败：${reply.getString("error")}"
        else "已点击 (${"%.3f".format(x)}, ${"%.3f".format(y)})"
    }

    fun mouseMove(x: Float, y: Float): String {
        requireSession()
        val reply = request("action", mapOf(
            "session_id" to sessionId,
            "action" to mapOf("type" to "mouse_move", "x" to x, "y" to y)
        ))
        return if (reply.has("error")) "移动失败：${reply.getString("error")}"
        else "鼠标已移动到 (${"%.3f".format(x)}, ${"%.3f".format(y)})"
    }

    fun mouseDrag(fromX: Float, fromY: Float, toX: Float, toY: Float): String {
        requireSession()
        val reply = request("action", mapOf(
            "session_id" to sessionId,
            "action" to mapOf(
                "type" to "drag",
                "from_x" to fromX, "from_y" to fromY,
                "to_x" to toX, "to_y" to toY
            )
        ))
        return if (reply.has("error")) "拖拽失败：${reply.getString("error")}"
        else "已从 (${"%.3f".format(fromX)}, ${"%.3f".format(fromY)}) 拖到 (${"%.3f".format(toX)}, ${"%.3f".format(toY)})"
    }

    fun mouseScroll(x: Float, y: Float, delta: Int): String {
        requireSession()
        val reply = request("action", mapOf(
            "session_id" to sessionId,
            "action" to mapOf("type" to "scroll", "x" to x, "y" to y, "delta" to delta)
        ))
        return if (reply.has("error")) "滚动失败：${reply.getString("error")}"
        else "已在 (${"%.3f".format(x)}, ${"%.3f".format(y)}) 滚动 $delta"
    }

    // ─── 键盘 ──────────────────────────────────────────────────────────────────

    fun typeText(text: String): String {
        requireSession()
        if (text.length > 1024) return "错误：文字过长（最多 1024 字符）"
        val reply = request("action", mapOf(
            "session_id" to sessionId,
            "action" to mapOf("type" to "type_text", "text" to text)
        ))
        return if (reply.has("error")) "输入失败：${reply.getString("error")}"
        else "已输入 ${text.length} 个字符"
    }

    fun sendKey(keyCode: Int, modifier: String = ""): String {
        requireSession()
        val mods = modifier.split("+").map { it.trim() }.filter { it.isNotEmpty() }
        val action = mutableMapOf<String, Any>(
            "type" to "key_down",
            "key_value" to keyCode
        )
        if (mods.isNotEmpty()) action["modifiers"] = mods
        val replyDown = request("action", mapOf("session_id" to sessionId, "action" to action))
        if (replyDown.has("error")) return "按键失败：${replyDown.getString("error")}"
        action["type"] = "key_up"
        val replyUp = request("action", mapOf("session_id" to sessionId, "action" to action))
        return if (replyUp.has("error")) "按键释放失败：${replyUp.getString("error")}"
        else "已发送按键 keyCode=$keyCode modifier=$modifier"
    }

    // ─── 剪贴板 ────────────────────────────────────────────────────────────────

    fun clipboardGet(): String {
        requireSession()
        val reply = request("clipboard", mapOf(
            "session_id" to sessionId,
            "operation" to "get"
        ))
        return if (reply.has("error")) "读取失败：${reply.getString("error")}"
        else reply.optString("text", "（剪贴板为空）")
    }

    fun clipboardSet(text: String): String {
        requireSession()
        if (text.length > 16384) return "错误：文字过长（最多 16384 字符）"
        val reply = request("clipboard", mapOf(
            "session_id" to sessionId,
            "operation" to "set",
            "text" to text
        ))
        return if (reply.has("error")) "设置失败：${reply.getString("error")}"
        else "剪贴板已设置（${text.length} 字符）"
    }

    // ─── 设备树 ────────────────────────────────────────────────────────────────

    fun desktopTree(maxDepth: Int = 5, maxNodes: Int = 200): String {
        requireSession()
        val reply = request("desktop", mapOf(
            "session_id" to sessionId,
            "operation" to "tree",
            "max_depth" to maxDepth,
            "max_nodes" to maxNodes
        ))
        return if (reply.has("error")) "获取失败：${reply.getString("error")}"
        else {
            val tree = reply.optJSONObject("tree") ?: return "（空树）"
            // 返回紧凑 JSON，AI 可以分析找元素
            tree.toString(2).take(2000)
        }
    }

    // ─── Shell ─────────────────────────────────────────────────────────────────

    fun shellStart(cols: Int = 120, rows: Int = 30): String {
        requireSession()
        val reply = request("shell", mapOf(
            "session_id" to sessionId,
            "operation" to "start",
            "cols" to cols,
            "rows" to rows
        ))
        return if (reply.has("error")) "启动失败：${reply.getString("error")}"
        else "Shell 已请求启动，等待主机用户确认…（status=${reply.optString("status")}）"
    }

    fun shellInput(data: String): String {
        requireSession()
        if (data.length > 4096) return "错误：输入过长（最多 4096 字节）"
        val reply = request("shell", mapOf(
            "session_id" to sessionId,
            "operation" to "input",
            "data" to data
        ))
        return if (reply.has("error")) "发送失败：${reply.getString("error")}"
        else "已发送 ${data.length} 字节"
    }

    fun shellOutput(offset: Long = 0): Map<String, Any> {
        requireSession()
        val reply = request("shell", mapOf(
            "session_id" to sessionId,
            "operation" to "output",
            "offset" to offset
        ))
        return mapOf(
            "data" to reply.optString("data", ""),
            "next_offset" to reply.optLong("next_offset", offset),
            "status" to reply.optString("status", "unknown"),
            "exit_code" to reply.optInt("exit_code", 0)
        )
    }

    fun shellOutputText(offset: Long = 0): String {
        val result = shellOutput(offset)
        return buildString {
            append("status: ${result["status"]}\n")
            val data = result["data"] as? String ?: ""
            if (data.isNotEmpty()) append("output:\n$data\n")
            append("next_offset: ${result["next_offset"]}")
            if (result["status"] == "exited") append("\nexit_code: ${result["exit_code"]}")
        }
    }

    fun shellClose(): String {
        requireSession()
        val reply = request("shell", mapOf(
            "session_id" to sessionId,
            "operation" to "close"
        ))
        return if (reply.has("error")) "关闭失败：${reply.getString("error")}"
        else "Shell 已关闭"
    }

    // ─── 内部工具 ──────────────────────────────────────────────────────────────

    private fun requireSession() {
        if (sessionId.isEmpty()) throw IllegalStateException("未连接设备，请先调用 crossdesk_connect")
    }

    private fun request(method: String, params: Map<String, Any>): JSONObject {
        return try {
            val id = seq.incrementAndGet()
            val body = JSONObject(params + mapOf("id" to id, "method" to method))
            val url = URL("$BASE_URL/automation")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 15000
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            val response = BufferedReader(InputStreamReader(conn.inputStream)).readText()
            JSONObject(response)
        } catch (e: Exception) {
            Log.e(TAG, "request $method failed", e)
            JSONObject(mapOf("error" to (e.message ?: "网络错误")))
        }
    }
}
