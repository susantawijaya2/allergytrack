# AllergyTrack — HT-08

AllergyTrack adalah aplikasi Android untuk mencatat makanan yang dikonsumsi, waktu paparan, keluhan yang muncul, dan tindakan yang dicatat. Catatan dapat dibuka kembali sebagai diary saat konsultasi. Aplikasi ini menggunakan data simulasi; isinya tidak digunakan untuk diagnosis atau penentuan terapi. Pada keadaan darurat, pengguna diarahkan mencari pertolongan medis.

Proyek mata kuliah Pemrograman Bergerak (SSI3140), Universitas Ma Chung, dikerjakan oleh Gede Susanta Wijaya (322410006) dan Timothy Nathaniel Christopher (322410016).

## Perkembangan UTS–UAS

Versi UTS merupakan prototipe satu layar dengan data sementara. Versi UAS melanjutkan source yang sama, ditandai tag `uts-v1.0`, lalu menambahkan Navigation Compose, penyimpanan Room, CRUD, pencarian dan filter, serta ringkasan berdasarkan catatan. Login Google dan sinkronisasi Firestore ditambahkan untuk pemulihan catatan antarperangkat.

## Layar dan fitur

| Layar | Fungsi |
|---|---|
| Beranda | Jumlah kejadian, kategori keluhan, makanan yang sering dicatat, dan kejadian terbaru. |
| Jurnal | Daftar, pencarian makanan, filter, urutan, kalender, dan keadaan kosong. Tanggal mendatang tidak dapat dipilih. |
| Catat/Ubah kejadian | Form dua langkah untuk makanan dan keluhan, validasi, simpan, serta ubah data lama. |
| Detail kejadian | Seluruh informasi catatan, urutan waktu, ubah, dan hapus dengan konfirmasi. |
| Wawasan | Ringkasan kejadian, kategori keluhan, dan pilihan ringkasan konsultasi dalam PDF. |
| Panduan | Artikel singkat tentang pencatatan diary dan label makanan. |
| Profil dan Pengaturan | Data akun, makanan tersimpan, makanan yang diperhatikan, pengingat, penyimpanan, dan privasi. |

## Data dan arsitektur

Aplikasi dibuat dengan Kotlin, Jetpack Compose, Material 3, Navigation Compose, dan Room. `AllergyRecordEntity` menyimpan ID, tanggal paparan, jam makan, nama makanan, kategori dan jam keluhan, tindakan, serta catatan tambahan. DAO menangani tambah, baca semua dan berdasarkan ID, ubah, hapus, dan antrean sinkronisasi. Data pada layar dibaca dari Room sehingga catatan tetap dapat dibuat dan dibuka saat offline.

Firebase Authentication digunakan untuk login Google. Database lokal dipisahkan menurut UID akun; WorkManager mengirim perubahan ke Cloud Firestore ketika koneksi tersedia. Login pertama dan pemulihan catatan di perangkat lain membutuhkan internet. Catatan yang belum tersinkron hanya tersedia pada perangkat asal.

## Menjalankan proyek

1. Buka folder ini di Android Studio; minimum Android API 24.
2. Lakukan Gradle Sync. Konfigurasi klien Firebase tersedia di `app/google-services.json` dan aturan database di `firestore.rules`.
3. Jika APK dibangun dengan kunci penandatanganan yang berbeda, SHA kunci tersebut harus terdaftar pada aplikasi Android di Firebase agar Google Sign-In bekerja.
4. Jalankan aplikasi melalui Android Studio, atau unduh [APK AllergyTrack](deliverables/UAS_PemrogramanBergerak_HT-08_AllergyTrack.apk).

Perintah pemeriksaan komputer:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline
```

## Pengujian dan dokumen

Pemeriksaan komputer pada 17 Desember 2026 menghasilkan APK debug, 73 tes JVM lulus, tes Android berhasil dikompilasi, dan lint 0 error/54 warning. Pengujian langsung di HP serta hasil minimal 15 skenario manual belum tercatat sebagai lulus. [Daftar skenario dan hasil](docs/uas-test-cases.md) memuat status masing-masing pengujian.

[Wireframe](docs/uas-wireframe.svg) dan [alur navigasi serta rancangan database](docs/uas-design.md) disimpan di `docs/`. [Kontribusi anggota](CONTRIBUTIONS.md), [penggunaan AI](AI_USAGE.md), dan [riwayat perubahan](CHANGELOG.md) ada di root repositori. File presentasi dan laporan praktikum disimpan terpisah dari repositori kode.

Lima screenshot aplikasi dari laporan praktikum:

| Beranda | Form | Jurnal | Kalender | Wawasan |
|---|---|---|---|---|
| ![Beranda](docs/screenshots/beranda.jpg) | ![Form](docs/screenshots/form-catatan.jpg) | ![Jurnal](docs/screenshots/jurnal.jpg) | ![Kalender](docs/screenshots/kalender.jpg) | ![Wawasan](docs/screenshots/wawasan.jpg) |

Pengaturan pengingat tersimpan di perangkat dan tidak ikut sinkronisasi Firestore. Backup sistem Android dinonaktifkan; pemulihan antarperangkat bergantung pada catatan yang sudah terkirim ke Firestore.
