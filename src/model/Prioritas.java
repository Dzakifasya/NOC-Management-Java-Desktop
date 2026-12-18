package model;

/** Prioritas tiket. */
public enum Prioritas {
    HIGH("high"),
    NORMAL("normal"),
    LOW("low");

    private final String kode;
    Prioritas(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static Prioritas dariKode(String kode) {
        for (Prioritas e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode Prioritas tidak dikenal: " + kode);
    }
}
