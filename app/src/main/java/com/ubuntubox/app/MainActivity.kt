package com.ubuntubox.app

import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private val sessions = mutableListOf<TerminalSession>()
    private var activeSession: TerminalSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        web = findViewById(R.id.terminalWebView)

        web.settings.javaScriptEnabled = true
        web.settings.allowFileAccess = true
        web.addJavascriptInterface(Bridge(), "AndroidBridge")

        // --- AUTO CLEAR CACHE SISA EKSTRAK ---
        File(cacheDir, "rootfs.tar.xz").delete()

        RootfsInstaller.installIfNeeded(this) { status ->
            runOnUiThread {
                web.loadUrl("file:///android_asset/terminal.html")
                web.evaluateJavascript(
                    "window.setStatus && window.setStatus(${JSONObject.quote(status)})", null
                )
            }
        }
    }

    @JavascriptInterface
    fun onUbuntuReady() = runOnUiThread { newTab() }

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
        activeSession = s
    }

    inner class Bridge {
        @JavascriptInterface
        fun sendInput(data: String) {
            activeSession?.write(data)
        }

        @JavascriptInterface
        fun onReady() {
            onUbuntuReady()
        }
    }
}