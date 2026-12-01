package com.ubuntubox.app

import android.content.Context

object ProotLauncher {
    fun cmd(ctx: Context): String {
        // Path proot kita di codeCacheDir
        val prootPath = "${ctx.codeCacheDir.absolutePath}/proot"
        val root = "${ctx.filesDir.absolutePath}/ubuntu"
        
        // TRIK: Eksekusi menggunakan /system/bin/linker64 (Dynamic Linker Android)
        // Ini adalah cara Termux melewati pembatasan W^X di Android 10+
        return "export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin && " +
               "/system/bin/linker64 $prootPath -0 -r $root -b /dev -b /proc -b /sys -b /storage/emulated/0:/sdcard -w /root /bin/bash -l"
    }
}