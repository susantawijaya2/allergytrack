# AllergyTrack Edit and Delete — Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans for this bounded stage.

**Goal:** Tambah, ubah, dan hapus catatan Room melalui alur form dan detail yang dapat dipahami pengguna.

**Architecture:** Skema Room v1 tetap. DAO mengembalikan jumlah baris yang berubah agar ID yang hilang tidak dilaporkan sukses. ViewModel activity-scoped mempertahankan draf dan operasi saat konfigurasi berubah. Form tambah/ubah memakai field v1 dalam dua langkah. Detail meminta konfirmasi sebelum menghapus.

**Tech Stack:** Kotlin, Compose, Navigation Compose, Room, JUnit.

**Spec:** Panduan UAS halaman 3/11; Figma file `4SL0Hfvf87KChBFzvOMK10`, form `6:553`, `7:500`, edit `7:572`, detail `7:535`, konfirmasi hapus `10:1000`; keputusan pengguna: satu tahap/commit/push, belum tes HP.

## Batas dan keputusan

- Figma memiliki kolom bahan makanan, rincian keluhan umum, dan tanggal keluhan yang belum ada di Room v1. Tahap ini memakai field UTS yang sudah ada agar catatan lama tetap terbaca. Tidak menampilkan kolom yang belum dapat disimpan.
- Tampilan mengikuti gradasi ungu–putih, Nunito, kartu putih dan tombol membulat yang sudah ada. Tidak membuat ilustrasi baru.
- Edit mempertahankan ID dan mengubah baris yang sama. Delete fisik sebelum sinkronisasi cloud tersedia. Tahap cloud berikutnya perlu desain tombstone/migrasi untuk penghapusan setelah sinkronisasi aktif.
- Tidak ada ADB, pemasangan APK, atau tes perangkat sampai pengguna meminta.
- README yang telah berubah di working tree sebelum tahap ini tidak masuk commit.

## Task 1 — Mapping dan DAO

1. Tes `AllergyRecord.toFormState()` termasuk kategori `Lainnya (detail)` dan round trip ID.
2. Tes DAO pada file database terisolasi untuk update satu baris dengan ID tetap, delete satu baris, dan hasil 0 untuk ID hilang; instrumentasi hanya dikompilasi.
3. Tambah DAO `@Update ...: Int` serta `DELETE ... WHERE id=:id: Int`; skema Room v1 tidak berubah.

## Task 2 — Operasi ViewModel

1. Tes edit draft yang bertahan saat ViewModel diambil ulang, penolakan double tap, kegagalan update, ID hilang, cancel edit, dan transisi ke add.
2. Tes delete dengan konfirmasi dipicu UI, penolakan tap ganda, kegagalan dan ID hilang.
3. Implementasikan operasi di `viewModelScope`, dengan status sibuk dan hasil sekali pakai. Kegagalan mempertahankan form/detail; sukses saja yang menavigasi.

## Task 3 — Form, detail, dan navigasi

1. Form dua langkah add/edit dari field v1; isi edit dari record sekali per ID dan pertahankan draf saat rotasi.
2. Tombol Ubah dan Hapus pada detail; dialog konfirmasi menampilkan makanan, Batal tidak menghapus, Hapus memanggil ViewModel.
3. Rute edit membawa ID Long. Setelah edit sukses kembali ke detail; setelah delete sukses kembali ke layar asal; setelah add sukses tetap ke beranda.
4. Tes UI/navigasi instrumentasi hanya dikompilasi.

## Task 4 — Verifikasi dan GitHub

1. `assembleDebug`, unit test, `lintDebug`, `assembleDebugAndroidTest` offline pada komputer; cek 0 error, jumlah tes, schema v1, diff dan staged files.
2. Review independen untuk data hilang, state rotasi, back stack, dan aksesibilitas.
3. Catat hasil jujur di plan/`AI_USAGE.md`, salin APK debug lokal, commit hanya tahap 6, push ke `susantawijya`, verifikasi hash remote.

## Ledger

- BASE `f57c2eee7d043fcb77a35337ad2bbd69d5dd0935`.
- Ruling: skema v1 tidak dimigrasi hanya demi field tambahan Figma; tahap ini menutup CRUD pada data yang sudah tersedia.
- Implemented: form tambah/ubah dua langkah, kategori `Lainnya` dipulihkan dari catatan lama, update memakai ID yang sama, delete meminta konfirmasi. Ubah dan hapus dengan ID yang tidak ada atau error database tidak dilaporkan sukses; draf edit tetap tersedia untuk dicoba lagi.
- Verified 9 Des 2026: `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline` lulus. Total 25 unit test, 0 gagal; lint 0 error, 16 warning. Tes instrumentasi hanya dikompilasi dan belum dijalankan di HP sesuai permintaan pengguna.
- Room schema v1 SHA-256 `E348A36AF3F430FE2158402098CED5E2C7635DD78EE2C2A05605C7CAB9F36420`, sama dengan tahap 5.
- Independent review: label tes form lama, tombol kembali saat penghapusan, dan posisi scroll antar langkah diperbaiki sebelum verifikasi akhir.
