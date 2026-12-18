package dao;

import model.Client;
import util.KoneksiDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDAOImpl implements ClientDAOInterface {

    private Client mapRow(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getInt("id"));
        client.setNamaPerusahaan(rs.getString("nama_perusahaan"));
        client.setPic(rs.getString("pic"));
        client.setKontak(rs.getString("kontak"));
        client.setEmail(rs.getString("email"));
        client.setAktif(rs.getBoolean("aktif"));
        return client;
    }

    @Override
    public List<Client> ambilSemuaAktif() throws SQLException {
        return ambilDenganQuery("SELECT id, nama_perusahaan, pic, kontak, email, aktif FROM client WHERE aktif = TRUE ORDER BY id ASC");
    }

    @Override
    public List<Client> ambilSemuaTermasukNonaktif() throws SQLException {
        return ambilDenganQuery("SELECT id, nama_perusahaan, pic, kontak, email, aktif FROM client ORDER BY aktif DESC, id ASC");
    }

    private List<Client> ambilDenganQuery(String sql) throws SQLException {
        List<Client> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) daftar.add(mapRow(rs));
        }
        return daftar;
    }

    @Override
    public void tambahClient(Client client) throws SQLException {
        String sql = "INSERT INTO client (nama_perusahaan, pic, kontak, email, aktif) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getNamaPerusahaan());
            ps.setString(2, client.getPic());
            ps.setString(3, client.getKontak());
            ps.setString(4, client.getEmail());
            ps.setBoolean(5, client.isAktif());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateClient(Client client) throws SQLException {
        String sql = "UPDATE client SET nama_perusahaan = ?, pic = ?, kontak = ?, email = ?, aktif = ? WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getNamaPerusahaan());
            ps.setString(2, client.getPic());
            ps.setString(3, client.getKontak());
            ps.setString(4, client.getEmail());
            ps.setBoolean(5, client.isAktif());
            ps.setInt(6, client.getId());
            ps.executeUpdate();
        }
    }
}
