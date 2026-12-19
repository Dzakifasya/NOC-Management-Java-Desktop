package model;

public class LaporanTiket {

    private int id;
    private String kode;
    private String judul;
    private String namaClient;
    private String namaKategori;
    private String prioritas;
    private String status;
    private String namaPembuat;
    private String namaEngineer;

    public LaporanTiket() {
    }

    public LaporanTiket(
            int id,
            String kode,
            String judul,
            String namaClient,
            String namaKategori,
            String prioritas,
            String status,
            String namaPembuat,
            String namaEngineer
    ) {
        this.id = id;
        this.kode = kode;
        this.judul = judul;
        this.namaClient = namaClient;
        this.namaKategori = namaKategori;
        this.prioritas = prioritas;
        this.status = status;
        this.namaPembuat = namaPembuat;
        this.namaEngineer = namaEngineer;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getNamaClient() {
        return namaClient;
    }

    public void setNamaClient(String namaClient) {
        this.namaClient = namaClient;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(String prioritas) {
        this.prioritas = prioritas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNamaPembuat() {
        return namaPembuat;
    }

    public void setNamaPembuat(String namaPembuat) {
        this.namaPembuat = namaPembuat;
    }

    public String getNamaEngineer() {
        return namaEngineer;
    }

    public void setNamaEngineer(String namaEngineer) {
        this.namaEngineer = namaEngineer;
    }
}