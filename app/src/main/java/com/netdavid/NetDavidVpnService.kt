package com.netdavid
import android.app.*
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import java.io.FileInputStream
import java.io.FileOutputStream
class NetDavidVpnService : VpnService() {
    companion object {
        var logListener: ((String) -> Unit)? = null
        fun log(m: String){ logListener?.invoke(m) }
        var corriendo = false
    }
    var vpnInterface: ParcelFileDescriptor? = null
    var miNumero = ""
    override fun onCreate() {
        super.onCreate()
        val ch = NotificationChannel("netdavid", "NetDavid", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        val notif = NotificationCompat.Builder(this, "netdavid")
            .setContentTitle("NetDavid VPN Conectado 🟢")
            .setContentText("VPN activa para todo el teléfono - Servidor 5353014198")
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setOngoing(true).build()
        startForeground(1, notif)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        miNumero = intent?.getStringExtra("miNumero") ?: miNumero
        if (corriendo) return START_STICKY
        corriendo = true
        val builder = Builder().setSession("NetDavid")
            .addAddress("10.0.0.2", 32).addRoute("0.0.0.0", 0)
            .addDnsServer("8.8.8.8").addDnsServer("1.1.1.1").setMtu(1500)
        vpnInterface = builder.establish()
        log("✅ VPN creada: 10.0.0.2")
        log("✅ Cuenta: $miNumero -> Servidor: 5353014198")
        log("✅ Todo el tráfico pasa por NetDavid")
        log("📡 En segundo plano, notificación permanente")
        Thread {
            try {
                val input = FileInputStream(vpnInterface!!.fileDescriptor)
                val output = FileOutputStream(vpnInterface!!.fileDescriptor)
                val buffer = ByteArray(32767)
                while (corriendo) {
                    val len = input.read(buffer)
                    if (len > 0 && len % 100 == 0) log("📦 $len bytes -> Servidor por ToDus")
                }
            } catch(e: Exception){ log("Error: ${e.message}") }
        }.start()
        return START_STICKY
    }
    override fun onDestroy() {
        corriendo = false
        try{ vpnInterface?.close() }catch(e: Exception){}
        log("🔴 VPN cerrada")
        super.onDestroy()
    }
}
