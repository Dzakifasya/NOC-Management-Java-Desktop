package model;

/** Jenis aksi pada riwayat tiket. */
public enum AksiRiwayat {
    DIBUAT("dibuat"),
    STATUS_DIUBAH("status_diubah"),
    ENGINEER_DIASSIGN("engineer_diassign"),
    PRIORITAS_DIUBAH("prioritas_diubah"),
    CATATAN("catatan");

    private final String kode;
    AksiRiwayat(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static AksiRiwayat dariKode(String kode) {
        for (AksiRiwayat e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode AksiRiwayat tidak dikenal: " + kode);
    }
}
