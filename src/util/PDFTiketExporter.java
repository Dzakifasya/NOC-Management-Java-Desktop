package util;

import model.DetailTiket;

import java.io.ByteArrayOutputStream;
import java.io.File;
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
    private static final int MAX_LINE_CHARS = 88;
    private static final int LINES_PER_PAGE = 48;

    private PDFTiketExporter() {}

    public static void simpan(DetailTiket d, Path tujuan) throws IOException {
        simpan(d, tujuan, List.of());
    }

    public static void simpan(DetailTiket d, Path tujuan, List<File> evidenceFiles) throws IOException {
        if (d == null) {
            throw new IllegalArgumentException("DetailTiket tidak boleh null.");
        }
        if (tujuan == null) {
            throw new IllegalArgumentException("Path tujuan tidak boleh null.");
        }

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

        if (evidenceFiles != null && !evidenceFiles.isEmpty()) {
            lines.add("");
            lines.add("Lampiran Evidence (referensi):");
            for (File f : evidenceFiles) {
                if (f == null) continue;
                try {
                    String status = Files.exists(f.toPath()) ? "ada" : "tidak ditemukan";
                    lines.add("  - " + f.getName() + " (" + status + ")");
                } catch (Exception ignored) {
                    lines.add("  - " + f.getName() + " (diabaikan)");
                }
            }
        }

        lines.add("");
        lines.add("Dokumen dibuat oleh aplikasi PRACNET-NOC.");

        List<String> wrapped = bungkusBaris(lines);
        List<List<String>> pages = bagiHalaman(wrapped);

        int pageCount = pages.size();
        int objectCount = 3 + pageCount * 2;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeAscii(out, "%PDF-1.4\n");

        int[] offsets = new int[objectCount + 1];

        StringBuilder kids = new StringBuilder("[");
        for (int p = 0; p < pageCount; p++) {
            kids.append(4 + p * 2).append(" 0 R ");
        }
        kids.append("]");

        writeObj(out, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        writeObj(out, offsets, 2, "<< /Type /Pages /Kids " + kids + " /Count " + pageCount + " >>");
        writeObj(out, offsets, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");

        for (int p = 0; p < pageCount; p++) {
            int pageObj = 4 + p * 2;
            int streamObj = pageObj + 1;

            StringBuilder content = new StringBuilder("BT\n/F1 10 Tf\n50 790 Td\n14 TL\n");
            for (String line : pages.get(p)) {
                content.append("(").append(escapePdfString(line)).append(") Tj\nT*\n");
            }
            content.append("ET\n");
            byte[] streamBytes = content.toString().getBytes(StandardCharsets.ISO_8859_1);

            String pageDict = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R >> >> /Contents " + streamObj + " 0 R >>";
            writeObj(out, offsets, pageObj, pageDict);
            writeStreamObj(out, offsets, streamObj, streamBytes);
        }

        int xrefOffset = out.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(objectCount + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int i = 1; i <= objectCount; i++) {
            xref.append(String.format("%010d 00000 n \n", offsets[i]));
        }
        xref.append("trailer\n<< /Size ").append(objectCount + 1).append(" /Root 1 0 R >>\n")
                .append("startxref\n").append(xrefOffset).append("\n%%EOF\n");
        writeAscii(out, xref.toString());

        Path parent = tujuan.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(tujuan, out.toByteArray());
    }

    private static List<String> bungkusBaris(List<String> lines) {
        List<String> wrapped = new ArrayList<>();
        for (String line : lines) {
            if (line.length() <= MAX_LINE_CHARS) {
                wrapped.add(line);
                continue;
            }
            String remaining = line;
            while (remaining.length() > MAX_LINE_CHARS) {
                int cut = remaining.lastIndexOf(' ', MAX_LINE_CHARS);
                if (cut < 1) {
                    cut = MAX_LINE_CHARS;
                }
                wrapped.add(remaining.substring(0, cut));
                remaining = "  " + remaining.substring(cut).trim();
            }
            wrapped.add(remaining);
        }
        return wrapped;
    }

    private static List<List<String>> bagiHalaman(List<String> wrapped) {
        List<List<String>> pages = new ArrayList<>();
        for (int i = 0; i < wrapped.size(); i += LINES_PER_PAGE) {
            pages.add(wrapped.subList(i, Math.min(i + LINES_PER_PAGE, wrapped.size())));
        }
        if (pages.isEmpty()) {
            pages.add(List.of("DETAIL TIKET PRACNET-NOC"));
        }
        return pages;
    }

    private static void tambah(List<String> lines, String label, String value) {
        String v = nilai(value);
        String[] parts = v.split("\\R", -1);
        lines.add(label + ": " + parts[0]);
        for (int i = 1; i < parts.length; i++) {
            lines.add("  " + parts[i]);
        }
    }

    private static String nilai(String s) {
        return (s == null || s.isBlank()) ? "-" : s.trim();
    }

    private static String tanggal(java.time.LocalDateTime t) {
        return t == null ? "-" : t.format(FORMAT);
    }

    private static String escapePdfString(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            char out = (c >= 32 && c <= 255 && c != 127) ? c : '?';
            if (out == '(' || out == ')' || out == '\\') {
                b.append('\\');
            }
            b.append(out);
        }
        return b.toString();
    }

    private static void writeObj(ByteArrayOutputStream out, int[] offsets, int id, String body) throws IOException {
        offsets[id] = out.size();
        writeAscii(out, id + " 0 obj\n" + body + "\nendobj\n");
    }

    private static void writeStreamObj(ByteArrayOutputStream out, int[] offsets, int id, byte[] data) throws IOException {
        offsets[id] = out.size();
        writeAscii(out, id + " 0 obj\n<< /Length " + data.length + " >>\nstream\n");
        out.write(data);
        writeAscii(out, "\nendstream\nendobj\n");
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}