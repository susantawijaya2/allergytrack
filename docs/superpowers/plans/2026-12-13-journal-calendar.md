# Tahap 9 — Kalender jurnal

**Tujuan:** Menambahkan kalender bulanan Android sesuai frame Figma `6:331`, dengan tanggal mendatang abu-abu dan tidak dapat dipilih.

**Batas tahap:** Tampilan daftar, pencarian dan filter yang sudah ada tetap bekerja. Kalender membaca catatan Room yang sama; tidak ada perubahan skema, navigasi, atau protokol sinkronisasi. Pengujian HP tetap ditunda sesuai permintaan pengguna.

## Perilaku

- Tab **Daftar/Kalender** menukar tampilan jurnal tanpa menghapus state pencarian daftar.
- Kalender mulai Senin, memberi titik pada tanggal yang memiliki catatan dan menampilkan catatan dari hari terpilih.
- Tanggal setelah hari ini memakai warna abu-abu dan tombol nonaktif. Tombol bulan berikutnya nonaktif pada bulan berjalan.
- Hari ini dihitung dengan zona waktu perangkat dan diperbarui setelah pergantian hari saat layar masih terbuka. Bulan/tanggal terpilih bertahan saat perubahan konfigurasi.
- Tanggal legacy yang tidak valid tetap dapat dilihat di daftar, tetapi tidak diberi titik di kalender.

## Verifikasi

- Tes JVM untuk batas hari ini, lintas tahun, tahun kabisat, zona waktu, dan format tanggal tidak valid.
- Tes UI Compose untuk tanggal mendatang nonaktif dan pemilihan hari yang memiliki catatan **dikompilasi**, belum dijalankan pada HP.
- `assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`, dan `lintDebug` dijalankan pada komputer sebelum commit.

Catatan: pemilih tanggal pada formulir masih merupakan pekerjaan terpisah; tahap ini mengunci tanggal mendatang pada tampilan kalender jurnal.
