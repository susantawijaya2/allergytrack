# Catatan Penggunaan AI - AllergyTrack (HT-08)

Dokumen ini mencatat bagian proyek yang dibantu AI. Proyek UTS menjadi dasar pengembangan UAS; penggunaan AI pada masing-masing tahap dijelaskan di bawah.

Pada tahap UAS, Codex membantu menyusun draf kode dan dokumentasi. Kedua anggota bertanggung jawab meninjau, memahami, memodifikasi jika diperlukan, dan menguji hasilnya sebelum pengumpulan. Hasil pengujian perangkat dicatat setelah dilakukan.

---

| Tanggal/waktu | Alat AI | Prompt / instruksi | Tujuan | Bagian yang digunakan | Modifikasi dan pemahaman mahasiswa |
| --- | --- | --- | --- | --- | --- |
| 26 Oktober 2026 | ChatGPT | Menanyakan referensi standar wireframe dan tata letak aplikasi kesehatan. | Merancang antarmuka UTS. | Referensi struktur umum antarmuka satu layar. | Mahasiswa merancang dan menggambar sendiri wireframe di Figma sesuai spesifikasi modul HT-08. |
| 27 Oktober 2026 | ChatGPT | Menanyakan contoh sintaks penggunaan `data class` dan `mutableStateListOf` di Kotlin. | Memahami model dan state. | Contoh potongan sintaks dasar. | Mahasiswa menulis sendiri file `AllergyRecord.kt` dan `AllergyFormState.kt` di Android Studio. |
| 28 Oktober 2026 | ChatGPT | Menanyakan dokumentasi Compose untuk `DatePickerDialog` dan `rememberTimePickerState`. | Memahami picker. | Contoh parameter callback `DatePickerDialog`. | Mahasiswa menyusun dan mengintegrasikan dialog DatePicker dan TimePicker ke dalam `FormSection.kt`. |
| 28 Oktober 2026 | ChatGPT | Diskusi logika percabangan untuk kolom input saat opsi "Lainnya" dipilih. | Mengelola input kategori. | Saran konsep percabangan `if-else`. | Mahasiswa menulis logika field `keluhanLainnya` dan penggabungan teksnya. |
| 29 Oktober 2026 | ChatGPT | Menanyakan perbaikan warning `Locale` dan penyusunan tabel test case. | Memeriksa kode dan dokumentasi. | Format tabel laporan pengujian. | Mahasiswa mencatat uji manual UTS di `docs/test-cases.md`. |
| 3 Desember 2026, sesi pagi WIB | Codex (OpenAI) | Mengembangkan proyek UAS dari source code UTS sesuai panduan. | Menyiapkan dasar fitur UAS untuk ditinjau kelompok. | Draf kode Room, navigasi empat layar, CRUD, pencarian, ringkasan, tes logika; draf wireframe dan dokumentasi. | Review, modifikasi, dan uji perangkat oleh anggota belum dicatat; isi setelah dilakukan. |
| 6 Desember 2026 | Codex dan Figma vector generation | Membuat komponen, ilustrasi, dan UI aplikasi lengkap di Figma berdasarkan referensi yang diberikan. | Menyiapkan rancangan visual sebelum implementasi Android. | Draf 31 layar, 14 keluarga komponen, empat ilustrasi vektor, serta prototype alur utama. Ikon memakai sumber Lucide dengan lisensi ISC. | Rancangan menunggu review pengguna dan kelompok. Kode aplikasi belum disesuaikan dengan desain baru. |
| 7 Desember 2026 | Codex dan Figma image generation | Memperbaiki UI dan menambah ilustrasi modern berdasarkan referensi baru pengguna. | Menyiapkan revisi desain V2 sebelum implementasi. | Rancangan ulang 31 layar, 15 keluarga komponen, 10 ilustrasi raster bergaya 3D, preview, serta 116 tautan prototype. | Desain menunggu review pengguna; form dan layanan di Figma merupakan simulasi. Kode aplikasi belum menggunakan desain V2. |
| 7 Desember 2026 | Codex dan Figma | Membuat warna lebih soft dengan gradient, glow, dan pencampuran warna berdasarkan referensi baru. | Menyempurnakan warna sebelum implementasi bertahap. | 11 style gradasi, empat style efek, revisi warna 31 layar, preview serta spesifikasi Soft Glow. | Pengguna meninjau desain sebelum implementasi; kode Android belum diubah pada tahap warna ini. |
