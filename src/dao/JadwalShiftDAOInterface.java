package dao;

import model.JadwalShift;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface JadwalShiftDAOInterface {
    List<JadwalShift> ambilSemuaJadwal() throws SQLException;
    List<JadwalShift> ambilJadwalByTanggal(LocalDate tanggal) throws SQLException;
    List<JadwalShift> ambilPetugasSedangBertugas() throws SQLException;

    void tambahJadwal(LocalDate tanggal, int idPengguna, int idShift) throws SQLException;
    void simpanJadwalHarian(LocalDate tanggal, Map<Integer, List<Integer>> shiftKeDaftarPengguna) throws SQLException;
    void updateJadwal(JadwalShift jadwal) throws SQLException;
    void hapusJadwal(int idJadwal) throws SQLException;
}