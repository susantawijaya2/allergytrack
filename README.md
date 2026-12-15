# AllergyTrack (HT-08) - Proyek UAS Pemrograman Bergerak

AllergyTrack adalah diary paparan makanan dan keluhan yang dapat dibawa saat berbicara dengan tenaga kesehatan. Aplikasi memakai data simulasi untuk proyek kuliah. Aplikasi tidak mendiagnosis alergi, menentukan terapi, atau menggantikan pertolongan medis darurat.

## Identitas

- Mata kuliah: Pemrograman Bergerak (SSI3140), Universitas Ma Chung.
- Anggota: Gede Susanta Wijaya (322410006) dan Timothy Nathaniel Christopher (322410016).
- Platform: Android, Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room.
- Pengembangan berlanjut dari source UTS pada tag `uts-v1.0` di repository yang sama.

## Fitur UAS

| Bagian | Fungsi |
| --- | --- |
| Beranda | Jumlah kejadian, jumlah kategori, makanan sering dicatat, kejadian terbaru, dan akses ke form/jurnal. |
| Jurnal | Daftar dari Room, pencarian makanan, filter/urutan, kalender, dan detail kejadian. Tanggal mendatang tidak dapat dipilih. |
| Form dan detail | Tambah, ubah, validasi input, dan hapus setelah konfirmasi. |
| Wawasan | Ringkasan deskriptif dari catatan lokal; bukan diagnosis. |
| Panduan | Cara menggunakan diary, membaca label, dan mengenali keadaan darurat, dengan tautan sumber. |
| Pengingat | Pilihan jam dan hari untuk notifikasi diary di perangkat ini. |
| Akun dan sinkronisasi | Login Google melalui Firebase; catatan Room dipisahkan per akun dan disinkronkan ke Firestore saat ada internet. |

Prototipe UTS memakai satu layar dan data sementara. UAS menambahkan navigasi beberapa layar, Room v2, operasi CRUD, pencarian, ringkasan, dan antrean sinkronisasi. Room menjadi sumber data layar. Setelah akun berhasil masuk, catatan dapat dibaca dan diubah tanpa internet; perubahan menunggu koneksi untuk dikirim. **Login Google pertama kali dan pemulihan catatan di HP lain memerlukan internet.**

Backup data aplikasi oleh Android dinonaktifkan. Pemulihan catatan di HP lain bergantung pada catatan yang sudah berhasil tersinkron ke Firestore. Catatan offline yang belum terkirim tidak dapat dipulihkan jika perangkat asal hilang atau datanya terhapus.

## Model data

`AllergyRecordEntity` menyimpan ID, tanggal paparan, jam makan, nama makanan, kategori dan jam keluhan, tindakan, serta catatan tambahan. Kolom `cloudId`, `mutationId`, `remoteRevision`, `dirty`, dan `deleted` mendukung sinkronisasi dan penghapusan aman. DAO menyediakan pembacaan daftar/ID, tambah, ubah, hapus, serta query antrean sinkronisasi. Database lokal dipisahkan berdasarkan UID Firebase; migrasi Room v1 ke v2 mempertahankan catatan lama.

## Menjalankan

1. Buka folder proyek ini di Android Studio dan tunggu Gradle Sync.
2. Konfigurasikan Firebase Android, Google Sign-In, dan Firestore mengikuti [panduan Firebase](docs/firebase-setup.md) serta [sinkronisasi](docs/firestore-sync.md). File `app/google-services.json` disimpan lokal dan diabaikan Git.
3. Jalankan aplikasi pada Android API 24 atau lebih baru. Masuk melalui Google, lalu gunakan data simulasi.
4. Untuk membangun dan memeriksa di komputer:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline
```

Pengingat memerlukan izin notifikasi pada Android 13 ke atas. Waktu pengiriman dapat bergeser karena kebijakan baterai. Pengaturan pengingat tersimpan di perangkat dan tidak ikut sinkronisasi Firestore.

## Bukti dan dokumen

- [Rancangan layar, alur, dan database](docs/uas-design.md) serta [wireframe awal](docs/uas-wireframe.svg).
- [Skenario pengujian](docs/uas-test-cases.md) dan [verifikasi komputer](docs/uas-verification.md).
- [Presentasi UAS yang bisa diedit](docs/presentation/AllergyTrack_UAS_HT-08.pptx) (10 slide, dengan catatan pembicara).
- [Kontribusi](CONTRIBUTIONS.md), [riwayat perubahan](CHANGELOG.md), dan [penggunaan AI](AI_USAGE.md).

Verifikasi komputer terakhir: 73 unit test JVM lulus, APK debug dan APK tes instrumentasi berhasil dibangun, serta lint 0 error/59 warning pada 15 Desember 2026. Delapan tes aturan Firestore emulator merupakan hasil pemeriksaan 13 Desember 2026. **Tes instrumentasi, login Google, sinkronisasi antar-HP, pengingat nyata, dan minimal 15 skenario pada perangkat belum dijalankan.** Lima screenshot aplikasi dari perangkat masih harus diambil. Presentasi sudah tersedia sebagai bahan latihan, tetapi demo dan defense kedua anggota belum dilakukan. APK debug bernama sesuai ketentuan tersedia secara lokal di `deliverables/UAS_PemrogramanBergerak_HT-08_AllergyTrack.apk`; folder `deliverables` diabaikan Git, sehingga APK harus diunggah terpisah saat pengumpulan.

Gunakan hanya data simulasi. Kedua anggota perlu meninjau kode dan hasil AI serta mampu menjelaskan dan memodifikasinya saat defense.
