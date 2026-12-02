package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan saya (docs/asumsi.md A-03 dan A-04):
 * DIAJUKAN tidak dihitung dalam kuota, dan peminjaman yang sudah berakhir
 * (DITOLAK/DIBATALKAN/DIKEMBALIKAN) tidak lagi menempati jadwal.
 */
@Tag("week9")
class KeputusanJadwalTest {

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = TestSupport.peminjam("P-BUDI");

        for (int i = 1; i <= kuota + 1; i++) {
            jadwal.ajukan(pinjam("a" + i, budi, TestSupport.laptop("L-A" + i), 8, 9));
        }

        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void diajukanMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.ajukan(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));

        assertThatThrownBy(() ->
                jadwal.ajukan(pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11)))
                .isInstanceOf(PeminjamanBentrokException.class);
    }

    @Test
    void ditolakDanDibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        Peminjaman ditolak = pinjam("ditolak", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman dibatalkan = pinjam("dibatalkan", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11);
        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        assertThatCode(() ->
                jadwal.ajukan(pinjam("baru", TestSupport.peminjam("P3"), TestSupport.ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(3);
    }

    @Test
    void dikembalikanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        Peminjaman selesai = pinjam("selesai", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        selesai.ubahStatus(StatusPeminjaman.DISETUJUI);
        selesai.ubahStatus(StatusPeminjaman.DIPINJAM);
        selesai.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        jadwal.tambah(selesai);

        assertThatCode(() ->
                jadwal.ajukan(pinjam("baru", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }
}
