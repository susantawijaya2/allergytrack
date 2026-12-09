# AllergyTrack Welcome Screen — Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans to implement this stage only.

**Goal:** Menampilkan layar selamat datang Figma dan menghubungkan tombol utama ke aplikasi yang sudah ada dalam satu commit tersendiri.

**Architecture:** `WelcomeActivity` menjadi launcher dan menampilkan `WelcomeScreen`. Tombol membuka `MainActivity` melalui explicit intent `CLEAR_TOP | SINGLE_TOP`, lalu menutup welcome. `MainActivity.kt` tidak diubah karena berisi draf Room/navigasi yang belum di-commit. Layar menggunakan fondasi UI tahap 1 dan resource ilustrasi lokal.

**Tech Stack:** Kotlin, Compose, Activity Compose, Material3; tidak menambah dependensi.

**Spec:** Figma `5:2`, file `4SL0Hfvf87KChBFzvOMK10`; `docs/design-assets/reference-modern/README.md`.

## Batas tahap

- Implementasikan satu layar awal dan satu perpindahan menuju aplikasi saat ini.
- Figma menautkan welcome ke login; pada tahap ini tombol langsung membuka aplikasi. Login Google dikerjakan pada tahap akun, tanpa login palsu atau data pengguna buatan.
- Ilustrasi diambil persis dari aset Figma, proporsi 1:1, fit, sudut 28dp, maksimum lebar 342dp.
- Gunakan system status/navigation bar asli, safe area, tata letak yang dapat di-scroll, dan teks yang bisa membesar.
- Hindari memasukkan draf MainActivity/Room/Navigation/Gradle/model yang telah ada.

## Implementasi

- [x] Tambahkan `WelcomeScreen.kt`, strings resource, dan ilustrasi PNG lokal.
- [x] Tambahkan `WelcomeActivity.kt` serta ubah launcher pada manifest. MainActivity menjadi activity internal.
- [x] Tambahkan uji alur tombol menggunakan dependensi Compose test yang sudah tersedia.
- [x] Bangun snapshot isi commit; jalankan unit test/lint dan compile instrumentation test.
- [x] Periksa perubahan; commit/push tahap ini dicatat pada riwayat Git dan diverifikasi terhadap remote.

## Pemeriksaan interaksi

- Cold start membuka welcome; Back di welcome keluar.
- Tombol lanjut membuka satu MainActivity dan menutup welcome.
- Warm reentry menggunakan MainActivity yang sudah hidup melalui flags intent.
- Layar sempit, orientasi landscape, dan font besar tetap dapat mencapai tombol melalui scroll.
- Ilustrasi lokal harus tidak kosong dan sesuai slot Figma; APK tidak menggunakan URL aset sementara.

Pengujian perangkat dan kecocokan visual dicatat setelah verifikasi; jangan mengklaim UI test dijalankan jika tidak ada perangkat/emulator.

## Hasil verifikasi

- Snapshot hanya memuat perubahan tahap 2 di atas commit fondasi UI. Draf MainActivity/Room/Gradle yang sudah ada tidak ikut snapshot atau commit.
- `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` berhasil pada versi final. Lint mencatat 0 error dan 14 warning; tidak ada warning pada berkas Welcome.
- APK aplikasi dan APK instrumented test berhasil dibuat. Tes navigasi baru berhasil dikompilasi, belum dijalankan karena tidak ada perangkat ADB/emulator terhubung.
- Resource ilustrasi asli diunduh dari keluaran Figma `5:2`; berkas PNG 1024×1024, 998239 byte. Tampilan memakai Fit, rasio 1:1, radius 28dp, dan batas lebar 342dp. Tidak memakai screenshot seluruh UI sebagai aset.
- Gradasi mengikuti konten scroll sehingga header putih dan teks isi tidak berpindah ke bidang warna yang salah pada layar pendek. Preview tersedia untuk 412dp dan 320dp/font 1,5; hasil render/perilaku di HP belum diverifikasi.
- Pemeriksaan akhir menemukan dan memperbaiki dua lock cache transform Gradle yang berisi 17 byte nol. File rusak dicadangkan pada folder tmp workspace, lalu hanya kedua lock itu direset. Build sempat menggunakan cache terisolasi; kompilasi dengan cache global sesudah reset juga berhasil. Cache artefak tidak dihapus.
