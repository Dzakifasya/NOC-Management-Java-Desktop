package model;

/** Peran / Jabatan pengguna aplikasi PRACNET-NOC. */
public enum Peran {
    ADMIN("admin", "Admin Sistem"),
    NOC("noc", "NOC"),
    LEAD_NOC("lead_noc", "Lead NOC"),
    ENGINEER("engineer", "Engineer"),
    LEAD_ENGINEER("lead_engineer", "Lead Engineer");

    private final String kode;
    private final String label;

    Peran(String kode, String label) {
        this.kode = kode;
        this.label = label;
    }

    /** Nilai yang disimpan di kolom database. */
    public String getKode() { return kode; }

    public String getLabel() { return label; }

    /** Mengubah teks dari database menjadi enum. */
    public static Peran dariKode(String kode) {
        for (Peran e : values()) if (e.kode.equalsIgnoreCase(kode)) return e;
        throw new IllegalArgumentException("Kode Peran tidak dikenal: " + kode);
    }

    @Override
    public String toString() { return label; }
}