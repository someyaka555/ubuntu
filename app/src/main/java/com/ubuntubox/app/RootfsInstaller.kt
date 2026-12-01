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
        val installedFlag = File(root, ".installed")
        val prootSymlink = File(ctx.filesDir, "proot_exec")

        if (installedFlag.exists()) {
            onProgress("✅ Ubuntu sudah terinstall. Menyiapkan terminal...")
            setupProotSymlink(ctx, prootSymlink)
            onProgress("__START_UBUNTU__")
            return
        }

        try {
            onProgress("📦 Mengekstrak Ubuntu Rootfs...")
            onProgress("(Proses ini memakan waktu 1-3 menit, harap tunggu)")
            root.mkdirs()
            installedFlag.delete() 

            val cacheTar = File(ctx.cacheDir, "ubuntu-rootfs.tar.gz")
            if (!cacheTar.exists() || cacheTar.length() == 0L) {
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
                            if (fileCount % 500 == 0) {
                                onProgress("   ... ${entry.name}")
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
            
            setupProotSymlink(ctx, prootSymlink)
            
            onProgress("\r\n✅ Ubuntu berhasil diinstall!")
            onProgress("__START_UBUNTU__")
            
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("UbuntuBox", "Ekstrak gagal", e)
            onProgress("\r\n❌ GAGAL: ${e.message}\r\n")
            root.deleteRecursively()
        }
    }

    // Fungsi membuat symlink dari libproot.so ke filesDir/proot_exec
    private fun setupProotSymlink(ctx: Context, prootSymlink: File) {
        try {
            val nativeLibDir = ctx.applicationInfo.nativeLibraryDir
            val libprootPath = "$nativeLibDir/libproot.so"
            
            // Hapus symlink lama jika ada
            if (prootSymlink.exists()) prootSymlink.delete()
            
            // Buat symlink menggunakan perintah 'ln -s'
            val cmd = "ln -s $libprootPath ${prootSymlink.absolutePath}"
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            process.waitFor()
            
            // Beri izin eksekusi
            prootSymlink.setExecutable(true, false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}