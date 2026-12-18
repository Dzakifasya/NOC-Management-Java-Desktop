package model;

import java.util.ArrayList;
import java.util.List;

/** Permintaan: cukup mencatat apa yang sudah dikerjakan. */
public class Permintaan extends Tiket {
    @Override public JenisTiket getJenis() { return JenisTiket.PERMINTAAN; }

    @Override
    protected List<String> validasiPenutupan() {
        List<String> kurang = new ArrayList<>();
        if (kosong(getRingkasanSolusi())) kurang.add("Ringkasan pekerjaan wajib diisi");
        return kurang;
    }
}
