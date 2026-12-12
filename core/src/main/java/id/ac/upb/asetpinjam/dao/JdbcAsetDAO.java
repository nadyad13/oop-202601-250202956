package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. WAJIB PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database gunakan AsetFactory (minggu 10).
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String KOLOM =
            "kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
            + "nomor_inventaris, laboratorium, tingkat_risiko";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        String sql = "INSERT INTO aset (" + KOLOM + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiKolom(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        String sql = "SELECT " + KOLOM + " FROM aset WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(dariBaris(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = "SELECT " + KOLOM + " FROM aset ORDER BY kode";
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua aset", e);
        }
        return hasil;
    }

    @Override
    public void perbarui(Aset aset) {
        String sql = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM aset WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    private static Aset dariBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));

        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama,
                    String.valueOf(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }

    private static void isiKolom(PreparedStatement ps, Aset aset) throws SQLException {
        ps.setString(1, aset.getKode());
        ps.setString(2, aset.getNama());
        ps.setString(3, aset.getJenis().name());
        ps.setString(4, aset.getStatus().name());
        ps.setString(5, aset.getKondisi().name());

        Integer kapasitas = null;
        String spesifikasi = null;
        String nomorInventaris = null;
        String laboratorium = null;
        String risiko = null;
        if (aset instanceof Ruang r) {
            kapasitas = r.getKapasitas();
        } else if (aset instanceof Laptop l) {
            spesifikasi = l.getSpesifikasi();
            nomorInventaris = l.getNomorInventaris();
        } else if (aset instanceof AlatLab a) {
            laboratorium = a.getLaboratorium();
            risiko = a.getTingkatRisiko().name();
        }

        if (kapasitas == null) {
            ps.setNull(6, Types.INTEGER);
        } else {
            ps.setInt(6, kapasitas);
        }
        ps.setString(7, spesifikasi);
        ps.setString(8, nomorInventaris);
        ps.setString(9, laboratorium);
        ps.setString(10, risiko);
    }
}
