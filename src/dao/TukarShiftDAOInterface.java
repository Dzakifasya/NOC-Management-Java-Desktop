package dao;
import model.TukarShift;
import java.sql.SQLException;
import java.util.List;
public interface TukarShiftDAOInterface {
 List<TukarShift> ambilSemuaTukarShift() throws SQLException;
 void tambahTukarShift(TukarShift tukarShift) throws SQLException;
 void putuskanTukarShift(int idTukarShift, String status, int idPenyetuju) throws SQLException;
}
