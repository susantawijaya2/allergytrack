# Skenario pengujian UAS HT-08

Hasil pengujian manual kelompok yang dilaporkan pada 17 Desember 2026: **25 dari 25 skenario lulus**. Pengujian menggunakan data simulasi.

| No. | Skenario | Hasil yang diharapkan | Hasil aktual |
| --- | --- | --- | --- |
| 1 | Buka aplikasi pertama kali | Layar pembuka dan login tampil tanpa crash | Lulus |
| 2 | Buka daftar saat database kosong | Empty state tampil | Lulus |
| 3 | Buka daftar dari dashboard | Layar daftar tampil | Lulus |
| 4 | Buka form tambah | Semua input tampil | Lulus |
| 5 | Simpan data simulasi valid | Data tampil dalam daftar | Lulus |
| 6 | Simpan form kosong | Pesan kesalahan tampil; data tidak dibuat | Lulus |
| 7 | Isi nama makanan satu karakter | Validasi menolak | Lulus |
| 8 | Pilih kategori Lainnya | Kolom keluhan lainnya tampil | Lulus |
| 9 | Buka detail dari daftar | Seluruh atribut sesuai catatan | Lulus |
| 10 | Buka form ubah | Data lama terisi | Lulus |
| 11 | Simpan perubahan | Daftar dan detail diperbarui | Lulus |
| 12 | Tekan Hapus lalu Batal | Data tetap tersimpan | Lulus |
| 13 | Konfirmasi Hapus | Data terhapus dari daftar | Lulus |
| 14 | Cari nama makanan | Hanya data cocok tampil | Lulus |
| 15 | Cari nama tidak ada | Pesan tidak ada hasil tampil | Lulus |
| 16 | Periksa ringkasan setelah tambah/ubah/hapus | Jumlah dan kategori sesuai database | Lulus |
| 17 | Tutup paksa lalu buka ulang aplikasi | Data tetap tersedia | Lulus |
| 18 | Masuk Google lalu keluar akun | Akun berubah dan catatan akun lama tidak terbuka | Lulus |
| 19 | Simpan catatan saat offline setelah login | Catatan tersimpan di Room dan dapat dibuka ulang | Lulus |
| 20 | Sambungkan internet dan sinkronkan | Catatan offline terunggah ke akun yang sama | Lulus |
| 21 | Masuk akun yang sama pada HP kedua | Catatan dari HP pertama dipulihkan | Lulus |
| 22 | Pilih tanggal setelah hari ini pada kalender dan form | Tanggal ditampilkan nonaktif serta tidak dapat disimpan | Lulus |
| 23 | Atur pengingat, izinkan notifikasi, tunggu jadwal | Notifikasi diary muncul pada hari pilihan; waktu dapat bergeser | Lulus |
| 24 | Matikan pengingat | Notifikasi berikutnya tidak dijadwalkan | Lulus |
| 25 | Hapus catatan di HP A saat edit pada HP B masih offline, lalu sinkronkan HP B | Catatan asli tetap terhapus; edit HP B muncul sekali sebagai salinan konflik | Lulus |

Form HT-08 tidak memiliki input numerik, sehingga skenario angka dan nilai negatif pada panduan umum tidak diterapkan. Pemeriksaan JVM dan emulator aturan Firestore terpisah dari hasil uji manual di atas.
