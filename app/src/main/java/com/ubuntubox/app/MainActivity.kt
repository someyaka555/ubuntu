package com.ubuntubox.app

import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private val sessions = mutableListOf<TerminalSession>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        web = findViewById(R.id.terminalWebView)

        RootfsInstaller.installIfNeeded(this) { status ->
            runOnUiThread {
                web.loadUrl("file:///android_asset/terminal.html")
                web.evaluateJavascript(
                    "window.setStatus && window.setStatus(${JSONObject.quote(status)})", null
                )
            }
        }
    }

    fun newTab() {
        val s = TerminalSession(filesDir.absolutePath) { out ->
            runOnUiThread {
                web.evaluateJavascript(
                    "window.writeToTerminal && window.writeToTerminal(${JSONObject.quote(out)})",
                    null
                )
            }
        }
        s.start()
        sessions.add(s)
    }
}