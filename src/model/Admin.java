package model;

import java.util.Arrays;
import java.util.List;

/** Admin: mengelola semua, termasuk menyetujui akun baru. */
public class Admin extends Pengguna {
    @Override public Peran getPeran() { return Peran.ADMIN; }

    @Override public List<String> getMenu() {
        return Arrays.asList("Dashboard", "Tiket Layanan", "Jadwal Shift", "Handover",
                             "Knowledge Base", "Client & Kategori Tiket", "Kelola Pengguna", "Laporan");
    }
    @Override public boolean bolehMenyetujuiAkun() { return true; }
    @Override public boolean bolehMengaturJadwal() { return true; }
}
