package dao;

import model.JadwalShift;
import util.KoneksiDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JadwalShiftDAOImpl implements JadwalShiftDAOInterface {

    private JadwalShift mapRow(ResultSet rs) throws SQLException {
        JadwalShift j = new JadwalShift();
        j.setId(rs.getInt("id"));
        j.setTanggal(rs.getDate("tanggal").toLocalDate());
        j.setIdPengguna(rs.getInt("id_pengguna"));
        j.setIdShift(rs.getInt("id_shift"));
        j.setNamaPengguna(rs.getString("nama_pengguna"));
        j.setNamaShift(rs.getString("nama_shift"));
        try {
            j.setPeranPengguna(rs.getString("peran"));
        } catch (SQLException ignored) {
        }
        try {
            j.setStatusPegawai(rs.getString("status_pegawai"));
        } catch (SQLException ignored) {
        }
        return j;
    }

    @Override
    public List<JadwalShift> ambilSemuaJadwal() throws SQLException {
        List<JadwalShift> daftar = new ArrayList<>();
        String sql =
                "SELECT j.*, p.nama AS nama_pengguna, p.peran, p.status_pegawai, s.nama_shift " +
                        "FROM jadwal_shift j " +
                        "JOIN pengguna p ON j.id_pengguna = p.id " +
                        "JOIN shift s ON j.id_shift = s.id " +
                        "ORDER BY j.tanggal DESC, s.id ASC, p.nama ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    @Override
    public List<JadwalShift> ambilJadwalByTanggal(LocalDate tanggal) throws SQLException {
        List<JadwalShift> daftar = new ArrayList<>();
        String sql =
                "SELECT j.*, p.nama AS nama_pengguna, p.peran, p.status_pegawai, s.nama_shift " +
                        "FROM jadwal_shift j " +
                        "JOIN pengguna p ON j.id_pengguna = p.id " +
                        "JOIN shift s ON j.id_shift = s.id " +
                        "WHERE j.tanggal = ? " +
                        "ORDER BY s.id ASC, CASE WHEN p.peran IN ('lead_noc', 'noc') THEN 1 ELSE 2 END, p.nama ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
            }
        }
        return daftar;
    }

    @Override
    public List<JadwalShift> ambilPetugasSedangBertugas() throws SQLException {
        List<JadwalShift> daftar = new ArrayList<>();
        String sql =
                "WITH waktu_aktif AS ( " +
                        "    SELECT " +
                        "        CASE WHEN CURRENT_TIME < TIME '07:00:00' THEN CURRENT_DATE - INTERVAL '1 day' ELSE CURRENT_DATE END::date AS tgl_jadwal, " +
                        "        CASE " +
                        "            WHEN CURRENT_TIME >= TIME '07:00:00' AND CURRENT_TIME < TIME '15:00:00' THEN 1 " +
                        "            WHEN CURRENT_TIME >= TIME '15:00:00' AND CURRENT_TIME < TIME '23:00:00' THEN 2 " +
                        "            ELSE 3 " +
                        "        END AS id_shift_aktif " +
                        ") " +
                        "SELECT j.*, p.nama AS nama_pengguna, p.peran, p.status_pegawai, s.nama_shift " +
                        "FROM jadwal_shift j " +
                        "JOIN waktu_aktif w ON j.tanggal = w.tgl_jadwal AND j.id_shift = w.id_shift_aktif " +
                        "JOIN pengguna p ON j.id_pengguna = p.id " +
                        "JOIN shift s ON j.id_shift = s.id " +
                        "WHERE p.status_akun = 'aktif' " +
                        "ORDER BY CASE WHEN p.peran IN ('lead_noc', 'noc') THEN 1 ELSE 2 END, p.nama ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    @Override
    public void tambahJadwal(LocalDate tanggal, int idPengguna, int idShift) throws SQLException {
        String sql =
                "INSERT INTO jadwal_shift (tanggal, id_pengguna, id_shift) VALUES (?, ?, ?) " +
                        "ON CONFLICT (id_pengguna, tanggal) DO UPDATE SET id_shift = EXCLUDED.id_shift";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggal));
            ps.setInt(2, idPengguna);
            ps.setInt(3, idShift);
            ps.executeUpdate();
        }
    }

    @Override
    public void simpanJadwalHarian(LocalDate tanggal, Map<Integer, List<Integer>> shiftKeDaftarPengguna)
            throws SQLException {
        String upsertSql =
                "INSERT INTO jadwal_shift (tanggal, id_pengguna, id_shift) VALUES (?, ?, ?) " +
                        "ON CONFLICT (id_pengguna, tanggal) DO UPDATE SET id_shift = EXCLUDED.id_shift";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                for (Map.Entry<Integer, List<Integer>> entry : shiftKeDaftarPengguna.entrySet()) {
                    int idShift = entry.getKey();
                    for (Integer idPengguna : entry.getValue()) {
                        ps.setDate(1, Date.valueOf(tanggal));
                        ps.setInt(2, idPengguna);
                        ps.setInt(3, idShift);
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void updateJadwal(JadwalShift jadwal) throws SQLException {
        String cekSql = "SELECT COUNT(*) FROM jadwal_shift WHERE tanggal = ? AND id_pengguna = ? AND id <> ?";
        String updateSql = "UPDATE jadwal_shift SET tanggal = ?, id_pengguna = ?, id_shift = ? WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                psCek.setDate(1, Date.valueOf(jadwal.getTanggal()));
                psCek.setInt(2, jadwal.getIdPengguna());
                psCek.setInt(3, jadwal.getId());
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException(
                                "Pengguna ID " + jadwal.getIdPengguna() + " sudah memiliki jadwal lain pada tanggal " + jadwal.getTanggal());
                    }
                }
            }

            try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                psUpd.setDate(1, Date.valueOf(jadwal.getTanggal()));
                psUpd.setInt(2, jadwal.getIdPengguna());
                psUpd.setInt(3, jadwal.getIdShift());
                psUpd.setInt(4, jadwal.getId());
                int affected = psUpd.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Jadwal shift dengan ID " + jadwal.getId() + " tidak ditemukan.");
                }
            }
        }
    }

    @Override
    public void hapusJadwal(int idJadwal) throws SQLException {
        String sql = "DELETE FROM jadwal_shift WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJadwal);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Jadwal shift dengan ID " + idJadwal + " tidak ditemukan.");
            }
        }
    }
}