package model;

import java.time.*;
import java.util.*;

/** Induk semua pengguna (inheritance + abstract). */
public abstract class Pengguna {
    private int id;
    private String nama;
    private String username;
    private String passwordHash;
    private String email;
    private StatusPegawai statusPegawai = StatusPegawai.KONTRAK;
    private StatusAkun statusAkun = StatusAkun.MENUNGGU;
    private LocalDateTime dibuat;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public StatusPegawai getStatusPegawai() { return statusPegawai; }
    public void setStatusPegawai(StatusPegawai statusPegawai) { this.statusPegawai = statusPegawai; }
    public StatusAkun getStatusAkun() { return statusAkun; }
    public void setStatusAkun(StatusAkun statusAkun) { this.statusAkun = statusAkun; }
    public LocalDateTime getDibuat() { return dibuat; }
    public void setDibuat(LocalDateTime dibuat) { this.dibuat = dibuat; }

    public abstract Peran getPeran();
    public abstract List<String> getMenu();

    public boolean bolehMenyetujuiAkun() { return false; }
    public boolean bolehMengaturJadwal() { return false; }
    public boolean isAktif() { return statusAkun == StatusAkun.AKTIF; }

    @Override
    public String toString() {
        return nama + " (" + getPeran().getLabel() + " - " + statusPegawai.getLabel() + ")";
    }
}