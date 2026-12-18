package model;

import java.time.LocalDate;

/** Penugasan satu orang ke satu shift pada satu tanggal. */
public class JadwalShift {
    private int id;
    private LocalDate tanggal;
    private int idPengguna;
    private int idShift;
    private String namaPengguna;
    private String peranPengguna;
    private String statusPegawai;
    private String namaShift;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public int getIdShift() { return idShift; }
    public void setIdShift(int idShift) { this.idShift = idShift; }
    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }
    public String getPeranPengguna() { return peranPengguna; }
    public void setPeranPengguna(String peranPengguna) { this.peranPengguna = peranPengguna; }
    public String getStatusPegawai() { return statusPegawai; }
    public void setStatusPegawai(String statusPegawai) { this.statusPegawai = statusPegawai; }
    public String getNamaShift() { return namaShift; }
    public void setNamaShift(String namaShift) { this.namaShift = namaShift; }
}