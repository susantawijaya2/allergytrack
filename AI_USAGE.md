# Penggunaan AI dalam Pengembangan AllergyTrack

## Pekerjaan mahasiswa

Kami merancang dan mengembangkan AllergyTrack sebagai kelanjutan proyek UTS HT-08. Pada UTS, Gede mengerjakan struktur awal aplikasi, model catatan, state, validasi, dan integrasi pemilih tanggal serta waktu. Timothy mengerjakan komponen form, kartu catatan, riwayat, ringkasan, dan penggabungannya pada layar utama. Pembagian tugas dan riwayat commit ada di [CONTRIBUTIONS.md](CONTRIBUTIONS.md).

Pada UAS, kami menetapkan kebutuhan diary makanan dan keluhan, memilih serta merevisi desain layar, menentukan alur pencatatan dan sinkronisasi offline, dan menyiapkan proyek Firebase. Pengembangan dilakukan bertahap dari kode UTS melalui commit pada repositori yang sama. Kami menggunakan AI untuk diskusi teknis, draf implementasi, revisi desain, penelusuran masalah, dan pemeriksaan build. Bagian yang dihasilkan atau diubah dengan bantuan AI dicatat di bawah; keputusan produk dan penggunaan akhir aplikasi tetap berada pada kelompok.

## Rincian bantuan AI

| Waktu | Alat | Instruksi yang diberikan | Tujuan | Bagian yang digunakan | Tindak lanjut mahasiswa |
|---|---|---|---|---|---|
| 26–29 Oktober 2026 | ChatGPT | Membahas wireframe, state Kotlin, picker Compose, percabangan kategori, dan format pengujian. | Menyelesaikan prototipe UTS. | Penjelasan konsep dan contoh sintaks pendek. | Gede dan Timothy menerapkan rancangan serta komponen UTS sesuai pembagian tugas. |
| 3 Desember 2026 | Codex | Mengembangkan source UTS berdasarkan ketentuan UAS. | Menyiapkan rancangan fitur minimum. | Draf navigasi, Room, CRUD, pencarian, ringkasan, dan dokumentasi. | Kebutuhan HT-08 dan arah pengembangan ditetapkan kelompok; implementasi UAS dilanjutkan bertahap. |
| 6–7 Desember 2026 | Codex dan Figma | Membuat lalu merevisi desain berdasarkan referensi dan koreksi warna serta ilustrasi. | Menetapkan tampilan aplikasi. | Draf layar, komponen, warna, dan ilustrasi Figma. | Kelompok memilih referensi akhir, mengoreksi gaya ilustrasi, dan menentukan desain yang dipakai. |
| 9 Desember 2026 | Codex | Mengerjakan beranda, penyimpanan lokal, jurnal, detail, dan form secara bertahap. | Membangun alur pencatatan inti. | Draf kode Compose, Room, CRUD, validasi, tes unit, dan penyesuaian navigasi. | Perubahan diintegrasikan ke proyek UTS dan dicatat melalui commit per tahap; build serta tes JVM diperiksa. |
| 13 Desember 2026 | Codex | Menambahkan login Google, sinkronisasi offline, kalender, Wawasan, Panduan, dan pengingat. | Mengembangkan fitur UAS yang dipilih kelompok. | Draf kode Firebase Auth, Firestore, WorkManager, kalender, ringkasan, dan pengingat; tes aturan Firestore emulator. | Kelompok menyiapkan Firebase Console dan menerbitkan aturan Firestore; perubahan kode serta hasil pengujian komputer diperiksa per tahap. |
| 14–15 Desember 2026 | Codex dan asisten AI lain | Menyamakan layar dengan Figma, melengkapi profil, pengaturan, PDF, dan memperbaiki temuan build. | Menyelesaikan alur dan tampilan aplikasi. | Draf kode layar, navigasi, ekspor PDF, perbaikan tes Android, serta tampilan pengingat dan konfirmasi keluar. | Desain akhir dan isi fitur dipilih kelompok; APK, 73 tes JVM, kompilasi tes Android, dan lint diperiksa di komputer. |
| 17 Desember 2026 | Codex | Memeriksa repositori, hasil build, dan berkas pengumpulan. | Menyiapkan source serta APK di akun GitHub baru. | Pemeriksaan Git, build, tes, lint, dan penyuntingan dokumen. | Repositori dipindahkan ke `susantawijaya2/allergytrack`; APK dan konfigurasi klien Firebase disertakan. |

Pengujian manual perangkat tercatat terpisah pada [skenario pengujian](docs/uas-test-cases.md). Per 17 Desember 2026, skenario tersebut masih berstatus belum diuji.
