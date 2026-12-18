package dao;

import model.Pengguna;
import model.Peran;
import model.StatusAkun;
import model.StatusPegawai;

import java.sql.SQLException;
import java.util.List;

public interface PenggunaDAOInterface {
    Pengguna login(String username, String passwordPlain)
            throws SQLException;

    List<Pengguna> ambilSemua() throws SQLException;

    List<Pengguna> ambilAktifByPeran(List<Peran> daftarPeran) throws SQLException;

    Pengguna cariById(int id) throws SQLException;

    void registrasi(String nama, String username, String passwordPlain, String email,
                    Peran peran, StatusPegawai statusPegawai) throws SQLException;

    void tambahPenggunaOlehAdmin(String nama, String username, String passwordPlain,
                                 String email, Peran peran, StatusPegawai statusPegawai,
                                 int idAdmin) throws SQLException;

    void updatePengguna(int id, String nama, String email, Peran peran,
                        StatusPegawai statusPegawai, StatusAkun statusAkun,
                        String passwordBaruOpsional) throws SQLException;

    void setujuiAkun(int idPengguna, int idAdmin) throws SQLException;

    void tolakAkun(int idPengguna, int idAdmin) throws SQLException;

    void hapusPengguna(int idPengguna) throws SQLException;
}