package model;

/** Kanal tempat klien melapor. */
public enum SumberLaporan {
    TELEGRAM("Telegram"),
    WHATSAPP("WhatsApp"),
    EMAIL("Email"),
    TELEPON("Telepon"),
    LAINNYA("Lainnya");

    private final String kode;
    SumberLaporan(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static SumberLaporan dariKode(String kode) {
        for (SumberLaporan e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode SumberLaporan tidak dikenal: " + kode);
    }
}
