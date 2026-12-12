# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya mengisi `AsetFactory.buat` untuk membuat Ruang, Laptop, dan Alat Lab dari jenis dan atributnya. Saya juga membuat `LayananDenda` menerima `AturanDenda` lewat konstruktor. Setelah itu saya menulis tes sendiri untuk factory, strategi denda, dan keputusan di `docs/asumsi.md`.

## Keputusan desain
Factory menolak jenis null, jumlah atribut salah, kapasitas bukan angka atau tidak positif, dan tingkat risiko yang tidak dikenal. Alasan keputusan bisnis ada di `docs/asumsi.md` A-01 dan A-02.

## Kendala
Saya sempat bingung memisahkan validasi di factory dan di kelas model. Akhirnya jumlah atribut dicek di factory, sedangkan isi atribut tetap dicek di konstruktor tiap kelas.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: `AsetFactory.buat`, `LayananDenda`, dan kerangka tes.
- Prompt utama: "Jelaskan singkat pola Factory dan Strategy, lalu kode ini apa"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya rapikan sendiri pesan error dan memilih tes yang menurut saya paling penting.
- Satu hal yang saya pahami lebih baik sekarang: validasi di satu pintu factory membuat pembuatan aset lebih konsisten.
