package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman p) {
        String sql = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getPeminjam().id());
            ps.setString(3, p.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(p.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(p.getSelesai()));
            ps.setString(6, p.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + p.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return cari(id);
    }

    private Optional<Peminjaman> cari(String id) {
        String sql = "SELECT p.peminjam_id, m.nama AS peminjam_nama, p.aset_kode, p.mulai, p.selesai, p.status "
                + "FROM peminjaman p JOIN peminjam m ON m.id = p.peminjam_id WHERE p.id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Optional<Aset> aset = asetDao.cariByKode(rs.getString("aset_kode"));
                if (aset.isEmpty()) {
                    return Optional.empty();
                }
                Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
                Peminjaman p = new Peminjaman(id, peminjam, aset.get(),
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime());
                p.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                return Optional.of(p);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}
