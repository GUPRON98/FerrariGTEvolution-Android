# Ferrari GT: Evolution — Android Fullscreen

Port komunitas dari edisi Java ME 480×800 untuk Android. Area permainan memenuhi layar, kontrol sentuh tersedia langsung di dalam game, dan tombol **Cheat** ada di pojok kanan atas.

**[Unduh APK Ferrari GT: Evolution](./Ferrari_GT_Evolution_Native_Fullscreen.apk)** · Android 5.0 ke atas

## Screenshot

<p>
  <img src="screenshots/menu.png" alt="Menu utama Ferrari GT: Evolution dalam mode fullscreen" width="270">
  <img src="screenshots/balapan.png" alt="Hasil balapan Arcade dengan tombol Cheat di pojok kanan atas" width="270">
</p>

## Pembaruan

- Area permainan 480×640 ditampilkan fullscreen dalam orientasi potret. Keypad virtual di bagian bawah disembunyikan.
- Koordinat sentuhan mengikuti ukuran layar. Ketuk pilihan di menu dan sentuh sisi kiri atau kanan mobil untuk berbelok.
- Tombol **Cheat** mengaktifkan kemenangan instan saat balapan. Cheat bawaan untuk uang dan progres tetap aktif otomatis ketika masuk menu utama.
- Memperbaiki crash pada efek sorot keypad di lapisan grafis Android.

## Instalasi

1. Unduh APK dari tautan di atas, lalu buka di Android.
2. Jika Android meminta izin untuk memasang APK, ikuti petunjuk yang muncul.
3. Buka **Ferrari GT**. Untuk mencoba Cheat, mulai **Arcade Race** dan ketuk **Cheat** di pojok kanan atas saat balapan.

Build ini diuji lewat ADB sampai hasil balapan Arcade. Tombol **Cheat** membawa pemain finis di posisi pertama. APK ditandatangani dengan kunci debug yang berbeda dari build awal repo, sehingga Android dapat menolak pembaruan langsung dari build lama.

## Struktur proyek

- `android_project/` berisi pembungkus Android dan implementasi API Java ME untuk grafis, input, audio, dan penyimpanan.
- `j2me_extracted/` berisi bytecode dan data game yang dipakai oleh build.
- `screenshots/` berisi tangkapan layar dari APK ini.

Game aslinya dibuat oleh Gameloft. Proyek ini merupakan port komunitas.
