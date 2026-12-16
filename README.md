# Ferrari GT: Evolution — Native Android Port

Porting native Android dari game J2ME **Ferrari GT: Evolution** (Gameloft, 2008) menggunakan wrapper `javax.microedition.*` ringan ke Android Canvas/MediaPlayer/AudioTrack.

## Download APK
- **[Ferrari_GT_Evolution_Native_Fullscreen.apk](./Ferrari_GT_Evolution_Native_Fullscreen.apk)** (`com.gameloft.ferrarigt`, minSdk 21, targetSdk 33)

## Fitur & Perbaikan
- **Fullscreen Portrait (No Controller Overlay)**: Layar game di-crop bersih ke area utama (`480x640`) tanpa tombol virtual atau keypad bawaan di bagian bawah.
- **ART Resource Loader Fix**: Patch bytecode pada `b.class` dan `e.class` agar `getResourceAsStream()` memakai classloader aplikasi (bukan `BootClassLoader` dari `java.lang.String`).
- **Anti-ANR Offscreen Render Thread**: Proses `doPaint` dijalankan di background render thread (`J2MERender`) sehingga UI thread tetap responsif.
- **Auto-Enable Built-in Cheats**:
  - `CHEAT ENABLED` aktif otomatis saat masuk menu utama.
  - Cash otomatis `10.000.000`.
  - Progress `100%` dan seluruh mobil/event terbuka.

## Struktur Project
- `android_project/` — Source Java wrapper MIDP/LCDUI, `MainActivity.java`, `AndroidManifest.xml`, dan `res/`.
- `j2me_extracted/` — Bytecode J2ME yang sudah di-patch beserta seluruh aset game.
- `Ferrari_GT_Evolution_Native_Fullscreen.apk` — APK siap pasang (signed).
