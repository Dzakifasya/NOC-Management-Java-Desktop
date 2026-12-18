package dao;

import model.KategoriTiket;
import util.KoneksiDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Repository baca kategori dari master database; daftar kategori tidak dikelola dari aplikasi. */
public class KategoriTiketDAOImpl implements KategoriTiketDAOInterface {

    @Override
    public List<KategoriTiket> ambilSemua() throws SQLException {
        String sql = "SELECT id, jenis FROM kategori_tiket ORDER BY id ASC";
        List<KategoriTiket> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KategoriTiket kategori = new KategoriTiket();
                kategori.setId(rs.getInt("id"));
                kategori.setJenis(rs.getString("jenis"));
                daftar.add(kategori);
            }
        }
        return daftar;
    }
}
