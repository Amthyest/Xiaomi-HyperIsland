package com.aakash.Xiaomihyperisland.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aakash.Xiaomihyperisland.service.ListenerWatchdog

/** "Reconnect" action of the listener-down notification. Not exported. */
class ListenerReconnectReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_RECONNECT = "com.aakash.Xiaomihyperisland.ACTION_LISTENER_RECONNECT"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_RECONNECT) return
        ListenerWatchdog.reconnectNow(context, "notification")
    }
}
