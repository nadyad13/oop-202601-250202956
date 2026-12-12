package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut tidak boleh null");
        }

        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, atribut);
            case LAPTOP -> buatLaptop(kode, nama, atribut);
            case ALAT_LAB -> buatAlatLab(kode, nama, atribut);
        };
    }

    private static Ruang buatRuang(String kode, String nama, String[] atribut) {
        wajibJumlah(atribut, 1, "RUANG");
        int kapasitas;
        try {
            kapasitas = Integer.parseInt(atribut[0].trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Kapasitas ruang harus berupa angka: " + atribut[0], e);
        }
        return new Ruang(kode, nama, kapasitas);
    }

    private static Laptop buatLaptop(String kode, String nama, String[] atribut) {
        wajibJumlah(atribut, 2, "LAPTOP");
        return new Laptop(kode, nama, atribut[0], atribut[1]);
    }

    private static AlatLab buatAlatLab(String kode, String nama, String[] atribut) {
        wajibJumlah(atribut, 2, "ALAT_LAB");
        TingkatRisiko risiko;
        try {
            risiko = TingkatRisiko.valueOf(atribut[1].trim().toUpperCase());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + atribut[1], e);
        }
        return new AlatLab(kode, nama, atribut[0], risiko);
    }

    private static void wajibJumlah(String[] atribut, int jumlah, String jenis) {
        if (atribut.length != jumlah) {
            throw new IllegalArgumentException(
                    "Jenis " + jenis + " butuh " + jumlah + " atribut, tetapi diberi " + atribut.length);
        }
    }
}
