package dao;

import model.Client;

import java.sql.SQLException;
import java.util.List;

public interface ClientDAOInterface {
    List<Client> ambilSemuaAktif() throws SQLException;

    List<Client> ambilSemuaTermasukNonaktif() throws SQLException;

    default List<Client> ambilSemuaClientTermasukNonaktif() throws SQLException {
        return ambilSemuaTermasukNonaktif();
    }

    default List<Client> ambilSemuaClient() throws SQLException {
        return ambilSemuaAktif();
    }

    void tambahClient(Client client) throws SQLException;

    void updateClient(Client client) throws SQLException;
}