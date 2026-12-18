package model;

import java.util.Arrays;
import java.util.List;

/** Engineer: menangani tiket, membuat handover, menulis knowledge base. */
public class Engineer extends Pengguna {
    @Override public Peran getPeran() { return Peran.ENGINEER; }

    @Override public List<String> getMenu() {
        return Arrays.asList("Dashboard", "Tiket Layanan", "Jadwal Shift", "Handover", "Knowledge Base");
    }
}
