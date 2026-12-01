package com.ubuntubox.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private val sessions = mutableListOf<TerminalSession>()
    private var activeSession: TerminalSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Minta izin penyimpanan saat aplikasi dibuka
        checkStoragePermission()

        web = findViewById(R.id.terminalWebView)
        web.settings.javaScriptEnabled = true
        web.settings.allowFileAccess = true
        web.addJavascriptInterface(Bridge(), "AndroidBridge")

        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                RootfsInstaller.installIfNeeded(this@MainActivity) { status ->
                    runOnUiThread {
                        if (status == "__START_UBUNTU__") {
                            newTab()
                        } else {
                            web.evaluateJavascript(
                                "window.writeToTerminal && window.writeToTerminal(${JSONObject.quote(status + "\r\n")})", null
                            )
                        }
                    }
                }
            }
        }

        web.loadUrl("file:///android_asset/terminal.html")
    }

    // --- FUNGSI CEK IZIN PENYIMPANAN ---
    private fun checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11 ke atas (Butuh All Files Access)
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        } else {
            // Android 10 ke bawah
            val permissions = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            if (ContextCompat.checkSelfPermission(this, permissions[0]) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, permissions, 101)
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
        try {
            s.start()
            sessions.add(s)
            activeSession = s
        } catch (e: Exception) {
            runOnUiThread {
                web.evaluateJavascript(
                    "window.writeToTerminal && window.writeToTerminal(${JSONObject.quote("\r\n❌ Gagal menjalankan proot: ${e.message}\r\n")})",
                    null
                )
            }
        }
    }

    inner class Bridge {
        @JavascriptInterface
        fun sendInput(data: String) { activeSession?.write(data) }
        @JavascriptInterface
        fun onReady() { onUbuntuReady() }
    }
}