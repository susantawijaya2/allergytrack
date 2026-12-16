# Changelog AllergyTrack

## UAS - pengembangan awal (3 Desember 2026)

- Memisahkan prototipe UTS satu layar menjadi dashboard, daftar kejadian, formulir tambah/ubah, dan detail.
- Menambahkan Navigation Compose untuk perpindahan antarlayar.
- Menambahkan Room Database dengan entity catatan alergi, DAO, dan penyimpanan lokal.
- Menambahkan operasi tambah, baca, ubah, dan hapus dengan konfirmasi.
- Menambahkan pencarian nama makanan di daftar kejadian.
- Menampilkan ringkasan dari catatan yang dibaca dari Room.
- Mempertahankan form, validasi dasar, dan pesan keselamatan dari UTS.

Pengujian build dan uji pada perangkat dicatat terpisah. Kode ini adalah draf implementasi berbantuan AI yang wajib dipahami dan ditinjau kedua anggota.

## UAS - pengembangan bertahap (9–13 Desember 2026)

- Menerapkan desain beranda, Room v2, jurnal, detail, CRUD, pencarian, filter, dan kalender.
- Menambahkan login Google Firebase dengan pemisahan database lokal per akun.
- Menambahkan antrean sinkronisasi offline Room–Firestore, pemulihan catatan, serta aturan akses per UID.
- Menolak tanggal paparan mendatang dan membuat tanggal mendatang pada kalender tidak dapat dipilih.
- Menambahkan Wawasan, Panduan, dan pengingat diary lokal pada hari/jam pilihan.
- Menjalankan build, 68 unit test JVM, kompilasi APK tes instrumentasi, lint, serta delapan tes aturan Firestore emulator. Pengujian pada HP tetap menunggu pelaksanaan.

## UAS - verifikasi dan berkas (13 Desember 2026)

- Memperbarui README, rancangan, skenario tes, catatan kontribusi, dan status verifikasi sesuai implementasi.
- Menyiapkan APK debug dengan nama pengumpulan yang diminta panduan.

## UAS - bahan presentasi (14 Desember 2026)

- Menyiapkan PowerPoint 10 slide yang dapat diedit dengan catatan pembicara, alur demo, arsitektur, dan batas hasil verifikasi.
- Memisahkan fakta hasil tes komputer dari skenario yang masih perlu diuji pada HP.

## UAS - perlindungan edit saat konflik hapus (14 Desember 2026)

- Menyimpan edit lokal yang belum tersinkron sebagai salinan konflik bila catatan asli sudah dihapus di cloud.
- Menjaga tombstone pada catatan asli agar penghapusan tidak dibatalkan, dan mencegah salinan ganda saat retry.
- Build APK dan 69 tes JVM lulus di komputer; alur dua HP tetap perlu diuji pada perangkat.

## UAS - aturan backup Android (14 Desember 2026)

- Menonaktifkan backup sistem dan mengecualikan data aplikasi dari cloud backup serta transfer perangkat Android.
- Mendokumentasikan bahwa pemulihan antar-HP bergantung pada sinkronisasi Firestore; catatan offline yang belum terkirim tetap hanya ada di perangkat asal.

## UAS - validasi jam catatan (14 Desember 2026)

- Menolak jam makan dan jam keluhan yang bukan format 24 jam `HH:mm` atau di luar rentang waktu.
- Menyamakan validasi langkah pertama form dengan validasi saat menyimpan catatan.

## UAS - penyelarasan kalender dengan Figma (14 Desember 2026)

- Memisahkan tab Daftar/Kalender dan memberi garis tepi pada setiap kotak tanggal seperti rancangan Figma.
- Merapatkan panel kalender; tanggal mendatang tetap abu-abu dan tidak dapat dipilih.
- Menampilkan nama hari pada judul tanggal terpilih, sambil mempertahankan navigasi bulan dan tanggal berdasarkan waktu perangkat.
- Menata teks kartu kejadian pada kalender agar waktu dan ringkasan keluhan mengikuti hierarki rancangan.

## UAS - Panduan sesuai Figma (14 Desember 2026)

- Menyusun ulang layar Panduan sebagai hero dan tiga kartu artikel sesuai rancangan 15.
- Menambahkan layar artikel membuat diary dan membaca label makanan sesuai rancangan 16 dan 30.
- Memakai empat ilustrasi yang sudah ada di file Figma; tidak membuat ilustrasi baru.

## UAS - Pengaturan dan privasi sesuai Figma (14 Desember 2026)

- Menambahkan layar Pengaturan dan Data & privasi dari rancangan 19 dan 28.
- Menghubungkan Profil ke Pengaturan, Pengaturan ke Pengingat/Data & privasi, dan tombol keluar ke alur akun yang sudah ada.
- Memakai dua ilustrasi yang sudah ada di Figma; alur pembuatan PDF masih tahap berikutnya.

## UAS - ringkasan konsultasi (14 Desember 2026)

- Menambahkan pemilihan rentang tanggal dan kategori, pratinjau berdasarkan catatan nyata, dan layar ringkasan siap sesuai rancangan 13, 14, dan 27.
- Menyimpan PDF melalui pemilih dokumen Android serta membagikan ringkasan teks lewat menu berbagi.
- Menghubungkan tombol ringkasan dari Wawasan dan Data & privasi. Dua tes seleksi catatan lulus.

## UAS - profil dan pilihan makanan (14 Desember 2026)

- Menambahkan profil awal setelah login pertama, nama panggilan, dan daftar makanan yang diperhatikan sesuai rancangan 03 dan 21.
- Menata ulang Profil sesuai rancangan 17 dan menghubungkan seluruh menu ke layar yang tersedia.
- Menambahkan daftar makanan tersimpan dan template lokal per akun sesuai rancangan 18. Penggunaan template saat ini mengisi nama makanan.

## UAS - keadaan jurnal (14 Desember 2026)

- Menyesuaikan layar jurnal kosong dan pencarian tanpa hasil dengan rancangan 22 dan 25 memakai ilustrasi yang sudah ada.
- Menambahkan layar setelah catatan tersimpan sesuai alur rancangan 26, dengan tautan ke detail catatan dan beranda.

## UAS - Pengaturan dan tes Android (15 Desember 2026)

- Menampilkan status dan jam pengingat sesuai setelan yang disimpan, serta meminta konfirmasi sebelum keluar akun.
- Menyesuaikan tes Android dengan layar Profil terbaru dan alur pengaturan profil awal.
- APK debug dan APK tes Android berhasil dibangun; 73 tes JVM lulus dan lint menghasilkan 0 error/59 warning. Tes di HP belum dilakukan.

## UAS - informasi Pengaturan dan migrasi repo (17 Desember 2026)

- Memisahkan halaman Penyimpanan data, Privasi & batas penggunaan, dan Tentang AllergyTrack dari menu Pengaturan.
- Build APK dan APK tes Android berhasil; 73 tes JVM lulus dan lint menghasilkan 0 error/54 warning. Pengujian HP pada tahap ini belum dijalankan.
- Menyiapkan perpindahan riwayat Git ke repository akun baru tanpa mengubah penulis commit lama.
