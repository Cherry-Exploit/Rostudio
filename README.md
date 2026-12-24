# Rostudio

Rostudio adalah plugin Roblox Studio untuk mempublikasikan dan menyimpan place
langsung dari toolbar, menggunakan akun Roblox yang sedang login di Roblox Studio.

![Rostudio release artwork](artwork/rostudio-release-cover.svg)

Unduh paket source dari [GitHub Releases](https://github.com/Cherry-Exploit/Rostudio/releases).

## Fitur MVP

- Membuka dialog publish bawaan Roblox Studio untuk place saat ini.
- Membuka dialog **Save as** untuk menyimpan place sebagai place baru.
- Menampilkan jumlah objek yang sedang dipilih di Explorer.
- Dock widget yang dapat dibuka dan ditutup dari toolbar.
- Generator script Luau melalui endpoint OpenAI-compatible.
- Masukkan script hasil AI ke `ServerScriptService`.
- Audit place untuk jumlah part, mesh, cahaya, particle, dan streaming.
- Penyimpanan API key lokal melalui Plugin Settings, bukan repository.

## Generator AI

Rostudio mendukung endpoint API OpenAI-compatible. Konfigurasikan:

- **Endpoint**: contoh `https://api.openai.com/v1/chat/completions`
- **API key**: disimpan lokal oleh plugin melalui `Plugin:GetSetting`
- **Model**: contoh `gpt-4o-mini`

API key tidak pernah ditulis ke repository atau source file. Namun, pengguna
tetap bertanggung jawab atas key, limit, biaya, dan kebijakan penyedia API.

## Batas platform dan performa

- Roblox Studio hanya berjalan di PC/Mac; plugin tidak dapat dipasang ke HP.
- Game hasil publish dapat dimainkan di HP, tetapi performa HP kentang tidak
  dapat dijamin oleh plugin.
- Gunakan audit Rostudio, StreamingEnabled, model sederhana, texture ringan,
  dan batasi cahaya/particle untuk perangkat rendah.
- Tidak ada layanan AI bawaan Roblox yang dapat dijamin tersedia; penyedia AI
  harus dikonfigurasi oleh pengguna.

## Pengembangan lokal

Rostudio menggunakan format project Rojo.

1. Instal [Rojo](https://rojo.space/docs/v7/getting-started/installation/) dan
   [Visual Studio Code](https://code.visualstudio.com/).
2. Pasang plugin Rojo dari GitHub atau Marketplace.
3. Jalankan server Rojo dari folder repository:

   ```bash
   rojo serve
   ```

4. Buka Roblox Studio, sambungkan plugin Rojo ke `localhost`, lalu sync project.

Untuk penggunaan tanpa Rojo, buat plugin baru di Roblox Studio, kemudian copy
isi `src/init.server.lua` ke script `Plugin` dan jalankan.

## Instalasi plugin

1. Buka **Plugins > Manage Plugins** di Roblox Studio.
2. Klik **Install** dan pilih package/plugin yang telah dipublish ke Marketplace.
3. Aktifkan toolbar **Rostudio**.

## Publikasi

1. Buka place yang ingin dipublikasikan.
2. Klik tombol **Rostudio** pada toolbar.
3. Pilih **Publikasikan place saat ini** atau **Simpan sebagai place baru**.
4. Selesaikan pilihan place dan izin akun pada dialog Roblox Studio bawaan.

Rostudio hanya membuka dialog publish/simpan milik Roblox Studio. Hak akun,
kepemilikan place, dan publish permissions tetap dikontrol oleh Roblox.

## Struktur

```text
Rostudio/
├── default.project.json
├── README.md
└── src/
    └── init.server.lua
```