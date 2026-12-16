package com.ornek.tvgateway

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.Inet4Address
import java.net.NetworkInterface

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
        }

        val ipText = TextView(this).apply {
            text = "TV Ağ Geçidi IP Adresi:\n${getLocalIp() ?: "Ağ Bağlantısı Yok"}"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val startBtn = Button(this).apply {
            text = "AĞ GEÇİDİNİ BAŞLAT"
            textSize = 22f
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
            setOnClickListener {
                val intent = VpnService.prepare(this@MainActivity)
                if (intent != null) {
                    startActivityForResult(intent, 0)
                } else {
                    onActivityResult(0, Activity.RESULT_OK, null)
                }
            }
        }

        layout.addView(ipText)
        layout.addView(startBtn)
        setContentView(layout)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            startService(Intent(this, GatewayVpnService::class.java))
        }
    }

    private fun getLocalIp(): String? {
        NetworkInterface.getNetworkInterfaces()?.toList()?.forEach { intf ->
            intf.inetAddresses?.toList()?.forEach { addr ->
                if (!addr.isLoopbackAddress && addr is Inet4Address) {
                    return addr.hostAddress
                }
            }
        }
        return null
    }
}
