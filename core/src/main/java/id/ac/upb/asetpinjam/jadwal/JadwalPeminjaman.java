package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    /** Status akhir yang tidak lagi menempati jadwal (docs/asumsi.md A-04). */
    private static final Set<StatusPeminjaman> STATUS_AKHIR = Set.of(
            StatusPeminjaman.DITOLAK, StatusPeminjaman.DIBATALKAN, StatusPeminjaman.DIKEMBALIKAN);

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Batas waktu diperlakukan sebagai rentang setengah terbuka: selesai sama dengan mulai
     * dianggap TIDAK bentrok (docs/asumsi.md A-01).
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman yang diperiksa tidak boleh null");
        }
        String kodeAset = baru.getAset().getKode();
        return daftar.stream()
                .filter(JadwalPeminjaman::menempatiJadwal)
                .anyMatch(lama -> lama.getAset().getKode().equals(kodeAset) && tumpangTindih(lama, baru));
    }

    /**
     * Peminjaman yang sudah selesai (DITOLAK, DIBATALKAN, DIKEMBALIKAN) tidak lagi
     * menempati jadwal, sehingga tidak boleh menghalangi pengajuan baru pada aset yang sama.
     */
    private static boolean menempatiJadwal(Peminjaman p) {
        return !STATUS_AKHIR.contains(p.getStatus());
    }

    /** Dua rentang [mulai, selesai) tumpang tindih jika saling memotong, bukan hanya bersentuhan. */
    private static boolean tumpangTindih(Peminjaman a, Peminjaman b) {
        return a.getMulai().isBefore(b.getSelesai()) && b.getMulai().isBefore(a.getSelesai());
    }

    /** Semua peminjaman, diurutkan menaik menurut waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        return daftar.stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId))
                .toList();
    }

    /** Peminjaman dikelompokkan menurut kode aset, urutan kunci mengikuti urutan penambahan. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream().collect(Collectors.groupingBy(
                p -> p.getAset().getKode(),
                LinkedHashMap::new,
                Collectors.toList()));
    }

    /** Hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Periksa lalu tambahkan. Bentrok: {@link PeminjamanBentrokException}. Peminjam sudah memegang
     * {@link #kuotaLaptop()} laptop aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi:
     * {@link KuotaHabisException}. Daftar tidak berubah bila pengajuan ditolak.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset() instanceof Laptop && laptopAktifPeminjam(baru) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }
        daftar.add(baru);
    }

    /** Jumlah laptop aktif milik peminjam yang sama; DIAJUKAN tidak dihitung (docs/asumsi.md A-03). */
    private long laptopAktifPeminjam(Peminjaman baru) {
        return daftar.stream()
                .filter(p -> p.getAset() instanceof Laptop)
                .filter(p -> p.getPeminjam().id().equals(baru.getPeminjam().id()))
                .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                        || p.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
    }
}
