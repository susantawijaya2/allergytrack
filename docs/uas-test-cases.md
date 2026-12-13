# Skenario pengujian UAS HT-08

Status awal semua skenario: **belum diuji pada perangkat**. Isi kolom hasil setelah menjalankan aplikasi dengan data simulasi. Catat tanggal, perangkat, dan bukti screenshot saat pengujian.

| No. | Skenario | Hasil yang diharapkan | Hasil aktual |
| --- | --- | --- | --- |
| 1 | Buka aplikasi pertama kali | Dashboard tampil tanpa crash | Belum diuji |
| 2 | Buka daftar saat database kosong | Empty state tampil | Belum diuji |
| 3 | Buka daftar dari dashboard | Layar daftar tampil | Belum diuji |
| 4 | Buka form tambah | Semua input tampil | Belum diuji |
| 5 | Simpan data simulasi valid | Data tampil dalam daftar | Belum diuji |
| 6 | Simpan form kosong | Pesan kesalahan tampil; data tidak dibuat | Belum diuji |
| 7 | Isi nama makanan satu karakter | Validasi menolak | Belum diuji |
| 8 | Pilih kategori Lainnya | Kolom keluhan lainnya tampil | Belum diuji |
| 9 | Buka detail dari daftar | Seluruh atribut sesuai catatan | Belum diuji |
| 10 | Buka form ubah | Data lama terisi | Belum diuji |
| 11 | Simpan perubahan | Daftar dan detail diperbarui | Belum diuji |
| 12 | Tekan Hapus lalu Batal | Data tetap tersimpan | Belum diuji |
| 13 | Konfirmasi Hapus | Data terhapus dari daftar | Belum diuji |
| 14 | Cari nama makanan | Hanya data cocok tampil | Belum diuji |
| 15 | Cari nama tidak ada | Pesan tidak ada hasil tampil | Belum diuji |
| 16 | Periksa ringkasan setelah tambah/ubah/hapus | Jumlah dan kategori sesuai database | Belum diuji |
| 17 | Tutup paksa lalu buka ulang aplikasi | Data tetap tersedia | Belum diuji |
| 18 | Masuk Google lalu keluar akun | Akun berubah dan catatan akun lama tidak terbuka | Belum diuji |
| 19 | Simpan catatan saat offline setelah login | Catatan tersimpan di Room dan dapat dibuka ulang | Belum diuji |
| 20 | Sambungkan internet dan sinkronkan | Catatan offline terunggah ke akun yang sama | Belum diuji |
| 21 | Masuk akun yang sama pada HP kedua | Catatan dari HP pertama dipulihkan | Belum diuji |
| 22 | Pilih tanggal setelah hari ini pada kalender dan form | Tanggal ditampilkan nonaktif serta tidak dapat disimpan | Belum diuji |
| 23 | Atur pengingat, izinkan notifikasi, tunggu jadwal | Notifikasi diary muncul pada hari pilihan; waktu dapat bergeser | Belum diuji |
| 24 | Matikan pengingat | Notifikasi berikutnya tidak dijadwalkan | Belum diuji |
| 25 | Hapus catatan di HP A saat edit pada HP B masih offline, lalu sinkronkan HP B | Catatan asli tetap terhapus; edit HP B muncul sekali sebagai salinan konflik | Belum diuji |

Skenario input numerik dan nilai negatif pada panduan umum tidak berlaku untuk HT-08 karena form studi kasus ini tidak memiliki kolom angka. Jelaskan alasan tersebut saat defense.

Tes JVM dan emulator aturan keamanan dicatat terpisah di [laporan verifikasi komputer](uas-verification.md). Status **belum diuji** di tabel ini tidak boleh diganti menjadi lulus sebelum skenario dijalankan dan buktinya dicatat pada perangkat.
