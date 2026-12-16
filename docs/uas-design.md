# Rancangan UAS HT-08

## Evaluasi prototipe UTS

Prototipe awal menampilkan semua komponen pada satu layar. Data disimpan pada `mutableStateListOf`, sehingga hilang ketika aplikasi ditutup. Belum ada halaman detail, ubah, hapus, atau pencarian.

## Alur navigasi

Welcome → Login Google → Siapkan profil (saat pertama kali masuk) → Beranda. Beranda → Jurnal (Daftar/Kalender) → Detail → Form ubah; Beranda dan Jurnal dapat membuka Form tambah dua langkah. Setelah catatan baru disimpan, layar Catatan tersimpan membuka Detail atau Beranda. Beranda, Jurnal, Wawasan, dan Panduan terhubung melalui navigasi bawah. Panduan membuka artikel membuat diary dan membaca label makanan. Wawasan membuka pemilihan ringkasan konsultasi → pratinjau PDF → Ringkasan siap. Profil membuka makanan yang diperhatikan, makanan tersimpan, ringkasan konsultasi, dan Pengaturan; Pengaturan membuka Pengingat, Penyimpanan data, Privasi & batas penggunaan, dan Tentang AllergyTrack serta menyediakan keluar akun dengan konfirmasi. Setelah ubah/hapus, aplikasi kembali ke layar sebelumnya sesuai aksi.

## Rancangan database

Database Room v2 memiliki tabel `allergy_records`. Berkas database dipisahkan per UID akun Google; nama `allergytrack.db` dipakai sebagai sumber lama sebelum pemisahan akun:

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | Long | Primary key, dibuat otomatis |
| `tanggalPaparan` | String | Tanggal dari picker |
| `jamMakan` | String | Jam paparan |
| `namaMakanan` | String | Nama/jenis makanan |
| `kategoriKeluhan` | String | Kategori atau `Lainnya (teks)` |
| `jamKeluhan` | String | Waktu keluhan muncul |
| `tindakan` | String | Opsional |
| `catatanTambahan` | String | Opsional |
| `cloudId` | String | Identitas catatan di Firestore |
| `mutationId` | String | Identitas perubahan lokal |
| `remoteRevision` | Long | Versi terakhir dari server |
| `dirty` | Boolean | Menandai perubahan yang menunggu sinkronisasi |
| `deleted` | Boolean | Tombstone penghapusan |

DAO menyediakan `observeAll`, `findById`, `insert`, `update`, `deleteById`, dan operasi antrean/merge sinkronisasi. Dashboard menghitung jumlah kejadian, jumlah kategori, makanan paling sering, dan kejadian terbaru dari Room. Jurnal menyediakan pencarian nama makanan, filter kategori/periode, urutan, dan kalender. Sinkronisasi Firestore terjadi saat koneksi tersedia; perangkat tetap membaca Room. Pengingat hanya disimpan dan dijadwalkan secara lokal.

## Wireframe teks awal

1. **Dashboard:** judul, deskripsi, pesan darurat, tombol tambah/daftar, kartu ringkasan, kejadian terbaru.
2. **Daftar:** tombol kembali, judul/jumlah, kolom pencarian, tombol tambah, kartu kejadian/empty state.
3. **Form:** tombol batal, judul, input tanggal/jam/makanan/kategori/keluhan/tindakan/catatan, tombol simpan/batal, pesan validasi.
4. **Detail:** tombol kembali, seluruh atribut catatan, tombol ubah/hapus, dialog konfirmasi hapus.

Wireframe awal empat layar tersedia di [uas-wireframe.svg](uas-wireframe.svg). Desain Figma berkembang setelah wireframe ini. Screenshot aplikasi pada perangkat masih perlu dibuat setelah pengujian bersama anggota kelompok.
