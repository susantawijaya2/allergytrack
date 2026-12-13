# Firestore Sync Implementation Plan

> **For agentic workers:** Execute this bounded stage task by task; user authorized coding and one commit/push per stage.

**Goal:** Catatan akun tersimpan offline di Room, dikirim otomatis saat koneksi tersedia dan dipulihkan pada HP lain melalui Firestore.

**Architecture:** Baris Room v2 menjadi antrean perubahan durable dengan cloud ID stabil, mutation ID, remote revision, dirty dan tombstone. WorkManager per UID mengirim transaksi Firestore dan menarik data server, dipicu setelah perubahan lokal, saat aplikasi dibuka/resume, serta tombol sinkronisasi profil. Tidak memakai cache Firestore sebagai sumber diary.

**Tech Stack:** Kotlin/Compose, Room, WorkManager, Firebase Auth/Firestore, SQLite JDBC untuk tes migrasi komputer, Firebase Emulator untuk aturan akses.

**Spec:** Keputusan pengguna: login Google, catatan offline, sinkron/pemulihan antar-HP; rencana tahap 4 dan 7. Tahap 9 tetap terpisah.

## Constraints and policy

- Jangan tes/install ke HP atau ADB. Tes UI/database instrumentasi hanya dikompilasi.
- Jangan ubah README dan aset desain lama yang sudah ada di working tree.
- Migrasi v1→v2 mempertahankan field dan ID lokal, tanpa destructive migration. ID cloud UUID berbeda dari ID numerik lokal.
- Firestore `/users/{uid}/records/{cloudId}` hanya dapat dibaca/ditulis pemilik. Physical delete ditolak; tombstone menghapus isi field dan tidak dapat diaktifkan lagi.
- Transaksi memakai revision CAS dan mutation ID untuk retry idempoten. Delete selalu menang. Konflik edit membuat salinan lokal baru yang tetap antre upload; versi server menggantikan baris asli. Jam perangkat tidak menentukan pemenang.
- Ack tidak boleh membersihkan perubahan lokal yang lebih baru. Pull tidak menimpa baris dirty, kecuali tombstone server. Snapshot kosong bukan perintah menghapus data lokal.
- Worker memeriksa UID aktif sebelum/sesudah operasi network. Database selalu ditentukan lewat AccountLocalStorage, bukan nama dari input worker.
- Unique work APPEND_OR_REPLACE menghindari enqueue yang hilang di akhir worker. Startup/resume memperbaiki kemungkinan proses mati antara commit lokal dan enqueue.
- Firestore dibuat pengguna sendiri dalam Production mode; aturan disiapkan dan diuji sebelum diterapkan. Tidak menggunakan data kesehatan nyata untuk tes cloud/emulator.

## Files and tasks

- [x] Data: `AllergyRecordEntity/Dao/Database.kt`, helper migration SQL dan tes SQLite JDBC, fakes/instrumentation; pertahankan API lokal insert/update/delete bagi DiaryViewModel.
- [x] Sync core: `sync/SyncEngine.kt`, `FirestoreCloudStore.kt`, unit tests revision/idempotency/tombstone/ack/account-change. DAO `pending`, `finishUpload`, `mergeRemote` diadaptasi lewat local-store boundary.
- [x] Scheduling/UI: `sync/DiarySyncWorker.kt`, scheduler/status di profil; callback local commit, startup/resume/manual queue. Offline/permission errors tidak menghapus antrean.
- [x] Rules: `firestore.rules`, Firebase CLI config dan delapan tes emulator untuk pemilik/nonpemilik/revision/tombstone.
- [ ] Penerapan rules produksi oleh pengguna melalui console; akun CLI yang tersedia tidak memiliki izin proyek. Konfirmasi database/rules serta tes dua HP masih diperlukan.
- [x] Verifikasi: build APK, unit tests, migrasi SQL, kompilasi AndroidTest, lint dan emulator rules; review independen, AI_USAGE/ledger dan APK lokal selesai. Tahap kode ini ditutup melalui commit/push terpisah; aktivasi rules produksi tetap langkah pengguna di atas.

## Ledger

- BASE `6b632126d7263bb3addc8e85a4fb924e7d8e5deb`.
- 13 Des 2026: Firestore API belum aktif. Pengguna memilih menyiapkan console sendiri dan telah diberi panduan Standard/(default)/asia-southeast2/Production mode.
- Ruling: sync pada startup/resume/perubahan lokal/manual; live listener terus-menerus tidak diperlukan untuk kebutuhan pemulihan dan menambah lifecycle/cache races. Perubahan HP lain diambil pada sync berikutnya.
- Ruling: konflik edit disimpan sebagai catatan baru berlabel '(salinan konflik)' supaya isian offline tidak hilang. Tombstone menang atas edit dari perangkat lama.
- Review independen menemukan draf form terbuka bisa memakai revision baris baru setelah pull. Perbaikan: draf menyimpan mutation token asli, DAO menyimpan salinan konflik bila token baris berubah. Dua tes DAO dan satu tes ViewModel memverifikasi form lama tidak menimpa catatan baru.
- Delapan tes Firebase Emulator lulus pada project simulasi `demo-allergytrack`, termasuk signed-out/cross-account denial, field/revision validation, server timestamps, tombstone terminal dan physical-delete denial. Tidak ada data produksi dipakai.
- `gcloud firestore databases list --project=allergytrack-10cdb` ditolak karena akun CLI tidak memiliki izin; Firebase CLI belum memiliki sesi login. Tidak ada rule produksi yang diterapkan. Panduan manual tersedia di `docs/firestore-sync.md`.
- Koreksi kalender: Figma frame `6:331` diubah; tanggal 14–31 Desember 2026 abu-abu tanpa interaksi. Gambar verifikasi lokal `deliverables/design/calendar-future-disabled.png`. Kalender jurnal Android tetap pekerjaan terpisah dari sync.
- Verified: `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline` lulus pada kode akhir; 54 unit test, 0 gagal, lint 0 error/24 warning. Room schema v1 tetap tidak berubah, schema v2 diekspor. Tes migrasi menjalankan SQL nyata dan membuka ulang file SQLite; pengujian Room/UI Android hanya dikompilasi. Tidak ada ADB atau pemasangan APK.
