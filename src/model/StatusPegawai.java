package model;

/** Kategori status kepegawaian tim NOC & Engineer. */
public enum StatusPegawai {
    KONTRAK("Kontrak"),
    MAGANG("Magang"),
    PKL("PKL");

    private final String label;
    StatusPegawai(String label) { this.label = label; }

    public String getLabel() { return label; }

    public static StatusPegawai dariLabel(String teks) {
        if (teks == null || teks.trim().isEmpty()) return KONTRAK;
        for (StatusPegawai s : values()) {
            if (s.label.equalsIgnoreCase(teks.trim())) return s;
        }
        return KONTRAK;
    }

    @Override
    public String toString() { return label; }
}