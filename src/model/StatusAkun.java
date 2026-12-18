package model;

/** Status akun: daftar -> menunggu -> di-ACC admin -> aktif. */
public enum StatusAkun {
    MENUNGGU("menunggu"),
    AKTIF("aktif"),
    DITOLAK("ditolak"),
    NONAKTIF("nonaktif");

    private final String kode;
    StatusAkun(String kode) { this.kode = kode; }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    /** Mengubah teks dari database menjadi enum. */
    public static StatusAkun dariKode(String kode) {
        for (StatusAkun e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode StatusAkun tidak dikenal: " + kode);
    }
}
