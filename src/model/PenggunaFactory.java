package model;

/** Membuat objek Pengguna yang tepat berdasarkan peran. */
public class PenggunaFactory {
    private PenggunaFactory() {}

    public static Pengguna buat(Peran peran) {
        switch (peran) {
            case ADMIN:         return new Admin();
            case NOC:           return new Noc();
            case LEAD_NOC:      return new LeadNoc();
            case LEAD_ENGINEER: return new LeadEngineer();
            default:            return new Engineer();
        }
    }
}