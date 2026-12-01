package com.ubuntubox.app

object ProotLauncher {
    fun cmd(filesDir: String): String {
        val proot = "$filesDir/proot"
        val root = "$filesDir/ubuntu"
        return "$proot -0 -r $root -b /dev -b /proc -b /sys -w /root /bin/bash -l"
    }
}