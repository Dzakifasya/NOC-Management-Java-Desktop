package model;

import java.time.*;
import java.util.*;
/** Catatan knowledge base: gejala, langkah, solusi. */
public class Troubleshooting {
    private int id;
    private Integer idTiket;
    private Integer idKategori;
    private int idPenulis;
    private String namaPenulis;
    private String judul;
    private String gejala;
    private String langkah;
    private String solusi;
    private LocalDateTime dibuat;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getIdTiket() { return idTiket; }
    public void setIdTiket(Integer idTiket) { this.idTiket = idTiket; }
    public Integer getIdKategori() { return idKategori; }
    public void setIdKategori(Integer idKategori) { this.idKategori = idKategori; }
    public int getIdPenulis() { return idPenulis; }
    public void setIdPenulis(int idPenulis) { this.idPenulis = idPenulis; }
    public String getNamaPenulis() { return namaPenulis; }
    public void setNamaPenulis(String namaPenulis) { this.namaPenulis = namaPenulis; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getGejala() { return gejala; }
    public void setGejala(String gejala) { this.gejala = gejala; }
    public String getLangkah() { return langkah; }
    public void setLangkah(String langkah) { this.langkah = langkah; }
    public String getSolusi() { return solusi; }
    public void setSolusi(String solusi) { this.solusi = solusi; }
    public LocalDateTime getDibuat() { return dibuat; }
    public void setDibuat(LocalDateTime dibuat) { this.dibuat = dibuat; }
}
