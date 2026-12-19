package dao;

import model.AksiRiwayat;
import model.StatusTiket;
import model.Tiket;
import model.TiketRiwayat;
import model.DetailTiket;
import model.LaporanTiket;

import java.sql.SQLException;
import java.util.List;

public interface TiketDAOInterface {

    List<Tiket> ambilSemua() throws SQLException;

    Tiket cariByKode(String kode) throws SQLException;

    DetailTiket ambilDetailById(int idTiket) throws SQLException;

    // Mengambil seluruh data laporan tiket menggunakan JOIN.
    List<LaporanTiket> ambilLaporanTiket() throws SQLException;

    void buatTiket(Tiket tiket, int idPembuat) throws SQLException;

    void updateTiket(Tiket tiket, int idPengguna) throws SQLException;

    void hapusTiket(int idTiket) throws SQLException;

    void simpanPerubahanStatus(
            Tiket tiket,
            int idPengguna,
            AksiRiwayat aksi,
            StatusTiket statusLama,
            String keterangan
    ) throws SQLException;

    List<TiketRiwayat> ambilRiwayat(int idTiket) throws SQLException;
}