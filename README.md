# Praktikum OOP 202601: Aset-Pinjam

Repositori template mata kuliah Object Oriented Programming, Universitas Putra Bangsa, semester 202601.
Studi kasus: **Aset-Pinjam**, sistem peminjaman ruang, laptop, dan alat laboratorium kampus.
Semua tugas dikerjakan **individu**, bertahap selama 16 pertemuan pada satu proyek yang sama.

## Mulai dari sini

1. **Fork** repositori ini, ganti nama menjadi `oop-202601-<nim>`, lalu clone.
2. Tambahkan repositori dosen sebagai `upstream` (`git remote add upstream <url-repo-dosen>`).
   Tiap minggu: `git fetch upstream` lalu `git merge upstream/main` untuk mendapat tes dan dokumen baru.
3. Isi **`core/src/main/resources/mahasiswa.properties`** dengan NIM dan nama Anda.
   NIM menentukan varian aturan Anda (lihat [docs/varian.md](docs/varian.md)). Tes akan gagal sampai diisi.
4. Pasang JDK 21 dan Maven. Cek dengan `java -version` dan `mvn -v`.
5. Baca [docs/kebijakan-ai.md](docs/kebijakan-ai.md) sebelum mengerjakan apa pun.
6. Kerjakan minggu aktif: baca `docs/minggu-NN.md`, lengkapi bagian bertanda `TODO`, jalankan tes.

```bash
# Linux/macOS/Git Bash
bash scripts/uji.sh       # jalankan tes minggu 1 sampai minggu aktif
# Windows PowerShell
.\scripts\uji.ps1
```

`minggu-aktif.txt` diatur dosen dan ikut terbarui lewat `upstream`. Tes minggu yang belum aktif tidak dijalankan.

## Cara menjalankan aplikasi

### Prasyarat

- JDK 21
- Maven 3.9+
- Docker Desktop (opsional, untuk menjalankan API + PostgreSQL dengan mudah)

### Menjalankan tes

```bash
# Linux/macOS/Git Bash
bash scripts/uji.sh

# Windows PowerShell
.\scripts\uji.ps1
```

Skrip hanya menjalankan tes sampai minggu yang tercatat di `minggu-aktif.txt`.

### Menjalankan API (mode memori, tanpa database)

Mode default memakai repository in-memory. Cocok untuk mencoba endpoint cepat tanpa PostgreSQL.

```bash
# dari root proyek
mvn -q install -DskipTests   # pasang modul core ke ~/.m2 bila belum ada
mvn -pl api spring-boot:run
```

API berjalan di `http://localhost:8080`.

### Menjalankan API + PostgreSQL dengan Docker Compose

Ini cara paling mudah untuk mode JDBC.

1. Salin `.env.example` menjadi `.env`, lalu isi `DB_PASSWORD`.
2. Jalankan:

```bash
docker compose up --build
```

Perintah ini menyalakan PostgreSQL, memuat `sql/schema.sql` dan `sql/seed.sql`, lalu menjalankan API dengan profil `jdbc`.

### Menjalankan API dengan profil JDBC secara lokal

1. Jalankan PostgreSQL lokal dan siapkan database `asetpinjam`.
2. Atur variabel lingkungan `DB_URL`, `DB_USER`, dan `DB_PASSWORD` (lihat `.env.example`).
3. Jalankan:

```bash
# Linux/macOS/Git Bash
export SPRING_PROFILES_ACTIVE=jdbc
mvn -pl api spring-boot:run

# Windows PowerShell
$env:SPRING_PROFILES_ACTIVE="jdbc"
mvn -pl api spring-boot:run
```

Jika `mvn -pl api spring-boot:run` gagal mencari `asetpinjam-core`, jalankan `mvn -q install -DskipTests` dari root proyek lebih dulu.

### Dokumentasi API (OpenAPI/Swagger)

Saat aplikasi berjalan, dokumentasi tersedia di:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### Contoh endpoint utama

- `POST /api/aset` - membuat aset
- `GET /api/aset` - daftar aset
- `GET /api/aset/{kode}` - detail aset
- `PATCH /api/aset/{kode}` - ubah aset
- `DELETE /api/aset/{kode}` - hapus aset
- `POST /api/peminjaman` - ajukan peminjaman
- `POST /api/peminjaman/{id}/setujui|tolak|batalkan|pinjam|terlambat|kembalikan` - ubah status peminjaman
- `GET /api/laporan/aset-per-jenis` - laporan aset per jenis
- `GET /api/laporan/peminjaman-per-jenis` - laporan peminjaman per jenis
- `GET /api/laporan/peminjaman-per-periode?dari=...&sampai=...` - laporan peminjaman per periode

## Panduan lengkap dari nol

Jika Anda membutuhkan panduan langkah demi langkah mulai dari instalasi JDK 21, Maven, Git, Docker, PostgreSQL, JDBC, Spring Boot, hingga persiapan UAS, buka **[docs/panduan/README.md](docs/panduan/README.md)**. Seluruh proyek ini dikerjakan secara **individu** dari awal hingga akhir (bukan tugas kelompok).

## Struktur

```
core/                   modul Java biasa: minggu 1 sampai 11 (model, jadwal, denda, factory, dao)
api/                    modul Spring Boot: minggu 12 sampai 15 (REST API)
sql/                    skema dan data awal PostgreSQL
docs/                   panduan mingguan, aturan bisnis, asumsi, UML, template
catatan/                catatan-ai dan refleksi per minggu (milik Anda)
scripts/                pembantu menjalankan tes
minggu-aktif.txt        minggu yang sedang berlaku (diatur dosen)
```

Folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` adalah **milik Anda** untuk tes buatan sendiri.

## Cara kerja tiap minggu

1. Baca `docs/minggu-NN.md`.
2. Kerjakan `TODO` pada kode. Kelas yang bertanda **DISEDIAKAN dosen** jangan diubah.
3. Jalankan tes. Tes terbuka hanya menguji kasus yang jelas. Tes tersembunyi dosen (di UTS dan UAS) menguji lebih banyak.
4. Isi `catatan/minggu-NN.md` (salin dari `catatan/_template.md`), termasuk bagian pemakaian AI.
5. Commit dengan format `minggu-NN: ringkasan singkat`, lalu push. Bukti penilaian adalah CI hijau.

## Aturan penting

- Kerja individu. Berdiskusi boleh, menyalin kode tidak. Kode yang mirip akan ditandai otomatis.
- **AI boleh dipakai untuk tugas mingguan dengan pengungkapan** (lihat kebijakan). Kuis, UTS, dan change request UAS tanpa AI.
- Anda harus mampu menjelaskan setiap baris kode yang Anda kumpulkan. Sebagian mahasiswa akan diminta menjelaskan langsung.
- Kata sandi dan kredensial tidak boleh masuk ke repo. Gunakan `.env` (sudah di `.gitignore`).
- Aturan bisnis yang sengaja tidak dijelaskan dosen: putuskan sendiri dan catat di [docs/asumsi.md](docs/asumsi.md).

## Penilaian

| Komponen | Bobot |
|---|---|
| Praktikum (dinilai otomatis oleh CI) | 34% |
| Tugas (kuis tanpa AI, laporan) | 27% |
| Partisipatif | 5% |
| UTS (tertulis 7% + coding di lab 7%) | 14% |
| UAS (demo 10% + change request di lab 10%) | 20% |

Rincian per minggu ada di RPS dan matriks penilaian.

## Referensi

Liang, *Introduction to Java Programming and Data Structures*; Horstmann, *Core Java Vol. I*; Schildt, *Java: The Complete Reference*;
Spring Boot Reference Documentation; JUnit 5 User Guide; PostgreSQL Documentation.
