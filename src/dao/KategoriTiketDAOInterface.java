package dao;

import model.KategoriTiket;
import java.sql.SQLException;
import java.util.List;

public interface KategoriTiketDAOInterface {
    List<KategoriTiket> ambilSemua() throws SQLException;

    default List<KategoriTiket> ambilSemuaKategori() throws SQLException {
        return ambilSemua();
    }
}
