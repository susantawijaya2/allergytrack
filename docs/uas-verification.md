# Verifikasi komputer UAS AllergyTrack

Tanggal pemeriksaan: 13–17 Desember 2026 (WIB). Hasil build dan tes di bawah berasal dari komputer pengembangan. Pemeriksaan 17 Desember tidak menjalankan tes pada HP.

| Pemeriksaan | Hasil | Batas hasil |
| --- | --- | --- |
| `:app:assembleDebug` | Lulus, 17 Desember | APK debug terbangun; bukan bukti aplikasi berjalan di perangkat. |
| `:app:testDebugUnitTest` | 73 tes lulus, 17 Desember | Mencakup validasi tanggal/jam, kalender dan judul tanggal, pemilihan ringkasan konsultasi, Room/migrasi, sinkronisasi termasuk penghapusan cloud bersamaan dengan edit lokal, dan jadwal pengingat. |
| `:app:assembleDebugAndroidTest` | Lulus, 17 Desember | Kode tes berhasil dikompilasi; tes instrumentasi belum dijalankan pada pemeriksaan ini. |
| `:app:lintDebug` | 0 error, 54 warning, 17 Desember | Warning yang tersisa tidak memblokir build; perlu ditinjau sebelum rilis. |
| `npm test` di `tools/firestore-tests` | 8 tes aturan Firestore emulator lulus, 13 Desember | Emulator lokal; tidak memverifikasi aturan produksi atau sinkronisasi dua HP. |

APK debug terbaru tersedia di `deliverables/UAS_PemrogramanBergerak_HT-08_AllergyTrack.apk` dan ikut dalam repository pengumpulan. Konfigurasi klien Firebase `app/google-services.json` juga disertakan agar source dapat dibangun; pendaftaran SHA untuk kunci penandatanganan lain tetap harus dilakukan di Firebase.

Tahap aturan backup 14 Desember: build dan lint lulus; manifest gabungan berisi `allowBackup=false` dan kedua referensi aturan backup. Kedua XML aturan berhasil dibaca. Perilaku backup/transfer pada perangkat belum diuji.

## Kecocokan fitur minimum HT-08

- Source UTS dilanjutkan; tag `uts-v1.0` tersedia.
- Dashboard, daftar, form, dan detail terhubung dengan Navigation Compose.
- Room v2 dan DAO mendukung tambah, baca, ubah, hapus, serta penyimpanan lokal.
- Daftar memiliki pencarian/filter; dashboard dan Wawasan menampilkan ringkasan catatan.
- Validasi input, empty state, konfirmasi hapus, dan pesan umum keadaan darurat tersedia.
- Aplikasi memakai data simulasi dan tidak menyatakan diagnosis atau terapi.

## Yang masih perlu dibuktikan sebelum pengumpulan

1. Jalankan minimal 15 skenario di [test case UAS](uas-test-cases.md) pada perangkat dan isi hasil aktual dengan tanggal serta bukti.
2. Uji login Google, pemulihan sesi saat offline, CRUD setelah aplikasi dibuka ulang, sinkronisasi dua HP, dan pengingat/notifikasi nyata.
3. Ambil minimal lima screenshot **aplikasi yang berjalan**, bukan gambar Figma.
4. [Berkas presentasi 10 slide](presentation/AllergyTrack_UAS_HT-08.pptx) telah disiapkan pada 14 Desember 2026. Kedua anggota masih perlu meninjau isi, berlatih demo dan defense, lalu memperbarui slide bila hasil uji perangkat berubah.
5. Lengkapi kontribusi Git asli masing-masing anggota. Audit sampai `1a69ac2` menunjukkan 31 commit UAS, seluruhnya memakai konfigurasi penulis `susantawijaya`; syarat delapan commit UAS per anggota belum terpenuhi untuk Timothy.
6. Periksa aturan Firestore yang benar-benar terpasang di produksi. Tes emulator tidak membuktikannya.

Login Google pertama kali memerlukan internet. Sesudah login, operasi catatan memakai Room dan dapat berjalan offline; sinkronisasi tertunda sampai jaringan tersedia. Karena login dan alur offline belum diuji di perangkat, ini masih merupakan batas verifikasi, bukan klaim hasil uji lapangan.
