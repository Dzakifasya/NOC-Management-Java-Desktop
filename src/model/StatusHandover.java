package model;

/** Status handover antar shift. */
public enum StatusHandover {
    DRAFT("draft"),
    DISERAHKAN("diserahkan"),
    DITERIMA("diterima");

    private final String kode;
    StatusHandover(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static StatusHandover dariKode(String kode) {
        for (StatusHandover e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode StatusHandover tidak dikenal: " + kode);
    }
}
