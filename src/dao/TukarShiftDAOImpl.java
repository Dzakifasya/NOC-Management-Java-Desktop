package dao;
import util.KoneksiDB;
import model.TukarShift;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class TukarShiftDAOImpl implements TukarShiftDAOInterface {
public List<TukarShift> ambilSemuaTukarShift() throws SQLException {
        List<TukarShift> daftar = new ArrayList<>();
        String sql = "SELECT ts.*, j.tanggal AS tanggal_jadwal, s.nama_shift, " +
                "pem.nama AS nama_pemohon, peng.nama AS nama_pengganti, setuju.nama AS nama_penyetuju " +
                "FROM tukar_shift ts " +
                "JOIN jadwal_shift j ON ts.id_jadwal = j.id " +
                "JOIN shift s ON j.id_shift = s.id " +
                "JOIN pengguna pem ON ts.id_pemohon = pem.id " +
                "JOIN pengguna peng ON ts.id_pengganti = peng.id " +
                "LEFT JOIN pengguna setuju ON ts.disetujui_oleh = setuju.id " +
                "ORDER BY ts.dibuat DESC, ts.id DESC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TukarShift item = new TukarShift();
                item.setId(rs.getInt("id"));
                item.setIdJadwal(rs.getInt("id_jadwal"));
                item.setTanggalJadwal(rs.getDate("tanggal_jadwal").toLocalDate());
                item.setNamaShift(rs.getString("nama_shift"));
                item.setIdPemohon(rs.getInt("id_pemohon"));
                item.setNamaPemohon(rs.getString("nama_pemohon"));
                item.setIdPengganti(rs.getInt("id_pengganti"));
                item.setNamaPengganti(rs.getString("nama_pengganti"));
                item.setAlasan(rs.getString("alasan"));
                item.setStatus(rs.getString("status"));
                int idPenyetuju = rs.getInt("disetujui_oleh");
                if (!rs.wasNull()) item.setDisetujuiOleh(idPenyetuju);
                item.setNamaPenyetuju(rs.getString("nama_penyetuju"));
                Timestamp dibuat = rs.getTimestamp("dibuat");
                if (dibuat != null) item.setDibuat(dibuat.toLocalDateTime());
                daftar.add(item);
            }
        }
        return daftar;
    }

public void tambahTukarShift(TukarShift tukarShift) throws SQLException {
        String sql = "INSERT INTO tukar_shift (id_jadwal, id_pemohon, id_pengganti, alasan, status) " +
                "VALUES (?, ?, ?, ?, 'diajukan') RETURNING id, dibuat, status";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tukarShift.getIdJadwal());
            ps.setInt(2, tukarShift.getIdPemohon());
            ps.setInt(3, tukarShift.getIdPengganti());
            ps.setString(4, tukarShift.getAlasan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tukarShift.setId(rs.getInt("id"));
                    tukarShift.setStatus(rs.getString("status"));
                    Timestamp dibuat = rs.getTimestamp("dibuat");
                    if (dibuat != null) tukarShift.setDibuat(dibuat.toLocalDateTime());
                }
            }
        }
    }

public void putuskanTukarShift(int idTukarShift, String status, int idPenyetuju) throws SQLException {
        if (!"disetujui".equals(status) && !"ditolak".equals(status)) {
            throw new SQLException("Status keputusan harus 'disetujui' atau 'ditolak'.");
        }
        String sql = "UPDATE tukar_shift SET status = ?, disetujui_oleh = ? " +
                "WHERE id = ? AND status = 'diajukan'";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idPenyetuju);
            ps.setInt(3, idTukarShift);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Permintaan tukar shift tidak ditemukan atau sudah diputuskan.");
            }
        }
    }
}
