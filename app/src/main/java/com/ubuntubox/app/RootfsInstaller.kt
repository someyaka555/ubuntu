package com.ubuntubox.app

import android.content.Context
import android.util.Log
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream

object RootfsInstaller {
    fun installIfNeeded(ctx: Context, onProgress: (String) -> Unit) {
        val root = File(ctx.filesDir, "ubuntu")
        val prootFile = File(ctx.filesDir, "proot")
        val installedFlag = File(root, ".installed")

        if (installedFlag.exists() && prootFile.exists() && prootFile.length() > 0L) {
            onProgress("✅ Ubuntu sudah terinstall. Menyiapkan terminal...")
            onProgress("__START_UBUNTU__")
            return
        }

        try {
            onProgress("📦 [1/2] Mengekstrak proot...")
            ctx.assets.open("proot").use { input ->
                prootFile.outputStream().use { input.copyTo(it) }
            }
            prootFile.setExecutable(true, false)
            Runtime.getRuntime().exec("chmod 755 ${prootFile.absolutePath}").waitFor()
            onProgress("✔️ Proot siap.")
            
            onProgress("📦 [2/2] Mengekstrak Ubuntu Rootfs...")
            onProgress("(Proses ini memakan waktu 1-3 menit, harap tunggu)")
            root.mkdirs()
            installedFlag.delete() 

            // BACA DARI FILE .ubx
            val cacheTar = File(ctx.cacheDir, "ubuntu-rootfs.tar.gz")
            if (!cacheTar.exists() || cacheTar.length() == 0L) {
                // Ekstrak .ubx dari assets ke cache
                ctx.assets.open("rootfs/rootfs-arm64.ubx").use { input ->
                    cacheTar.outputStream().use { input.copyTo(it) }
                }
            }

            var fileCount = 0
            cacheTar.inputStream().use { fileStream ->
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
                                if (entry.name.startsWith("bin/") || entry.name.startsWith("usr/bin/")) {
                                    outputFile.setExecutable(true, false)
                                }
                            }
                            fileCount++
                            if (fileCount % 100 == 0) {
                                onProgress("   ... mengekstrak ${entry.name}")
                            }
                            entry = tarStream.nextEntry
                        }
                    }
                }
            }

            cacheTar.delete()

            val etcDir = File(root, "etc")
            if (!etcDir.exists()) etcDir.mkdirs()
            File(etcDir, "resolv.conf").writeText("nameserver 8.8.8.8\nnameserver 1.1.1.1\n")
            installedFlag.createNewFile()
            
            onProgress("\r\n✅ Ubuntu berhasil diinstall!")
            onProgress("__START_UBUNTU__")
            
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("UbuntuBox", "Ekstrak gagal", e) // Muncul di Logcat
            onProgress("\r\n❌ GAGAL MENGEKSTRAK: ${e.message}\r\n")
            root.deleteRecursively()
        }
    }
}