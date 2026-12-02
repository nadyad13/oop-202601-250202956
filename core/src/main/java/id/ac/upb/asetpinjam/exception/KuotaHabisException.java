package id.ac.upb.asetpinjam.exception;

/** Minggu 9: kuota peminjaman peminjam sudah habis. Pesan menyebut peminjam dan kuotanya. */
public class KuotaHabisException extends AsetPinjamException {

    /** Pesan umum untuk pemakaian tanpa data peminjam. */
    public KuotaHabisException() {
        super("Kuota peminjaman laptop peminjam sudah habis.");
    }

    /** Pesan menyebut id peminjam dan batas kuota laptop yang berlaku. */
    public KuotaHabisException(String idPeminjam, int kuota) {
        super("Kuota laptop habis: peminjam " + idPeminjam
                + " sudah memegang " + kuota + " laptop aktif (batas kuota " + kuota + ").");
    }
}
