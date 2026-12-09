# AllergyTrack Local Persistence — Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans for this bounded stage.

**Goal:** Catatan form disimpan ke Room dan dibaca kembali oleh beranda/jurnal, tanpa mengimplementasikan login atau sinkronisasi sekaligus.

**Architecture:** Room menjadi sumber catatan lokal. Host Compose mengamati Flow DAO. DiaryViewModel mempertahankan form serta proses simpan ketika Activity dibuat ulang, dan host menampilkan hasil operasi setelah transaksi berhasil. Pertahankan database `allergytrack.db`, tabel dan delapan kolom v1 dari draf sebelumnya, tanpa destructive migration.

**Tech Stack:** Kotlin, Compose, Room 2.8.5, KSP 2.3.14; built-in Kotlin AGP 9.3.3.

**Spec:** Panduan UAS halaman 3, 11, 13; keputusan pengguna 9 Desember 2026: login Google melalui Firebase dan sinkronisasi antar-HP dengan kemampuan mencatat offline.

## Rancangan akun dan sinkronisasi yang disepakati

- Firebase Authentication menangani login Google; Room tetap diperlukan untuk penyimpanan offline dan ketentuan UAS.
- Cloud Firestore dipilih sebagai layanan sinkronisasi pada tahap berikutnya. Firestore tidak otomatis menyinkronkan database Room; penghubung serta antrean perubahan harus diimplementasikan dan diuji tersendiri.
- Layar membaca Room. Penyimpanan offline tidak boleh menunggu respons cloud; perubahan dikirim ketika koneksi tersedia dan pemulihan di HP lain memerlukan login serta koneksi internet.
- Sebelum sinkronisasi diaktifkan, tambahkan kepemilikan berdasarkan Firebase UID, identitas cloud yang stabil, status perubahan dan penanganan penghapusan melalui migrasi v1 berikutnya. ID numerik lokal tidak boleh menjadi identitas lintas-HP.
- Data akun harus dipisahkan dan aturan Firestore harus membatasi akses ke UID pemilik. Kebijakan penggabungan catatan lokal sebelum login serta konflik edit harus dipastikan pada tahap sinkronisasi.
- Tahap ini belum menyediakan login, upload, antrean cloud atau pemulihan lintas-HP. Catatan saat ini hanya lokal.

## Task 1 — Room lokal dan integrasi penyimpanan

Files: `data/AllergyRecordEntity.kt`, `data/AllergyRecordDao.kt`, `data/AllergyDatabase.kt`, `ui/DiaryViewModel.kt`, `MainActivity.kt`, `FormButtons.kt`, `allergyRecordCard.kt`, `res/values/home_strings.xml`, tiga berkas Gradle, `app/schemas`, serta tes mapping, ViewModel dan instrumentasi database.

- [x] Tulis tes mapping kategori Lainnya dan tes database nyata untuk insert, observasi Flow, buka ulang file serta kompatibilitas tabel v1.
- [x] Jalankan tes mapping sebelum implementasi. Hasil: gagal karena API persistence belum tersedia.
- [x] Aktifkan Room runtime/compiler dan KSP dengan ekspor schema. Minimum SDK tetap 24, schema v1 tersedia tanpa fallback destruktif.
- [x] Implementasikan entity dan mapping yang mempertahankan field UTS; DAO hanya insert/observeAll pada tahap ini.
- [x] Ganti daftar memori host dengan Flow Room; validasi diikuti insert, status simpan mencegah duplikasi, form dipertahankan jika insert gagal, sukses kembali ke Home.
- [x] Unit test, assembleDebug, lintDebug, assembleDebugAndroidTest berhasil pada source final.
- [x] Review independen serta pemeriksaan schema dilakukan; temuan proses simpan saat rotasi diperbaiki melalui ViewModel dan tes regresi.
- Commit/push dilakukan setelah pemeriksaan isi index; hash remote diverifikasi sebelum penyerahan.

## Review focus

- Format database sama dengan draf v1: jangan membuat data lama terhapus atau memerlukan reinstall.
- Klik simpan berulang tidak membuat duplikat; tombol reset/back tidak mengganggu transaksi aktif.
- Kegagalan simpan mempertahankan form dan tidak menampilkan sukses; cancellation coroutine tidak ditelan.
- Beranda dan jurnal menerima daftar yang sama dari Room setelah perubahan.
- Pengujian JVM mapping bukan bukti persistensi file Android. Tes instrumentasi harus dilaporkan sebagai belum dijalankan apabila tidak ada perangkat/emulator.

## Ledger

- BASE: `f9bb6fd596b6d2563ea2de828bf756215b1ecf54`.
- Ruling: kerja di checkout Android Studio yang sama, sesuai instruksi pengguna untuk pengembangan bertahap dan push ke repo; README draf dan aset lain yang belum di-commit tidak dimasukkan.
- Ruling: schema v1 dipertahankan, field sinkronisasi ditambahkan melalui migrasi pada tahap tersendiri agar instalasi draf lama tetap terbaca.
- Review: simpan melalui rememberCoroutineScope berisiko batal saat rotasi. Pindahkan form/save ke DiaryViewModel dan tambahkan tes save tertunda, kegagalan, validasi, cancellation, serta draf tes recreation Activity.
- Hasil regresi: tes mapping gagal sebelum API data tersedia; tes ViewModel gagal sebelum implementasi tersedia. Suite final 14/14 lulus, termasuk simpan tertunda setelah ViewModel diambil ulang, penolakan klik ulang/edit/reset selama simpan, kegagalan database, validasi, dan cancellation.
- Schema v1 dan generated Room implementation diperiksa terpisah: delapan kolom sesuai draf lama, identity hash `a8262524fc3f243239c05645ef75c0ca`, tanpa destructive migration.
- `assembleDebug`, `testDebugUnitTest`, `lintDebug`, `assembleDebugAndroidTest` final berhasil. Lint 0 error dan 15 warning resource/dependensi base. Pembacaan locale kartu riwayat diperbarui agar teramati Compose.
- Pemeriksaan lint sempat macet; hanya daemon build sendiri dihentikan. Pemeriksaan ulang pada source final selesai dalam 1 menit 2 detik.
- Tes instrumentasi belum dijalankan: Gradle connected test offline membutuhkan artefak UTP yang belum di-cache, lalu pemasangan APK pengujian langsung ditolak perangkat. APK aplikasi sempat terpasang sebagai update yang mempertahankan data. Pengguna kemudian memutuskan HP dan meminta agar pengujian HP ditunda; tidak ada tes/instalasi HP berikutnya dilakukan.
- Batas: login Firebase, sinkronisasi, pemulihan lintas-HP, update/delete serta UI jurnal/detail baru belum masuk tahap ini. Draft form dan proses simpan bertahan perubahan konfigurasi melalui ViewModel, bukan penghentian paksa proses sebelum transaksi selesai. Persistensi file database dan rotasi di perangkat menunggu pengujian berikutnya.
