package com.ubuntubox.app

import android.content.Context

class TerminalSession(
    private val ctx: Context,
    private val onOutput: (String) -> Unit
) {
    private var fd: Int = -1
    private var reader: Thread? = null

    fun start() {
        fd = createPty(ProotLauncher.cmd(ctx), ctx.filesDir.absolutePath)
        if (fd < 0) throw RuntimeException("Gagal membuat PTY")
        
        reader = Thread {
            val buf = ByteArray(8192)
            while (fd > 0) {
                val n = readPty(fd, buf)
                if (n > 0) onOutput(String(buf, 0, n))
                else if (n < 0) Thread.sleep(10)
                else break
            }
        }.apply { start() }
    }

    fun write(s: String) { if (fd > 0) writePty(fd, s) }
    fun stop() { fd = -1; reader?.interrupt() }

    private external fun createPty(cmd: String, cwd: String): Int
    private external fun readPty(fd: Int, buf: ByteArray): Int
    private external fun writePty(fd: Int, s: String)

    companion object { init { System.loadLibrary("pty") } }
}