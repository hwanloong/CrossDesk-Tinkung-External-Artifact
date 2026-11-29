package com.crossdesk.artifact

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "CrossDesk Artifact\n\n" +
                "此 App 为 Tinkung AI 提供远程桌面控制能力。\n\n" +
                "在 Tinkung 设置 → External Artifact → 刷新，即可启用。\n\n" +
                "支持功能：\n" +
                "• 连接/断开 CrossDesk 设备\n" +
                "• 截图\n" +
                "• 鼠标点击、移动、拖拽、滚动\n" +
                "• 键盘输入\n" +
                "• 剪贴板读写\n" +
                "• 获取桌面元素树\n" +
                "• 远程 Shell（cmd.exe）\n\n" +
                "需要在被控电脑上运行 CrossDesk 桌面端，\n" +
                "并在手机上运行 CrossDesk CLI（automation 模式）。"
            setPadding(48, 48, 48, 48)
            textSize = 15f
        }
        setContentView(tv)
    }
}
