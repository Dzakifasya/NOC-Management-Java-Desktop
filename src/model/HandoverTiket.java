package model;

import java.time.*;
import java.util.*;
/** Tiket yang diserahkan dalam handover, beserta catatan tindak lanjut. */
public class HandoverTiket {
    private int id;
    private int idHandover;
    private int idTiket;
    private String kodeTiket;
    private String catatan;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdHandover() { return idHandover; }
    public void setIdHandover(int idHandover) { this.idHandover = idHandover; }
    public int getIdTiket() { return idTiket; }
    public void setIdTiket(int idTiket) { this.idTiket = idTiket; }
    public String getKodeTiket() { return kodeTiket; }
    public void setKodeTiket(String kodeTiket) { this.kodeTiket = kodeTiket; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}
