# AllergyTrack Soft Glow

Catatan versi sebelumnya. Arah visual terbaru berada di [Warm Soft](../warm-soft/README.md), berdasarkan koreksi pengguna tentang gradasi dan pemisahan kartu dari background.

Revisi visual 7 Desember 2026 berdasarkan referensi pengguna: warna bercampur lembut, glow, dan permukaan berlapis.

- [Desain dan preview Figma](https://www.figma.com/design/4SL0Hfvf87KChBFzvOMK10?node-id=48-1009)
- [Prototype](https://www.figma.com/proto/4SL0Hfvf87KChBFzvOMK10?node-id=5-2&starting-point-node-id=5%3A2)
- [Preview PNG](preview.png)
- [Spesifikasi warna](palette.json)
- [Hasil pemeriksaan](audit.json)

## Perubahan

Latar menggunakan cream, lilac dan biru dengan dua ambient glow. Kartu memakai tiga warna gradasi dan garis putih halus. Tombol utama bergradasi ungu-biru; navigasi mempertahankan kapsul gelap dengan warna yang lebih lembut. Judul besar memakai gradasi gelap, sedangkan teks isi tetap solid agar terbaca.

Terdapat 11 paint style gradasi dan empat effect style untuk kartu, kontrol, tombol utama, serta navigasi. Semua 31 layar diperbarui; 116 tautan prototype tetap tersedia. Ilustrasi raster 3D V2 digunakan kembali sebagai aset konten. Revisi ini belum diterapkan ke program Android.

## Batas tahap

Tahap ini mencakup desain Figma, preview, spesifikasi warna dan catatan penggunaan AI. Rancangan database serta implementasi sinkronisasi tetap dikerjakan pada tahap berikutnya. Prototype memperagakan data simulasi; login, pemulihan cloud, filter dan ekspor belum menjadi layanan fungsional di Figma.

## Pemeriksaan

Preview beranda, wawasan, form, panduan dan dialog hapus diperiksa secara visual. Audit 31 layar tidak menemukan teks keluar dari wadah dan memverifikasi 116 tautan navigasi. Preview ini adalah desain, bukan screenshot aplikasi Android.
