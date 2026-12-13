# Tahap 10 — Batas tanggal paparan

**Tujuan:** Form catatan mengikuti aturan kalender jurnal: tanggal setelah hari ini belum dapat dipilih atau disimpan.

**Batas tahap:** Hanya pemilih tanggal dan validasi form. Skema Room, data lama, navigasi dan sinkronisasi Firestore tidak diubah.

## Perilaku

- `DatePicker` menonaktifkan tanggal mendatang. Tanggal yang dipilih Material 3 dihitung sebagai tengah malam UTC untuk tanggal kalender setempat.
- Konfirmasi tanggal hanya aktif jika tanggal yang dipilih tidak melebihi hari ini.
- Tombol **Lanjut** pada langkah pertama langsung menampilkan kesalahan bila draf lama memiliki tanggal rusak atau mendatang.
- ViewModel memvalidasi kembali saat menyimpan, sehingga tanggal tidak valid atau mendatang ditolak sekalipun datang dari draf lama.
- Tanggal lama yang sah tetap diterima. Jika draf lama berisi tanggal mendatang, pengguna perlu memilih tanggal yang sudah terjadi sebelum menyimpan.

## Verifikasi

- Tes JVM memeriksa hari ini/masa lampau/masa depan, format tidak valid, tahun kabisat, zona waktu, serta batas UTC untuk DatePicker.
- Build APK, unit test, kompilasi tes Android, dan lint dijalankan pada komputer. Tidak ada pengujian HP sesuai permintaan pengguna.
