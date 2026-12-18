package model;

/** Alasan tiket di-pending. */
public enum AlasanPending {
    MENUNGGU_USER("menunggu_user"),
    MENUNGGU_VENDOR("menunggu_vendor"),
    MENUNGGU_JADWAL("menunggu_jadwal");

    private final String kode;
    AlasanPending(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static AlasanPending dariKode(String kode) {
        for (AlasanPending e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode AlasanPending tidak dikenal: " + kode);
    }
}
