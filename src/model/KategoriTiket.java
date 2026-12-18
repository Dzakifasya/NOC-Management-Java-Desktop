package model;

/** Master kategori tiket sesuai tabel kategori_tiket (id, jenis). */
public class KategoriTiket {
    private int id;
    private String jenis;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    @Override
    public String toString() { return jenis == null ? "" : jenis; }
}
