package dao;
import model.Troubleshooting;
import java.sql.SQLException;
import java.util.List;
public interface TroubleshootingDAOInterface {
 List<Troubleshooting> ambilSemuaTroubleshooting() throws SQLException;
 void tambahTroubleshooting(Troubleshooting tr) throws SQLException;
}
