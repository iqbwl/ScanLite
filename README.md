# ScanLite

Aplikasi pemindai QR Code dan Barcode modern untuk Android menggunakan **Kotlin**, **Jetpack Compose (Material 3)**, **CameraX**, **Google ML Kit Barcode Scanning**, dan **Room Database**.

## Fitur Utama

1. **Live Camera Scanner**:
   - Preview kamera penuh menggunakan CameraX (`PreviewView` + `ImageAnalysis`).
   - Kotak panduan scan interaktif di tengah layar lengkap dengan animasi garis laser.
   - Tombol **Flash (Senter)** dengan deteksi otomatis ketersediaan lampu flash perangkat.
   - Tombol **Galeri** menggunakan Android Photo Picker (`PickVisualMedia`) untuk memindai QR Code/Barcode dari gambar yang tersimpan.
2. **Bottom Sheet Hasil Scan**:
   - Otomatis menjeda pemindaian dan menampilkan hasil teks beserta format barcode dalam Material 3 `ModalBottomSheet`.
   - Tombol **Salin Teks** ke clipboard sistem.
   - Tombol **Buka Link** yang tampil otomatis apabila hasil scan berupa URL web valid.
3. **Riwayat Scan (Room Database)**:
   - Tersimpan otomatis secara lokal dengan fitur pencarian, lihat detail, salin cepat, hapus per item (dengan *Undo*), dan hapus semua dengan dialog konfirmasi.
   - **Ekspor ke CSV** sesuai standar RFC-4180 (dengan UTF-8 BOM untuk Excel/Google Sheets), mendukung penyimpanan langsung ke perangkat (Storage Access Framework) maupun berbagi lewat `FileProvider`.

## Cara Menjalankan Proyek

1. Buka folder proyek ini menggunakan **Android Studio** (versi Ladybug 2024.2 atau lebih baru, JDK 17).
2. Tunggu proses **Gradle Sync** selesai (Android Studio akan otomatis mengunduh Gradle 8.11.1 dan semua dependensi di `gradle/libs.versions.toml`).
3. Jalankan pada perangkat Android fisik (`minSdk 24` / Android 7.0+) atau emulator dengan kamera aktif.
