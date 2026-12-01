package com.ubuntubox.app

object ProotLauncher {
    fun cmd(filesDir: String): String {
        val proot = "$filesDir/proot"
        val root = "$filesDir/ubuntu"
        
        // Bind /storage/emulated/0 ke /sdcard agar bisa akses file HP
        return "export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin && " +
               "$proot -0 -r $root -b /dev -b /proc -b /sys -b /storage/emulated/0:/sdcard -w /root /bin/bash -l"
    }
}