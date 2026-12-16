# Riwayat Perubahan AllergyTrack

## UTS — prototipe awal

- Membuat model catatan makanan dan keluhan, form dengan validasi, ringkasan, serta riwayat sementara pada satu layar.
- Menandai versi ini dengan tag `uts-v1.0` sebelum pengembangan UAS.

## UAS — 9 Desember 2026

- Menambahkan beranda, navigasi antarlayar, Room, serta form tambah dan ubah.
- Menambahkan jurnal dengan pencarian, filter, detail kejadian, dan konfirmasi hapus.
- Menata ulang antarmuka berdasarkan rancangan Figma.

## UAS — 13 Desember 2026

- Menambahkan login Google melalui Firebase Authentication dan database lokal terpisah per akun.
- Menambahkan antrean sinkronisasi Room–Firestore, pemulihan catatan, serta aturan akses berdasarkan UID.
- Menambahkan kalender jurnal, pembatasan tanggal mendatang, Wawasan, Panduan, dan pengingat lokal.

## UAS — 14–15 Desember 2026

- Menyelaraskan kalender, Panduan, profil, pengaturan, dan keadaan jurnal dengan rancangan layar.
- Menambahkan makanan tersimpan, makanan yang diperhatikan, serta ringkasan konsultasi dan ekspor PDF.
- Memperbaiki perlindungan edit lokal saat konflik penghapusan, validasi jam, tampilan pengingat, dan konfirmasi keluar akun.
- Menonaktifkan backup sistem Android untuk data akun yang disinkronkan.

## UAS — 17 Desember 2026

- Memisahkan informasi penyimpanan, privasi, dan tentang aplikasi pada menu Pengaturan.
- Menyiapkan source Android Studio dan APK pengumpulan pada repositori `susantawijaya2/allergytrack`.
- Merapikan dokumen repositori sesuai berkas pengumpulan UAS; file presentasi disimpan terpisah.
