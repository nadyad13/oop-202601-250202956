# Catatan Minggu 15: Ulasan Sejawat dan Dokumentasi

## Yang saya kerjakan
Saya menambah dokumentasi cara menjalankan aplikasi di README, JavaDoc pada kelas API utama, dan anotasi OpenAPI untuk endpoint aset, peminjaman, dan laporan. Saya juga menyiapkan catatan ini dan mengecek ulang rubrik ulasan sejawat. Saya sudah membuat Pull Request (PR) #1 dari branch minggu-15 menuju main di repositori saya sendiri. Ulasan dua PR teman masih menunggu penugasan dari dosen.

## Keputusan desain
Dokumentasi memakai bahasa Indonesia dan contoh perintah PowerShell serta Bash. OpenAPI memakai `springdoc` yang sudah ada, tanpa menambah dependensi baru. Saya tidak mengubah logika bisnis atau kontrak dosen; perubahan hanya dokumentasi dan anotasi.

## Kendala
Kendala yang saya hadapi adalah memahami bagian dokumentasi yang perlu ditambahkan dan menyesuaikannya dengan struktur proyek yang sudah ada. Saya juga perlu memastikan penjelasan pada README, JavaDoc, dan anotasi OpenAPI sesuai dengan fungsi masing-masing serta tidak mengubah logika program.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: draf README, JavaDoc, dan anotasi OpenAPI.
- Prompt utama: "Bantu rapikan README dan JavaDoc API ini. Jelaskan cara menjalankan aplikasinya dan lengkapi dokumentasi Swagger tanpa mengubah logika."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya tolak dependensi dan perubahan kontrak yang diusulkan karena `springdoc` sudah tersedia dan kontrak dosen harus utuh; saya cek sendiri isi Swagger dan perintah menjalankan aplikasi.
- Satu hal yang saya pahami lebih baik sekarang: dokumentasi yang baik harus menjelaskan cara menjalankan aplikasi dan makna setiap endpoint, bukan hanya daftar URL.
