package model;

import java.time.*;
import java.util.*;
/** Definisi shift kerja. */
public class Shift {
    private int id;
    private String namaShift;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNamaShift() { return namaShift; }
    public void setNamaShift(String namaShift) { this.namaShift = namaShift; }
    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public void setJamSelesai(LocalTime jamSelesai) { this.jamSelesai = jamSelesai; }

    /** Apakah waktu tertentu berada dalam shift ini? Shift malam (23:00-07:00) melewati tengah malam. */
    public boolean cakup(LocalTime waktu) {
        if (jamMulai.isBefore(jamSelesai))
            return !waktu.isBefore(jamMulai) && waktu.isBefore(jamSelesai);
        return !waktu.isBefore(jamMulai) || waktu.isBefore(jamSelesai);
    }
}
