package util;

import model.DetailTiket;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Pembuat PDF ringan tanpa dependency tambahan; isi selalu berasal dari DetailTiket DAO. */
public final class PDFTiketExporter {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private PDFTiketExporter() {}

    public static void simpan(DetailTiket d, Path tujuan) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("DETAIL TIKET PRACNET-NOC");
        lines.add("Kode Tiket: " + nilai(d.getKode()));
        lines.add("==============================================================");
        tambah(lines, "Judul", d.getJudul());
        tambah(lines, "Deskripsi", d.getDeskripsi());
        tambah(lines, "Client", d.getClient());
        tambah(lines, "PIC Client", d.getPic());
        tambah(lines, "Kategori", d.getKategori());
        tambah(lines, "Kategori Tiket", d.getJenis());
        tambah(lines, "Sumber Laporan", d.getSumberLaporan());
        tambah(lines, "Pembuat", d.getPembuat());
        tambah(lines, "Engineer", d.getEngineer());
        tambah(lines, "Prioritas", d.getPrioritas());
        tambah(lines, "Status", d.getStatus());
        tambah(lines, "Dibuat", tanggal(d.getDibuat()));
        tambah(lines, "Waktu Respons", tanggal(d.getResponPada()));
        tambah(lines, "Waktu Selesai", tanggal(d.getSelesaiPada()));
        tambah(lines, "Alasan Pending", d.getAlasanPending());
        tambah(lines, "Penyebab Gangguan", d.getPenyebab());
        tambah(lines, "Ringkasan Solusi", d.getRingkasanSolusi());
        lines.add("");
        lines.add("Dokumen dibuat oleh aplikasi PRACNET-NOC.");
        List<String> wrapped = new ArrayList<>();
        for (String line : lines) {
            if (line.length() <= 88) wrapped.add(line);
            else {
                String remaining = line;
                while (remaining.length() > 88) {
                    int cut = remaining.lastIndexOf(' ', 88);
                    if (cut < 1) cut = 88;
                    wrapped.add(remaining.substring(0, cut));
                    remaining = "  " + remaining.substring(cut).trim();
                }
                wrapped.add(remaining);
            }
        }
        List<List<String>> pages = new ArrayList<>();
        for (int i=0; i<wrapped.size(); i+=48)
            pages.add(wrapped.subList(i, Math.min(i+48, wrapped.size())));
        if (pages.isEmpty()) pages.add(List.of("DETAIL TIKET PRACNET-NOC"));

        int pageCount = pages.size();
        int objectCount = 3 + pageCount * 2;
        StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        addObj(pdf, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids = new StringBuilder("[");
        for (int p=0; p<pageCount; p++) kids.append(4+p*2).append(" 0 R ");
        kids.append("]");
        addObj(pdf, offsets, 2, "<< /Type /Pages /Kids "+kids+" /Count "+pageCount+" >>");
        addObj(pdf, offsets, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");

        for (int p=0; p<pageCount; p++) {
            int pageObj = 4+p*2, streamObj = pageObj+1;
            StringBuilder content = new StringBuilder("BT\n/F1 10 Tf\n50 790 Td\n14 TL\n");
            for (String line : pages.get(p)) {
                content.append("(").append(escape(line)).append(") Tj\nT*\n");
            }
            content.append("ET\n");
            byte[] stream = content.toString().getBytes(StandardCharsets.ISO_8859_1);
            addObj(pdf, offsets, pageObj, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents "+streamObj+" 0 R >>");
            addStreamObj(pdf, offsets, streamObj, stream);
        }
        int xref = pdf.length();
        pdf.append("xref\n0 ").append(objectCount+1).append("\n");
        pdf.append("0000000000 65535 f \n");
        for (int i=1; i<offsets.size(); i++)
            pdf.append(String.format("%010d 00000 n \n", offsets.get(i)));
        pdf.append("trailer\n<< /Size ").append(objectCount+1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(xref).append("\n%%EOF");
        Files.write(tujuan, pdf.toString().getBytes(StandardCharsets.ISO_8859_1));
    }
    private static void tambah(List<String> l, String label, String value) {
        String v = nilai(value);
        String[] parts = v.split("\\R", -1);
        l.add(label + ": " + parts[0]);
        for (int i=1;i<parts.length;i++) l.add("  " + parts[i]);
    }
    private static String nilai(String s) { return s == null || s.isBlank() ? "-" : s.trim(); }
    private static String tanggal(java.time.LocalDateTime t) { return t == null ? "-" : t.format(FORMAT); }
    private static String escape(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            char out = c <= 255 ? c : '?';
            if (out == '(' || out == ')' || out == '\\') b.append('\\');
            if (out < 32 || out > 255) out = '?';
            b.append(out);
        }
        return b.toString();
    }
    private static void addObj(StringBuilder pdf, List<Integer> offsets, int id, String body) {
        offsets.add(pdf.length()); pdf.append(id).append(" 0 obj\n").append(body).append("\nendobj\n");
    }
    private static void addStreamObj(StringBuilder pdf, List<Integer> offsets, int id, byte[] data) {
        offsets.add(pdf.length());
        pdf.append(id).append(" 0 obj\n<< /Length ").append(data.length).append(" >>\nstream\n");
        pdf.append(new String(data, StandardCharsets.ISO_8859_1));
        pdf.append("endstream\nendobj\n");
    }
}
