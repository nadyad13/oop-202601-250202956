package id.ac.upb.asetpinjam.exception;

/** Minggu 9: jadwal peminjaman bentrok. Pesan menyebut aset yang bentrok. */
public class PeminjamanBentrokException extends AsetPinjamException {

    /** Pesan umum untuk pemakaian tanpa data aset. */
    public PeminjamanBentrokException() {
        super("Jadwal peminjaman bentrok dengan peminjaman lain pada aset yang sama.");
    }

    /** Pesan menyebut kode aset yang membuat jadwal bentrok. */
    public PeminjamanBentrokException(String kodeAset) {
        super("Jadwal bentrok: aset " + kodeAset
                + " sudah dipinjam pada rentang waktu yang tumpang tindih.");
    }
}
