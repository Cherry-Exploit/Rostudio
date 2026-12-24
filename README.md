# Rostudio

Rostudio adalah aplikasi **Android** ringan untuk menulis script Luau di HP dan
mempublikasikan draft place ke Roblox Open Cloud. Aplikasi memakai komponen UI
Android bawaan tanpa framework editor berat agar tetap sederhana di perangkat
berspesifikasi rendah.

![Rostudio mobile app artwork](artwork/rostudio-release-cover.svg)

## Fitur Android MVP

- Editor Luau layar sentuh dengan draft tersimpan otomatis di perangkat.
- Template awal untuk obby checkpoint, coin pickup, dan speed pad.
- Buka dan ekspor file `.lua`.
- Buat file place XML minimal dengan baseplate dan satu server Script, lalu kirim ke place Roblox
  yang sudah ada melalui Open Cloud.
- API key dienkripsi dengan Android Keystore dan dikirim langsung ke Roblox;
  Rostudio tidak menggunakan server proxy.
- Mendukung Android 6.0 (API 23) ke atas.

## Batasan MVP

Rostudio **bukan salinan penuh Roblox Studio**: belum ada editor 3D drag-and-drop,
simulator game, LocalScript/ModuleScript editor, kolaborasi, atau dukungan iOS.
Place yang dibuat MVP ini berisi baseplate sederhana dan satu server Script;
fitur game tambahan perlu dibuat dengan script Luau. Hasil dan script harus diuji
serta ditinjau sebelum digunakan.

Studio resmi Roblox tidak tersedia untuk Android. Rostudio adalah editor mobile
terpisah dan tidak menjamin semua game bisa dibuat, dipublikasikan, atau berjalan
di setiap HP.

## Build APK

Build membutuhkan JDK 17, Android SDK Platform 35, dan Gradle 8.9.

```bash
gradle assembleDebug
```

APK debug dibuat di `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions
membangun APK pada push ke branch `main` dan menyimpannya sebagai artifact.

## Publish ke Roblox

1. Buat Open Cloud API key di Creator Hub dengan izin publish untuk experience
   yang dituju.
2. Buka Rostudio, tekan **Publish**, lalu isi Universe ID, Place ID, dan API key.
3. Tinjau script Luau sebelum mengirim; publish akan membuat versi baru pada place
   yang dipilih.

API key tetap merupakan rahasia akunmu. Jangan bagikan key; gunakan izin minimum
yang diperlukan dan cabut key dari Creator Hub bila bocor. Rostudio menyimpannya
terenkripsi di perangkat, tetapi tidak dapat melindungi perangkat yang sudah
di-root atau dikompromikan.

## Riwayat repository

Rilis `v0.1.0` berisi prototipe plugin desktop awal, bukan aplikasi Android.
Kode prototipe tersebut masih ada di folder `src/`; aplikasi Android sekarang
berada di folder `app/`.
