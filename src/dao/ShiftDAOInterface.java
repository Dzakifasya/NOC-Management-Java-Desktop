package dao;
import model.Shift;
import java.sql.SQLException;
import java.util.List;
public interface ShiftDAOInterface { List<Shift> ambilSemuaShift() throws SQLException; }
