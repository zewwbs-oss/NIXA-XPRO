# NIXA XPRO — Project Android gabungan

Brand: NIXA XPRO | Creator: By Nixalonely
Package: `com.nixalonely.nixaxpro` | Kotlin + Gradle + Android Gradle Plugin 8.7.3
Min Android: 8.0 (API 26), compile SDK 35.

## Fitur project
- Home hitam-putih NIXA XPRO, By Nixalonely.
- Daftar aplikasi/game terpasang dan launcher.
- Deteksi perangkat USB host/OTG.
- Menu keymap untuk menyimpan koordinat tombol; AccessibilityService masih kerangka.
- Profil keymap sederhana dan sensitivitas mouse.
- Game Graphics Control: preset Smooth/Balanced/HD/Ultra HD/Custom, target FPS, resolusi, tekstur, efek, simpan nama game.
- FPS Monitor overlay PC Gaming di kanan bawah, CPU/RAM sistem dan refresh rate layar.

## Batasan
- Graphics Control menyimpan preset/rekomendasi. Tanpa root, aplikasi tidak dapat memaksa semua game mengubah resolusi, tekstur, bayangan atau FPS internal. Terapkan setting melalui menu game.
- FPS game dan frame-time tetap N/A. Android tidak menyediakan API publik universal untuk membaca FPS internal game lain. Refresh rate layar bukan FPS game.
- Suhu N/A karena akses sensor termal tidak konsisten.
- Keymap saat ini hanya menyimpan koordinat. AccessibilityService belum melakukan injeksi sentuhan/keymapping penuh.
- USB OTG hanya mendeteksi perangkat USB; belum mengubah semua input mouse/keyboard menjadi sentuhan game.
- Bukan pengganti GG Mouse Pro yang sudah lengkap. Uji kompatibilitas di perangkat sendiri.

## Build melalui Termux (tanpa nano)
Build paling stabil melalui Ubuntu di Termux (proot-distro).

1. Unduh ZIP ke folder Download HP. Di Termux:
   ```sh
   termux-setup-storage
   pkg update -y
   pkg install proot-distro unzip -y
   proot-distro install ubuntu
   proot-distro login ubuntu
   ```
2. Di prompt Ubuntu:
   ```sh
   apt update
   apt install -y openjdk-17-jdk wget unzip
   mkdir -p ~/nixa
   cp /sdcard/Download/NIXA_XPRO_Combined_Termux.zip ~/nixa/
   cd ~/nixa
   unzip -o NIXA_XPRO_Combined_Termux.zip
   cd NIXA_XPRO
   ```
3. Jalankan script build (tidak perlu nano):
   ```sh
   chmod +x build_termux.sh
   ./build_termux.sh
   ```
4. APK akan disalin ke `/sdcard/Download/NIXA_XPRO.apk`.

Script mengunduh Android command-line tools, SDK API 35, build-tools 35.0.0 dan Gradle 8.9. Build pertama perlu internet, ruang penyimpanan dan RAM yang cukup. Jika perangkat kehabisan memori, build dapat gagal.

## Manual build
Lihat `build_termux.sh`; seluruh file sudah tersedia di ZIP. Tidak perlu editor nano.
