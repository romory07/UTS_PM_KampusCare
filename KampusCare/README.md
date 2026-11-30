# KampusCare

Aplikasi Android untuk mencatat temuan fasilitas kampus secara lokal.



## Menjalankan

Buka proyek di Android Studio dengan Android SDK 37 dan JDK 17 atau lebih baru. Sinkronkan Gradle, jalankan `gradlew.bat :app:assembleDebug :app:testDebugUnitTest`, lalu jalankan konfigurasi app pada perangkat Android API 26 atau lebih tinggi. Proyek menggunakan Android Gradle Plugin 9.4.1, Gradle 9.6.0, Room 3.0.3 dan KSP 2.3.12. Dependensi harus tersedia melalui repositori Gradle atau cache.

## Fitur dan struktur

Beranda menampilkan jumlah, daftar memakai RecyclerView, rincian menyediakan ubah dan hapus dengan konfirmasi, dan formulir memvalidasi input. Pengaturan menyimpan urutan melalui SharedPreferences. `MainActivity` mengelola Fragment, `FormActivity` menangani input, `CatatanViewModel` mengelola state dan akses melalui `CatatanRepository`, dan `Data.kt` memuat Entity, DAO, serta Room database. Skema tersimpan di `app/schemas`. Sketsa awal ada di `RANCANGAN.md`.

## Pengujian dan keterbatasan

Build debug dan unit test validasi berhasil pada lingkungan pengembangan. Emulator API 37 digunakan untuk memeriksa formulir kosong, penyimpanan lima catatan melalui formulir, daftar, rincian, penghapusan, urutan, dan data setelah force stop; screenshot tersedia di `bukti/`. Beberapa skenario masih diuji sebagian atau belum diuji menyeluruh. Identitas pengembang masih harus diisi pada aplikasi dan screenshot pengaturan perlu diperbarui. Pengujian yang belum memiliki bukti tidak dianggap lulus.

## Sebelum pengumpulan

- Isi nama, NIM, dan kelas pada `app/src/main/java/id/antasari/p05/kampuscare/MainActivity.kt` (bagian Pengaturan), README, dan rancangan.
- Perbarui screenshot pengaturan setelah identitas diisi.
- Lengkapi pengujian yang masih sebagian atau belum diuji dan catat hasil sebenarnya.
- Buat repository dan unggah source code, konfigurasi Gradle, wrapper, skema Room, README, dan bukti. Jangan sertakan cache, direktori build, atau `local.properties`.
