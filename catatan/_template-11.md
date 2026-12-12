# Catatan Minggu 11: DAO dan JDBC

## Yang saya kerjakan
Saya mengisi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` memakai `PreparedStatement` dan try-with-resources. `SQLException` saya bungkus jadi `DataAksesException`, dan pembacaan baris aset memakai `AsetFactory`.

## Keputusan desain
Saya tetap memakai satu tabel `aset` dengan kolom khusus jenis yang boleh kosong (lihat `docs/asumsi.md` A-05). Status peminjaman dipulihkan lewat `setStatusDariPenyimpanan` saat dibaca dari database.

## Kendala
Docker di laptop saya belum bisa mengunduh image `postgres:16` karena jaringan, jadi tes DAO saya andalkan lewat CI yang punya service PostgreSQL.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: `JdbcAsetDAO`, `JdbcPeminjamanDAO`, dan pemetaan baris database.
- Prompt utama: "Jelaskan cara aman pakai JDBC dengan PreparedStatement, lalu bantu isi kedua DAO sesuai tugas Minggu 11."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya pakai query terpisah untuk peminjam dan tidak mengubah skema tabel.
- Satu hal yang saya pahami lebih baik sekarang: try-with-resources membuat koneksi dan statement pasti tertutup walau terjadi error.
