# Catatan Minggu 9: Exception Handling

## Yang saya kerjakan
Saya melengkapi tiga exception domain agar pesannya jelas, lalu mengisi `Peminjaman.ubahStatus` sesuai aturan perpindahan status. Saya juga mengisi `JadwalPeminjaman.ajukan` untuk mengecek bentrok dan kuota laptop sebelum menambah jadwal.

## Keputusan desain
- DIAJUKAN tidak dihitung dalam kuota karena belum disetujui. Kuota hanya untuk laptop berstatus DISETUJUI atau DIPINJAM.
- DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak menempati jadwal, jadi slot waktunya bisa dipakai lagi.
Alasan ada di `docs/asumsi.md` A-03 dan A-04. Tesnya ada di `mahasiswa/KeputusanJadwalTest.java`.

## Kendala
Saya sempat bingung urutan pengecekan di `ajukan`. Akhirnya saya ikuti alur diagram: cek bentrok dulu, lalu kuota, baru tambahkan. Jadi kalau gagal, jadwal tetap tidak berubah.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: pesan exception, `ubahStatus`, `ajukan`, dan tes keputusan.
- Prompt utama: Pesan exception jelas, `ajukan` cek bentrok lalu kuota.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya sesuaikan pesan exception agar memuat kode aset, id peminjam, dan angka kuota. Saya juga memilih sendiri aturan DIAJUKAN dan status akhir.
- Satu hal yang saya pahami lebih baik sekarang: validasi harus selesai sebelum objek diubah, supaya status dan jadwal tetap konsisten saat terjadi kegagalan.
