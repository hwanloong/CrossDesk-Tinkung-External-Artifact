package com.crossdesk.artifact

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ArtifactDiscoveryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // 不需要处理任何内容，只是让 Tinkung 能发现这个 App
    }
}
