package model;

/** Jenis tiket. */
public enum JenisTiket {
    GANGGUAN("gangguan"),
    PERMINTAAN("permintaan");

    private final String kode;
    JenisTiket(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static JenisTiket dariKode(String kode) {
        for (JenisTiket e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode JenisTiket tidak dikenal: " + kode);
    }
}
