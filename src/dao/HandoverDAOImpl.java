package dao;

import util.KoneksiDB;
import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HandoverDAOImpl implements HandoverDAOInterface {

    @Override
    public List<Handover> ambilSemuaHandover() throws SQLException {
        List<Handover> daftar = new ArrayList<>();
        String sql =
                "SELECT h.*, sa.nama_shift AS nama_shift_asal, st.nama_shift AS nama_shift_tujuan " +
                        "FROM handover h " +
                        "JOIN shift sa ON h.id_shift_asal = sa.id " +
                        "JOIN shift st ON h.id_shift_tujuan = st.id " +
                        "ORDER BY h.tanggal DESC, h.id DESC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Handover h = new Handover();
                h.setId(rs.getInt("id"));
                h.setTanggal(rs.getDate("tanggal").toLocalDate());
                h.setIdShiftAsal(rs.getInt("id_shift_asal"));
                h.setIdShiftTujuan(rs.getInt("id_shift_tujuan"));
                h.setNamaShiftAsal(rs.getString("nama_shift_asal"));
                h.setNamaShiftTujuan(rs.getString("nama_shift_tujuan"));
                h.setIdPembuat(rs.getInt("id_pembuat"));

                int idPenerima = rs.getInt("id_penerima");
                if (!rs.wasNull()) h.setIdPenerima(idPenerima);

                h.setRingkasanKerja(rs.getString("ringkasan"));
                h.setStatus(StatusHandover.dariKode(rs.getString("status")));

                Timestamp tsDiterima = rs.getTimestamp("diterima_pada");
                if (tsDiterima != null) h.setDiterimaPada(tsDiterima.toLocalDateTime());

                h.setDaftarTiket(ambilTiketHandover(conn, h.getId()));
                daftar.add(h);
            }
        }
        return daftar;
    }

    private List<HandoverTiket> ambilTiketHandover(Connection conn, int idHandover) throws SQLException {
        List<HandoverTiket> list = new ArrayList<>();
        String sql =
                "SELECT ht.*, t.kode AS kode_tiket " +
                        "FROM handover_tiket ht " +
                        "JOIN tiket t ON ht.id_tiket = t.id " +
                        "WHERE ht.id_handover = ? ORDER BY ht.id ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idHandover);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HandoverTiket ht = new HandoverTiket();
                    ht.setId(rs.getInt("id"));
                    ht.setIdHandover(rs.getInt("id_handover"));
                    ht.setIdTiket(rs.getInt("id_tiket"));
                    ht.setKodeTiket(rs.getString("kode_tiket"));
                    ht.setCatatan(rs.getString("catatan"));
                    list.add(ht);
                }
            }
        }
        return list;
    }

    @Override
    public void simpanHandoverBaru(Handover h) throws SQLException {
        String sqlHandover =
                "INSERT INTO handover (tanggal, id_shift_asal, id_shift_tujuan, id_pembuat, ringkasan, status, dibuat) " +
                        "VALUES (?, ?, ?, ?, ?, ?, NOW()) RETURNING id";
        String sqlDetail =
                "INSERT INTO handover_tiket (id_handover, id_tiket, catatan) VALUES (?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idHandoverBaru;
                try (PreparedStatement ps = conn.prepareStatement(sqlHandover)) {
                    ps.setDate(1, Date.valueOf(h.getTanggal()));
                    ps.setInt(2, h.getIdShiftAsal());
                    ps.setInt(3, h.getIdShiftTujuan());
                    ps.setInt(4, h.getIdPembuat());
                    ps.setString(5, h.getRingkasanKerja());
                    ps.setString(6, h.getStatus().getKode());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idHandoverBaru = rs.getInt(1);
                        h.setId(idHandoverBaru);
                    }
                }

                if (h.getDaftarTiket() != null && !h.getDaftarTiket().isEmpty()) {
                    try (PreparedStatement psDet = conn.prepareStatement(sqlDetail)) {
                        for (HandoverTiket ht : h.getDaftarTiket()) {
                            psDet.setInt(1, idHandoverBaru);
                            psDet.setInt(2, ht.getIdTiket());
                            psDet.setString(3, ht.getCatatan());
                            psDet.addBatch();
                        }
                        psDet.executeBatch();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void updateHandover(Handover h) throws SQLException {
        String sql = "UPDATE handover SET id_shift_asal = ?, id_shift_tujuan = ?, ringkasan = ? WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, h.getIdShiftAsal());
            ps.setInt(2, h.getIdShiftTujuan());
            ps.setString(3, h.getRingkasanKerja());
            ps.setInt(4, h.getId());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Handover dengan ID " + h.getId() + " tidak ditemukan.");
            }
        }
    }

    @Override
    public void hapusHandover(int idHandover) throws SQLException {
        String sqlDetail = "DELETE FROM handover_tiket WHERE id_handover = ?";
        String sqlHandover = "DELETE FROM handover WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psDet = conn.prepareStatement(sqlDetail)) {
                    psDet.setInt(1, idHandover);
                    psDet.executeUpdate();
                }
                int affected;
                try (PreparedStatement psHo = conn.prepareStatement(sqlHandover)) {
                    psHo.setInt(1, idHandover);
                    affected = psHo.executeUpdate();
                }
                if (affected == 0) {
                    throw new SQLException("Handover dengan ID " + idHandover + " tidak ditemukan.");
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void updateStatusHandover(Handover h) throws SQLException {
        String sql = "UPDATE handover SET status = ?, id_penerima = ?, diterima_pada = ? WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getStatus().getKode());
            if (h.getIdPenerima() != null) ps.setInt(2, h.getIdPenerima());
            else ps.setNull(2, Types.INTEGER);
            ps.setTimestamp(3, h.getDiterimaPada() != null ? Timestamp.valueOf(h.getDiterimaPada()) : null);
            ps.setInt(4, h.getId());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Handover dengan ID " + h.getId() + " tidak ditemukan.");
            }
        }
    }

    public static void main(String[] args) {
        try {
            System.out.println("=== JADWAL SHIFT ===");
            for (JadwalShift j : new JadwalShiftDAOImpl().ambilSemuaJadwal()) {
                System.out.println("- " + j.getTanggal() + " | " + j.getNamaShift() + " : " + j.getNamaPengguna());
            }
            System.out.println("\n=== HANDOVER SHIFT ===");
            for (Handover h : new HandoverDAOImpl().ambilSemuaHandover()) {
                System.out.println("- [" + h.getStatus() + "] " + h.teksNotifikasi());
            }
            System.out.println("\n=== KNOWLEDGE BASE ===");
            for (Troubleshooting tr : new TroubleshootingDAOImpl().ambilSemuaTroubleshooting()) {
                System.out.println("- " + tr.getJudul() + " (Oleh: " + tr.getNamaPenulis() + ")");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}