package model;

/** Membuat subtype bisnis tiket yang telah ada; kategori master tetap disimpan melalui id_kategori. */
public final class TiketFactory {
    private TiketFactory() {}

    public static Tiket buat(JenisTiket jenis) {
        return jenis == JenisTiket.GANGGUAN ? new Gangguan() : new Permintaan();
    }

    public static Tiket buatUntukKategori(int idKategori) {
        return buat(idKategori == 1 ? JenisTiket.GANGGUAN : JenisTiket.PERMINTAAN);
    }
}
