package model;

import java.time.LocalDateTime;

/** Data lengkap tiket hasil JOIN untuk tampilan detail dan dokumen PDF. */
public class DetailTiket {
    private int id;
    private String kode, judul, deskripsi, client, pic, kategori, jenis, sumberLaporan;
    private String pembuat, engineer, prioritas, status, alasanPending, penyebab, ringkasanSolusi;
    private LocalDateTime dibuat, responPada, selesaiPada;

    public int getId(){return id;} public void setId(int v){id=v;}
    public String getKode(){return kode;} public void setKode(String v){kode=v;}
    public String getJudul(){return judul;} public void setJudul(String v){judul=v;}
    public String getDeskripsi(){return deskripsi;} public void setDeskripsi(String v){deskripsi=v;}
    public String getClient(){return client;} public void setClient(String v){client=v;}
    public String getPic(){return pic;} public void setPic(String v){pic=v;}
    public String getKategori(){return kategori;} public void setKategori(String v){kategori=v;}
    public String getJenis(){return jenis;} public void setJenis(String v){jenis=v;}
    public String getSumberLaporan(){return sumberLaporan;} public void setSumberLaporan(String v){sumberLaporan=v;}
    public String getPembuat(){return pembuat;} public void setPembuat(String v){pembuat=v;}
    public String getEngineer(){return engineer;} public void setEngineer(String v){engineer=v;}
    public String getPrioritas(){return prioritas;} public void setPrioritas(String v){prioritas=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getAlasanPending(){return alasanPending;} public void setAlasanPending(String v){alasanPending=v;}
    public String getPenyebab(){return penyebab;} public void setPenyebab(String v){penyebab=v;}
    public String getRingkasanSolusi(){return ringkasanSolusi;} public void setRingkasanSolusi(String v){ringkasanSolusi=v;}
    public LocalDateTime getDibuat(){return dibuat;} public void setDibuat(LocalDateTime v){dibuat=v;}
    public LocalDateTime getResponPada(){return responPada;} public void setResponPada(LocalDateTime v){responPada=v;}
    public LocalDateTime getSelesaiPada(){return selesaiPada;} public void setSelesaiPada(LocalDateTime v){selesaiPada=v;}
}
