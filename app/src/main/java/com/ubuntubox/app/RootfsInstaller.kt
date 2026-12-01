package com.ubuntubox.app

import android.content.Context
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream

object RootfsInstaller {
    fun installIfNeeded(ctx: Context, onProgress: (String) -> Unit) {
        val root = File(ctx.filesDir, "ubuntu")
        val prootFile = File(ctx.filesDir, "proot")

        // Auto reset jika file proot rusak/kosong
        if (File(root, ".installed").exists() && (!prootFile.exists() || prootFile.length() == 0L)) {
            File(root, ".installed").delete()
        }

        if (File(root, ".installed").exists()) return

        try {
            onProgress("Extract proot...")
            ctx.assets.open("proot").use { input ->
                prootFile.outputStream().use { input.copyTo(it) }
            }
            prootFile.setExecutable(true, false)
            
            try {
                Runtime.getRuntime().exec("chmod 755 ${prootFile.absolutePath}").waitFor()
            } catch (e: Exception) { e.printStackTrace() }

            onProgress("Extract Ubuntu (Mohon tunggu 1-2 menit)...")
            root.mkdirs()

            // --- EKSTRAK TAR.GZ MENGGUNAKAN JAVA ---
            ctx.assets.open("rootfs/rootfs-arm64.tar.gz").use { fileStream ->
                GzipCompressorInputStream(BufferedInputStream(fileStream)).use { gzStream ->
                    TarArchiveInputStream(gzStream).use { tarStream ->
                        var entry = tarStream.nextEntry
                        while (entry != null) {
                            val outputFile = File(root, entry.name)
                            if (entry.isDirectory) {
                                outputFile.mkdirs()
                            } else {
                                outputFile.parentFile?.mkdirs()
                                FileOutputStream(outputFile).use { fos ->
                                    tarStream.copyTo(fos)
                                }
                                // Set permission executable untuk folder bin
                                if (entry.name.startsWith("bin/") || entry.name.startsWith("usr/bin/")) {
                                    outputFile.setExecutable(true, false)
                                }
                            }
                            entry = tarStream.nextEntry
                        }
                    }
                }
            }

            // Pastikan folder etc ada sebelum menulis resolv.conf
            val etcDir = File(root, "etc")
            if (!etcDir.exists()) etcDir.mkdirs()
            
            File(etcDir, "resolv.conf").writeText("nameserver 8.8.8.8\nnameserver 1.1.1.1\n")
            File(root, ".installed").createNewFile()
            onProgress("Ubuntu ready ✅")

        } catch (e: Exception) {
            e.printStackTrace()
            onProgress("GAGAL: ${e.message}")
            // Hapus sisa file jika gagal agar bisa diulang
            root.deleteRecursively()
        }
    }
}