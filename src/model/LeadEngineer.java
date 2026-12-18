package model;

import java.util.*;

public class LeadEngineer extends Pengguna {
    @Override public Peran getPeran() { return Peran.LEAD_ENGINEER; }

    @Override
    public List<String> getMenu() {
        return Arrays.asList("TIKET", "SHIFT", "KB");
    }

    @Override
    public boolean bolehMengaturJadwal() { return true; }
}