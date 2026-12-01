#!/usr/bin/env bash
set -e

ASSETS="app/src/main/assets"
mkdir -p "$ASSETS/xterm" "$ASSETS/rootfs"

# ---------- 1. XTERM.JS (offline) ----------
if [ ! -f "$ASSETS/xterm/xterm.js" ]; then
  echo "📦 Downloading xterm.js..."
  XTERM_VER="5.3.0"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm@${XTERM_VER}/lib/xterm.js" -o "$ASSETS/xterm/xterm.js"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm@${XTERM_VER}/css/xterm.css" -o "$ASSETS/xterm/xterm.css"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm-addon-fit@0.8.0/lib/xterm-addon-fit.js" -o "$ASSETS/xterm/addon-fit.js"
fi

# ---------- 2. PROOT (arm64 Android - UserLAnd) ----------
if [ ! -f "$ASSETS/proot" ]; then
  echo "📦 Downloading proot..."
  curl -sL "https://github.com/CypherpunkArmory/UserLAnd-Assets-Support/raw/master/proot/arm64-v8a/proot" -o "$ASSETS/proot"
  chmod +x "$ASSETS/proot"
fi

# ---------- 3. UBUNTU ROOTFS (arm64) ----------
if [ ! -f "$ASSETS/rootfs/rootfs-arm64.tar.gz" ]; then
  echo "📦 Downloading Ubuntu base arm64..."
  UBUNTU_VER="22.04.4"
  curl -fL "https://cdimage.ubuntu.com/ubuntu-base/releases/22.04/release/ubuntu-base-${UBUNTU_VER}-base-arm64.tar.gz" -o /tmp/ubuntu-base.tar.gz
    
  mkdir -p /tmp/ubuntu-rootfs
  tar -xzf /tmp/ubuntu-base.tar.gz -C /tmp/ubuntu-rootfs
  echo "nameserver 8.8.8.8" > /tmp/ubuntu-rootfs/etc/resolv.conf
  
  # Repack
  tar -czf "$ASSETS/rootfs/rootfs-arm64.tar.gz" -C /tmp/ubuntu-rootfs .
  rm -rf /tmp/ubuntu-rootfs /tmp/ubuntu-base.tar.gz
fi

# --- VERIFIKASI FILE ---
if [ ! -s "$ASSETS/rootfs/rootfs-arm64.tar.gz" ]; then
  echo "❌ ERROR: File rootfs-arm64.tar.gz kosong atau gagal diunduh!"
  exit 1
fi

echo "✅ Assets ready:"
ls -lh "$ASSETS" "$ASSETS/rootfs" "$ASSETS/xterm"