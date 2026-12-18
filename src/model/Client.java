package model;

/** Perusahaan klien sesuai kolom tabel client. */
public class Client {
    private int id;
    private String namaPerusahaan;
    private String pic;
    private String kontak;
    private String email;
    private boolean aktif = true;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNamaPerusahaan() { return namaPerusahaan; }
    public void setNamaPerusahaan(String namaPerusahaan) { this.namaPerusahaan = namaPerusahaan; }
    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }
    public String getKontak() { return kontak; }
    public void setKontak(String kontak) { this.kontak = kontak; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public String toString() { return namaPerusahaan == null ? "" : namaPerusahaan; }
}
