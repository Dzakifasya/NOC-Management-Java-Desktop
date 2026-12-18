package ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

public class UITheme {

    public static boolean isDarkMode = true; // Default: Mode Malam Biru Tua Pudar

    // =========================================================================
    // PALET UTAMA: BIRU TUA, BIRU MUDA, PUTIH
    // PALET SEKUNDER: HITAM, PUTIH, ABU-ABU
    // =========================================================================
    public static final Color NAVY_DEEP       = new Color(11, 24, 43);     // #0B182B (Sidebar Biru Tua)
    public static final Color NAVY_MUTED_BG   = new Color(18, 35, 59);     // #12233B (Dasar Biru Tua Pudar Mode Malam)
    public static final Color NAVY_CARD_DARK  = new Color(26, 49, 82);     // #1A3152 (Kartu Mode Malam)
    public static final Color NAVY_ELEVATED   = new Color(33, 61, 100);    // #213D64 (Header Tabel / Hover)
    public static final Color NAVY_BORDER     = new Color(48, 82, 128);    // #305280 (Garis Border Mode Malam)

    public static final Color LIGHT_BG        = new Color(244, 247, 251);  // #F4F7FB (Dasar Putih Abu Mode Terang)
    public static final Color LIGHT_CARD      = new Color(255, 255, 255);  // #FFFFFF (Kartu Putih Bersih)
    public static final Color LIGHT_ELEVATED  = new Color(238, 244, 252);  // #EEF4FC (Header Tabel Terang)
    public static final Color LIGHT_BORDER    = new Color(203, 213, 225);  // #CBD5E1 (Abu-abu Border)

    public static final Color BLUE_PRIMARY    = new Color(33, 150, 243);   // #2196F3 (Biru Muda Utama Logo PRACNET)
    public static final Color BLUE_LIGHT_ACC  = new Color(56, 189, 248);   // #38BDF8 (Biru Muda Terang)
    public static final Color BLACK_INK       = new Color(15, 23, 42);     // #0F172A (Hitam Sekunder)
    public static final Color GRAY_MUTED      = new Color(100, 116, 139);  // #64748B (Abu-abu Sekunder)
    public static final Color GRAY_LIGHT_TEXT = new Color(186, 203, 224);  // #BACBE0 (Abu-abu Terang Mode Malam)

    // Warna Dinamis Mengikuti Mode Aktif
    public static Color BG_APP          = NAVY_MUTED_BG;
    public static Color BG_CARD         = NAVY_CARD_DARK;
    public static Color BG_HEADER       = NAVY_CARD_DARK;
    public static Color BG_SIDEBAR      = NAVY_DEEP;
    public static Color BG_SIDEBAR_HOV  = NAVY_ELEVATED;
    public static Color BG_SIDEBAR_ACT  = BLUE_PRIMARY;
    public static Color BORDER_COLOR    = NAVY_BORDER;
    public static Color ROW_ALT         = new Color(22, 42, 71);
    public static Color TEXT_PRIMARY    = Color.WHITE;
    public static Color TEXT_SECONDARY  = GRAY_LIGHT_TEXT;

    // Aksen Semantik Status (Tetap Harmonis dengan Biru, Hitam, Putih, Abu)
    public static final Color PRIMARY         = BLUE_PRIMARY;
    public static final Color SUCCESS         = new Color(16, 185, 129);
    public static final Color WARNING         = new Color(245, 158, 11);
    public static final Color DANGER          = new Color(239, 68, 68);

    // Tipografi
    public static final Font FONT_TITLE       = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD        = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL       = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BADGE       = new Font("Segoe UI", Font.BOLD, 11);

    public static void setup() {
        applyTheme(true); // Mulai dengan Mode Malam Biru Tua Pudar
    }

    public static void applyTheme(boolean darkMode) {
        isDarkMode = darkMode;
        try {
            if (darkMode) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                BG_APP         = NAVY_MUTED_BG;
                BG_CARD        = NAVY_CARD_DARK;
                BG_HEADER      = NAVY_CARD_DARK;
                BG_SIDEBAR     = NAVY_DEEP;
                BG_SIDEBAR_HOV = NAVY_ELEVATED;
                BG_SIDEBAR_ACT = BLUE_PRIMARY;
                BORDER_COLOR   = NAVY_BORDER;
                ROW_ALT        = new Color(22, 42, 71);
                TEXT_PRIMARY   = Color.WHITE;
                TEXT_SECONDARY = GRAY_LIGHT_TEXT;
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
                BG_APP         = LIGHT_BG;
                BG_CARD        = LIGHT_CARD;
                BG_HEADER      = LIGHT_CARD;
                BG_SIDEBAR     = NAVY_DEEP; // Sidebar tetap Biru Tua PRACNET agar elegan
                BG_SIDEBAR_HOV = NAVY_ELEVATED;
                BG_SIDEBAR_ACT = BLUE_PRIMARY;
                BORDER_COLOR   = LIGHT_BORDER;
                ROW_ALT        = new Color(248, 250, 252);
                TEXT_PRIMARY   = BLACK_INK;
                TEXT_SECONDARY = GRAY_MUTED;
            }

            UIManager.put("defaultFont", FONT_BODY);
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.placeholderTextColor", GRAY_MUTED);
            UIManager.put("TabbedPane.selectedBackground", BG_CARD);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 14");
        return panel;
    }

    private static JButton baseButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JButton primaryButton(String text) {
        return baseButton(text, BLUE_PRIMARY, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        Color bg = isDarkMode ? NAVY_ELEVATED : new Color(241, 245, 249);
        Color fg = isDarkMode ? Color.WHITE : BLACK_INK;
        JButton btn = baseButton(text, bg, fg);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(7, 13, 7, 13)
        ));
        return btn;
    }

    public static JButton successButton(String text) {
        return baseButton(text, SUCCESS, Color.WHITE);
    }

    public static JButton warningButton(String text) {
        return baseButton(text, WARNING, BLACK_INK);
    }

    public static JButton dangerButton(String text) {
        return baseButton(text, DANGER, Color.WHITE);
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_COLOR);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(isDarkMode ? new Color(33, 150, 243, 85) : new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(isDarkMode ? NAVY_ELEVATED : LIGHT_ELEVATED);
        header.setForeground(isDarkMode ? BLUE_LIGHT_ACC : NAVY_DEEP);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static void styleInputField(JComponent comp) {
        if (comp == null) return;

        if (comp instanceof JTextComponent tc) {
            tc.setBackground(Color.WHITE);
            tc.setForeground(BLACK_INK);
            tc.setCaretColor(BLACK_INK);
            tc.setSelectedTextColor(Color.WHITE);
            tc.setSelectionColor(BLUE_PRIMARY);
            tc.setOpaque(true);
        } else if (comp instanceof JComboBox<?> cb) {
            cb.setBackground(Color.WHITE);
            cb.setForeground(BLACK_INK);
            cb.setOpaque(true);
            if (cb.getEditor() != null && cb.getEditor().getEditorComponent() instanceof JComponent ed) {
                ed.setBackground(Color.WHITE);
                ed.setForeground(BLACK_INK);
                if (ed instanceof JTextComponent edText) {
                    edText.setCaretColor(BLACK_INK);
                }
            }
        } else if (comp instanceof JSpinner sp) {
            sp.setBackground(Color.WHITE);
            sp.setForeground(BLACK_INK);
            JComponent editor = sp.getEditor();
            if (editor != null) {
                editor.setBackground(Color.WHITE);
                editor.setForeground(BLACK_INK);
                if (editor instanceof JSpinner.DefaultEditor defEd) {
                    defEd.getTextField().setBackground(Color.WHITE);
                    defEd.getTextField().setForeground(BLACK_INK);
                    defEd.getTextField().setCaretColor(BLACK_INK);
                }
            }
        }
    }

    public static void applyInputFieldTheme(Container root) {
        if (root == null) return;
        for (Component c : root.getComponents()) {
            if (c instanceof JTextComponent || c instanceof JComboBox<?> || c instanceof JSpinner) {
                styleInputField((JComponent) c);
            }
            if (c instanceof Container child) {
                applyInputFieldTheme(child);
            }
        }
    }

    // =========================================================================
    // RENDERER BADGE STATUS YANG ADAPTIF (MODE MALAM & MODE TERANG)
    // =========================================================================
    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String val = value != null ? value.toString().toUpperCase() : "";
            lbl.setFont(FONT_BADGE);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);

            if (!isSelected) {
                if (val.contains("SELESAI") || val.contains("AKTIF") || val.contains("AMAN") || val.contains("DITERIMA") || val.contains("TERPENUHI")) {
                    lbl.setBackground(isDarkMode ? new Color(16, 185, 129, 45) : new Color(220, 252, 231));
                    lbl.setForeground(isDarkMode ? new Color(110, 231, 183) : new Color(21, 128, 61));
                } else if (val.contains("BREACH") || val.contains("HIGH") || val.contains("DITOLAK") || val.contains("NONAKTIF")) {
                    lbl.setBackground(isDarkMode ? new Color(239, 68, 68, 50) : new Color(254, 226, 226));
                    lbl.setForeground(isDarkMode ? new Color(252, 165, 165) : new Color(185, 28, 28));
                } else if (val.contains("PENDING") || val.contains("MENUNGGU") || val.contains("MENDEKATI") || val.contains("NORMAL")) {
                    lbl.setBackground(isDarkMode ? new Color(245, 158, 11, 50) : new Color(254, 243, 199));
                    lbl.setForeground(isDarkMode ? new Color(253, 224, 71) : new Color(180, 83, 9));
                } else {
                    lbl.setBackground(isDarkMode ? new Color(33, 150, 243, 55) : new Color(219, 234, 254));
                    lbl.setForeground(isDarkMode ? BLUE_LIGHT_ACC : new Color(29, 78, 216));
                }
            }
            return lbl;
        }
    }

    // =========================================================================
    // LOADER LOGO PRACNET (DARI FILE GAMBAR ATAU FALLBACK VEKTOR)
    // =========================================================================
    public static ImageIcon loadPracnetLogo(int size) {
        BufferedImage raw = null;
        try {
            InputStream is = UITheme.class.getResourceAsStream("/assets/logo_pracnet.png");
            if (is == null) is = UITheme.class.getResourceAsStream("/logo_pracnet.png");
            if (is != null) {
                raw = ImageIO.read(is);
            } else {
                File f1 = new File("src/assets/logo_pracnet.png");
                File f2 = new File("logo_pracnet.png");
                if (f1.exists()) raw = ImageIO.read(f1);
                else if (f2.exists()) raw = ImageIO.read(f2);
            }
        } catch (Exception ignored) {
        }

        // Render di resolusi 2x lalu perkecil agar anti-aliasing jauh lebih halus
        int renderSize = size * 2;
        BufferedImage highRes = new BufferedImage(renderSize, renderSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = highRes.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);

        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(2, 2, renderSize - 4, renderSize - 4));

        if (raw != null) {
            int pad = (int) (renderSize * 0.05);
            g2.setClip(new Ellipse2D.Double(4, 4, renderSize - 8, renderSize - 8));
            Image scaled = raw.getScaledInstance(renderSize - (pad * 2), renderSize - (pad * 2), Image.SCALE_SMOOTH);
            g2.drawImage(scaled, pad, pad, null);
        } else {
            g2.setColor(BLACK_INK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, (int) (renderSize * 0.20)));
            FontMetrics fm = g2.getFontMetrics();
            String txt = "PRACNET";
            g2.drawString(txt, (renderSize - fm.stringWidth(txt)) / 2, (int) (renderSize * 0.56));
        }
        g2.dispose();

        BufferedImage finalImg = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gFinal = finalImg.createGraphics();
        gFinal.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gFinal.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        gFinal.drawImage(highRes, 0, 0, size, size, null);
        gFinal.dispose();

        return new ImageIcon(finalImg);
    }

    public static JButton accentButton(String text) {
        Color bg = isDarkMode ? new Color(21, 94, 117) : new Color(224, 242, 254);
        Color fg = isDarkMode ? new Color(186, 230, 253) : new Color(3, 105, 161);
        JButton btn = baseButton(text, bg, fg);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLUE_LIGHT_ACC, 2, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }
}