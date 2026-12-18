package model;

import java.util.ArrayList;
import java.util.List;

/** Gangguan: wajib mencatat penyebab dan solusi sebelum selesai. */
public class Gangguan extends Tiket {
    @Override public JenisTiket getJenis() { return JenisTiket.GANGGUAN; }

    @Override
    protected List<String> validasiPenutupan() {
        List<String> kurang = new ArrayList<>();
        if (kosong(getPenyebab()))         kurang.add("Penyebab masalah wajib diisi");
        if (kosong(getRingkasanSolusi()))  kurang.add("Ringkasan solusi wajib diisi");
        return kurang;
    }
}
