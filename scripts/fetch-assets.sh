#!/usr/bin/env bash
set -e

ASSETS="app/src/main/assets"
mkdir -p "$ASSETS/xterm" "$ASSETS/rootfs"

# ---------- 1. XTERM.JS (offline) ----------
if [ ! -f "$ASSETS/xterm/xterm.js" ]; then
  echo "📦 Downloading xterm.js..."
  curl -sL "https://cdn.jsdelivr.net/npm/xterm@5.3.0/lib/xterm.js" -o "$ASSETS/xterm/xterm.js"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm@5.3.0/css/xterm.css" -o "$ASSETS/xterm/xterm.css"
  curl -sL "https://cdn.jsdelivr.net/npm/xterm-addon-fit@0.8.0/lib/xterm-addon-fit.js" -o "$ASSETS/xterm/addon-fit.js"
fi

# ---------- 2. PROOT (Termux Archive) ----------
if [ ! -f "$ASSETS/proot.bin" ]; then
  echo "📦 Downloading proot (Termux Archive)..."
  # Unduh paket .deb resmi Termux
  curl -fL "https://packages.termux.dev/apt/termux-main/pool/main/p/proot/proot_5.1.107.65_aarch64.deb" -o /tmp/proot.deb
  
  # Ekstrak .deb untuk mengambil file biner proot
  mkdir -p /tmp/proot_extract
  dpkg-deb -x /tmp/proot.deb /tmp/proot_extract
  cp /tmp/proot_extract/data/data/com.termux/files/usr/bin/proot "$ASSETS/proot.bin"
  
  # Bersihkan file sementara
  rm -rf /tmp/proot.deb /tmp/proot_extract
fi

# Pastikan file bukan HTML/teks kosong
if head -c 4 "$ASSETS/proot.bin" | grep -q "0a"; then
  echo "❌ ERROR: Proot yang diunduh bukan file biner (kemungkinan 404)!"
  exit 1
fi

# ---------- 3. UBUNTU ROOTFS (arm64) ----------
if [ ! -f "$ASSETS/rootfs/rootfs-arm64.ubx" ]; then
  echo "📦 Downloading Ubuntu base arm64..."
  curl -fL "https://cdimage.ubuntu.com/ubuntu-base/releases/22.04/release/ubuntu-base-22.04.4-base-arm64.tar.gz" -o /tmp/ubuntu-base.tar.gz
    
  mkdir -p /tmp/ubuntu-rootfs
  tar -xzf /tmp/ubuntu-base.tar.gz -C /tmp/ubuntu-rootfs
  echo "nameserver 8.8.8.8" > /tmp/ubuntu-rootfs/etc/resolv.conf
  
  tar -czf "$ASSETS/rootfs/rootfs-arm64.ubx" -C /tmp/ubuntu-rootfs .
  rm -rf /tmp/ubuntu-rootfs /tmp/ubuntu-base.tar.gz
fi

if [ ! -s "$ASSETS/rootfs/rootfs-arm64.ubx" ]; then
  echo "❌ ERROR: File rootfs kosong!"
  exit 1
fi
echo "✅ Assets ready!"