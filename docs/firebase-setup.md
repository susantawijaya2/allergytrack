# Pengaturan Firebase AllergyTrack

Login memakai Firebase Authentication + Credential Manager. Sinkronisasi Cloud Firestore dikerjakan pada tahap 8; catatan tahap 7 tetap lokal dan dipisahkan berdasarkan Firebase UID.

Kode tahap 8 kini tersedia dengan antrean offline Room dan pemulihan Firestore. Pengaktifan database/rules dan panduan verifikasi ada di [firestore-sync.md](firestore-sync.md). Catatan hasil tahap 7 di bawah dipertahankan sebagai riwayat verifikasi.

## Pengaturan console

1. Buka [Firebase Console](https://console.firebase.google.com/), buat proyek **AllergyTrack HT08**. Google Analytics tidak diperlukan untuk login.
2. Tambahkan aplikasi Android dengan package **`com.example.allergytrack`**.
3. Tambahkan fingerprint debug komputer ini:
   - SHA-1: `76:53:A6:24:16:2B:2E:3E:75:0D:58:C6:97:FA:68:B1:0D:39:9F:E5`
   - SHA-256: `A7:8E:C0:49:49:B9:F7:7A:ED:F9:9C:BE:DB:A0:05:B5:52:77:7D:39:13:B6:86:57:43:9E:C6:E0:A9:64:91:4C`
4. Authentication → Sign-in method → Google → aktifkan; pilih email dukungan milikmu dan simpan.
5. Unduh **google-services.json terbaru setelah Google provider aktif**, taruh di `app/google-services.json`. File ini diabaikan Git agar konfigurasi milik proyek tidak tercampur dengan source umum. Jangan memakai service-account private key untuk aplikasi Android.
6. Gradle Sync. Plugin Google Services aktif ketika file konfigurasi tersedia dan menghasilkan `default_web_client_id`. Client ID yang digunakan adalah jenis **Web**, bukan Android.

Debug keystore berbeda di komputer anggota kelompok: tambahkan SHA-1 mereka juga. Untuk APK release, tambahkan fingerprint keystore release yang sebenarnya.

## Pemeriksaan komputer

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug
```

Tanpa konfigurasi, build tetap dapat dibuat dan layar login menjelaskan bahwa login belum siap. Tidak ada akun demo atau keberhasilan login palsu. Setelah konfigurasi tersedia, verifikasi komputer perlu diulang.

Jika file sudah ada tetapi belum memiliki Web OAuth client untuk package aplikasi, Gradle menghentikan build dengan petunjuk mengaktifkan Google dan mengunduh ulang file. API key saja tidak cukup untuk Google Sign-In.

## Status konfigurasi 13 Desember 2026

Pengguna membuat proyek Firebase `allergytrack-10cdb` dan memasukkan konfigurasi Android sendiri. File lokal terbaru memiliki satu Android OAuth client dengan SHA-1 debug yang sesuai serta satu Web OAuth client. Resource `default_web_client_id` dan `project_id` hasil Google Services telah dibandingkan dengan file konfigurasi dan cocok.

Build APK debug, 36 unit test, kompilasi tes UI dan lint lulus dengan konfigurasi nyata. APK lokal: `deliverables/AllergyTrack-stage7-debug.apk`. File `google-services.json` tetap lokal dan tidak masuk commit. Login Google nyata, logout, dan pemulihan sesi offline masih menunggu pengujian perangkat saat pengguna mengizinkan; sinkronisasi Firestore masuk tahap 8.

## Pengujian perangkat setelah pengguna mengizinkan

- Login pertama lewat akun Google, batal memilih akun, gagal internet, lalu coba lagi.
- Buka ulang setelah login saat offline; catatan akun yang sama tetap dapat dibaca/diubah.
- Jika ada catatan dari tahap 6, pilih hubungkan ke akun yang benar atau mulai kosong. Pilihan hubungkan hanya boleh menetapkan satu pemilik.
- Logout, tekan Back, login dengan akun lain; tidak boleh muncul catatan/draf akun sebelumnya. Login kembali dengan akun pertama membuka catatannya.
- Rotasi saat memilih akun/pertukaran token; tombol tidak mengirim pertukaran dua kali.

Referensi: [Firebase Google login](https://firebase.google.com/docs/auth/android/google-signin), [Credential Manager](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation), [Firebase Android setup](https://firebase.google.com/docs/android/setup).
