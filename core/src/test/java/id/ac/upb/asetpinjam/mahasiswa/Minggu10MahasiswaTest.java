package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk Minggu 10: Factory, Strategy, dan keputusan di
 * docs/asumsi.md (A-01 batas bentrok dan A-02 denda progresif).
 */
@Tag("week10")
class Minggu10MahasiswaTest {

    private static final long TARIF = Varian.aktif().dendaPerHari;

    @Test
    void factoryMembuatRuangDenganKapasitas() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "80");

        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(80);
    }

    @Test
    void factoryMembuatLaptopDenganAtributLengkap() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i7/32GB", "INV-7");

        assertThat(a).isInstanceOf(Laptop.class);
        assertThat(((Laptop) a).getSpesifikasi()).isEqualTo("i7/32GB");
        assertThat(((Laptop) a).getNomorInventaris()).isEqualTo("INV-7");
    }

    @Test
    void factoryMembuatAlatLabDanMembacaRisiko() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Mikroskop", "Lab Fisika", " tinggi ");

        assertThat(a).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) a).getLaboratorium()).isEqualTo("Lab Fisika");
        assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void factoryMenolakJumlahAtributSalah() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "L", "hanya-satu"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "A", "Lab"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakKapasitasBukanAngka() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "delapan puluh"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakKapasitasTidakPositif() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakTingkatRisikoTidakDikenal() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "A", "Lab", "SANGAT-TINGGI"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X-1", "X"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkan() {
        Aset a = new Ruang("R-1", "Aula", 10);

        long hasil = new LayananDenda((aset, hari) -> 42L).hitung(a, 3);

        assertThat(hasil).isEqualTo(42L);
    }

    @Test
    void layananDendaBisaGantiStrategiTanpaUbahKelas() {
        Aset a = new Ruang("R-1", "Aula", 10);

        assertThat(new LayananDenda(new DendaFlat()).hitung(a, 3))
                .isEqualTo(a.hitungDenda(3));
        assertThat(new LayananDenda(new DendaProgresif()).hitung(a, 30))
                .isGreaterThan(a.hitungDenda(30));
    }

    @Test
    void dendaFlatSesuaiTarifVarianDanMultiplier() {
        assertThat(new DendaFlat().hitung(new Ruang("R-1", "Aula", 10), 2)).isEqualTo(2 * TARIF);
        assertThat(new DendaFlat().hitung(TestSupport.laptop("L-1"), 2)).isEqualTo(4 * TARIF);
        assertThat(new DendaFlat().hitung(
                new AlatLab("T-1", "Mikroskop", "Lab", TingkatRisiko.RENDAH), 2)).isEqualTo(8 * TARIF);
    }

    @Test
    void dendaProgresifMulaiNaikSetelahHariKetujuh() {
        Aset a = new Ruang("R-1", "Aula", 10);
        DendaProgresif progresif = new DendaProgresif();

        assertThat(progresif.hitung(a, 7)).isEqualTo(a.hitungDenda(7));
        assertThat(progresif.hitung(a, 8)).isGreaterThan(progresif.hitung(a, 7));
        assertThat(progresif.hitung(a, 30)).isGreaterThan(new DendaFlat().hitung(a, 30));
    }

    @Test
    void dendaMenolakHariNegatif() {
        assertThatThrownBy(() -> new Ruang("R-1", "Aula", 10).hitungDenda(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void batasBentrokBersentuhanTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(TestSupport.pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));

        Peminjaman baru = TestSupport.pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 11, 13);

        assertThat(jadwal.bentrok(baru)).as("A-01: rentang setengah terbuka").isFalse();
    }

    @Test
    void tumpangTindihSedikitTetapBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(TestSupport.pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));

        Peminjaman baru = TestSupport.pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 10, 12);

        assertThat(jadwal.bentrok(baru)).isTrue();
    }
}

