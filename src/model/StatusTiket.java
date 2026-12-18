package model;

/** Status tiket (kolom kanban). PENDING = tiket ditunda. */
public enum StatusTiket {
    BARU("baru"),
    IN_PROGRESS("in_progress"),
    PENDING("pending"),
    SELESAI("selesai");

    private final String kode;
    StatusTiket(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static StatusTiket dariKode(String kode) {
        for (StatusTiket e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode StatusTiket tidak dikenal: " + kode);
    }
}
