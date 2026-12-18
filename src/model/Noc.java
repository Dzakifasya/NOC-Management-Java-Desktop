package model;

import java.util.*;

public class Noc extends Pengguna {
    @Override public Peran getPeran() { return Peran.NOC; }

    @Override
    public List<String> getMenu() {
        return Arrays.asList("TIKET", "SHIFT", "KB");
    }
}