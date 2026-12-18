package dao;

import model.Handover;
import java.sql.SQLException;
import java.util.List;

public interface HandoverDAOInterface {
 List<Handover> ambilSemuaHandover() throws SQLException;
 void simpanHandoverBaru(Handover h) throws SQLException;
 void updateHandover(Handover h) throws SQLException;
 void hapusHandover(int idHandover) throws SQLException;
 void updateStatusHandover(Handover h) throws SQLException;
}