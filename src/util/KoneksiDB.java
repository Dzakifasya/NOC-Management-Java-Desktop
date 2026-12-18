package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {
    private static final String URL = System.getenv().getOrDefault(
            "PRACNET_DB_URL", "jdbc:postgresql://localhost:5432/dbpracnet");
    private static final String USER = System.getenv().getOrDefault("PRACNET_DB_USER", "postgres");
    private static final String PASSWORD = System.getenv().getOrDefault("PRACNET_DB_PASSWORD", "12345");

    private KoneksiDB() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        String sql = "SELECT current_database(), current_user";

        try (Connection conn = getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String namaDatabase = rs.getString("current_database");
                String namaUser = rs.getString("current_user");

                if (!"dbpracnet".equalsIgnoreCase(namaDatabase)) {
                    System.err.println("Koneksi berhasil, tetapi database yang terbuka bukan dbpracnet: "
                            + namaDatabase);
                    return;
                }

                System.out.println("BERHASIL terhubung ke PostgreSQL.");
                System.out.println("Database : " + namaDatabase);
                System.out.println("User     : " + namaUser);
            }
        } catch (SQLException e) {
            System.err.println("GAGAL terhubung ke database: " + e.getMessage());
            System.err.println("Periksa PostgreSQL, port 5432, database dbpracnet, username, dan password.");
        }
    }
}