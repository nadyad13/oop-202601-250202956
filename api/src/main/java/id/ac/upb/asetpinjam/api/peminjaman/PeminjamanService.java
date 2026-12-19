package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.HariTerlambat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Orkestrasi aturan peminjaman: controller hanya memanggil metode di kelas ini.
 *
 * <p>Service memeriksa ketersediaan aset, batas durasi ruang, bentrok, kuota laptop, dan aturan
 * status. Denda dihitung melalui {@link LayananDenda}, sedangkan jadwal diisi ulang dari repository
 * saat aplikasi dimulai.
 */
@Service
public class PeminjamanService {

    private final AsetRepository asetRepository;
    private final PeminjamanRepository repository;
    private final LayananDenda layananDenda;
    private final JadwalPeminjaman jadwal;

    public PeminjamanService(AsetRepository asetRepository, PeminjamanRepository repository,
            LayananDenda layananDenda) {
        this.asetRepository = asetRepository;
        this.repository = repository;
        this.layananDenda = layananDenda;
        this.jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }

    /** Jadwal diisi ulang dari penyimpanan supaya bentrok tetap tercegah setelah restart. */
    @PostConstruct
    public void muatJadwal() {
        repository.semua().forEach(jadwal::tambah);
    }

    public PeminjamanResponse ajukan(PeminjamanRequest request) {
        Aset aset = asetRepository.cariByKode(request.asetKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(request.asetKode()));
        if (!aset.bisaDipinjam()) {
            throw new AsetTidakTersediaException(aset.getKode());
        }
        if (aset instanceof Ruang
                && Duration.between(request.mulai(), request.selesai()).toHours() > Varian.aktif().batasDurasiJam) {
            throw new DurasiMelebihiBatasException(Varian.aktif().batasDurasiJam);
        }

        Peminjam peminjam = new Peminjam(request.peminjamId(), request.namaPeminjam());
        Peminjaman baru = new Peminjaman("PJ-" + UUID.randomUUID(), peminjam, aset,
                request.mulai(), request.selesai());
        jadwal.ajukan(baru); // bentrok dan kuota laptop sesuai aturan pasti
        try {
            repository.simpan(baru);
        } catch (RuntimeException e) {
            jadwal.hapus(baru.getId());
            throw e;
        }
        return PeminjamanResponse.dari(baru);
    }

    public PeminjamanResponse setujui(String id) {
        Peminjaman p = cari(id);
        if (p.getAset() instanceof AlatLab alat
                && alat.getTingkatRisiko() == TingkatRisiko.TINGGI
                && alat.getKondisi() != Kondisi.BAIK) {
            throw new StatusTidakSahException(p.getStatus(), StatusPeminjaman.DISETUJUI);
        }
        return ubahStatus(p, StatusPeminjaman.DISETUJUI);
    }

    public PeminjamanResponse tolak(String id) {
        return ubahStatus(cari(id), StatusPeminjaman.DITOLAK);
    }

    public PeminjamanResponse batalkan(String id) {
        return ubahStatus(cari(id), StatusPeminjaman.DIBATALKAN);
    }

    public PeminjamanResponse terlambat(String id) {
        return ubahStatus(cari(id), StatusPeminjaman.TERLAMBAT);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = cari(id);
        if (!p.getAset().bisaDipinjam()) {
            throw new AsetTidakTersediaException(p.getAset().getKode());
        }
        p.getAset().setStatus(StatusAset.DIPINJAM);
        repository.perbaruiAset(p.getAset());
        return ubahStatus(p, StatusPeminjaman.DIPINJAM);
    }

    public PeminjamanResponse kembalikan(String id, KembalikanRequest request) {
        Peminjaman p = cari(id);
        LocalDateTime kembali = request.waktuKembali() == null ? LocalDateTime.now() : request.waktuKembali();
        int hari = HariTerlambat.dari(p.getSelesai(), kembali);
        if (p.getStatus() == StatusPeminjaman.DIPINJAM && hari > 0) {
            ubahStatus(p, StatusPeminjaman.TERLAMBAT);
        }
        PeminjamanResponse hasil = ubahStatus(p, StatusPeminjaman.DIKEMBALIKAN);
        long denda = layananDenda.hitung(p.getAset(), hari);

        Kondisi kondisi = request.kondisi() == null ? p.getAset().getKondisi() : request.kondisi();
        p.getAset().setKondisi(kondisi);
        p.getAset().setStatus(kondisi == Kondisi.RUSAK_BERAT ? StatusAset.RUSAK : StatusAset.TERSEDIA);
        repository.perbaruiAset(p.getAset());
        return new PeminjamanResponse(hasil.id(), hasil.peminjamId(), hasil.peminjamNama(), hasil.asetKode(),
                hasil.mulai(), hasil.selesai(), hasil.status(), hari, denda, kondisi);
    }

    public PeminjamanResponse cariById(String id) {
        return PeminjamanResponse.dari(cari(id));
    }

    public List<PeminjamanResponse> semua() {
        return repository.semua().stream().map(PeminjamanResponse::dari).toList();
    }

    private Peminjaman cari(String id) {
        return repository.cariById(id)
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
    }

    private PeminjamanResponse ubahStatus(Peminjaman p, StatusPeminjaman status) {
        p.ubahStatus(status);
        repository.perbaruiStatus(p, status);
        return PeminjamanResponse.dari(p);
    }
}
