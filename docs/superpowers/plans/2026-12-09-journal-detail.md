# AllergyTrack Journal and Detail — Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans for this bounded stage.

**Goal:** Mengganti jurnal UTS dengan daftar catatan Room yang dapat dicari dan difilter, menampilkan detail baca saja, dan memakai Navigation Compose untuk alur beranda–form–jurnal–detail.

**Architecture:** Room v1 tetap menjadi satu-satunya sumber data. Host mengamati Flow yang sudah ada, meneruskan daftar ke layar stateless, dan membawa ID numerik lokal pada rute detail. Operasi ubah/hapus dan sinkronisasi tidak dimasukkan pada tahap ini.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Navigation Compose 2.10.2, Room 2.8.5, JUnit.

**Spec:** Panduan UAS halaman 3 dan 11; desain Figma file `4SL0Hfvf87KChBFzvOMK10`, jurnal `6:255`, detail `7:535`, jurnal kosong `10:905`, filter `6:505`; keputusan pengguna: kerja bertahap, commit dan push tiap tahap, tanpa pengujian HP sekarang.

## Batas tahap

- Jurnal: daftar `LazyColumn` dari Room, pencarian nama makanan, filter kategori dan periode (semua, 7 hari, bulan ini), urutan terbaru/terlama, keadaan kosong dan hasil pencarian kosong.
- Detail: menampilkan makanan, kategori, urutan waktu, tindakan, dan catatan berdasarkan ID; tampilan aman saat catatan tidak ditemukan.
- Navigasi: Home → Journal → Detail → Journal, Home/Journal → Form, kembali dari Form ke layar asal, dan setelah simpan sukses ke Home seperti perilaku tahap 4. Tautan catatan terbaru di Home membuka Detail.
- Visual: Nunito Sans, gradasi ungu–putih, kartu putih, tombol dan radius mengikuti komponen/foto Figma yang sudah ada. Tidak membuat ilustrasi baru; aset yang sudah disetujui boleh dipakai ulang.
- Kalender, ubah, hapus, template, login, dan cloud tetap tahap berikutnya. Kontrol yang belum bekerja tidak ditampilkan sebagai tombol aktif.
- Schema database v1 dan data pengguna tidak diubah atau dihapus.

## Task 1 — Penyaringan jurnal

Files: `util/JournalQuery.kt`, `app/src/test/.../JournalQueryTest.kt`.

1. Tulis tes pencarian case-insensitive, kategori `Lainnya (...)`, periode lintas bulan/tahun dan urutan berdasarkan tanggal/jam paparan, termasuk tanggal lama tidak valid.
2. Jalankan tes untuk membuktikan kegagalan sebelum implementasi.
3. Implementasikan fungsi Kotlin murni dengan parsing tanggal Indonesia yang ketat dan waktu lokal.
4. Jalankan tes yang sama sampai lulus.

## Task 2 — Layar dan navigasi

Files: `ui/screens/JournalScreen.kt`, `ui/screens/RecordDetailScreen.kt`, `MainActivity.kt`, `HomeScreen.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, string resources, tes navigasi instrumentasi yang hanya **dikompilasi**.

1. Tambahkan tes navigasi untuk daftar → detail → kembali ke daftar, dan pencarian/filter yang menampilkan data Room.
2. Tambahkan Navigation Compose dari cache, rute ID bertipe Long, serta state simpan form yang tetap activity-scoped.
3. Bangun jurnal dan detail menggunakan komponen desain yang sudah ada; filter yang terlihat harus bekerja.
4. Periksa pratinjau Compose dan output build pada komputer; jangan jalankan ADB, install APK, atau tes di HP.

## Task 3 — Pemeriksaan dan pengiriman

1. Jalankan `assembleDebug`, unit test, `lintDebug`, dan `assembleDebugAndroidTest` secara offline.
2. Review perubahan untuk navigasi kembali, state filter, nilai ID, inset layar, aksesibilitas, dan tidak berubahnya schema Room.
3. Catat hasil dan batas verifikasi di plan dan `AI_USAGE.md` secara jujur.
4. Stage hanya berkas tahap 5; pertahankan perubahan `README.md` dan aset lain yang sudah ada di working tree. Commit, push ke `main` repo `susantawijya`, lalu verifikasi hash remote.

## Ledger

- BASE: `4e01dd7e5b27f4f48dcf6a736ac8aa34ef38e627`.
- Ruling: gunakan checkout yang sama dengan Android Studio sesuai alur bertahap pengguna; jangan masukkan perubahan README yang telah ada.
- Ruling: filter periode menggunakan 7 hari terakhir dan bulan berjalan agar filter tanggal berfungsi tanpa menambah layar kalender dalam tahap ini.
- Ruling: layar detail tetap baca saja. Tombol ubah/hapus/template dan kalender tidak ditampilkan karena operasi tersebut belum ada pada tahap ini.
- Tes penyaringan RED: `JournalQueryTest` gagal kompilasi karena API belum ada. Setelah implementasi, 4/4 tesnya lulus: pencarian dan kategori, 7 hari lintas tahun, bulan ini, urutan berdasar tanggal/jam dan data lama tidak valid.
- Tes UI ditulis sebelum layar dibuat dan sempat gagal kompilasi karena layar belum ada. Tes instrumentasi hanya dikompilasi; tidak dijalankan sesuai permintaan pengguna untuk menunda tes HP.
- Review independen menemukan efek status bar tiap layar dapat bertabrakan saat animasi navigasi, label kembali detail tidak cocok jika asalnya dari beranda, dan keadaan kosong jurnal dapat muncul selama Room masih memuat. Ketiganya diperbaiki; mode status bar sekarang di host, label kembali netral, dan keadaan memuat berbeda dari data kosong. Indikator jumlah filter aktif serta tag tes juga ditambahkan.
- Spot check sesudah perbaikan menemukan angka `0 catatan` masih tampil saat memuat; angka tersebut diganti dengan status memuat dan build akhir dijalankan lagi.
- Pemeriksaan akhir pada kode final: `assembleDebug`, `testDebugUnitTest`, `lintDebug`, dan `assembleDebugAndroidTest` lulus secara offline. Unit test 18/18 lulus, lint 0 error dengan 15 warning baseline yang tidak berasal dari berkas tahap ini. Schema Room v1 tidak berubah. Tidak ada ADB, instalasi APK atau tes HP pada tahap ini.
- Batas: tampilan Compose dan tes navigasi instrumentasi belum dilihat pada perangkat; operasi ubah/hapus, login Firebase, dan sinkronisasi antar-HP masih belum diimplementasikan.
