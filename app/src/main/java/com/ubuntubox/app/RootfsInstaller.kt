package com.ubuntubox.app

import android.content.Context
import java.io.File
import java.io.FileOutputStream

object RootfsInstaller {
    fun installIfNeeded(ctx: Context, onProgress: (String) -> Unit) {
        val root = File(ctx.filesDir, "ubuntu")
        val prootFile = File(ctx.filesDir, "proot")

        // Auto clear cache / reset jika file proot rusak
        if (File(root, ".installed").exists() && (!prootFile.exists() || prootFile.length() == 0L)) {
            File(root, ".installed").delete()
        }

        if (File(root, ".installed").exists()) return

        onProgress("Extract proot...")
        ctx.assets.open("proot").use { input ->
            prootFile.outputStream().use { input.copyTo(it) }
        }
        prootFile.setExecutable(true, false)
        
        // Paksa izin eksekusi via shell (karena setExecutable kadang gagal di MIUI)
        Runtime.getRuntime().exec("chmod 755 ${prootFile.absolutePath}").waitFor()

        onProgress("Extract Ubuntu rootfs (Mohon tunggu)...")
        root.mkdirs()

        // Ekstrak langsung pakai Java (lebih aman dari bug shell xz di Android)
        val tarFile = File(ctx.cacheDir, "rootfs.tar.xz")
        if (!tarFile.exists()) {
            ctx.assets.open("rootfs/rootfs-arm64.tar.xz").use { input ->
                tarFile.outputStream().use { input.copyTo(it) }
            }
        }

        val process = ProcessBuilder("tar", "-xJf", tarFile.absolutePath, "-C", root.absolutePath).start()
        process.waitFor()

        File(root, "etc/resolv.conf").writeText("nameserver 8.8.8.8\nnameserver 1.1.1.1\n")
        File(root, ".installed").createNewFile()
        
        // Hapus cache tar setelah selesai
        tarFile.delete()
        onProgress("Ubuntu ready ✅")
    }
}