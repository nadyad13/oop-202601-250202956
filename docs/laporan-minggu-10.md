# Laporan Singkat Minggu 10: Design Pattern dan Testing

## 1. Tujuan dan ruang lingkup
Minggu ini saya menerapkan pola **Factory** pada `AsetFactory.buat` dan pola **Strategy** pada `LayananDenda`. Saya juga menulis unit test sendiri di folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` untuk mengawal aturan bisnis dan keputusan di `docs/asumsi.md`.

## 2. Desain
- `AsetFactory.buat(JenisAset, kode, nama, atribut...)` menjadi satu pintu pembuatan `Ruang`, `Laptop`, dan `AlatLab`. Jumlah dan isi atribut divalidasi di satu tempat agar pemakaian di DAO dan service nanti konsisten.
- `LayananDenda` menyimpan `AturanDenda` di field final dan hanya mendelegasikan perhitungan. Strategi bisa diganti (`DendaFlat` atau `DendaProgresif`) tanpa mengubah kelas ini.

## 3. Hasil
`.\scripts\uji.ps1 -Minggu 10` lulus: 82 tes hijau, termasuk 16 tes baru di `Minggu10MahasiswaTest`. Tautan commit menyusul setelah di-commit.

## 4. Keputusan dan asumsi
Keputusan bisnis ada di `docs/asumsi.md` A-01 (batas bentrok) dan A-02 (denda progresif). Tes yang saya anggap paling penting:
- Tes penolakan factory, karena factory adalah pintu masuk data aset. Kalau validasinya bocor, objek tidak valid bisa menyebar ke jadwal dan denda.
- Tes `LayananDenda` null dan ganti strategi, karena membuktikan pola Strategy benar-benar bisa ditukar tanpa mengubah kelas.
- Tes tarif denda per jenis, untuk memastikan tarif varian NIM dan multiplier tidak tertukar.
- Tes batas bentrok A-01, karena salah tafsir batas waktu langsung memengaruhi pengajuan yang sah.

## 5. Manfaat testing yang saya rasakan
Menulis tes membuat saya lebih berani mengubah kode. Waktu factory saya ubah, tes langsung memberi tahu bagian mana yang rusak. Saya juga jadi terbiasa memikirkan kasus batas seperti kapasitas nol, jenis null, dan bentrok tepat di batas waktu sebelum menulis kode.

## 6. Refleksi
Kalau mengulang, saya akan menulis tes lebih dulu sebelum implementasi agar keputusan desain langsung teruji, bukan menyesuaikan tes setelah kode jadi.
