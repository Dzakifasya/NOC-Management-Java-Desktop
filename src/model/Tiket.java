package model;

import java.time.*;
import java.util.*;
/** Induk tiket. Subclass: Gangguan, Permintaan. Aturan bisnis tiket dienkapsulasi di sini. */
public abstract class Tiket implements DapatDinotifikasi {
    private int id;
    private String kode;
    private String judul;
    private String deskripsi;
    private SumberLaporan sumber = SumberLaporan.TELEGRAM;
    private int idClient;
    private String namaClient;
    private int idKategori;
    private String namaKategori;
    private Prioritas prioritas = Prioritas.NORMAL;
    private StatusTiket status = StatusTiket.BARU;
    private int idPembuat;
    private String usernamePembuat;
    private Integer idEngineer;
    private String namaEngineer;
    private LocalDateTime dibuat;
    private LocalDateTime responPada;
    private LocalDateTime selesaiPada;
    private AlasanPending alasanPending;
    private LocalDateTime dijedaSejak;
    private int totalJedaMenit;
    private String penyebab;
    private String ringkasanSolusi;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public SumberLaporan getSumber() { return sumber; }
    public void setSumber(SumberLaporan sumber) { this.sumber = sumber; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getNamaClient() { return namaClient; }
    public void setNamaClient(String namaClient) { this.namaClient = namaClient; }
    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }
    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }
    public Prioritas getPrioritas() { return prioritas; }
    public void setPrioritas(Prioritas prioritas) { this.prioritas = prioritas; }
    public StatusTiket getStatus() { return status; }
    public void setStatus(StatusTiket status) { this.status = status; }
    public int getIdPembuat() { return idPembuat; }
    public void setIdPembuat(int idPembuat) { this.idPembuat = idPembuat; }
    public String getUsernamePembuat() { return usernamePembuat; }
    public void setUsernamePembuat(String usernamePembuat) { this.usernamePembuat = usernamePembuat; }
    public Integer getIdEngineer() { return idEngineer; }
    public void setIdEngineer(Integer idEngineer) { this.idEngineer = idEngineer; }
    public String getNamaEngineer() { return namaEngineer; }
    public void setNamaEngineer(String namaEngineer) { this.namaEngineer = namaEngineer; }
    public LocalDateTime getDibuat() { return dibuat; }
    public void setDibuat(LocalDateTime dibuat) { this.dibuat = dibuat; }
    public LocalDateTime getResponPada() { return responPada; }
    public void setResponPada(LocalDateTime responPada) { this.responPada = responPada; }
    public LocalDateTime getSelesaiPada() { return selesaiPada; }
    public void setSelesaiPada(LocalDateTime selesaiPada) { this.selesaiPada = selesaiPada; }
    public AlasanPending getAlasanPending() { return alasanPending; }
    public void setAlasanPending(AlasanPending alasanPending) { this.alasanPending = alasanPending; }
    public LocalDateTime getDijedaSejak() { return dijedaSejak; }
    public void setDijedaSejak(LocalDateTime dijedaSejak) { this.dijedaSejak = dijedaSejak; }
    public int getTotalJedaMenit() { return totalJedaMenit; }
    public void setTotalJedaMenit(int totalJedaMenit) { this.totalJedaMenit = totalJedaMenit; }
    public String getPenyebab() { return penyebab; }
    public void setPenyebab(String penyebab) { this.penyebab = penyebab; }
    public String getRingkasanSolusi() { return ringkasanSolusi; }
    public void setRingkasanSolusi(String ringkasanSolusi) { this.ringkasanSolusi = ringkasanSolusi; }

    // ---- diwajibkan oleh subclass (abstract) ----
    public abstract JenisTiket getJenis();
    /** Daftar kekurangan data sebelum tiket boleh selesai. Kosong = lengkap. */
    protected abstract List<String> validasiPenutupan();

    protected static boolean kosong(String s) { return s == null || s.trim().isEmpty(); }

    // ---- aturan perubahan status ----
    public void assign(int idEngineer, String namaEngineer, LocalDateTime sekarang)
             {
        if (status == StatusTiket.SELESAI)
            throw new IllegalStateException("Tiket " + kode + " sudah selesai, tidak bisa di-assign.");
        this.idEngineer = idEngineer;
        this.namaEngineer = namaEngineer;
        if (responPada == null) responPada = sekarang;          // waktu respons pertama
        if (status == StatusTiket.BARU) status = StatusTiket.IN_PROGRESS;
    }

    public void jeda(AlasanPending alasan, LocalDateTime sekarang)  {
        if (status != StatusTiket.IN_PROGRESS)
            throw new IllegalStateException("Hanya tiket In Progress yang bisa di-pending (sekarang: " + status + ").");
        if (alasan == null)
            throw new IllegalStateException("Alasan pending wajib diisi.");
        status = StatusTiket.PENDING;
        alasanPending = alasan;
        dijedaSejak = sekarang;                                 
    }

    public void lanjutkan(LocalDateTime sekarang)  {
        if (status != StatusTiket.PENDING)
            throw new IllegalStateException("Tiket tidak sedang pending (sekarang: " + status + ").");
        totalJedaMenit += (int) Duration.between(dijedaSejak, sekarang).toMinutes();
        dijedaSejak = null;
        alasanPending = null;
        status = StatusTiket.IN_PROGRESS;
    }

    public void selesaikan(LocalDateTime sekarang)
             {
        if (status != StatusTiket.IN_PROGRESS)
            throw new IllegalStateException("Hanya tiket In Progress yang bisa diselesaikan (sekarang: " + status + ").");
        List<String> kurang = validasiPenutupan();               // polimorfisme: beda tiap jenis tiket
        if (!kurang.isEmpty()) throw new IllegalStateException("Data penyelesaian belum lengkap: " + String.join(", ", kurang));
        selesaiPada = sekarang;
        status = StatusTiket.SELESAI;
    }

    // ---- implementasi interface DapatDinotifikasi ----
    @Override
    public String teksNotifikasi() {
        return "Tiket " + kode + " [" + prioritas + "] " + judul + " | Klien: " + namaClient
                + " | Status: " + status + " | Engineer: " + (namaEngineer == null ? "belum di-assign" : namaEngineer);
    }

    @Override
    public String toString() {
        return getJenis() + "{" + kode + ", " + prioritas + ", " + status + ", " + judul + "}";
    }
}