package model;

import java.time.*;
import java.util.*;
/** Jejak audit perubahan tiket. */
public class TiketRiwayat {
    private int id;
    private int idTiket;
    private int idPengguna;
    private AksiRiwayat aksi;
    private StatusTiket statusLama;
    private StatusTiket statusBaru;
    private String keterangan;
    private LocalDateTime waktu;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTiket() { return idTiket; }
    public void setIdTiket(int idTiket) { this.idTiket = idTiket; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public AksiRiwayat getAksi() { return aksi; }
    public void setAksi(AksiRiwayat aksi) { this.aksi = aksi; }
    public StatusTiket getStatusLama() { return statusLama; }
    public void setStatusLama(StatusTiket statusLama) { this.statusLama = statusLama; }
    public StatusTiket getStatusBaru() { return statusBaru; }
    public void setStatusBaru(StatusTiket statusBaru) { this.statusBaru = statusBaru; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
    public LocalDateTime getWaktu() { return waktu; }
    public void setWaktu(LocalDateTime waktu) { this.waktu = waktu; }
}
