package dao;

import model.Pengguna;
import model.PenggunaFactory;
import model.Peran;
import model.StatusAkun;
import model.StatusPegawai;
import util.KoneksiDB;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAOImpl implements PenggunaDAOInterface {

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        Peran peran = Peran.dariKode(rs.getString("peran"));
        Pengguna p = PenggunaFactory.buat(peran);
        p.setId(rs.getInt("id"));
        p.setNama(rs.getString("nama"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setEmail(rs.getString("email"));
        p.setStatusPegawai(StatusPegawai.dariLabel(rs.getString("status_pegawai")));
        p.setStatusAkun(StatusAkun.dariKode(rs.getString("status_akun")));
        Timestamp ts = rs.getTimestamp("dibuat");
        if (ts != null) {
            p.setDibuat(ts.toLocalDateTime());
        }
        return p;
    }

    public static String sha256(String plainText) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritma SHA-256 tidak tersedia", e);
        }
    }

    @Override
    public Pengguna login(String username, String passwordPlain) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE (username = ? OR email = ?) AND password_hash = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, username);
            ps.setString(3, sha256(passwordPlain));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Username atau password salah.");
                }
                Pengguna pengguna = mapRow(rs);
                if (!pengguna.isAktif()) {
                    throw new SQLException(
                            "Akun berstatus '" + pengguna.getStatusAkun().getKode() + "', belum diaktifkan admin.");
                }
                return pengguna;
            }
        }
    }

    @Override
    public List<Pengguna> ambilSemua() throws SQLException {
        List<Pengguna> daftar = new ArrayList<>();
        String sql = "SELECT * FROM pengguna ORDER BY id ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    @Override
    public List<Pengguna> ambilAktifByPeran(List<Peran> daftarPeran) throws SQLException {
        List<Pengguna> hasil = new ArrayList<>();
        if (daftarPeran == null || daftarPeran.isEmpty()) {
            return hasil;
        }

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM pengguna WHERE status_akun = ? AND peran IN ("
        );
        for (int i = 0; i < daftarPeran.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("?");
        }
        sql.append(") ORDER BY nama ASC");

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, StatusAkun.AKTIF.getKode());
            for (int i = 0; i < daftarPeran.size(); i++) {
                ps.setString(i + 2, daftarPeran.get(i).getKode());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public Pengguna cariById(int id) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                throw new SQLException("Pengguna dengan ID " + id + " tidak ditemukan.");
            }
        }
    }

    @Override
    public void registrasi(String nama, String username, String passwordPlain, String email,
                           Peran peran, StatusPegawai statusPegawai) throws SQLException {
        String sql = "INSERT INTO pengguna (nama, username, password_hash, email, peran, status_pegawai, status_akun) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, sha256(passwordPlain));
            ps.setString(4, email);
            ps.setString(5, peran.getKode());
            ps.setString(6, statusPegawai.getLabel());
            ps.setString(7, StatusAkun.MENUNGGU.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void tambahPenggunaOlehAdmin(String nama, String username, String passwordPlain,
                                        String email, Peran peran, StatusPegawai statusPegawai,
                                        int idAdmin) throws SQLException {
        String sql = "INSERT INTO pengguna (nama, username, password_hash, email, peran, status_pegawai, status_akun, disetujui_oleh, disetujui_pada) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'aktif', ?, NOW())";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, sha256(passwordPlain));
            ps.setString(4, email);
            ps.setString(5, peran.getKode());
            ps.setString(6, statusPegawai.getLabel());
            ps.setInt(7, idAdmin);
            ps.executeUpdate();
        }
    }

    @Override
    public void updatePengguna(int id, String nama, String email, Peran peran,
                               StatusPegawai statusPegawai, StatusAkun statusAkun,
                               String passwordBaruOpsional) throws SQLException {
        boolean gantiPass = passwordBaruOpsional != null && !passwordBaruOpsional.trim().isEmpty();
        String sql = gantiPass
                ? "UPDATE pengguna SET nama = ?, email = ?, peran = ?, status_pegawai = ?, status_akun = ?, password_hash = ? WHERE id = ?"
                : "UPDATE pengguna SET nama = ?, email = ?, peran = ?, status_pegawai = ?, status_akun = ? WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, peran.getKode());
            ps.setString(4, statusPegawai.getLabel());
            ps.setString(5, statusAkun.getKode());
            if (gantiPass) {
                ps.setString(6, sha256(passwordBaruOpsional.trim()));
                ps.setInt(7, id);
            } else {
                ps.setInt(6, id);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void setujuiAkun(int idPengguna, int idAdmin) throws SQLException {
        String sql = "UPDATE pengguna SET status_akun = 'aktif', disetujui_oleh = ?, disetujui_pada = NOW() WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdmin);
            ps.setInt(2, idPengguna);
            ps.executeUpdate();
        }
    }

    @Override
    public void tolakAkun(int idPengguna, int idAdmin) throws SQLException {
        String sql = "UPDATE pengguna SET status_akun = 'ditolak', disetujui_oleh = ?, disetujui_pada = NOW() WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdmin);
            ps.setInt(2, idPengguna);
            ps.executeUpdate();
        }
    }

    @Override
    public void hapusPengguna(int idPengguna) throws SQLException {
        String sql = "UPDATE pengguna SET status_akun = 'nonaktif' WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Pengguna dengan ID " + idPengguna + " tidak ditemukan.");
            }
        }
    }
}