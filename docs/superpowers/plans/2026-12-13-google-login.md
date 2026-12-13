# Google Login Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans task by task. The user already authorized implementation, one stage/commit/push at a time.

**Goal:** Login Google melalui Firebase, sesi akun yang tetap dapat membuka catatan lokal saat offline, profil dan logout.

**Architecture:** Credential Manager mengambil Google ID token; Firebase Authentication memvalidasinya. Activity utama hanya menerima UID dari Firebase. Room v1 dipisahkan per akun lewat nama database; catatan lama hanya dihubungkan sekali setelah persetujuan di aplikasi. Firestore masuk tahap 8.

**Tech Stack:** Kotlin, Compose, Credential Manager, Firebase Auth, Room.

**Spec:** Keputusan pengguna pada chat: login Google, sinkron antar-HP dan offline; urutan tahap di `2026-12-09-ui-foundation.md`. Figma login `5:68`, profil `9:784`, error `14:1208`.

## Global Constraints

- Satu tahap di-commit dan di-push ke repo `susantawijya/uts-mobile-ht-08-allergytrack`.
- Tidak menjalankan ADB, pemasangan APK, atau tes HP.
- Gunakan ilustrasi yang sudah disetujui, Nunito dan gradasi/kartu aplikasi yang sudah ada.
- Jangan memasukkan perubahan README/aset desain lain yang sudah ada sebelum tahap ini ke commit.
- Tidak ada konfigurasi Firebase palsu. Tanpa konfigurasi nyata, login ditampilkan sebagai belum siap.

## Review Focus

- Akun B tidak boleh melihat catatan/draf/navigasi akun A setelah logout.
- Batal memilih akun tidak dianggap sukses atau memunculkan error teknis.
- Kegagalan Firebase/konfigurasi tidak membuka diary sebagai pengguna palsu.
- Catatan lama tidak hilang dan tidak otomatis dimiliki semua akun.
- Rotasi atau ketukan ganda tidak mengirim pertukaran token dua kali.

## Tasks

- [x] Tambahkan dependensi Firebase Auth dan Credential Manager; conditional Google Services untuk konfigurasi lokal yang belum ada. Dokumentasikan package/SHA1/provider Google.
- [x] Buat sesi Firebase dan ViewModel pertukaran token: tes fake gateway untuk double tap, gagal, batal coroutine, dan sukses.
- [x] Buat pemisahan nama DB per UID, pilihan satu kali catatan lama dan tes kebijakan nama/pemilik. Skema v1 tetap.
- [x] Hubungkan welcome → login → diary, profil/logout dan guard sesi Activity. Login/profil mengikuti Figma dan tidak mengklaim sinkronisasi tersedia.
- [x] Sesuaikan host tes diary agar pengujian UI lokal tidak memerlukan akun Firebase; kompilasi tes UI saja.
- [x] Jalankan build, unit test, lint dan kompilasi AndroidTest; review independen; salin APK; catat penggunaan AI, commit/push dan cocokkan hash remote. Kode inti dikirim melalui `ee768f9`; verifikasi ulang dengan konfigurasi nyata dicatat di bawah.
- [x] Konfigurasi Firebase dibuat pengguna sendiri setelah panduan. Periksa file Android/Web OAuth dan build nyata; login di perangkat tetap belum diuji.

## Ledger

- BASE `e9b997013bc0e38753cf518329f01bf7d884c44f`.
- 13 Des 2026: pengguna belum memiliki proyek Firebase; `google-services.json` tidak ada di repo/Downloads.
- Ruling: catatan lama dihubungkan lewat preferensi pemilik satu kali, bukan menyalin baris atau mengubah skema; menjaga ID dan isi lama tetap utuh.
- Ruling: implementasi langsung pada checkout ini mengikuti alur commit/push main yang telah dipakai dan diotorisasi pengguna; rencana ini bukan permintaan persetujuan ulang.
- Ruling: Firebase BoM 35.3.0/Auth 25 gagal dikompilasi karena metadata Kotlin 2.4 sementara compiler proyek memakai 2.2. Gunakan BoM 34.6.0/Auth 24.0.1 agar tahap akun tidak memaksa perubahan toolchain Android yang lebih luas.
- Verified: `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline` lulus setelah review; 36 unit test, 0 gagal, lint 0 error, 22 warning. Tes UI hanya dikompilasi, tanpa ADB/perangkat.
- Review: perbaiki rollback preferensi ketika `commit()` gagal karena SharedPreferences telah memperbarui memori sebelum menulis disk. Dua tes regresi menyimulasikan kegagalan write dan rollback write agar retry tetap meminta pilihan pemilik.
- Room v1 SHA-256 tetap `E348A36AF3F430FE2158402098CED5E2C7635DD78EE2C2A05605C7CAB9F36420`; tidak ada perubahan skema.
- Firebase console terbuka pada pemilihan akun Google dalam keadaan signed out. Tidak ada proyek, provider, atau kredensial cloud yang dibuat pada tahap kode ini. Konfigurasi nyata dan verifikasi build dengan konfigurasi menunggu login pengguna.
- Follow-up 13 Des 2026: pengguna membuat proyek `allergytrack-10cdb` sendiri. File pertama tidak memiliki OAuth client. Validasi Gradle baru menolak konfigurasi tersebut dengan petunjuk yang jelas, sebelum kode mengacu pada resource Web client yang belum tersedia.
- File terbaru memiliki package `com.example.allergytrack`, satu Android OAuth client dengan SHA-1 debug yang cocok dan satu Web OAuth client. Google Services menghasilkan `default_web_client_id` serta `project_id` yang cocok dengan JSON. File konfigurasi tidak masuk Git.
- Verified dengan konfigurasi nyata: `:app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --offline` lulus; 36 unit test, 0 gagal, lint 0 error. Review independen tidak menemukan masalah yang menghalangi penyelesaian. APK tahap 7 diperbarui. Tidak ada tes HP atau klaim login nyata berhasil.
