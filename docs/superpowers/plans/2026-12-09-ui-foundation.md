# AllergyTrack UI Foundation — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Menyelesaikan satu tahap fondasi UI Compose yang dapat dibangun dan di-commit tanpa membawa draf fitur Room/navigasi yang sudah ada di working tree.

**Architecture:** Pertahankan `AllergyTrackTheme` dan Material3 yang sudah digunakan aplikasi. Tambahkan font lokal, warna, bentuk, serta komponen gradasi/kartu/tombol untuk dipakai pada layar berikutnya. Tidak mengubah alur atau penyimpanan data pada tahap ini.

**Tech Stack:** Kotlin, Jetpack Compose, Material3, font Nunito Sans lokal.

**Spec:** `docs/design-assets/reference-modern/README.md`; Figma button `31:1423`, file `4SL0Hfvf87KChBFzvOMK10`.

## Global Constraints

- Satu tahap per commit, kemudian push ke `susantawijya/uts-mobile-ht-08-allergytrack`.
- Minimum SDK tetap 24; font harus berupa instance TTF statis agar kompatibel.
- Warna tombol `#4B43B9`, teks `#252331`, font Nunito Sans; tombol minimum tinggi 54dp dan radius 20dp.
- Gradasi: `#6152B8` → `#7562BE` → `#DED8F1` → putih, berhenti pada 0%,14%,30%,48%,100% tinggi.
- Jangan memasukkan draf MainActivity/Room/Navigation/Gradle yang telah ada ke commit ini.

## Tahap 1: Fondasi tampilan

Files: `ui/theme/Color.kt`, `Type.kt`, `Theme.kt`, `Shape.kt`; `ui/components/AllergyUiFoundation.kt`; `res/font/nunito_sans_*.ttf`; lisensi font di `res/raw/nunito_sans_ofl.txt` untuk APK dan `docs/licenses/NunitoSans-OFL.txt` untuk repositori.

Sumber font: [Google Fonts — Nunito Sans](https://github.com/google/fonts/tree/main/ofl/nunitosans). Instance statis 400/600/700 memakai `YTLC=500`, `opsz=14`, `wdth=100`; masing-masing diverifikasi tanpa tabel `fvar` dan dengan bobot OS/2 sesuai resource. fontTools hanya dipakai pada folder sementara, bukan dependensi aplikasi.

- [x] Turunkan instance statis 400/600/700 dari font resmi Google Fonts dan sertakan OFL.
- [x] Peta warna, tipografi dan shape ke Material3; default dynamicColor nonaktif.
- [x] Sediakan `AllergyScreenBackground`, `AllergyCard`, `AllergyPrimaryButton` dan Compose Preview untuk meninjau fondasi.
- [x] Build/debug dan lint dari snapshot isi commit, terpisah dari draf fitur yang belum di-commit.
- [x] Periksa daftar file commit; tahap ini disimpan dan di-push terpisah (lihat riwayat Git untuk hash commit dan hasil push).

## Batas pemeriksaan

- API24: font statis, tidak memerlukan provider font/internet saat aplikasi berjalan.
- Ukuran teks besar: tombol memakai minimum tinggi, tidak mengunci tinggi sehingga label dapat membesar/wrap.
- Tema rancangan: light theme dan palet tetap menjadi default; dynamic color hanya jika diminta eksplisit.
- Background gradasi merupakan komponen eksplisit. Scaffold lama menutup background-nya sendiri; pemasangan gradasi ke layar termasuk tahap layar, bukan klaim hasil tahap fondasi.
- Uji pada HP serta kecocokan visual layar lengkap dilakukan saat layar pertama diintegrasikan.

## Urutan setelah tahap ini (belum dikerjakan)

2. Layar awal dan kerangka navigasi sesuai Figma.
3. Beranda yang terhubung dengan catatan lokal.
4. Penyimpanan lokal Room dari form UTS ke beranda/jurnal.
5. Jurnal dan detail.
6. Form tambah/ubah serta validasi.
7. Login Google melalui Firebase Authentication, dengan konfigurasi akun pengguna.
8. Sinkronisasi Cloud Firestore dan pemulihan catatan antar-HP, tetap mendukung pencatatan offline melalui Room.
9. Wawasan, panduan, pengingat, dan pengujian akhir.

Setiap tahap dibatasi ulang sesuai kondisi kode saat mulai, diverifikasi, di-commit, dan di-push secara terpisah.

## Hasil verifikasi tahap 1

- `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` berhasil pada snapshot index yang hanya berisi tahap 1 di atas HEAD. Lint tidak melaporkan error; 12 warning berada di luar berkas fondasi yang diubah.
- Setelah lisensi raw dimasukkan, `:app:assembleDebug` diulang dan berhasil. Ketiga TTF dan lisensi diverifikasi hadir serta tidak kosong di APK.
- Font reguler/semibold/bold diverifikasi statis dan berbobot 400/600/700.
- Kode snapshot dibandingkan byte per byte dengan lima berkas Kotlin fondasi di working tree.
- Tidak ada perangkat ADB terhubung. Preview Compose tersedia pada 390dp dan 320dp dengan skala font 1,5; belum dirender/diperiksa pada perangkat fisik.
