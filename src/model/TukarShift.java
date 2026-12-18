package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Model permintaan pertukaran jadwal shift sesuai tabel tukar_shift. */
public class TukarShift {
    private int id;
    private int idJadwal;
    private LocalDate tanggalJadwal;
    private String namaShift;
    private int idPemohon;
    private String namaPemohon;
    private int idPengganti;
    private String namaPengganti;
    private String alasan;
    private String status;
    private Integer disetujuiOleh;
    private String namaPenyetuju;
    private LocalDateTime dibuat;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }
    public LocalDate getTanggalJadwal() { return tanggalJadwal; }
    public void setTanggalJadwal(LocalDate tanggalJadwal) { this.tanggalJadwal = tanggalJadwal; }
    public String getNamaShift() { return namaShift; }
    public void setNamaShift(String namaShift) { this.namaShift = namaShift; }
    public int getIdPemohon() { return idPemohon; }
    public void setIdPemohon(int idPemohon) { this.idPemohon = idPemohon; }
    public String getNamaPemohon() { return namaPemohon; }
    public void setNamaPemohon(String namaPemohon) { this.namaPemohon = namaPemohon; }
    public int getIdPengganti() { return idPengganti; }
    public void setIdPengganti(int idPengganti) { this.idPengganti = idPengganti; }
    public String getNamaPengganti() { return namaPengganti; }
    public void setNamaPengganti(String namaPengganti) { this.namaPengganti = namaPengganti; }
    public String getAlasan() { return alasan; }
    public void setAlasan(String alasan) { this.alasan = alasan; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getDisetujuiOleh() { return disetujuiOleh; }
    public void setDisetujuiOleh(Integer disetujuiOleh) { this.disetujuiOleh = disetujuiOleh; }
    public String getNamaPenyetuju() { return namaPenyetuju; }
    public void setNamaPenyetuju(String namaPenyetuju) { this.namaPenyetuju = namaPenyetuju; }
    public LocalDateTime getDibuat() { return dibuat; }
    public void setDibuat(LocalDateTime dibuat) { this.dibuat = dibuat; }
}
