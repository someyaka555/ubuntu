package com.ubuntubox.app

import android.content.Context

object ProotLauncher {
    fun cmd(ctx: Context): String {
        // Proot sekarang berada di codeCacheDir, tempat yang diizinkan Android untuk eksekusi
        val proot = "${ctx.codeCacheDir.absolutePath}/proot"
        val root = "${ctx.filesDir.absolutePath}/ubuntu"
        
        return "export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin && " +
               "$proot -0 -r $root -b /dev -b /proc -b /sys -b /storage/emulated/0:/sdcard -w /root /bin/bash -l"
    }
}