package com.ubuntubox.app

import android.content.Context
import java.io.File

object RootfsInstaller {
    fun installIfNeeded(ctx: Context, onProgress: (String) -> Unit) {
        val root = File(ctx.filesDir, "ubuntu")
        if (File(root, ".installed").exists()) return

        onProgress("Extract rootfs...")
        root.mkdirs()

        ctx.assets.open("rootfs/rootfs-arm64.tar.xz").use { input ->
            val xz = ProcessBuilder("xz", "-d", "-c").redirectErrorStream(true).start()
            val tar = ProcessBuilder("tar", "-x", "-C", root.absolutePath).redirectErrorStream(true).start()

            Thread {
                input.copyTo(xz.outputStream)
                xz.outputStream.close()
            }.start()
            xz.inputStream.copyTo(tar.outputStream)
            tar.outputStream.close()
            xz.waitFor(); tar.waitFor()
        }

        ctx.assets.open("proot").use { input ->
            val out = File(ctx.filesDir, "proot")
            out.outputStream().use { input.copyTo(it) }
            out.setExecutable(true)
        }

        File(root, "etc/resolv.conf").writeText("nameserver 8.8.8.8\nnameserver 1.1.1.1\n")
        File(root, ".installed").createNewFile()
        onProgress("Ubuntu ready ✅")
    }
}