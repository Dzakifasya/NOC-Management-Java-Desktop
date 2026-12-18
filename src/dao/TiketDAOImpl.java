package dao;

import model.AksiRiwayat;
import model.AlasanPending;
import model.JenisTiket;
import model.Prioritas;
import model.StatusTiket;
import model.SumberLaporan;
import model.Tiket;
import model.TiketFactory;
import model.TiketRiwayat;
import model.DetailTiket;
import util.KoneksiDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TiketDAOImpl implements TiketDAOInterface {

    private Tiket mapRow(ResultSet rs) throws SQLException {
        // Subclass bisnis yang ada dipertahankan: kategori Gangguan memakai validasi Gangguan,
        // kategori operasional lainnya memakai validasi Permintaan. Nama kategori tetap berasal dari JOIN.
        Tiket t = TiketFactory.buatUntukKategori(rs.getInt("id_kategori"));

        t.setId(rs.getInt("id"));
        t.setKode(rs.getString("kode"));
        t.setJudul(rs.getString("judul"));
        t.setDeskripsi(rs.getString("deskripsi"));
        t.setSumber(SumberLaporan.dariKode(rs.getString("sumber_laporan")));
        t.setIdClient(rs.getInt("id_client"));
        t.setNamaClient(rs.getString("nama_client"));
        t.setIdKategori(rs.getInt("id_kategori"));
        t.setNamaKategori(rs.getString("nama_kategori"));
        t.setPrioritas(Prioritas.dariKode(rs.getString("prioritas")));
        t.setStatus(StatusTiket.dariKode(rs.getString("status")));
        t.setIdPembuat(rs.getInt("id_pembuat"));

        int idEng = rs.getInt("id_engineer");
        if (!rs.wasNull()) {
            t.setIdEngineer(idEng);
            t.setNamaEngineer(rs.getString("nama_engineer"));
        }

        Timestamp tsDibuat = rs.getTimestamp("dibuat");
        if (tsDibuat != null) t.setDibuat(tsDibuat.toLocalDateTime());

        Timestamp tsRespon = rs.getTimestamp("respon_pada");
        if (tsRespon != null) t.setResponPada(tsRespon.toLocalDateTime());

        Timestamp tsSelesai = rs.getTimestamp("selesai_pada");
        if (tsSelesai != null) t.setSelesaiPada(tsSelesai.toLocalDateTime());

        String alasan = rs.getString("alasan_pending");
        if (alasan != null) t.setAlasanPending(AlasanPending.dariKode(alasan));

        Timestamp tsJeda = rs.getTimestamp("dijeda_sejak");
        if (tsJeda != null) t.setDijedaSejak(tsJeda.toLocalDateTime());

        t.setTotalJedaMenit(rs.getInt("total_jeda_menit"));
        t.setPenyebab(rs.getString("penyebab"));
        t.setRingkasanSolusi(rs.getString("ringkasan_solusi"));

        return t;
    }

    private static final String BASE_SELECT =
            "SELECT t.*, k.jenis AS nama_kategori, c.nama_perusahaan AS nama_client, p.nama AS nama_engineer " +
                    "FROM tiket t " +
                    "JOIN client c ON t.id_client = c.id " +
                    "JOIN kategori_tiket k ON t.id_kategori = k.id " +
                    "LEFT JOIN pengguna p ON t.id_engineer = p.id ";

    @Override
    public List<Tiket> ambilSemua() throws SQLException {
        List<Tiket> daftar = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY t.dibuat DESC";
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
    public Tiket cariByKode(String kode) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.kode = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new SQLException("Tiket dengan kode " + kode + " tidak ditemukan.");
            }
        }
    }


    /** Mengambil detail tiket dan identitas relasi menggunakan JOIN berdasarkan ID. */
    @Override
    public DetailTiket ambilDetailById(int idTiket) throws SQLException {
        String sql = "SELECT t.id, t.kode, t.judul, t.deskripsi, " +
                "c.nama_perusahaan AS client, c.pic, k.jenis AS kategori, k.jenis AS jenis, " +
                "t.sumber_laporan, pembuat.nama AS pembuat, engineer.nama AS engineer, " +
                "t.prioritas, t.status, t.dibuat, t.respon_pada, t.selesai_pada, " +
                "t.alasan_pending, t.penyebab, t.ringkasan_solusi " +
                "FROM tiket t " +
                "JOIN client c ON t.id_client = c.id " +
                "JOIN kategori_tiket k ON t.id_kategori = k.id " +
                "JOIN pengguna pembuat ON t.id_pembuat = pembuat.id " +
                "LEFT JOIN pengguna engineer ON t.id_engineer = engineer.id " +
                "WHERE t.id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTiket);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Tiket dengan ID " + idTiket + " tidak ditemukan.");
                DetailTiket d = new DetailTiket();
                d.setId(rs.getInt("id"));
                d.setKode(rs.getString("kode"));
                d.setJudul(rs.getString("judul"));
                d.setDeskripsi(rs.getString("deskripsi"));
                d.setClient(rs.getString("client"));
                d.setPic(rs.getString("pic"));
                d.setKategori(rs.getString("kategori"));
                d.setJenis(rs.getString("jenis"));
                d.setSumberLaporan(rs.getString("sumber_laporan"));
                d.setPembuat(rs.getString("pembuat"));
                d.setEngineer(rs.getString("engineer"));
                d.setPrioritas(rs.getString("prioritas"));
                d.setStatus(rs.getString("status"));
                Timestamp dibuat = rs.getTimestamp("dibuat");
                if (dibuat != null) d.setDibuat(dibuat.toLocalDateTime());
                Timestamp respon = rs.getTimestamp("respon_pada");
                if (respon != null) d.setResponPada(respon.toLocalDateTime());
                Timestamp selesai = rs.getTimestamp("selesai_pada");
                if (selesai != null) d.setSelesaiPada(selesai.toLocalDateTime());
                d.setAlasanPending(rs.getString("alasan_pending"));
                d.setPenyebab(rs.getString("penyebab"));
                d.setRingkasanSolusi(rs.getString("ringkasan_solusi"));
                return d;
            }
        }
    }

    @Override
    public void buatTiket(Tiket tiket, int idPembuat) throws SQLException {
        String sqlTiket =
                "INSERT INTO tiket (judul, deskripsi, sumber_laporan, id_client, id_kategori, prioritas, status, id_pembuat, dibuat) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW()) RETURNING id, kode";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idTiketBaru;
                try (PreparedStatement ps = conn.prepareStatement(sqlTiket)) {
                    ps.setString(1, tiket.getJudul());
                    ps.setString(2, tiket.getDeskripsi());
                    ps.setString(3, tiket.getSumber().getKode());
                    ps.setInt(4, tiket.getIdClient());
                    ps.setInt(5, tiket.getIdKategori());
                    ps.setString(6, tiket.getPrioritas().getKode());
                    ps.setString(7, StatusTiket.BARU.getKode());
                    ps.setInt(8, idPembuat);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idTiketBaru = rs.getInt("id");
                        tiket.setId(idTiketBaru);
                        tiket.setKode(rs.getString("kode"));
                    }
                }
                catatRiwayat(conn, idTiketBaru, idPembuat, AksiRiwayat.DIBUAT, null, StatusTiket.BARU, "Tiket dibuat");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void simpanPerubahanStatus(Tiket tiket, int idPengguna, AksiRiwayat aksi,
                                      StatusTiket statusLama, String keterangan) throws SQLException {
        String sql =
                "UPDATE tiket SET id_engineer = ?, status = ?, respon_pada = ?, selesai_pada = ?, " +
                        "alasan_pending = ?, dijeda_sejak = ?, total_jeda_menit = ?, penyebab = ?, ringkasan_solusi = ? " +
                        "WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (tiket.getIdEngineer() != null) ps.setInt(1, tiket.getIdEngineer());
                else ps.setNull(1, Types.INTEGER);

                ps.setString(2, tiket.getStatus().getKode());
                ps.setTimestamp(3, tiket.getResponPada() != null ? Timestamp.valueOf(tiket.getResponPada()) : null);
                ps.setTimestamp(4, tiket.getSelesaiPada() != null ? Timestamp.valueOf(tiket.getSelesaiPada()) : null);
                ps.setString(5, tiket.getAlasanPending() != null ? tiket.getAlasanPending().getKode() : null);
                ps.setTimestamp(6, tiket.getDijedaSejak() != null ? Timestamp.valueOf(tiket.getDijedaSejak()) : null);
                ps.setInt(7, tiket.getTotalJedaMenit());
                ps.setString(8, tiket.getPenyebab());
                ps.setString(9, tiket.getRingkasanSolusi());
                ps.setInt(10, tiket.getId());
                ps.executeUpdate();

                catatRiwayat(conn, tiket.getId(), idPengguna, aksi, statusLama, tiket.getStatus(), keterangan);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<TiketRiwayat> ambilRiwayat(int idTiket) throws SQLException {
        List<TiketRiwayat> list = new ArrayList<>();
        String sql = "SELECT * FROM tiket_riwayat WHERE id_tiket = ? ORDER BY waktu ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTiket);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TiketRiwayat r = new TiketRiwayat();
                    r.setId(rs.getInt("id"));
                    r.setIdTiket(rs.getInt("id_tiket"));
                    r.setIdPengguna(rs.getInt("id_pengguna"));
                    r.setAksi(AksiRiwayat.dariKode(rs.getString("aksi")));
                    String sl = rs.getString("status_lama");
                    if (sl != null) r.setStatusLama(StatusTiket.dariKode(sl));
                    String sb = rs.getString("status_baru");
                    if (sb != null) r.setStatusBaru(StatusTiket.dariKode(sb));
                    r.setKeterangan(rs.getString("keterangan"));
                    Timestamp ts = rs.getTimestamp("waktu");
                    if (ts != null) r.setWaktu(ts.toLocalDateTime());
                    list.add(r);
                }
            }
        }
        return list;
    }

    private void catatRiwayat(Connection conn, int idTiket, int idPengguna, AksiRiwayat aksi,
                              StatusTiket statusLama, StatusTiket statusBaru, String keterangan) throws SQLException {
        String sql = "INSERT INTO tiket_riwayat (id_tiket, id_pengguna, aksi, status_lama, status_baru, keterangan, waktu) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTiket);
            ps.setInt(2, idPengguna);
            ps.setString(3, aksi.getKode());
            ps.setString(4, statusLama != null ? statusLama.getKode() : null);
            ps.setString(5, statusBaru != null ? statusBaru.getKode() : null);
            ps.setString(6, keterangan);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateTiket(Tiket tiket, int idPengguna) throws SQLException {
        String sqlStatusLama = "SELECT status FROM tiket WHERE id = ? FOR UPDATE";
        String sqlUpdate = "UPDATE tiket SET judul = ?, deskripsi = ?, sumber_laporan = ?, id_client = ?, "
                + "id_kategori = ?, prioritas = ?, status = ?, id_engineer = ?, penyebab = ?, "
                + "ringkasan_solusi = ? WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                StatusTiket statusLama;
                try (PreparedStatement psCek = conn.prepareStatement(sqlStatusLama)) {
                    psCek.setInt(1, tiket.getId());
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Tiket dengan ID " + tiket.getId() + " tidak ditemukan.");
                        }
                        statusLama = StatusTiket.dariKode(rs.getString("status"));
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, tiket.getJudul());
                    ps.setString(2, tiket.getDeskripsi());
                    ps.setString(3, tiket.getSumber().getKode());
                    ps.setInt(4, tiket.getIdClient());
                    ps.setInt(5, tiket.getIdKategori());
                    ps.setString(6, tiket.getPrioritas().getKode());
                    ps.setString(7, tiket.getStatus().getKode());
                    if (tiket.getIdEngineer() == null) {
                        ps.setNull(8, Types.INTEGER);
                    } else {
                        ps.setInt(8, tiket.getIdEngineer());
                    }
                    ps.setString(9, tiket.getPenyebab());
                    ps.setString(10, tiket.getRingkasanSolusi());
                    ps.setInt(11, tiket.getId());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Data tiket gagal diperbarui.");
                    }
                }

                catatRiwayat(conn, tiket.getId(), idPengguna, AksiRiwayat.CATATAN,
                        statusLama, tiket.getStatus(), "Data tiket diperbarui melalui formulir edit.");
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void hapusTiket(int idTiket) throws SQLException {
        throw new SQLException("Penghapusan tiket dinonaktifkan agar tiket_riwayat tetap tersimpan. "
                + "Pertahankan tiket sebagai arsip aktivitas.");
    }

    public static void main(String[] args) {
        TiketDAOInterface dao = new TiketDAOImpl();
        try {
            System.out.println("=== DAFTAR TIKET LAYANAN (VIA TiketDAOImpl) ===");
            for (Tiket t : dao.ambilSemua()) {
                System.out.println("- " + t.teksNotifikasi());
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}