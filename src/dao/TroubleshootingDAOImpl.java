package dao;
import util.KoneksiDB;
import model.Troubleshooting;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class TroubleshootingDAOImpl implements TroubleshootingDAOInterface {
public List<Troubleshooting> ambilSemuaTroubleshooting() throws SQLException {
        List<Troubleshooting> daftar = new ArrayList<>();
        String sql =
                "SELECT tr.*, p.nama AS nama_penulis " +
                        "FROM troubleshooting tr " +
                        "JOIN pengguna p ON tr.id_penulis = p.id " +
                        "ORDER BY tr.dibuat DESC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Troubleshooting tr = new Troubleshooting();
                tr.setId(rs.getInt("id"));

                int idTiket = rs.getInt("id_tiket");
                if (!rs.wasNull()) tr.setIdTiket(idTiket);

                int idKat = rs.getInt("id_kategori");
                if (!rs.wasNull()) tr.setIdKategori(idKat);

                tr.setIdPenulis(rs.getInt("id_penulis"));
                tr.setNamaPenulis(rs.getString("nama_penulis"));
                tr.setJudul(rs.getString("judul"));
                tr.setGejala(rs.getString("gejala"));
                tr.setLangkah(rs.getString("langkah"));
                tr.setSolusi(rs.getString("solusi"));

                Timestamp tsDibuat = rs.getTimestamp("dibuat");
                if (tsDibuat != null) tr.setDibuat(tsDibuat.toLocalDateTime());

                daftar.add(tr);
            }
        }
        return daftar;
    }

public void tambahTroubleshooting(Troubleshooting tr) throws SQLException {
        String sql =
                "INSERT INTO troubleshooting (id_tiket, id_kategori, id_penulis, judul, gejala, langkah, solusi, dibuat) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (tr.getIdTiket() != null) ps.setInt(1, tr.getIdTiket());
            else ps.setNull(1, Types.INTEGER);

            if (tr.getIdKategori() != null) ps.setInt(2, tr.getIdKategori());
            else ps.setNull(2, Types.INTEGER);

            ps.setInt(3, tr.getIdPenulis());
            ps.setString(4, tr.getJudul());
            ps.setString(5, tr.getGejala());
            ps.setString(6, tr.getLangkah());
            ps.setString(7, tr.getSolusi());
            ps.executeUpdate();
        }
    }
}
