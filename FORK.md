# openGym Offline (versi ringkas)

Fork dari https://github.com/DuarteSantos8/openGym (AGPL-3.0, lihat LICENSE dan NOTICE.md). Diubah 29 Desember 2026.

- Selalu offline: flavor `offline` (tanpa izin INTERNET) jadi default.
- Dimatikan: berat badan, ukuran tubuh, foto progres, streak/motivasi, Coach, komunitas, integrasi jaringan, jam tangan, video, strength level, tema musiman, check-in gym, pengingat lokasi, jurnal, tools.
- Health Connect: tulis latihan dan kalori, baca detak jantung.
- Dihapus: server deploy, website, MCP, iOS, Wear OS.
- `api/` dipertahankan karena frontend mengimpor kode darinya.

## Build APK
GitHub Actions workflow "APK offline", atau lokal (Node 22, JDK 21, Android SDK):

    cd frontend && npm ci && npm run build:mobile
    cd android && ./gradlew :app:assembleOfflineDebug
