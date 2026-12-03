package com.aakash.Xiaomihyperisland.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aakash.Xiaomihyperisland.service.vpn.VpnControlRegistry

class VpnActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_DISCONNECT) return
        intent.getStringExtra(EXTRA_LOGICAL_ID)?.let(VpnControlRegistry::requestDisconnect)
    }

    companion object {
        const val ACTION_DISCONNECT = "com.aakash.Xiaomihyperisland.action.DISCONNECT_VPN"
        const val EXTRA_LOGICAL_ID = "vpn_logical_id"
    }
}

