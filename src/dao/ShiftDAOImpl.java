package dao;
import util.KoneksiDB;
import model.Shift;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class ShiftDAOImpl implements ShiftDAOInterface {
public List<Shift> ambilSemuaShift() throws SQLException {
        List<Shift> daftar = new ArrayList<>();
        String sql = "SELECT * FROM shift ORDER BY id ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Shift s = new Shift();
                s.setId(rs.getInt("id"));
                s.setNamaShift(rs.getString("nama_shift"));
                s.setJamMulai(rs.getTime("jam_mulai").toLocalTime());
                s.setJamSelesai(rs.getTime("jam_selesai").toLocalTime());
                daftar.add(s);
            }
        }
        return daftar;
    }
}
