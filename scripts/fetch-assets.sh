#!/usr/bin/env bash
set -e

ASSETS="app/src/main/assets"
mkdir -p "$ASSETS/xterm" "$ASSETS/rootfs"
mkdir -p "app/src/main/jniLibs/arm64-v8a" # Folder untuk proot

# ---------- 1. XTERM.JS (offline) ----------
if [ ! -f "$ASSETS/xterm/xterm.js" ]; then
  echo "📦 Downloading xterm.js..."
  curl -sL "https://cdn.jsdelivr.net/npm/xterm@5.3.0/lib/xterm.js" -o "$ASSETS/xterm/xterm.js"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm@5.3.0/css/xterm.css" -o "$ASSETS/xterm/xterm.css"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm-addon-fit@0.8.0/lib/xterm-addon-fit.js" -o "$ASSETS/xterm/addon-fit.js"
fi

# ---------- 2. PROOT (arm64 Android - Jadi libproot.so) ----------
if [ ! -f "app/src/main/jniLibs/arm64-v8a/libproot.so" ]; then
  echo "📦 Downloading proot..."
  curl -sL "https://github.com/CypherpunkArmory/UserLAnd-Assets-Support/raw/master/proot/arm64-v8a/proot" \
    -o "app/src/main/jniLibs/arm64-v8a/libproot.so"
  chmod +x "app/src/main/jniLibs/arm64-v8a/libproot.so"
fi

# ---------- 3. UBUNTU ROOTFS (arm64) -> DISIMPAN SEBAGAI .ubx ----------
if [ ! -f "$ASSETS/rootfs/rootfs-arm64.ubx" ]; then
  echo "📦 Downloading Ubuntu base arm64..."
  curl -fL "https://cdimage.ubuntu.com/ubuntu-base/releases/22.04/release/ubuntu-base-22.04.4-base-arm64.tar.gz" -o /tmp/ubuntu-base.tar.gz
    
  mkdir -p /tmp/ubuntu-rootfs
  tar -xzf /tmp/ubuntu-base.tar.gz -C /tmp/ubuntu-rootfs
  echo "nameserver 8.8.8.8" > /tmp/ubuntu-rootfs/etc/resolv.conf
  
  tar -czf "$ASSETS/rootfs/rootfs-arm64.ubx" -C /tmp/ubuntu-rootfs .
  rm -rf /tmp/ubuntu-rootfs /tmp/ubuntu-base.tar.gz
fi