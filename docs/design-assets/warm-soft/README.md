# AllergyTrack — Warm Soft

Revisi warna 7 Desember 2026 mengikuti koreksi pengguna dan referensi SOFTDAY: cream-peach, kartu putih hangat, teks gelap solid, dan warna aksen yang lebih terarah. Revisi ini menggantikan arah Soft Glow sebelumnya.

- [Overview Figma](https://www.figma.com/design/4SL0Hfvf87KChBFzvOMK10?node-id=54-1216)
- [Prototype](https://www.figma.com/proto/4SL0Hfvf87KChBFzvOMK10?node-id=5-2&starting-point-node-id=5%3A2)
- [Preview empat layar](preview.png)
- [Profil dan kartu menu](profile.png)
- [Form dengan validasi](validation.png)
- [Token dan rasio kontras](palette.json)
- [Hasil pemeriksaan](audit.json)

## Aturan visual

Background memakai solid `#FAEEE5`, sedangkan kartu memakai `#FFFCF8`. Garis tepi beige tipis dan bayangan netral kecil membantu memisahkan kartu dari latarnya. Judul, angka dan tombol utama memakai `#242220`; teks pendukung memakai `#6D645E`.

Kartu statistik, daftar, menu, artikel, form, dan navbar memakai warna solid. Gradasi UI dibatasi pada hero ilustratif di beranda. Ilustrasi raster 3D V2 tetap dipakai; warna dan pencahayaan yang sudah menyatu dalam gambar tetap menjadi bagian aset.

Navbar memakai permukaan putih hangat, lingkaran aktif hitam, ikon aktif putih, serta label gelap. Grafik memakai lilac `#9973C4`. Error tetap memakai teks dan garis merah sehingga statusnya tidak bergantung pada warna saja.

## Pemeriksaan

Semua 31 layar memakai background solid; 62 layer ambient glow dinonaktifkan. Audit menemukan satu panel UI bergradasi, yaitu hero beranda, dan 116 tautan navigasi prototype. Overview empat layar, form makanan, kartu menu profil dan validasi diperiksa secara visual setelah perbaikan.

Pasangan token teks utama terhadap background memiliki rasio 13,91:1, teks sekunder 5,07:1, dan lilac grafik terhadap kartu 3,66:1. Angka ini memeriksa pasangan token yang dicantumkan dalam `palette.json`, bukan audit aksesibilitas lengkap seluruh prototype.

Tahap ini mengubah desain Figma dan dokumentasinya. Preview bukan screenshot program Android; login Google, sinkronisasi, dan pemulihan catatan masih mengikuti tahap implementasi berikutnya.
