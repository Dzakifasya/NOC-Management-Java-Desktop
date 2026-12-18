package model;

import java.util.*;

public class LeadNoc extends Pengguna {
    @Override public Peran getPeran() { return Peran.LEAD_NOC; }

    @Override
    public List<String> getMenu() {
        return Arrays.asList("TIKET", "SHIFT", "KB");
    }

    @Override
    public boolean bolehMengaturJadwal() { return true; }
}