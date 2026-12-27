package com.netdavid
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
class AirplaneReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val avion = Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        if (!avion) {
            NetDavidVpnService.log("✈️ Modo avión quitado, reconectando sola...")
            context.startService(Intent(context, NetDavidVpnService::class.java))
        } else { NetDavidVpnService.log("✈️ Modo avión, esperando...") }
    }
}
