# AllergyTrack Home — Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans to implement only this home stage.

**Goal:** Menampilkan beranda Figma dengan ringkasan dari catatan yang tersedia serta akses ke formulir/jurnal lama.

**Architecture:** `HomeScreen(records, onAdd, onOpenJournal)` menerima daftar catatan yang sama dengan form dan jurnal UTS. Ringkasan dan kalender dihitung oleh helper Kotlin murni. Host memakai catatan sesi UTS; persistensi Room masuk pada tahap data/jurnal. Source aktif Android Studio disamakan dengan commit tahap ini.

**Spec:** Figma home `5:168`, file `4SL0Hfvf87KChBFzvOMK10`; fondasi tahap 1.

## Batas perubahan

- Warna, tipografi, bentuk, ilustrasi dan ikon mengikuti konteks Figma; tidak membuat ilustrasi baru.
- Jumlah kejadian/kategori/makanan teratas dan catatan terbaru memakai input records, tanpa data contoh pada aplikasi.
- Sapaan generik sampai akun/profil tersedia; menu Profil/Wawasan/Panduan memberi pesan belum tersedia, bukan halaman atau autentikasi palsu.
- Baris minggu menampilkan minggu berjalan dan penanda hari yang memiliki catatan; kalender interaktif merupakan tahap jurnal.
- Form dan riwayat menggunakan komponen UTS yang sudah ada, dengan Back kembali ke beranda.
- Draf MainActivity Room/Nav/CRUD, source data, konfigurasi dependensi dan tes lanjutan diarsipkan di `../tmp/stage3-future-drafts-20261209` (11 file dengan manifest SHA256). Draf tetap tersedia untuk tahap berikutnya dan tidak aktif pada build tahap ini.
- Penyimpanan catatan masih di memori Activity, mengikuti base UTS; catatan belum bertahan setelah Activity dibuat ulang. Pemulihan dan sinkronisasi belum diimplementasikan.

## Langkah

- [x] Uji gagal untuk helper ringkasan, pengelompokan nama, tanggal invalid, dan batas minggu/tahun.
- [x] Implementasikan helper agar uji lulus.
- [x] Impor aset Figma lokal dan implementasikan beranda, keadaan kosong, kalender minggu, serta navigasi yang tersedia.
- [x] Integrasikan host UTS dan pisahkan draf CRUD untuk tahap berikutnya.
- [x] Build, unit test, lint, compile UI test pada snapshot index; periksa resource ilustrasi dan ikon di APK.
- Commit/push dilakukan setelah pemeriksaan source aktif, lalu hash remote diverifikasi sebelum penyerahan.

## Hasil verifikasi

- Snapshot index dan source aktif Android Studio: `assembleDebug`, `testDebugUnitTest`, `lintDebug`, dan `assembleDebugAndroidTest` berhasil. Seluruh 73 file app/konfigurasi yang terlacak identik dengan index setelah normalisasi akhir baris.
- Delapan unit test lulus (tujuh tes beranda dan satu tes base); lint nol error, 14 warning dari resource/dependensi/label base. Tidak ada warning pada source beranda/host baru.
- Tujuh ikon beranda masuk APK; piksel PNG ilustrasi yang dikemas identik dengan sumber Figma 1024 × 1024.
- Review source memperbaiki status-bar scrim ketika scroll, resource Compose, dan inset IME form.
- Tidak ada perangkat/emulator tersambung. UI test dikompilasi, belum dijalankan; tampilan dan interaksi di HP masih perlu diperiksa.

## Pemeriksaan

- Ringkasan kosong menampilkan nol dan pesan memulai catatan.
- Nama makanan dibersihkan, perbedaan kapital/spasi tidak memecah penghitungan.
- Tanggal terbaru berdasarkan waktu paparan yang valid; tanggal lama/invalid tidak menyebabkan crash.
- Minggu dimulai Senin, tetap benar saat berganti bulan/tahun dan zona waktu.
- Font besar dan layar sempit dapat di-scroll; navigasi bawah tidak menutup isi.
- Asset PNG persis sumber Figma, rasio Fit dan ikon vector dikonversi otomatis dengan geometri sumber.
- Uji perilaku di perangkat hanya diklaim jika perangkat/emulator tersedia.
