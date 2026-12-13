# Sinkronisasi Firestore AllergyTrack

## Pengaturan cloud

1. Di [Firebase Console](https://console.firebase.google.com/project/allergytrack-10cdb/firestore), pilih **Firestore Database**, bukan Realtime Database.
2. Buat database **Standard edition**, ID **(default)**, lokasi **asia-southeast2 / Jakarta**, **Production mode**.
3. Buka tab **Rules**. Ganti isi editor dengan seluruh isi file [`firestore.rules`](../firestore.rules), lalu **Publish**.
4. Jangan membuat collection atau dokumen manual. Aplikasi membuat `/users/{Firebase UID}/records/{cloud ID}` setelah akun login dan sinkronisasi berjalan.

Aturan membatasi akses hanya ke UID pemilik, memvalidasi data/revision, serta menolak physical delete dan aktivasi ulang tombstone. Production mode default menolak akses hingga aturan ini diterapkan; aplikasi akan menampilkan status gagal akses dan mempertahankan antrean lokal.

Jika Firebase CLI sudah login menggunakan akun yang berhak mengelola proyek, alternatif penerapan:

```powershell
.\tools\firestore-tests\node_modules\.bin\firebase.cmd deploy --only firestore:rules --project allergytrack-10cdb
```

Jalankan dari folder root `AllergyTrack`. Penerapan aturan produksi tidak dilakukan oleh tes emulator.

## Cara kerja

- Room menjadi sumber data layar. Simpan/ubah/hapus berhasil setelah transaksi lokal, tanpa menunggu cloud.
- Room v2 menyimpan cloud ID, mutation ID, revision server, status antrean, dan tombstone. Migrasi v1 mempertahankan ID numerik serta tujuh field catatan yang sudah ada.
- Antrean WorkManager memerlukan koneksi. Sinkronisasi dijadwalkan setelah perubahan lokal, saat aplikasi dibuka/kembali aktif, dan melalui **Profil → Sinkronkan sekarang**.
- Catatan di HP lain dipulihkan saat masuk akun Google yang sama dan sinkronisasi berjalan. Perubahan di HP lain diambil pada sinkronisasi berikutnya; tidak ada listener cloud yang terus aktif sepanjang sesi.
- Backup/transfer data aplikasi oleh sistem Android dinonaktifkan. Pemulihan antar-HP mengandalkan Firestore; perubahan offline yang belum terkirim hanya ada di perangkat asal.
- Server menerima perubahan memakai transaksi revision dan mutation ID. Retry mutation yang sama tidak menggandakan penulisan. Acknowledgement lama tidak membersihkan edit lokal yang lebih baru.
- Jika dua perangkat mengubah versi yang sama, perubahan lokal yang tertinggal disimpan sebagai catatan baru berlabel **(salinan konflik)**. Versi server tetap tersedia sebagai catatan asli.
- Penghapusan menang atas edit lama dari perangkat lain. Jika edit lokal yang belum terkirim bertemu tombstone cloud, isinya disimpan sebagai catatan baru berlabel **(salinan konflik)**; catatan asli tetap terhapus. Tombstone mengosongkan isi makanan/keluhan/catatan tetapi mempertahankan identitas dan revision agar perangkat offline tidak menghidupkan data itu kembali.
- Worker berhenti menerapkan hasil ketika akun aktif berubah. Database setiap UID tetap terpisah seperti tahap 7.

## Verifikasi komputer

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline
```

Tes migrasi JVM menjalankan SQL migrasi yang sama pada file SQLite nyata, membuka ulang file, dan memeriksa ID/isi/unique index. Tes DAO dan engine memeriksa perubahan offline, ack tertunda, konflik, tombstone dan pergantian akun. Tes instrumentasi Room/UI dikompilasi saja sampai pengguna mengizinkan tes perangkat.

Tes aturan cloud memakai data simulasi pada emulator lokal:

```powershell
Set-Location tools/firestore-tests
npm ci
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
npm test
```

## Uji perangkat yang masih diperlukan

Hasil komputer tahap 8 pada 13 Desember 2026: build APK, 54 unit test, kompilasi AndroidTest dan lint lulus (0 error); delapan tes rules emulator lulus. Setelah itu pengguna memperlihatkan notifikasi **Publish** berhasil pada tab Firestore Rules di Firebase Console. Akun CLI lokal masih tidak memiliki izin untuk membaca aturan produksi, sehingga isi lengkap rules yang terpasang dan alur sinkronisasi produksi belum diverifikasi secara mandiri. File APK lokal tahap tersebut adalah `deliverables/AllergyTrack-stage8-debug.apk`.

- HP A masuk akun yang sama, mencatat saat offline, menutup aplikasi lalu membuka kembali. Data dan antrean harus tetap ada.
- Sambungkan internet, sinkronkan, lalu HP B masuk akun yang sama. Catatan HP A harus pulih.
- Ubah satu catatan bersamaan saat offline di dua HP. Kedua isian harus tersedia melalui versi cloud dan salinan konflik.
- Buka form edit di HP A, ubah catatan yang sama di HP B lalu sinkronkan HP A. Simpan form lama di HP A; perubahan HP B tidak boleh tertimpa diam-diam.
- Hapus di HP A, lalu sinkronkan edit lama dari HP B. Catatan yang dihapus tidak boleh muncul lagi.
- Pada HP B, pastikan edit yang belum terkirim tetap dapat ditemukan sebagai **salinan konflik** dan tidak menggandakan salinan saat sinkronisasi diulang.
- Logout lalu masuk akun berbeda. Catatan/draf akun sebelumnya tidak boleh terlihat.

## Kalender Figma

Sesuai koreksi pengguna, desain **Jurnal kalender** `6:331` menampilkan tanggal **14–31 Desember 2026** abu-abu dan tanpa interaksi prototype (patokan hari itu: 13 Desember 2026). Kalender bulanan Android ditambahkan pada tahap 9; batas tanggal di aplikasi dihitung dari tanggal setempat saat layar digunakan, bukan angka tetap di Figma.
