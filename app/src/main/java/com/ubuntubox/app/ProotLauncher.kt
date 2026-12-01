package com.ubuntubox.app

import android.content.Context
import java.io.File

object ProotLauncher {
    fun cmd(ctx: Context): String {
        // Ambil lokasi libproot.so dari nativeLibraryDir
        val nativeLibDir = ctx.applicationInfo.nativeLibraryDir
        val proot = "$nativeLibDir/libproot.so"
        
        val root = "${ctx.filesDir.absolutePath}/ubuntu"
        
        return "export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin && " +
               "$proot -0 -r $root -b /dev -b /proc -b /sys -b /storage/emulated/0:/sdcard -w /root /bin/bash -l"
    }
}