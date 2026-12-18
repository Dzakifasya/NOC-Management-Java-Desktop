package model;

import java.time.*;
import java.util.*;

/** Serah terima antar shift. Alur: draft -> diserahkan -> diterima. */
public class Handover implements DapatDinotifikasi {
    private int id;
    private LocalDate tanggal;
    private int idShiftAsal;
    private int idShiftTujuan;
    private String namaShiftAsal;
    private String namaShiftTujuan;
    private int idPembuat;
    private Integer idPenerima;
    private String ringkasanKerja;
    private StatusHandover status = StatusHandover.DRAFT;
    private LocalDateTime diterimaPada;
    private List<HandoverTiket> daftarTiket = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public int getIdShiftAsal() { return idShiftAsal; }
    public void setIdShiftAsal(int idShiftAsal) { this.idShiftAsal = idShiftAsal; }
    public int getIdShiftTujuan() { return idShiftTujuan; }
    public void setIdShiftTujuan(int idShiftTujuan) { this.idShiftTujuan = idShiftTujuan; }
    public String getNamaShiftAsal() { return namaShiftAsal; }
    public void setNamaShiftAsal(String namaShiftAsal) { this.namaShiftAsal = namaShiftAsal; }
    public String getNamaShiftTujuan() { return namaShiftTujuan; }
    public void setNamaShiftTujuan(String namaShiftTujuan) { this.namaShiftTujuan = namaShiftTujuan; }
    public int getIdPembuat() { return idPembuat; }
    public void setIdPembuat(int idPembuat) { this.idPembuat = idPembuat; }
    public Integer getIdPenerima() { return idPenerima; }
    public void setIdPenerima(Integer idPenerima) { this.idPenerima = idPenerima; }
    public String getRingkasanKerja() { return ringkasanKerja; }
    public void setRingkasanKerja(String ringkasanKerja) { this.ringkasanKerja = ringkasanKerja; }
    public StatusHandover getStatus() { return status; }
    public void setStatus(StatusHandover status) { this.status = status; }
    public LocalDateTime getDiterimaPada() { return diterimaPada; }
    public void setDiterimaPada(LocalDateTime diterimaPada) { this.diterimaPada = diterimaPada; }
    public List<HandoverTiket> getDaftarTiket() { return daftarTiket; }
    public void setDaftarTiket(List<HandoverTiket> daftarTiket) { this.daftarTiket = daftarTiket; }

    public void serahkan() {
        if (status != StatusHandover.DRAFT)
            throw new IllegalStateException("Handover hanya bisa diserahkan dari draft (sekarang: " + status + ").");
        if (ringkasanKerja == null || ringkasanKerja.trim().isEmpty())
            throw new IllegalStateException("Ringkasan kerja wajib diisi sebelum diserahkan.");
        status = StatusHandover.DISERAHKAN;
    }

    public void terima(int idPenerima, LocalDateTime sekarang) {
        if (status == StatusHandover.DITERIMA)
            throw new IllegalStateException("Handover sudah diterima sebelumnya.");
        if (status != StatusHandover.DISERAHKAN && status != StatusHandover.DRAFT)
            throw new IllegalStateException("Status handover tidak valid untuk diterima: " + status);
        this.idPenerima = idPenerima;
        this.diterimaPada = sekarang;
        status = StatusHandover.DITERIMA;
    }

    @Override
    public String teksNotifikasi() {
        return "Handover " + namaShiftAsal + " -> " + namaShiftTujuan + " (" + tanggal + "): "
                + ringkasanKerja + " | " + daftarTiket.size() + " tiket diserahkan";
    }
}