package com.netdavid
import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.chaquopy.python.Python
class MainActivity : AppCompatActivity() {
    lateinit var logText: TextView
    lateinit var phoneInput: EditText
    lateinit var btnLogin: Button
    lateinit var btnConectar: Button
    lateinit var layoutLogin: LinearLayout
    lateinit var layoutVpn: LinearLayout
    var miNumero = ""
    var conectado = false
    fun addLog(m: String){ runOnUiThread{ logText.append("\n$m") } }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        logText = findViewById(R.id.logText)
        phoneInput = findViewById(R.id.phoneInput)
        btnLogin = findViewById(R.id.btnLogin)
        btnConectar = findViewById(R.id.btnConectar)
        layoutLogin = findViewById(R.id.layoutLogin)
        layoutVpn = findViewById(R.id.layoutVpn)
        NetDavidVpnService.logListener = { addLog(it) }
        btnLogin.setOnClickListener {
            miNumero = phoneInput.text.toString().trim()
            if (miNumero.length < 8) { addLog("❌ Pon tu número completo"); return@setOnClickListener }
            addLog("📱 Número: $miNumero")
            addLog("🔌 Conectando con todus-sdk, sin código...")
            try {
                val py = Python.getInstance()
                val bridge = py.getModule("todus_bridge")
                val res = bridge.callAttr("conectar", miNumero).toString()
                addLog(res)
                addLog("📡 Ahora hablo con servidor 5353014198 con TU cuenta")
                layoutLogin.visibility = LinearLayout.GONE
                layoutVpn.visibility = LinearLayout.VISIBLE
            } catch(e: Exception) {
                addLog("❌ Error: ${e.message}")
            }
        }
        btnConectar.setOnClickListener {
            if (!conectado) {
                val intent = VpnService.prepare(this)
                if (intent != null) startActivityForResult(intent, 100)
                else iniciarVpn()
            } else {
                stopService(Intent(this, NetDavidVpnService::class.java))
                conectado = false
                btnConectar.text = "CONECTAR NetDavid VPN"
                addLog("🔴 VPN Desconectada")
            }
        }
    }
    override fun onActivityResult(rc: Int, res: Int, d: Intent?) {
        super.onActivityResult(rc, res, d)
        if (rc == 100 && res == Activity.RESULT_OK) iniciarVpn()
    }
    fun iniciarVpn() {
        val i = Intent(this, NetDavidVpnService::class.java)
        i.putExtra("miNumero", miNumero)
        startService(i)
        conectado = true
        btnConectar.text = "DESCONECTAR"
        addLog("▶️ Iniciando NetDavid VPN...")
        addLog("🔌 Yo ($miNumero) -> ToDus -> Servidor (5353014198)")
        addLog("🌐 VPN activa para TODO el teléfono")
    }
}
