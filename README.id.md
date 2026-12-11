# NOVA PDF untuk Android

<div align="center">
  <img src="assets/cover.png" width="100%" alt="Portada del proyecto">
</div>

**NOVA PDF** adalah pembaca PDF dan pustaka dokumen Android yang dibuat dengan Kotlin dan Jetpack Compose. Aplikasi ini mengutamakan penggunaan offline: pengguna dapat membuka, membaca, mengatur, dan memberi penanda pada PDF langsung di perangkat tanpa akun dan tanpa mengunggah dokumen ke cloud.

**Bahasa lain:** [English](README.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [हिन्दी](README.hi.md) · [العربية](README.ar.md) · [Français](README.fr.md) · [Português](README.pt.md) · [বাংলা](README.bn.md) · [Русский](README.ru.md) · [اردو](README.ur.md)

## Fitur versi ini

- Impor PDF melalui pemilih file Android dan buka PDF yang dibagikan dari aplikasi lain.
- Render halaman sesuai kebutuhan menggunakan `PdfRenderer` bawaan Android dan zoom dengan gerakan mencubit.
- Pustaka lokal persisten yang menyimpan nama, ukuran, jumlah halaman, waktu terakhir dibuka, dan progres membaca.
- Mengubah **nama tampilan di dalam NOVA PDF** dari menu dokumen. Nama disimpan di Room dan tetap ada setelah aplikasi dimulai ulang; file asli tidak diganti nama atau diubah.
- Favorit, pencarian berdasarkan nama, penanda halaman, catatan pribadi, dan melanjutkan dari halaman terakhir.
- Pencarian teks dalam PDF pada Android 15 (API 35) atau yang lebih baru.
- Membuat PDF baru dari satu atau beberapa gambar dan membagikan PDF melalui Android.
- Tema terang, gelap, dan mengikuti sistem.
- 11 bahasa: Spanyol, Inggris, Mandarin Sederhana, Hindi, Arab, Prancis, Portugis, Bengali, Rusia, Urdu, dan Indonesia; bahasa sistem juga tersedia.
- PDF tidak diunggah ke server oleh aplikasi ini.

## Status proyek

Repositori ini berisi tahap pertama aplikasi. **Belum semua persyaratan spesifikasi awal diimplementasikan.** Menggambar dan menyorot halaman, menyematkan anotasi ke PDF, OCR, pemindai kamera, menggabungkan/memisahkan/mengompres PDF, mengurutkan ulang halaman, mengedit formulir, dan tanda tangan belum tersedia pada versi ini.

Build dan pengujian pada perangkat Android fisik belum dilakukan di lingkungan pengembangan saat ini. Validasi pada emulator dan perangkat diperlukan sebelum rilis.

## Teknologi dan persyaratan

Kotlin, Jetpack Compose, Material 3, MVVM, Navigation Compose, Room, DataStore, Android Storage Access Framework, `PdfRenderer`, `PdfDocument`, dan AndroidX AppCompat. Memerlukan Android Studio, JDK 17, Android SDK Platform 37, dan Android 8.0 (API 26) atau lebih baru. Internet diperlukan untuk sinkronisasi Gradle pertama.

## Membuka dan menjalankan

Buka folder `NovaPDF` yang berisi `settings.gradle.kts` di Android Studio, pasang Android SDK Platform 37 bila diminta, tunggu sinkronisasi Gradle, lalu jalankan konfigurasi `app`. Di Windows, buat APK debug dengan:

```bat
gradlew.bat assembleDebug
```

Untuk membuat AAB, jalankan `gradlew.bat bundleRelease` dan atur penandatanganan release dengan aman sebelum distribusi.

## Mengimpor, menyimpan, dan mengganti nama PDF

Pilih **Open a PDF** atau **Import** pada pemilih Android. Jika penyedia file memberikan izin URI permanen, aplikasi menyimpannya; PDF yang dibagikan dengan izin sementara disalin ke penyimpanan privat aplikasi. Untuk mengubah nama yang terlihat di pustaka, buka menu tiga titik pada dokumen lalu pilih **Rename**. Nama baru disimpan di NOVA PDF, tetapi nama file asli tidak berubah. **Remove from library** hanya menghapus catatan aplikasi. Salinan privat dihapus saat data aplikasi dihapus atau aplikasi dicopot.

## Privasi dan pengujian

Tidak perlu akun, izin penyimpanan umum, atau izin Internet. PDF diproses di perangkat. Tersedia pengujian unit untuk normalisasi nama: `gradlew.bat test`. Pengujian Compose memerlukan emulator atau perangkat: `gradlew.bat connectedAndroidTest`. Lihat [ARCHITECTURE.md](ARCHITECTURE.md) dan [ROADMAP.md](ROADMAP.md). Lisensi open-source proyek belum dipilih.
