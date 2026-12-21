package ui;

import com.formdev.flatlaf.FlatClientProperties;
import dao.ClientDAOInterface;
import dao.ClientDAOImpl;
import dao.JadwalShiftDAOInterface;
import dao.JadwalShiftDAOImpl;
import dao.KategoriTiketDAOInterface;
import dao.KategoriTiketDAOImpl;
import dao.PenggunaDAOInterface;
import dao.PenggunaDAOImpl;
import dao.TiketDAOInterface;
import dao.TiketDAOImpl;
import dao.ShiftDAOInterface;
import dao.ShiftDAOImpl;
import dao.HandoverDAOInterface;
import dao.HandoverDAOImpl;
import dao.TroubleshootingDAOInterface;
import dao.TroubleshootingDAOImpl;
import model.*;
import util.PDFTiketExporter;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DashboardFrame extends JFrame {

    private static final int MAX_EVIDENCE_FILES = 3;

    private final Pengguna userLogin;
    private final TiketDAOInterface tiketDAO = new TiketDAOImpl();
    private final ShiftDAOInterface shiftDAO = new ShiftDAOImpl();
    private final HandoverDAOInterface handoverDAO = new HandoverDAOImpl();
    private final TroubleshootingDAOInterface troubleshootingDAO = new TroubleshootingDAOImpl();
    private final ClientDAOInterface clientDAO = new ClientDAOImpl();
    private final KategoriTiketDAOInterface kategoriDAO = new KategoriTiketDAOImpl();
    private final JadwalShiftDAOInterface jadwalDAO = new JadwalShiftDAOImpl();
    private final PenggunaDAOInterface penggunaDAO = new PenggunaDAOImpl();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<JButton> navButtons = new ArrayList<>();
    private final Map<String, JButton> navButtonMap = new HashMap<>();

    private String currentCard = "DASHBOARD";
    private JLabel lblPageTitle;
    private JLabel lblPageSub;

    // Status buka/tutup (collapse) per grup dropdown
    private final Set<String> grupTerlipat = new HashSet<>();

    // KPI & Petugas Sedang Bertugas Halaman Dashboard Utama
    private JLabel dashKpiTotal, dashKpiAktif, dashKpiPending, dashKpiShiftHariIni;
    private JLabel lblSedangBertugasNoc;
    private JLabel lblSedangBertugasEngineer;

    // Tabel Laporan JOIN Halaman Dashboard Utama
    private DefaultTableModel modelDashLaporanTiket;
    private JTable tblDashLaporanTiket;

    // Cache master data
    private List<Tiket> cacheTiket = new ArrayList<>();
    private List<LaporanTiket> cacheLaporanTiket = new ArrayList<>();
    private List<Client> cacheClients = new ArrayList<>();
    private List<Shift> cacheShifts = new ArrayList<>();
    private final Map<Integer, Pengguna> mapPengguna = new HashMap<>();

    // Halaman Tiket
    private DefaultTableModel modelTiket;
    private JTable tblTiket;
    private JTextField txtCariTiket;
    private JComboBox<String> cbFilterRentang;
    private JComboBox<String> cbFilterStatus;
    private final List<Tiket> barisTiketMap = new ArrayList<>();
    private final List<String> grupKeyTiketMap = new ArrayList<>();

    // Halaman Jadwal Shift
    private DefaultTableModel modelJadwal;
    private JTable tblJadwal;
    private JTextField txtCariJadwal;
    private JComboBox<String> cbFilterPeriodeJadwal;
    private LocalDate tanggalAcuanJadwal = LocalDate.now();
    private List<JadwalShift> cacheJadwal = new ArrayList<>();
    private final List<JadwalShift> barisJadwalMap = new ArrayList<>();
    private final List<String> grupKeyJadwalMap = new ArrayList<>();
    private final List<LocalDate> tanggalSlotJadwalMap = new ArrayList<>();

    // Halaman Handover
    private DefaultTableModel modelHandover;
    private JTable tblHandover;
    private JTextField txtCariHandover;
    private JComboBox<String> cbFilterStatusHandover;
    private JComboBox<String> cbFilterPeriodeHandover;
    private JButton btnEditHandover;
    private JButton btnTerimaHandover;
    private JLabel hoKpiTotal, hoKpiPending, hoKpiDiterima, hoKpiHariIni;
    private JTextArea txtPreviewHandover;
    private List<Handover> cacheHandover = new ArrayList<>();
    private final List<Handover> barisHandoverMap = new ArrayList<>();
    private final List<String> grupKeyHandoverMap = new ArrayList<>();

    // Halaman Knowledge Base
    private DefaultTableModel modelKB;
    private JTable tblKB;
    private List<Troubleshooting> cacheKB = new ArrayList<>();

    // Halaman Admin CRUD
    private DefaultTableModel modelAdminUser;
    private JTable tblAdminUser;
    private List<Pengguna> cacheUsers = new ArrayList<>();
    private DefaultTableModel modelAdminClient;
    private JTable tblAdminClient;
    private DefaultTableModel modelAdminKat;
    private JTable tblAdminKat;
    private List<KategoriTiket> cacheKategori = new ArrayList<>();

    private final DateTimeFormatter fmtWaktu = DateTimeFormatter.ofPattern("dd MMM HH:mm");

    // =========================================================================
    // PUSAT PRIVILEGE (ADMIN vs PEGAWAI OPERASIONAL SETARA) & DAO SAFE CALL
    // =========================================================================
    private enum AksiPriv {
        BUAT_TIKET,
        EDIT_TIKET,
        UBAH_STATUS_TIKET,
        HAPUS_TIKET,
        KELOLA_JADWAL,
        HAPUS_JADWAL,
        BUAT_HANDOVER,
        EDIT_HANDOVER,
        TERIMA_HANDOVER,
        HAPUS_HANDOVER,
        KELOLA_KB,
        KELOLA_MASTER_DATA
    }

    private boolean isAdmin() {
        return userLogin.getPeran() == Peran.ADMIN;
    }

    private boolean isAdminAtauLeadNoc() {
        return userLogin.getPeran() == Peran.ADMIN || userLogin.getPeran() == Peran.LEAD_NOC;
    }

    private boolean isPegawaiOperasional() {
        return switch (userLogin.getPeran()) {
            case NOC, LEAD_NOC, ENGINEER, LEAD_ENGINEER -> true;
            default -> false;
        };
    }

    private boolean boleh(AksiPriv aksi) {
        return boleh(aksi, null);
    }

    private boolean boleh(AksiPriv aksi, Object target) {
        return switch (aksi) {
            case KELOLA_MASTER_DATA, HAPUS_TIKET, HAPUS_HANDOVER -> isAdmin();

            case KELOLA_JADWAL, HAPUS_JADWAL -> isAdminAtauLeadNoc();

            case BUAT_TIKET, UBAH_STATUS_TIKET, BUAT_HANDOVER, TERIMA_HANDOVER, KELOLA_KB ->
                    isAdmin() || isPegawaiOperasional();

            case EDIT_TIKET -> {
                if (!(target instanceof Tiket t)) yield false;
                if (isAdmin()) yield true;
                if (!isPegawaiOperasional()) yield false;
                boolean aktif = t.getStatus() != StatusTiket.SELESAI;
                if (userLogin.getPeran() == Peran.ENGINEER || userLogin.getPeran() == Peran.LEAD_ENGINEER) {
                    yield aktif && (t.getIdEngineer() == 0 || t.getIdEngineer() == userLogin.getId());
                }
                yield aktif;
            }

            case EDIT_HANDOVER -> {
                if (!(target instanceof Handover h)) yield false;
                if (isAdmin()) yield h.getStatus() != StatusHandover.DITERIMA;
                yield isPegawaiOperasional()
                        && h.getIdPembuat() == userLogin.getId()
                        && h.getStatus() != StatusHandover.DITERIMA;
            }
        };
    }

    private boolean cekIzinAtauTolak(AksiPriv aksi, Object target, String pesanPenolakan) {
        if (boleh(aksi, target)) return true;
        JOptionPane.showMessageDialog(this, pesanPenolakan, "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private boolean panggilMethodDao(Object dao, String[] candidateNames, Class<?>[] paramTypes, Object[] args) throws Exception {
        for (String name : candidateNames) {
            for (Method m : dao.getClass().getMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == paramTypes.length) {
                    boolean cocok = true;
                    Class<?>[] actual = m.getParameterTypes();
                    for (int i = 0; i < paramTypes.length; i++) {
                        if (!actual[i].isAssignableFrom(paramTypes[i]) && !isPrimitiveCompatible(actual[i], paramTypes[i])) {
                            cocok = false;
                            break;
                        }
                    }
                    if (cocok) {
                        m.invoke(dao, args);
                        return true;
                    }
                }
            }
        }
        throw new NoSuchMethodException("Method tidak ditemukan di " + dao.getClass().getSimpleName() + ": " + String.join("/", candidateNames));
    }

    private boolean isPrimitiveCompatible(Class<?> target, Class<?> source) {
        if (target == int.class && (source == Integer.class || source == int.class)) return true;
        if (target == long.class && (source == Long.class || source == long.class)) return true;
        if (target == boolean.class && (source == Boolean.class || source == boolean.class)) return true;
        return false;
    }

    private void setOptionalStringProperty(Object target, String value, String... setterNames) {
        if (target == null || value == null) return;
        for (String setter : setterNames) {
            try {
                Method m = target.getClass().getMethod(setter, String.class);
                m.invoke(target, value);
                return;
            } catch (Exception ignored) {
            }
        }
    }

    private void setOptionalIntProperty(Object target, int value, String... setterNames) {
        if (target == null) return;
        for (String setter : setterNames) {
            try {
                Method m = target.getClass().getMethod(setter, int.class);
                m.invoke(target, value);
                return;
            } catch (Exception ignored) {
            }
        }
    }

    private String ambilUsernamePembuatTiket(Tiket t) {
        if (t == null) return "-";
        String fromModel = invokableString(t,
                "getUsernamePembuat", "getPembuatUsername", "getDibuatOleh", "getCreatorUsername", "getNamaPembuat");
        if (fromModel != null && !fromModel.trim().isEmpty()) {
            return fromModel.trim().startsWith("@") ? fromModel.trim() : "@" + fromModel.trim();
        }

        String idPembuatStr = invokableString(t, "getIdPembuat", "getIdUserPembuat", "getCreatedBy");
        if (idPembuatStr != null) {
            try {
                int idPembuat = Integer.parseInt(idPembuatStr);
                Pengguna p = mapPengguna.get(idPembuat);
                if (p != null && p.getUsername() != null && !p.getUsername().isEmpty()) {
                    return "@" + p.getUsername();
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (t.getDeskripsi() != null) {
            Matcher m = Pattern.compile("\\[Dibuat oleh\\]:\\s*@?([A-Za-z0-9._-]+)").matcher(t.getDeskripsi());
            if (m.find()) {
                return "@" + m.group(1);
            }
        }
        return "-";
    }

    private String ambilLabelPeranJadwal(JadwalShift j) {
        if (j == null) return "-";
        String peranRaw = j.getPeranPengguna();
        if (peranRaw == null || peranRaw.trim().isEmpty()) {
            Pengguna p = mapPengguna.get(j.getIdPengguna());
            if (p != null && p.getPeran() != null) {
                return p.getPeran().getLabel();
            }
            return "-";
        }
        String lower = peranRaw.toLowerCase();
        if (lower.contains("lead") && lower.contains("noc")) return "Lead NOC";
        if (lower.contains("noc")) return "NOC";
        if (lower.contains("lead") && lower.contains("engineer")) return "Lead Engineer";
        if (lower.contains("engineer")) return "Engineer";
        return peranRaw;
    }

    private boolean isNocRole(JadwalShift j) {
        String label = ambilLabelPeranJadwal(j).toLowerCase();
        return label.contains("noc");
    }

    public DashboardFrame(Pengguna userLogin) {
        this.userLogin = userLogin;
        setTitle("PRACNET NOC — Operational Command Center");
        setIconImage(UITheme.loadPracnetLogo(64).getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 840);
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);

        initUI();
        muatSemuaData();

        SwingUtilities.invokeLater(() ->
                setExtendedState(getExtendedState() | Frame.MAXIMIZED_BOTH)
        );
    }

    private void initUI() {
        navButtons.clear();
        navButtonMap.clear();
        contentPanel.removeAll();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        // =====================================================================
        // 1. SIDEBAR NAVIGASI KIRI (BIRU TUA PRACNET)
        // =====================================================================
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER_COLOR),
                new EmptyBorder(22, 16, 20, 16)
        ));

        JPanel brandBox = new JPanel(new BorderLayout(12, 0));
        brandBox.setOpaque(false);
        brandBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 58, 95)),
                new EmptyBorder(0, 4, 18, 4)
        ));

        JLabel lblLogoImg = new JLabel(UITheme.loadPracnetLogo(56));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel lblLogo = new JLabel("PRACNET");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblSubLogo = new JLabel("NETWORK INFRASTRUCTURE");
        lblSubLogo.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblSubLogo.setForeground(UITheme.BLUE_LIGHT_ACC);

        JLabel lblVersion = new JLabel("NOC Command Center v2.0");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersion.setForeground(UITheme.GRAY_LIGHT_TEXT);

        brandText.add(lblLogo);
        brandText.add(lblSubLogo);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(lblVersion);

        brandBox.add(lblLogoImg, BorderLayout.WEST);
        brandBox.add(brandText, BorderLayout.CENTER);

        JPanel menuContainer = new JPanel();
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setOpaque(false);
        menuContainer.setBorder(new EmptyBorder(16, 0, 0, 0));

        JLabel lblMainSec = new JLabel("  OPERASIONAL NOC");
        lblMainSec.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMainSec.setForeground(UITheme.BLUE_LIGHT_ACC);
        lblMainSec.setBorder(new EmptyBorder(0, 6, 8, 0));
        menuContainer.add(lblMainSec);

        JButton navDashboard = buatTombolSidebar("Dashboard", "DASHBOARD",
                "Dashboard Utama Operasional", "Rangkuman tiket, petugas bertugas, dan laporan tiket operasional JOIN");
        JButton navTiket = buatTombolSidebar("Tiket", "TIKET",
                "Manajemen Tiket NOC", "Kelola insiden jaringan, assignment engineer, status pending, dan penyelesaian");
        JButton navShift = buatTombolSidebar("Jadwal Shift", "SHIFT",
                "Jadwal Shift Petugas", "Atur dan pantau jadwal jaga Pagi, Sore, dan Malam tim NOC & Engineer");
        JButton navHandover = buatTombolSidebar("Handover", "HANDOVER",
                "Serah Terima Shift (Handover)", "Dokumentasi laporan dan penerimaan tanggung jawab antar shift");
        JButton navKB = buatTombolSidebar("Knowledge Base (SOP)", "KB",
                "Knowledge Base Troubleshooting", "Panduan solusi gangguan jaringan dan standar operasional teknis");

        menuContainer.add(navDashboard);
        menuContainer.add(Box.createVerticalStrut(5));
        menuContainer.add(navTiket);
        menuContainer.add(Box.createVerticalStrut(5));
        menuContainer.add(navShift);
        menuContainer.add(Box.createVerticalStrut(5));
        menuContainer.add(navHandover);
        menuContainer.add(Box.createVerticalStrut(5));
        menuContainer.add(navKB);

        if (boleh(AksiPriv.KELOLA_MASTER_DATA)) {
            menuContainer.add(Box.createVerticalStrut(18));
            JLabel lblAdminSec = new JLabel("  ADMINISTRASI SYSTEM");
            lblAdminSec.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblAdminSec.setForeground(UITheme.BLUE_LIGHT_ACC);
            lblAdminSec.setBorder(new EmptyBorder(0, 6, 8, 0));
            menuContainer.add(lblAdminSec);

            JButton navAdmin = buatTombolSidebar("Master Data & Pengguna", "ADMIN",
                    "Administrasi Master Data", "Kelola mitra client, kategori tiket, dan akun pegawai NOC/Engineer");
            menuContainer.add(navAdmin);
        }

        JPanel userBox = new JPanel(new BorderLayout(10, 0));
        userBox.setBackground(UITheme.NAVY_CARD_DARK);
        userBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 78, 122), 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        userBox.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);

        JLabel lblNamaUser = new JLabel(userLogin.getNama() + " (@" + userLogin.getUsername() + ")");
        lblNamaUser.setFont(UITheme.FONT_BOLD);
        lblNamaUser.setForeground(Color.WHITE);

        JLabel lblRoleUser = new JLabel(userLogin.getPeran().getLabel() + " • " + userLogin.getStatusPegawai().getLabel());
        lblRoleUser.setFont(UITheme.FONT_BADGE);
        lblRoleUser.setForeground(UITheme.BLUE_LIGHT_ACC);

        userInfo.add(lblNamaUser);
        userInfo.add(Box.createVerticalStrut(2));
        userInfo.add(lblRoleUser);

        JButton btnLogout = new JButton("Keluar");
        btnLogout.setFont(UITheme.FONT_SMALL);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(185, 28, 28));
        btnLogout.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        userBox.add(userInfo, BorderLayout.CENTER);
        userBox.add(btnLogout, BorderLayout.EAST);

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(menuContainer, BorderLayout.CENTER);
        sidebar.add(userBox, BorderLayout.SOUTH);

        // =====================================================================
        // 2. AREA UTAMA KANAN (TOP HEADER + CONTENT CARDS)
        // =====================================================================
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UITheme.BG_APP);

        JPanel topHeader = new JPanel(new BorderLayout(16, 0));
        topHeader.setBackground(UITheme.BG_HEADER);
        topHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        lblPageTitle = new JLabel("Dashboard Utama Operasional");
        lblPageTitle.setFont(UITheme.FONT_TITLE);
        lblPageTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblPageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblPageSub = new JLabel("Rangkuman tiket, petugas bertugas, dan laporan tiket operasional JOIN");
        lblPageSub.setFont(UITheme.FONT_SMALL);
        lblPageSub.setForeground(UITheme.TEXT_SECONDARY);
        lblPageSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleGroup.add(lblPageTitle);
        titleGroup.add(Box.createVerticalStrut(3));
        titleGroup.add(lblPageSub);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerActions.setOpaque(false);

        JButton btnToggleTheme = UITheme.secondaryButton(UITheme.isDarkMode ? "Mode Terang" : "Mode Malam");
        btnToggleTheme.setPreferredSize(new Dimension(btnToggleTheme.getPreferredSize().width, 34));
        btnToggleTheme.addActionListener(e -> gantiModeTema(!UITheme.isDarkMode));

        headerActions.add(btnToggleTheme);

        topHeader.add(titleGroup, BorderLayout.CENTER);
        topHeader.add(headerActions, BorderLayout.EAST);

        contentPanel.setBackground(UITheme.BG_APP);
        contentPanel.setBorder(new EmptyBorder(20, 24, 22, 24));

        contentPanel.add(buatHalamanDashboardUtama(), "DASHBOARD");
        contentPanel.add(buatHalamanTiket(), "TIKET");
        contentPanel.add(buatHalamanJadwalShift(), "SHIFT");
        contentPanel.add(buatHalamanHandover(), "HANDOVER");
        contentPanel.add(buatHalamanKB(), "KB");
        if (boleh(AksiPriv.KELOLA_MASTER_DATA)) {
            contentPanel.add(buatHalamanAdmin(), "ADMIN");
        }

        mainArea.add(topHeader, BorderLayout.NORTH);
        mainArea.add(contentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);

        pindahHalaman(currentCard);
    }

    private void gantiModeTema(boolean darkMode) {
        UITheme.applyTheme(darkMode);
        SwingUtilities.updateComponentTreeUI(this);
        initUI();
        muatSemuaData();
        revalidate();
        repaint();
    }

    private JButton buatTombolSidebar(String text, String cardName, String title, String sub) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(220, 40));
        btn.setForeground(UITheme.GRAY_LIGHT_TEXT);
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setBorder(new EmptyBorder(0, 14, 0, 14));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("cardName", cardName);
        btn.putClientProperty("pageTitle", title);
        btn.putClientProperty("pageSub", sub);

        btn.addActionListener(e -> pindahHalaman(cardName));

        navButtons.add(btn);
        navButtonMap.put(cardName, btn);
        return btn;
    }

    private void pindahHalaman(String cardName) {
        JButton targetBtn = navButtonMap.get(cardName);
        if (targetBtn == null) return;
        this.currentCard = cardName;

        for (JButton b : navButtons) {
            if (b == targetBtn) {
                b.setBackground(UITheme.BG_SIDEBAR_ACT);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(UITheme.BG_SIDEBAR);
                b.setForeground(UITheme.GRAY_LIGHT_TEXT);
            }
        }
        lblPageTitle.setText((String) targetBtn.getClientProperty("pageTitle"));
        lblPageSub.setText((String) targetBtn.getClientProperty("pageSub"));
        cardLayout.show(contentPanel, cardName);
    }

    // =========================================================================
    // HELPER TOOLBAR MODERN & RESPONSIF (BEBAS ABU-ABU)
    // =========================================================================
    private JPanel buatToolbarResponsifModern(JPanel filterGroup, JPanel actionGroup) {
        JPanel bar = new JPanel(new BorderLayout(12, 8)) {
            @Override
            public void doLayout() {
                super.doLayout();
                int w = getWidth();
                int minCombined = filterGroup.getPreferredSize().width + actionGroup.getPreferredSize().width + 36;
                if (w > 0 && w < minCombined) {
                    if (!(getLayout() instanceof BoxLayout)) {
                        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                        filterGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
                        actionGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
                        add(filterGroup);
                        add(Box.createVerticalStrut(6));
                        add(actionGroup);
                        revalidate();
                    }
                } else if (w >= minCombined) {
                    if (getLayout() instanceof BoxLayout) {
                        removeAll();
                        setLayout(new BorderLayout(12, 8));
                        add(filterGroup, BorderLayout.WEST);
                        add(actionGroup, BorderLayout.EAST);
                        revalidate();
                    }
                }
            }
        };

        bar.setOpaque(true);
        bar.setBackground(UITheme.isDarkMode ? UITheme.NAVY_MUTED_BG : Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        bar.putClientProperty(FlatClientProperties.STYLE, "arc: 14");

        filterGroup.setLayout(new WrapLayout(FlowLayout.LEFT, 8, 6));
        filterGroup.setOpaque(false);

        actionGroup.setLayout(new WrapLayout(FlowLayout.RIGHT, 8, 6));
        actionGroup.setOpaque(false);

        bar.add(filterGroup, BorderLayout.WEST);
        bar.add(actionGroup, BorderLayout.EAST);

        bar.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                bar.revalidate();
            }
        });

        return bar;
    }

    private void styleModernFilterInput(JComponent comp, int width, int height) {
        comp.setPreferredSize(new Dimension(width, height));
        comp.setMinimumSize(new Dimension(Math.min(width, 130), height));
        UITheme.styleInputField(comp);
        if (comp instanceof JComboBox<?>) {
            comp.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 10; background: #FFFFFF; buttonBackground: #FFFFFF; buttonArrowColor: #0F172A;");
        } else {
            comp.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 10; margin: 2,10,2,10; background: #FFFFFF;");
        }
    }

    private static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0) {
                    Container parent = target.getParent();
                    if (parent != null) targetWidth = parent.getWidth();
                }
                if (targetWidth <= 0) targetWidth = Integer.MAX_VALUE;

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = Math.max(1, targetWidth - (insets.left + insets.right + hgap * 2));

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (!m.isVisible()) continue;

                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                        addRow(dim, rowWidth, rowHeight);
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) rowWidth += hgap;
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += insets.left + insets.right + hgap * 2;
                dim.height += insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) dim.height += getVgap();
            dim.height += rowHeight;
        }
    }

    // =========================================================================
    // HELPER SHIFT, JAM, EVIDENCE MULTI-FILE & DROPDOWN BUKA/TUTUP
    // =========================================================================
    private File simpanBufferedImageKeEvidence(BufferedImage img, String prefix) throws Exception {
        File dirEvidence = new File("evidence");
        if (!dirEvidence.exists()) {
            dirEvidence.mkdirs();
        }
        String namaFile = System.currentTimeMillis() + "_" + prefix + ".png";
        File tujuan = new File(dirEvidence, namaFile);
        ImageIO.write(img, "png", tujuan);
        return tujuan;
    }

    private File salinFileKeEvidence(File sumber) throws Exception {
        File dirEvidence = new File("evidence");
        if (!dirEvidence.exists()) {
            dirEvidence.mkdirs();
        }
        String cleanName = sumber.getName().replaceAll("\\s+", "_");
        File tujuan = new File(dirEvidence, System.currentTimeMillis() + "_" + cleanName);
        Files.copy(sumber.toPath(), tujuan.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return tujuan;
    }

    private List<File> cariSemuaFileEvidence(String... teksSumber) {
        List<File> hasil = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Pattern p = Pattern.compile("\\[Evidence\\]:\\s*(.+)", Pattern.CASE_INSENSITIVE);
        for (String teks : teksSumber) {
            if (teks == null || teks.isEmpty()) continue;
            Matcher m = p.matcher(teks);
            while (m.find()) {
                String[] parts = m.group(1).split("\\s*\\|\\s*");
                for (String raw : parts) {
                    String pathRaw = raw.trim();
                    if (pathRaw.isEmpty()) continue;
                    File f = new File(pathRaw);
                    if (!f.exists()) {
                        f = new File(pathRaw.replace("\\", "/"));
                    }
                    if (f.exists() && seen.add(f.getAbsolutePath())) {
                        hasil.add(f);
                        if (hasil.size() >= MAX_EVIDENCE_FILES) return hasil;
                    }
                }
            }
        }
        return hasil;
    }

    private String formatRentangJamShift(String namaShift) {
        if (namaShift == null) return "-";
        String lower = namaShift.toLowerCase();
        if (lower.contains("pagi")) return "07:00 - 15:00 WIB";
        if (lower.contains("sore")) return "15:00 - 23:00 WIB";
        if (lower.contains("malam")) return "23:00 - 07:00 WIB";
        return "-";
    }

    private String formatLabelShift(Shift s) {
        if (s == null) return "-";
        String nama = s.getNamaShift();
        if (nama == null || nama.trim().isEmpty()) {
            nama = "Shift #" + s.getId();
        }
        String jamMulai = invokableString(s, "getJamMulai", "getMulai", "getWaktuMulai");
        String jamSelesai = invokableString(s, "getJamSelesai", "getSelesai", "getWaktuSelesai");
        if (jamMulai != null && jamSelesai != null && !jamMulai.isEmpty() && !jamSelesai.isEmpty()) {
            return nama + " (" + jamMulai + " - " + jamSelesai + ")";
        }
        String defaultJam = formatRentangJamShift(nama);
        return "-".equals(defaultJam) ? nama : nama + " (" + defaultJam + ")";
    }

    private String invokableString(Object target, String... methodNames) {
        if (target == null) return null;
        for (String mName : methodNames) {
            try {
                Method m = target.getClass().getMethod(mName);
                Object val = m.invoke(target);
                if (val != null) return val.toString();
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private ListCellRenderer<Object> buatRendererShift() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Shift s) {
                    setText(formatLabelShift(s));
                }
                return this;
            }
        };
    }

    private String namaHariSingkat(LocalDate tgl) {
        if (tgl == null) return "-";
        return switch (tgl.getDayOfWeek()) {
            case MONDAY -> "Senin";
            case TUESDAY -> "Selasa";
            case WEDNESDAY -> "Rabu";
            case THURSDAY -> "Kamis";
            case FRIDAY -> "Jumat";
            case SATURDAY -> "Sabtu";
            case SUNDAY -> "Minggu";
        };
    }

    private boolean isHeaderGrup(int row, List<?> dataMap) {
        return row >= 0 && row < dataMap.size() && dataMap.get(row) == null;
    }

    private boolean isGrupTerlipat(String groupKey) {
        return groupKey != null && grupTerlipat.contains(groupKey);
    }

    private void toggleGrup(String groupKey, Runnable onRefresh) {
        if (groupKey == null || groupKey.isEmpty()) return;
        if (grupTerlipat.contains(groupKey)) {
            grupTerlipat.remove(groupKey);
        } else {
            grupTerlipat.add(groupKey);
        }
        if (onRefresh != null) {
            onRefresh.run();
        }
    }

    private String formatLabelDropdown(String groupKey, String baseLabel) {
        String panah = isGrupTerlipat(groupKey) ? "> " : "v ";
        return panah + baseLabel;
    }

    private void pasangInteraksiDropdownTabel(JTable table, List<?> dataMap, List<String> groupKeyMap, Runnable onRefresh) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e) || e.getClickCount() != 1) return;
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && row < dataMap.size() && dataMap.get(row) == null && row < groupKeyMap.size()) {
                    String key = groupKeyMap.get(row);
                    if (key != null && !key.isEmpty()) {
                        toggleGrup(key, onRefresh);
                    }
                }
            }
        });

        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                boolean overHeader = row >= 0 && row < dataMap.size() && dataMap.get(row) == null
                        && row < groupKeyMap.size() && groupKeyMap.get(row) != null && !groupKeyMap.get(row).isEmpty();
                table.setCursor(Cursor.getPredefinedCursor(overHeader ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    // =========================================================================
    // HALAMAN 1: DASHBOARD UTAMA (KPI + PETUGAS BERTUGAS + LAPORAN JOIN)
    // =========================================================================
    private void rapikanTombolHeaderDashboard(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setMargin(new Insets(2, 8, 2, 8));
    }

    private JPanel buatPanelSedangBertugas() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridLayout(1, 2, 16, 0));

        lblSedangBertugasNoc = new JLabel("NOC Bertugas: -");
        lblSedangBertugasNoc.setFont(UITheme.FONT_BOLD);
        lblSedangBertugasNoc.setForeground(UITheme.BLUE_LIGHT_ACC);

        lblSedangBertugasEngineer = new JLabel("Engineer Bertugas: -");
        lblSedangBertugasEngineer.setFont(UITheme.FONT_BOLD);
        lblSedangBertugasEngineer.setForeground(UITheme.SUCCESS);

        card.add(lblSedangBertugasNoc);
        card.add(lblSedangBertugasEngineer);
        return card;
    }

    private JPanel buatHalamanDashboardUtama() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);

        JPanel topStack = new JPanel(new BorderLayout(0, 12));
        topStack.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        dashKpiTotal = new JLabel("0");
        dashKpiAktif = new JLabel("0");
        dashKpiPending = new JLabel("0");
        dashKpiShiftHariIni = new JLabel("0");

        kpiGrid.add(buatKartuKpi("TOTAL TIKET", dashKpiTotal, UITheme.TEXT_PRIMARY, UITheme.BLUE_PRIMARY));
        kpiGrid.add(buatKartuKpi("TIKET AKTIF", dashKpiAktif, UITheme.BLUE_LIGHT_ACC, UITheme.BLUE_LIGHT_ACC));
        kpiGrid.add(buatKartuKpi("TIKET PENDING", dashKpiPending, UITheme.DANGER, UITheme.DANGER));
        kpiGrid.add(buatKartuKpi("SHIFT HARI INI", dashKpiShiftHariIni, UITheme.BLUE_PRIMARY, UITheme.BLUE_PRIMARY));

        topStack.add(kpiGrid, BorderLayout.NORTH);
        topStack.add(buatPanelSedangBertugas(), BorderLayout.SOUTH);

        JPanel cardLaporanTiket = UITheme.createCardPanel();
        cardLaporanTiket.setLayout(new BorderLayout(0, 10));

        JPanel headLaporan = new JPanel(new BorderLayout(10, 0));
        headLaporan.setOpaque(false);

        JPanel judulLaporanBox = new JPanel();
        judulLaporanBox.setLayout(new BoxLayout(judulLaporanBox, BoxLayout.Y_AXIS));
        judulLaporanBox.setOpaque(false);

        JLabel lblLap = new JLabel("Laporan Tiket Operasional (JOIN)");
        lblLap.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLap.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblLapSub = new JLabel("Rekap tiket lintas tabel (tiket, client, kategori_tiket, pengguna) — klik untuk buka halaman Tiket");
        lblLapSub.setFont(UITheme.FONT_SMALL);
        lblLapSub.setForeground(UITheme.TEXT_SECONDARY);

        judulLaporanBox.add(lblLap);
        judulLaporanBox.add(lblLapSub);

        JButton btnKeDetailTiket = UITheme.secondaryButton("Kelola Tiket >");
        rapikanTombolHeaderDashboard(btnKeDetailTiket);
        btnKeDetailTiket.addActionListener(e -> pindahHalaman("TIKET"));

        headLaporan.add(judulLaporanBox, BorderLayout.CENTER);
        headLaporan.add(btnKeDetailTiket, BorderLayout.EAST);

        modelDashLaporanTiket = new DefaultTableModel(
                new String[]{"Kode", "Judul", "Client", "Kategori", "Prioritas", "Status", "Pembuat", "Engineer"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDashLaporanTiket = new JTable(modelDashLaporanTiket);
        UITheme.styleTable(tblDashLaporanTiket);
        tblDashLaporanTiket.setRowHeight(32);
        tblDashLaporanTiket.getColumnModel().getColumn(4).setCellRenderer(new UITheme.StatusBadgeRenderer());
        tblDashLaporanTiket.getColumnModel().getColumn(5).setCellRenderer(new UITheme.StatusBadgeRenderer());
        tblDashLaporanTiket.getColumnModel().getColumn(0).setPreferredWidth(115);
        tblDashLaporanTiket.getColumnModel().getColumn(1).setPreferredWidth(210);
        tblDashLaporanTiket.getColumnModel().getColumn(2).setPreferredWidth(145);
        tblDashLaporanTiket.getColumnModel().getColumn(3).setPreferredWidth(125);
        tblDashLaporanTiket.getColumnModel().getColumn(4).setPreferredWidth(95);
        tblDashLaporanTiket.getColumnModel().getColumn(5).setPreferredWidth(105);
        tblDashLaporanTiket.getColumnModel().getColumn(6).setPreferredWidth(135);
        tblDashLaporanTiket.getColumnModel().getColumn(7).setPreferredWidth(135);

        tblDashLaporanTiket.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tblDashLaporanTiket.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    int row = tblDashLaporanTiket.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        Object kodeObj = modelDashLaporanTiket.getValueAt(row, 0);
                        pindahHalaman("TIKET");
                        if (kodeObj != null && txtCariTiket != null) {
                            txtCariTiket.setText(kodeObj.toString());
                        }
                    }
                }
            }
        });

        cardLaporanTiket.add(headLaporan, BorderLayout.NORTH);
        cardLaporanTiket.add(new JScrollPane(tblDashLaporanTiket), BorderLayout.CENTER);

        page.add(topStack, BorderLayout.NORTH);
        page.add(cardLaporanTiket, BorderLayout.CENTER);
        return page;
    }

    private JPanel buatKartuKpi(String title, JLabel valueLabel, Color textAccent, Color barAccent) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 6));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTitle.setForeground(UITheme.TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(textAccent);

        JPanel pill = new JPanel();
        pill.setBackground(barAccent);
        pill.setPreferredSize(new Dimension(5, 0));

        card.add(pill, BorderLayout.WEST);
        JPanel inner = new JPanel(new BorderLayout(0, 4));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(0, 12, 0, 0));
        inner.add(lblTitle, BorderLayout.NORTH);
        inner.add(valueLabel, BorderLayout.CENTER);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    // HALAMAN 2: TIKET (DROPDOWN BUKA/TUTUP PER KATEGORI + TOOLBAR MODERN)
    // =========================================================================
    private JPanel buatHalamanTiket() {
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 14));

        JPanel filterLeft = new JPanel();

        txtCariTiket = new JTextField(18);
        txtCariTiket.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari kode, judul, client, pembuat...");
        styleModernFilterInput(txtCariTiket, 220, 36);
        txtCariTiket.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTabelTiket(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTabelTiket(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTabelTiket(); }
        });

        cbFilterRentang = new JComboBox<>(new String[]{
                "Hari Ini (1 Hari)",
                "7 Hari Terakhir",
                "14 Hari Terakhir",
                "1 Bulan (30 Hari)",
                "Semua Waktu"
        });
        cbFilterRentang.setSelectedIndex(3);
        styleModernFilterInput(cbFilterRentang, 165, 36);
        cbFilterRentang.addActionListener(e -> filterTabelTiket());

        cbFilterStatus = new JComboBox<>(new String[]{
                "Semua (Dengan Pembatas)",
                "Hanya Belum Selesai",
                "Hanya Sudah Selesai"
        });
        styleModernFilterInput(cbFilterStatus, 205, 36);
        cbFilterStatus.addActionListener(e -> filterTabelTiket());

        filterLeft.add(txtCariTiket);
        filterLeft.add(cbFilterRentang);
        filterLeft.add(cbFilterStatus);

        JPanel actionRight = new JPanel();

        JButton btnBuatTiket = UITheme.primaryButton("+ Tiket Baru");
        JButton btnEditTiket = UITheme.secondaryButton("Edit Tiket");
        JButton btnDetail = UITheme.secondaryButton("Buka Detail");

        btnBuatTiket.setEnabled(boleh(AksiPriv.BUAT_TIKET));
        btnBuatTiket.addActionListener(e -> bukaDialogBuatTiket());
        btnEditTiket.addActionListener(e -> bukaDialogEditTiket(getTiketTerpilih()));
        btnDetail.addActionListener(e -> {
            Tiket terpilih = getTiketTerpilih();
            if (terpilih != null) {
                bukaDialogDetailTiket(terpilih);
            }
        });

        actionRight.add(btnBuatTiket);
        actionRight.add(btnEditTiket);
        actionRight.add(btnDetail);

        if (boleh(AksiPriv.HAPUS_TIKET)) {
            JButton btnHapusTiket = UITheme.dangerButton("Hapus Tiket");
            btnHapusTiket.addActionListener(e -> aksiHapusTiket());
            actionRight.add(btnHapusTiket);
        }

        JPanel toolbar = buatToolbarResponsifModern(filterLeft, actionRight);

        String[] cols = {"Kode", "Kategori Tiket", "Judul Insiden / Permintaan", "Client", "Dibuat Oleh", "Prioritas", "Status", "Engineer", "Waktu Dibuat"};
        modelTiket = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTiket = new JTable(modelTiket);
        UITheme.styleTable(tblTiket);

        DefaultTableCellRenderer groupAwareRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));

                if (isHeaderGrup(row, barisTiketMap)) {
                    String headerText = value != null ? value.toString() : "";
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                    if (column == 0 || column == 2) {
                        lbl.setText(headerText);
                    } else {
                        lbl.setText("");
                    }

                    String gKey = row < grupKeyTiketMap.size() ? grupKeyTiketMap.get(row) : "";
                    boolean isGrupSelesai = "TIKET_SELESAI".equals(gKey);
                    if (isGrupSelesai) {
                        lbl.setBackground(UITheme.isDarkMode ? new Color(16, 185, 129, 45) : new Color(220, 252, 231));
                        lbl.setForeground(UITheme.isDarkMode ? new Color(110, 231, 183) : new Color(21, 128, 61));
                    } else {
                        lbl.setBackground(UITheme.isDarkMode ? new Color(33, 150, 243, 55) : new Color(219, 234, 254));
                        lbl.setForeground(UITheme.isDarkMode ? UITheme.BLUE_LIGHT_ACC : new Color(29, 78, 216));
                    }
                    return lbl;
                }

                lbl.setFont(UITheme.FONT_BODY);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.ROW_ALT);
                    lbl.setForeground(UITheme.TEXT_PRIMARY);
                }
                return lbl;
            }
        };

        UITheme.StatusBadgeRenderer groupAwareBadgeRenderer = new UITheme.StatusBadgeRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                if (isHeaderGrup(row, barisTiketMap)) {
                    return groupAwareRenderer.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
                }
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };

        for (int c = 0; c < cols.length; c++) {
            if (c == 5 || c == 6) {
                tblTiket.getColumnModel().getColumn(c).setCellRenderer(groupAwareBadgeRenderer);
            } else {
                tblTiket.getColumnModel().getColumn(c).setCellRenderer(groupAwareRenderer);
            }
        }

        tblTiket.getColumnModel().getColumn(0).setPreferredWidth(140);
        tblTiket.getColumnModel().getColumn(1).setPreferredWidth(150);
        tblTiket.getColumnModel().getColumn(2).setPreferredWidth(235);
        tblTiket.getColumnModel().getColumn(3).setPreferredWidth(135);
        tblTiket.getColumnModel().getColumn(4).setPreferredWidth(115);

        pasangInteraksiDropdownTabel(tblTiket, barisTiketMap, grupKeyTiketMap, this::filterTabelTiket);

        tblTiket.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = tblTiket.rowAtPoint(e.getPoint());
                    if (row >= 0 && !isHeaderGrup(row, barisTiketMap)) {
                        tblTiket.setRowSelectionInterval(row, row);
                        Tiket terpilih = getTiketTerpilih();
                        if (terpilih != null) {
                            bukaDialogDetailTiket(terpilih);
                        }
                    }
                }
            }
        });

        tableCard.add(toolbar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(tblTiket), BorderLayout.CENTER);
        return tableCard;
    }

    // =========================================================================
    // HALAMAN 4: JADWAL SHIFT (PERIODE: HARI INI, MINGGU INI, BULAN INI, MINGGU DEPAN, SEMUA TANGGAL)
    // =========================================================================
    private JPanel buatHalamanJadwalShift() {
        JPanel cardJadwal = UITheme.createCardPanel();
        cardJadwal.setLayout(new BorderLayout(0, 14));

        JPanel filterLeft = new JPanel();

        txtCariJadwal = new JTextField(18);
        txtCariJadwal.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari petugas, jabatan, hari, sesi...");
        styleModernFilterInput(txtCariJadwal, 230, 36);
        txtCariJadwal.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTabelJadwal(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTabelJadwal(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTabelJadwal(); }
        });

        cbFilterPeriodeJadwal = new JComboBox<>(new String[]{
                "Hari Ini",
                "Minggu Ini",
                "Bulan Ini",
                "Minggu Depan",
                "Semua Tanggal"
        });
        cbFilterPeriodeJadwal.setSelectedIndex(1); // Default: Minggu Ini
        styleModernFilterInput(cbFilterPeriodeJadwal, 185, 36);
        cbFilterPeriodeJadwal.addActionListener(e -> filterTabelJadwal());

        filterLeft.add(txtCariJadwal);
        filterLeft.add(cbFilterPeriodeJadwal);

        JPanel actionRight = new JPanel();

        if (boleh(AksiPriv.KELOLA_JADWAL)) {
            JButton btnTambahJadwal = UITheme.primaryButton("+ Input Jadwal Harian");
            JButton btnEditJadwal = UITheme.secondaryButton("Edit Jadwal");

            btnTambahJadwal.addActionListener(e -> bukaDialogTambahJadwal(tanggalAcuanJadwal));
            btnEditJadwal.addActionListener(e -> bukaDialogEditJadwal(getJadwalTerpilih()));

            actionRight.add(btnTambahJadwal);
            actionRight.add(btnEditJadwal);
        }

        if (boleh(AksiPriv.HAPUS_JADWAL)) {
            JButton btnHapusJadwal = UITheme.dangerButton("Hapus Jadwal");
            btnHapusJadwal.addActionListener(e -> aksiHapusJadwal());
            actionRight.add(btnHapusJadwal);
        }

        JPanel toolbar = buatToolbarResponsifModern(filterLeft, actionRight);

        String[] cols = {"Hari", "Tanggal", "Jam", "Sesi Shift", "Nama Petugas", "Jabatan / Peran"};
        modelJadwal = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblJadwal = new JTable(modelJadwal);
        UITheme.styleTable(tblJadwal);

        DefaultTableCellRenderer jadwalGroupRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));

                if (isHeaderGrup(row, barisJadwalMap)) {
                    String headerText = value != null ? value.toString() : "";
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                    if (column == 0 || column == 3) {
                        lbl.setText(headerText);
                    } else {
                        lbl.setText("");
                    }

                    String gKey = row < grupKeyJadwalMap.size() ? grupKeyJadwalMap.get(row) : "";
                    if (gKey.endsWith("_NOC")) {
                        lbl.setBackground(UITheme.isDarkMode ? new Color(33, 150, 243, 65) : new Color(219, 234, 254));
                        lbl.setForeground(UITheme.isDarkMode ? UITheme.BLUE_LIGHT_ACC : new Color(29, 78, 216));
                    } else if (gKey.endsWith("_ENG")) {
                        lbl.setBackground(UITheme.isDarkMode ? new Color(16, 185, 129, 55) : new Color(220, 252, 231));
                        lbl.setForeground(UITheme.isDarkMode ? new Color(110, 231, 183) : new Color(21, 128, 61));
                    } else {
                        lbl.setBackground(UITheme.isDarkMode ? UITheme.NAVY_ELEVATED : UITheme.LIGHT_ELEVATED);
                        lbl.setForeground(UITheme.TEXT_PRIMARY);
                    }
                    return lbl;
                }

                lbl.setFont(UITheme.FONT_BODY);
                lbl.setHorizontalAlignment(column == 5 ? SwingConstants.CENTER : SwingConstants.LEFT);
                if (!isSelected) {
                    if (column == 5) {
                        String txt = value != null ? value.toString().toLowerCase() : "";
                        lbl.setFont(UITheme.FONT_BADGE);
                        if (txt.contains("noc")) {
                            lbl.setBackground(UITheme.isDarkMode ? new Color(33, 150, 243, 38) : new Color(219, 234, 254));
                            lbl.setForeground(UITheme.isDarkMode ? UITheme.BLUE_LIGHT_ACC : new Color(29, 78, 216));
                        } else if (txt.contains("engineer")) {
                            lbl.setBackground(UITheme.isDarkMode ? new Color(16, 185, 129, 38) : new Color(220, 252, 231));
                            lbl.setForeground(UITheme.isDarkMode ? new Color(110, 231, 183) : new Color(21, 128, 61));
                        } else {
                            lbl.setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.ROW_ALT);
                            lbl.setForeground(UITheme.TEXT_PRIMARY);
                        }
                    } else {
                        lbl.setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.ROW_ALT);
                        lbl.setForeground(UITheme.TEXT_PRIMARY);
                    }
                }
                return lbl;
            }
        };

        for (int c = 0; c < cols.length; c++) {
            tblJadwal.getColumnModel().getColumn(c).setCellRenderer(jadwalGroupRenderer);
        }

        tblJadwal.getColumnModel().getColumn(0).setPreferredWidth(155);
        tblJadwal.getColumnModel().getColumn(1).setPreferredWidth(115);
        tblJadwal.getColumnModel().getColumn(2).setPreferredWidth(145);
        tblJadwal.getColumnModel().getColumn(3).setPreferredWidth(230);
        tblJadwal.getColumnModel().getColumn(4).setPreferredWidth(210);
        tblJadwal.getColumnModel().getColumn(5).setPreferredWidth(145);

        pasangInteraksiDropdownTabel(tblJadwal, barisJadwalMap, grupKeyJadwalMap, this::filterTabelJadwal);

        tblJadwal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = tblJadwal.rowAtPoint(e.getPoint());
                    if (row >= 0 && row < tanggalSlotJadwalMap.size() && isHeaderGrup(row, barisJadwalMap)) {
                        LocalDate tglSlot = tanggalSlotJadwalMap.get(row);
                        if (tglSlot != null && boleh(AksiPriv.KELOLA_JADWAL)) {
                            bukaDialogTambahJadwal(tglSlot);
                        }
                    }
                }
            }
        });

        cardJadwal.add(toolbar, BorderLayout.NORTH);
        cardJadwal.add(new JScrollPane(tblJadwal), BorderLayout.CENTER);
        return cardJadwal;
    }

    // =========================================================================
    // HALAMAN 5: HANDOVER ANTAR SHIFT (UPGRADED UI + QUICK PREVIEW + KPI)
    // =========================================================================
    private JPanel buatHalamanHandover() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JPanel hoKpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        hoKpiGrid.setOpaque(false);

        hoKpiTotal = new JLabel("0");
        hoKpiPending = new JLabel("0");
        hoKpiDiterima = new JLabel("0");
        hoKpiHariIni = new JLabel("0");

        hoKpiGrid.add(buatKartuKpi("TOTAL LOG HANDOVER", hoKpiTotal, UITheme.TEXT_PRIMARY, UITheme.BLUE_PRIMARY));
        hoKpiGrid.add(buatKartuKpi("MENUNGGU DITERIMA", hoKpiPending, UITheme.WARNING, UITheme.WARNING));
        hoKpiGrid.add(buatKartuKpi("SUDAH DITERIMA", hoKpiDiterima, UITheme.SUCCESS, UITheme.SUCCESS));
        hoKpiGrid.add(buatKartuKpi("HANDOVER HARI INI", hoKpiHariIni, UITheme.BLUE_LIGHT_ACC, UITheme.BLUE_LIGHT_ACC));

        JPanel cardHandover = UITheme.createCardPanel();
        cardHandover.setLayout(new BorderLayout(0, 12));

        JPanel filterLeft = new JPanel();

        txtCariHandover = new JTextField(18);
        txtCariHandover.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari sesi, petugas, atau ringkasan...");
        styleModernFilterInput(txtCariHandover, 210, 36);
        txtCariHandover.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTabelHandover(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTabelHandover(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTabelHandover(); }
        });

        cbFilterPeriodeHandover = new JComboBox<>(new String[]{
                "Hari Ini",
                "7 Hari Terakhir",
                "1 Bulan (30 Hari)",
                "Semua Waktu"
        });
        cbFilterPeriodeHandover.setSelectedIndex(0);
        styleModernFilterInput(cbFilterPeriodeHandover, 165, 36);
        cbFilterPeriodeHandover.addActionListener(e -> filterTabelHandover());

        cbFilterStatusHandover = new JComboBox<>(new String[]{
                "Semua (Dengan Pembatas)",
                "Menunggu Diterima",
                "Sudah Diterima"
        });
        styleModernFilterInput(cbFilterStatusHandover, 205, 36);
        cbFilterStatusHandover.addActionListener(e -> filterTabelHandover());

        filterLeft.add(txtCariHandover);
        filterLeft.add(cbFilterPeriodeHandover);
        filterLeft.add(cbFilterStatusHandover);

        JPanel hoBtns = new JPanel();
        JButton btnBuatHo = UITheme.primaryButton("+ Buat Handover Baru");
        btnEditHandover = UITheme.secondaryButton("Edit");
        btnTerimaHandover = UITheme.successButton("Terima Handover");

        btnBuatHo.setEnabled(boleh(AksiPriv.BUAT_HANDOVER));
        btnEditHandover.setEnabled(false);
        btnTerimaHandover.setEnabled(false);

        btnBuatHo.addActionListener(e -> bukaDialogBuatHandover());
        btnEditHandover.addActionListener(e -> bukaDialogEditHandover(getHandoverTerpilih()));
        btnTerimaHandover.addActionListener(e -> aksiTerimaHandover());

        hoBtns.add(btnBuatHo);
        hoBtns.add(btnEditHandover);
        hoBtns.add(btnTerimaHandover);

        if (boleh(AksiPriv.HAPUS_HANDOVER)) {
            JButton btnHapusHo = UITheme.dangerButton("Hapus Handover");
            btnHapusHo.addActionListener(e -> aksiHapusHandover());
            hoBtns.add(btnHapusHo);
        }

        JPanel toolbar = buatToolbarResponsifModern(filterLeft, hoBtns);

        String[] cols = {"Hari", "Tanggal", "Jam", "Sesi (Asal -> Tujuan)", "Petugas", "Ringkasan Operasional", "Status"};
        modelHandover = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHandover = new JTable(modelHandover);
        UITheme.styleTable(tblHandover);

        DefaultTableCellRenderer hoGroupRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));

                if (isHeaderGrup(row, barisHandoverMap)) {
                    String headerText = value != null ? value.toString() : "";
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                    if (column == 0 || column == 3) {
                        lbl.setText(headerText);
                    } else {
                        lbl.setText("");
                    }

                    String gKey = row < grupKeyHandoverMap.size() ? grupKeyHandoverMap.get(row) : "";
                    boolean isGrupDiterima = "HO_DITERIMA".equals(gKey);
                    if (isGrupDiterima) {
                        lbl.setBackground(UITheme.isDarkMode ? new Color(16, 185, 129, 45) : new Color(220, 252, 231));
                        lbl.setForeground(UITheme.isDarkMode ? new Color(110, 231, 183) : new Color(21, 128, 61));
                    } else {
                        lbl.setBackground(UITheme.isDarkMode ? new Color(245, 158, 11, 50) : new Color(254, 243, 199));
                        lbl.setForeground(UITheme.isDarkMode ? new Color(253, 224, 71) : new Color(180, 83, 9));
                    }
                    return lbl;
                }

                lbl.setFont(UITheme.FONT_BODY);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.ROW_ALT);
                    lbl.setForeground(UITheme.TEXT_PRIMARY);
                }
                return lbl;
            }
        };

        UITheme.StatusBadgeRenderer hoBadgeRenderer = new UITheme.StatusBadgeRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                if (isHeaderGrup(row, barisHandoverMap)) {
                    return hoGroupRenderer.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
                }
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        };

        for (int c = 0; c < cols.length; c++) {
            if (c == 6) {
                tblHandover.getColumnModel().getColumn(c).setCellRenderer(hoBadgeRenderer);
            } else {
                tblHandover.getColumnModel().getColumn(c).setCellRenderer(hoGroupRenderer);
            }
        }

        tblHandover.getColumnModel().getColumn(0).setPreferredWidth(135);
        tblHandover.getColumnModel().getColumn(1).setPreferredWidth(105);
        tblHandover.getColumnModel().getColumn(2).setPreferredWidth(135);
        tblHandover.getColumnModel().getColumn(3).setPreferredWidth(165);
        tblHandover.getColumnModel().getColumn(4).setPreferredWidth(150);
        tblHandover.getColumnModel().getColumn(5).setPreferredWidth(340);
        tblHandover.getColumnModel().getColumn(6).setPreferredWidth(115);

        pasangInteraksiDropdownTabel(tblHandover, barisHandoverMap, grupKeyHandoverMap, this::filterTabelHandover);

        tblHandover.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                sinkronkanTombolHandover();
                perbaruiPreviewHandover();
            }
        });

        tblHandover.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = tblHandover.rowAtPoint(e.getPoint());
                    if (row >= 0 && !isHeaderGrup(row, barisHandoverMap)) {
                        tblHandover.setRowSelectionInterval(row, row);
                        Handover terpilih = getHandoverTerpilih();
                        if (terpilih != null) {
                            bukaDialogDetailHandover(terpilih);
                        }
                    }
                }
            }
        });

        JPanel previewCard = new JPanel(new BorderLayout(8, 4));
        previewCard.setOpaque(true);
        previewCard.setBackground(UITheme.isDarkMode ? UITheme.NAVY_CARD_DARK : new Color(248, 250, 252));
        previewCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        previewCard.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        JLabel lblPrevTitle = new JLabel("PREVIEW CATATAN HANDOVER (Klik 2x baris untuk membuka detail penuh)");
        lblPrevTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPrevTitle.setForeground(UITheme.BLUE_LIGHT_ACC);

        txtPreviewHandover = new JTextArea(2, 60);
        txtPreviewHandover.setEditable(false);
        txtPreviewHandover.setLineWrap(true);
        txtPreviewHandover.setWrapStyleWord(true);
        txtPreviewHandover.setFont(UITheme.FONT_SMALL);
        txtPreviewHandover.setOpaque(false);
        txtPreviewHandover.setForeground(UITheme.TEXT_PRIMARY);
        txtPreviewHandover.setText("Pilih salah satu baris handover untuk melihat ringkasan lengkap.");

        previewCard.add(lblPrevTitle, BorderLayout.NORTH);
        previewCard.add(txtPreviewHandover, BorderLayout.CENTER);

        cardHandover.add(toolbar, BorderLayout.NORTH);
        cardHandover.add(new JScrollPane(tblHandover), BorderLayout.CENTER);
        cardHandover.add(previewCard, BorderLayout.SOUTH);

        page.add(hoKpiGrid, BorderLayout.NORTH);
        page.add(cardHandover, BorderLayout.CENTER);
        return page;
    }

    private void perbaruiPreviewHandover() {
        if (txtPreviewHandover == null || tblHandover == null) return;
        int row = tblHandover.getSelectedRow();
        if (row < 0 || isHeaderGrup(row, barisHandoverMap)) {
            txtPreviewHandover.setText("Pilih salah satu baris handover untuk melihat ringkasan lengkap.");
            return;
        }
        Handover h = barisHandoverMap.get(row);
        if (h == null) return;
        txtPreviewHandover.setText(
                "[" + h.getStatus().name() + "] " + namaHariSingkat(h.getTanggal()) + ", " + h.getTanggal()
                        + "  •  " + h.getNamaShiftAsal() + " -> " + h.getNamaShiftTujuan()
                        + "  •  Petugas: " + namaPetugasHandover(h)
                        + "\n" + (h.getRingkasanKerja() != null ? h.getRingkasanKerja() : "-")
        );
    }

    private void sinkronkanTombolHandover() {
        if (btnEditHandover == null || btnTerimaHandover == null || tblHandover == null) return;
        int row = tblHandover.getSelectedRow();
        if (row < 0 || row >= barisHandoverMap.size() || isHeaderGrup(row, barisHandoverMap)) {
            btnEditHandover.setEnabled(false);
            btnTerimaHandover.setEnabled(false);
            return;
        }
        Handover h = barisHandoverMap.get(row);
        if (h == null) {
            btnEditHandover.setEnabled(false);
            btnTerimaHandover.setEnabled(false);
            return;
        }
        btnEditHandover.setEnabled(boleh(AksiPriv.EDIT_HANDOVER, h));
        btnTerimaHandover.setEnabled(boleh(AksiPriv.TERIMA_HANDOVER, h) && h.getStatus() != StatusHandover.DITERIMA);
    }

    private int indexShiftBerikutnya(List<Shift> shifts, int currentIndex) {
        if (shifts == null || shifts.size() <= 1) return 0;
        int next = (currentIndex + 1) % shifts.size();
        for (int i = 0; i < shifts.size(); i++) {
            String nama = shifts.get(i).getNamaShift() != null ? shifts.get(i).getNamaShift().toLowerCase() : "";
            String cur = currentIndex >= 0 && currentIndex < shifts.size() && shifts.get(currentIndex).getNamaShift() != null
                    ? shifts.get(currentIndex).getNamaShift().toLowerCase() : "";
            if (cur.contains("pagi") && nama.contains("sore")) return i;
            if (cur.contains("sore") && nama.contains("malam")) return i;
            if (cur.contains("malam") && nama.contains("pagi")) return i;
        }
        return next;
    }

    private void bukaDialogDetailHandover(Handover h) {
        if (h == null) return;
        JDialog dlg = new JDialog(this, "Detail Handover #" + h.getId(), true);
        dlg.setSize(600, 460);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG_APP);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel headCard = UITheme.createCardPanel();
        headCard.setLayout(new BorderLayout(10, 4));
        JLabel lblHead = new JLabel("Catatan Serah Terima Shift #" + h.getId());
        lblHead.setFont(UITheme.FONT_SUBTITLE);
        lblHead.setForeground(UITheme.TEXT_PRIMARY);
        JLabel lblMeta = new JLabel(h.getNamaShiftAsal() + " -> " + h.getNamaShiftTujuan()
                + "  •  " + namaHariSingkat(h.getTanggal()) + ", " + h.getTanggal());
        lblMeta.setFont(UITheme.FONT_SMALL);
        lblMeta.setForeground(UITheme.BLUE_LIGHT_ACC);

        JLabel badge = new JLabel(h.getStatus().name());
        badge.setOpaque(true);
        badge.setFont(UITheme.FONT_BADGE);
        badge.setBorder(new EmptyBorder(5, 12, 5, 12));
        boolean diterima = h.getStatus() == StatusHandover.DITERIMA;
        badge.setBackground(diterima ? new Color(16, 185, 129, 55) : new Color(245, 158, 11, 55));
        badge.setForeground(diterima ? new Color(110, 231, 183) : new Color(253, 224, 71));

        JPanel leftHead = new JPanel();
        leftHead.setLayout(new BoxLayout(leftHead, BoxLayout.Y_AXIS));
        leftHead.setOpaque(false);
        leftHead.add(lblHead);
        leftHead.add(lblMeta);
        headCard.add(leftHead, BorderLayout.CENTER);
        headCard.add(badge, BorderLayout.EAST);
        root.add(headCard, BorderLayout.NORTH);

        JPanel bodyCard = UITheme.createCardPanel();
        bodyCard.setLayout(new BorderLayout(0, 6));
        StringBuilder sb = new StringBuilder();
        sb.append("Waktu / Jam    : ").append(formatJamHandover(h)).append("\n");
        sb.append("Petugas        : ").append(namaPetugasHandover(h)).append("\n");
        sb.append("Status         : ").append(h.getStatus().name()).append("\n\n");
        sb.append("Ringkasan Operasional:\n");
        sb.append(h.getRingkasanKerja() != null ? h.getRingkasanKerja() : "-");

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UITheme.FONT_BODY);
        UITheme.styleInputField(area);
        bodyCard.add(new JScrollPane(area), BorderLayout.CENTER);
        root.add(bodyCard, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        foot.setOpaque(false);
        if (boleh(AksiPriv.TERIMA_HANDOVER, h) && h.getStatus() != StatusHandover.DITERIMA) {
            JButton btnTerima = UITheme.successButton("Terima Handover");
            btnTerima.addActionListener(e -> {
                dlg.dispose();
                tblHandover.clearSelection();
                try {
                    h.terima(userLogin.getId(), LocalDateTime.now());
                    handoverDAO.updateStatusHandover(h);
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            });
            foot.add(btnTerima);
        }
        JButton btnTutup = UITheme.primaryButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        foot.add(btnTutup);
        root.add(foot, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // =========================================================================
    // HALAMAN 6: KNOWLEDGE BASE (TROUBLESHOOTING)
    // =========================================================================
    private JPanel buatHalamanKB() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lbl = new JLabel("Daftar Panduan & Solusi Troubleshooting");
        lbl.setFont(UITheme.FONT_SUBTITLE);
        lbl.setForeground(UITheme.TEXT_PRIMARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnBaca = UITheme.secondaryButton("Baca Panduan");
        JButton btnTambah = UITheme.primaryButton("+ Tambah Artikel KB");
        btnTambah.setEnabled(boleh(AksiPriv.KELOLA_KB));
        btnBaca.addActionListener(e -> aksiBacaKB());
        btnTambah.addActionListener(e -> bukaDialogTambahKB());
        btns.add(btnBaca);
        btns.add(btnTambah);

        top.add(lbl, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);

        modelKB = new DefaultTableModel(new String[]{"ID", "Judul Panduan", "Gejala", "Penulis", "Tanggal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKB = new JTable(modelKB);
        UITheme.styleTable(tblKB);
        tblKB.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblKB.getColumnModel().getColumn(1).setPreferredWidth(250);
        tblKB.getColumnModel().getColumn(2).setPreferredWidth(280);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tblKB), BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    // HALAMAN 7: ADMIN MASTER DATA CRUD
    // =========================================================================
    private JPanel buatHalamanAdmin() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.setOpaque(true);
        tabs.setBackground(UITheme.BG_CARD);
        tabs.setForeground(UITheme.TEXT_PRIMARY);

        tabs.addTab("  Mitra / Client  ", buatTabAdminClient());
        tabs.addTab("  Kategori Tiket  ", buatTabAdminKategori());
        tabs.addTab("  Pengguna & Pegawai NOC  ", buatTabAdminPengguna());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buatTabAdminPengguna() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lbl = new JLabel("Manajemen Akun Pegawai (NOC, Lead NOC, Engineer, Lead Engineer)");
        lbl.setFont(UITheme.FONT_SUBTITLE);
        lbl.setForeground(UITheme.TEXT_PRIMARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnTambah = UITheme.primaryButton("+ Tambah Pengguna");
        JButton btnEdit = UITheme.secondaryButton("Edit Akun / Jabatan");
        JButton btnAcc = UITheme.successButton("Setujui (ACC)");
        JButton btnTolak = UITheme.dangerButton("Tolak");
        JButton btnHapus = UITheme.dangerButton("Hapus Pegawai");

        btnTambah.addActionListener(e -> bukaDialogFormPengguna(null));
        btnEdit.addActionListener(e -> {
            int row = tblAdminUser.getSelectedRow();
            if (row < 0) { pesanPilihBaris(); return; }
            bukaDialogFormPengguna(cacheUsers.get(row));
        });
        btnAcc.addActionListener(e -> aksiUbahStatusUser(true));
        btnTolak.addActionListener(e -> aksiUbahStatusUser(false));
        btnHapus.addActionListener(e -> aksiHapusPegawai());

        btns.add(btnTambah);
        btns.add(btnEdit);
        btns.add(btnAcc);
        btns.add(btnTolak);
        btns.add(btnHapus);

        top.add(lbl, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);

        modelAdminUser = new DefaultTableModel(
                new String[]{"ID", "Nama Lengkap", "Username", "Email", "Jabatan / Peran", "Kategori Pegawai", "Status Akun"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAdminUser = new JTable(modelAdminUser);
        UITheme.styleTable(tblAdminUser);
        tblAdminUser.getColumnModel().getColumn(6).setCellRenderer(new UITheme.StatusBadgeRenderer());
        tblAdminUser.getColumnModel().getColumn(0).setPreferredWidth(45);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tblAdminUser), BorderLayout.CENTER);
        return card;
    }

    private JPanel buatTabAdminClient() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lbl = new JLabel("Daftar Perusahaan Mitra (Client)");
        lbl.setFont(UITheme.FONT_SUBTITLE);
        lbl.setForeground(UITheme.TEXT_PRIMARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnTambah = UITheme.primaryButton("+ Tambah Mitra / Client");
        JButton btnEdit = UITheme.secondaryButton("Edit Client");

        btnTambah.addActionListener(e -> bukaDialogFormClient(null));
        btnEdit.addActionListener(e -> {
            int row = tblAdminClient.getSelectedRow();
            if (row < 0) { pesanPilihBaris(); return; }
            bukaDialogFormClient(cacheClients.get(row));
        });

        btns.add(btnTambah);
        btns.add(btnEdit);

        top.add(lbl, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);

        modelAdminClient = new DefaultTableModel(new String[]{"ID", "Nama Perusahaan", "PIC", "Kontak", "Email", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAdminClient = new JTable(modelAdminClient);
        UITheme.styleTable(tblAdminClient);
        tblAdminClient.getColumnModel().getColumn(5).setCellRenderer(new UITheme.StatusBadgeRenderer());
        tblAdminClient.getColumnModel().getColumn(0).setPreferredWidth(45);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tblAdminClient), BorderLayout.CENTER);
        return card;
    }

    private JPanel buatTabAdminKategori() {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lbl = new JLabel("Kategori tiket yang dimuat langsung dari database");
        lbl.setFont(UITheme.FONT_SUBTITLE);
        lbl.setForeground(UITheme.TEXT_PRIMARY);

        top.add(lbl, BorderLayout.WEST);

        modelAdminKat = new DefaultTableModel(new String[]{"ID", "Kategori Tiket"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAdminKat = new JTable(modelAdminKat);
        UITheme.styleTable(tblAdminKat);
        tblAdminKat.getColumnModel().getColumn(0).setPreferredWidth(45);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tblAdminKat), BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    // PEMUATAN DATA & SINKRONISASI DASHBOARD, SHIFT, DAN HANDOVER
    // =========================================================================
    private void muatSemuaData() {
        try {
            cacheClients = clientDAO.ambilSemuaTermasukNonaktif();
            cacheUsers = penggunaDAO.ambilSemua();
            mapPengguna.clear();
            for (Pengguna u : cacheUsers) mapPengguna.put(u.getId(), u);

            cacheShifts = shiftDAO.ambilSemuaShift();

            cacheTiket = tiketDAO.ambilSemua();
            cacheLaporanTiket = tiketDAO.ambilLaporanTiket();
            filterTabelTiket();

            cacheJadwal = jadwalDAO.ambilSemuaJadwal();
            filterTabelJadwal();

            cacheHandover = handoverDAO.ambilSemuaHandover();
            perbaruiKpiHandover();
            filterTabelHandover();

            cacheKB = troubleshootingDAO.ambilSemuaTroubleshooting();
            modelKB.setRowCount(0);
            for (Troubleshooting tr : cacheKB) {
                modelKB.addRow(new Object[]{
                        tr.getId(), tr.getJudul(), tr.getGejala(), tr.getNamaPenulis(),
                        tr.getDibuat() != null ? tr.getDibuat().format(fmtWaktu) : "-"
                });
            }

            List<JadwalShift> petugasAktif = jadwalDAO.ambilPetugasSedangBertugas();
            List<String> nocAktif = new ArrayList<>();
            List<String> engAktif = new ArrayList<>();
            for (JadwalShift js : petugasAktif) {
                String labelPeran = ambilLabelPeranJadwal(js);
                String entry = js.getNamaPengguna() + " (" + labelPeran + ")";
                if (isNocRole(js)) {
                    nocAktif.add(entry);
                } else {
                    engAktif.add(entry);
                }
            }
            if (lblSedangBertugasNoc != null) {
                lblSedangBertugasNoc.setText("NOC Bertugas: " + (nocAktif.isEmpty() ? "-" : String.join(", ", nocAktif)));
            }
            if (lblSedangBertugasEngineer != null) {
                lblSedangBertugasEngineer.setText("Engineer Bertugas: " + (engAktif.isEmpty() ? "-" : String.join(", ", engAktif)));
            }

            perbaruiRangkumanDashboard(cacheJadwal);

            if (boleh(AksiPriv.KELOLA_MASTER_DATA)) {
                modelAdminUser.setRowCount(0);
                for (Pengguna p : cacheUsers) {
                    modelAdminUser.addRow(new Object[]{
                            p.getId(),
                            p.getNama(),
                            p.getUsername(),
                            p.getEmail(),
                            p.getPeran().getLabel(),
                            p.getStatusPegawai().getLabel(),
                            p.getStatusAkun().name()
                    });
                }

                modelAdminClient.setRowCount(0);
                for (Client c : cacheClients) {
                    modelAdminClient.addRow(new Object[]{
                            c.getId(), c.getNamaPerusahaan(), c.getPic(), c.getKontak(), c.getEmail(),
                            c.isAktif() ? "AKTIF" : "NONAKTIF"
                    });
                }

                cacheKategori = kategoriDAO.ambilSemua();
                modelAdminKat.setRowCount(0);
                for (KategoriTiket k : cacheKategori) {
                    modelAdminKat.addRow(new Object[]{k.getId(), k.getJenis()});
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void perbaruiKpiHandover() {
        if (hoKpiTotal == null) return;
        LocalDate hariIni = LocalDate.now();
        int total = cacheHandover.size();
        int pending = 0;
        int diterima = 0;
        int today = 0;
        for (Handover h : cacheHandover) {
            if (h.getStatus() == StatusHandover.DITERIMA) diterima++;
            else pending++;
            if (hariIni.equals(h.getTanggal())) today++;
        }
        hoKpiTotal.setText(String.valueOf(total));
        hoKpiPending.setText(String.valueOf(pending));
        hoKpiDiterima.setText(String.valueOf(diterima));
        hoKpiHariIni.setText(String.valueOf(today));
    }

    // =========================================================================
    // FILTER & DROPDOWN BUKA/TUTUP TABEL JADWAL SHIFT
    // =========================================================================
    private void filterTabelJadwal() {
        if (modelJadwal == null || txtCariJadwal == null) return;
        String kw = txtCariJadwal.getText().trim().toLowerCase();
        String periode = cbFilterPeriodeJadwal != null ? (String) cbFilterPeriodeJadwal.getSelectedItem() : "Minggu Ini";

        LocalDate hariIni = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;
        boolean generateSlots = true;

        if ("Hari Ini".equals(periode)) {
            startDate = hariIni;
            endDate = hariIni;
        } else if ("Minggu Ini".equals(periode)) {
            startDate = hariIni;
            endDate = hariIni.plusDays(7);
        } else if ("Bulan Ini".equals(periode)) {
            YearMonth ym = YearMonth.from(hariIni);
            startDate = ym.atDay(1);
            endDate = ym.atEndOfMonth();
        } else if ("Minggu Depan".equals(periode)) {
            LocalDate awalMingguDepan = hariIni.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
            startDate = awalMingguDepan;
            endDate = awalMingguDepan.plusDays(6);
        } else if ("Semua Tanggal".equals(periode)) {
            startDate = LocalDate.MIN;
            endDate = LocalDate.MAX;
            generateSlots = false;
        } else {
            startDate = hariIni;
            endDate = hariIni.plusDays(7);
        }

        Map<LocalDate, List<JadwalShift>> nocByDate = new LinkedHashMap<>();
        Map<LocalDate, List<JadwalShift>> engByDate = new LinkedHashMap<>();

        if (generateSlots && !startDate.equals(LocalDate.MIN) && !endDate.equals(LocalDate.MAX)) {
            for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
                nocByDate.put(d, new ArrayList<>());
                engByDate.put(d, new ArrayList<>());
            }
        }

        for (JadwalShift j : cacheJadwal) {
            if (j.getTanggal() == null) continue;
            LocalDate tgl = j.getTanggal();
            if (tgl.isBefore(startDate) || tgl.isAfter(endDate)) continue;

            String hariIndo = namaHariSingkat(tgl);
            String peranLabel = ambilLabelPeranJadwal(j).toLowerCase();
            boolean matchText = kw.isEmpty()
                    || (j.getNamaPengguna() != null && j.getNamaPengguna().toLowerCase().contains(kw))
                    || (j.getNamaShift() != null && j.getNamaShift().toLowerCase().contains(kw))
                    || peranLabel.contains(kw)
                    || hariIndo.toLowerCase().contains(kw)
                    || tgl.toString().contains(kw);
            if (!matchText) continue;

            if (isNocRole(j)) {
                nocByDate.computeIfAbsent(tgl, k -> new ArrayList<>()).add(j);
            } else {
                engByDate.computeIfAbsent(tgl, k -> new ArrayList<>()).add(j);
            }
        }

        List<LocalDate> semuaTanggal = new ArrayList<>();
        Set<LocalDate> union = new HashSet<>();
        union.addAll(nocByDate.keySet());
        union.addAll(engByDate.keySet());
        semuaTanggal.addAll(union);
        semuaTanggal.sort(Comparator.naturalOrder());

        Comparator<JadwalShift> urutSesi = Comparator
                .comparingInt(JadwalShift::getIdShift)
                .thenComparing(this::ambilLabelPeranJadwal)
                .thenComparing(j -> j.getNamaPengguna() == null ? "" : j.getNamaPengguna());

        modelJadwal.setRowCount(0);
        barisJadwalMap.clear();
        grupKeyJadwalMap.clear();
        tanggalSlotJadwalMap.clear();

        for (LocalDate d : semuaTanggal) {
            List<JadwalShift> listNoc = nocByDate.getOrDefault(d, new ArrayList<>());
            List<JadwalShift> listEng = engByDate.getOrDefault(d, new ArrayList<>());
            listNoc.sort(urutSesi);
            listEng.sort(urutSesi);

            String tagHari = d.equals(hariIni)
                    ? "HARI INI"
                    : (d.equals(hariIni.plusDays(1)) ? "BESOK" : namaHariSingkat(d).toUpperCase());
            String prefix = tagHari + " (" + d + ")";

            tambahSeksiJadwal(
                    "SHIFT_" + d + "_NOC",
                    prefix + " — NOC",
                    "TIM NOC / LEAD NOC (" + listNoc.size() + " PETUGAS)",
                    listNoc,
                    "Slot kosong",
                    d
            );
            tambahSeksiJadwal(
                    "SHIFT_" + d + "_ENG",
                    prefix + " — ENGINEER",
                    "TIM ENGINEER / LEAD ENGINEER (" + listEng.size() + " PETUGAS)",
                    listEng,
                    "Slot kosong",
                    d
            );
        }
    }

    private void tambahSeksiJadwal(String groupKey, String labelKiri, String labelTengah,
                                   List<JadwalShift> data, String pesanKosong, LocalDate tanggalSlot) {
        barisJadwalMap.add(null);
        grupKeyJadwalMap.add(groupKey);
        tanggalSlotJadwalMap.add(tanggalSlot);
        modelJadwal.addRow(new Object[]{
                formatLabelDropdown(groupKey, labelKiri), "", "", labelTengah, "", ""
        });
        if (!isGrupTerlipat(groupKey)) {
            if (data.isEmpty()) {
                barisJadwalMap.add(null);
                grupKeyJadwalMap.add("");
                tanggalSlotJadwalMap.add(tanggalSlot);
                modelJadwal.addRow(new Object[]{namaHariSingkat(tanggalSlot), tanggalSlot.toString(), "-", pesanKosong, "-", "-"});
            } else {
                for (JadwalShift j : data) tambahBarisJadwal(j, groupKey, tanggalSlot);
            }
        }
    }

    private void tambahBarisJadwal(JadwalShift j, String groupKey, LocalDate tanggalSlot) {
        barisJadwalMap.add(j);
        grupKeyJadwalMap.add(groupKey);
        tanggalSlotJadwalMap.add(tanggalSlot);
        modelJadwal.addRow(new Object[]{
                namaHariSingkat(j.getTanggal()),
                j.getTanggal().toString(),
                formatRentangJamShift(j.getNamaShift()),
                j.getNamaShift(),
                j.getNamaPengguna(),
                ambilLabelPeranJadwal(j)
        });
    }

    private JadwalShift getJadwalTerpilih() {
        int row = tblJadwal.getSelectedRow();
        if (row < 0 || isHeaderGrup(row, barisJadwalMap)) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih baris data jadwal shift (bukan baris pembatas).",
                    "Pilih Jadwal Shift", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return barisJadwalMap.get(row);
    }

    private void filterTabelHandover() {
        if (modelHandover == null || txtCariHandover == null) return;
        String kw = txtCariHandover.getText().trim().toLowerCase();
        String periode = (String) cbFilterPeriodeHandover.getSelectedItem();
        String mode = (String) cbFilterStatusHandover.getSelectedItem();
        LocalDate hariIni = LocalDate.now();
        boolean hanyaHariIni = "Hari Ini".equals(periode);

        LocalDate batasMulai = null;
        if ("7 Hari Terakhir".equals(periode)) {
            batasMulai = hariIni.minusDays(7);
        } else if ("1 Bulan (30 Hari)".equals(periode)) {
            batasMulai = hariIni.minusDays(30);
        }

        List<Handover> grupPending = new ArrayList<>();
        List<Handover> grupDiterima = new ArrayList<>();

        for (Handover h : cacheHandover) {
            if (h.getTanggal() == null) continue;
            if (hanyaHariIni && !hariIni.equals(h.getTanggal())) {
                continue;
            }
            if (!hanyaHariIni && batasMulai != null && h.getTanggal().isBefore(batasMulai)) {
                continue;
            }
            String jalur = (h.getNamaShiftAsal() != null ? h.getNamaShiftAsal() : "") + " -> "
                    + (h.getNamaShiftTujuan() != null ? h.getNamaShiftTujuan() : "");
            String namaPetugas = namaPetugasHandover(h);
            String hariIndo = namaHariSingkat(h.getTanggal()).toLowerCase();

            boolean matchText = kw.isEmpty()
                    || jalur.toLowerCase().contains(kw)
                    || namaPetugas.toLowerCase().contains(kw)
                    || hariIndo.contains(kw)
                    || (h.getRingkasanKerja() != null && h.getRingkasanKerja().toLowerCase().contains(kw))
                    || h.getTanggal().toString().contains(kw);
            if (!matchText) continue;

            if (h.getStatus() == StatusHandover.DITERIMA) {
                grupDiterima.add(h);
            } else {
                grupPending.add(h);
            }
        }

        Comparator<Handover> urutTerbaru = Comparator
                .comparing(Handover::getTanggal, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparingInt(Handover::getId).reversed();
        grupPending.sort(urutTerbaru);
        grupDiterima.sort(urutTerbaru);

        modelHandover.setRowCount(0);
        barisHandoverMap.clear();
        grupKeyHandoverMap.clear();

        boolean tampilPending = !"Sudah Diterima".equals(mode);
        boolean tampilDiterima = !"Menunggu Diterima".equals(mode);

        if (tampilPending) {
            String keyPending = "HO_PENDING";
            barisHandoverMap.add(null);
            grupKeyHandoverMap.add(keyPending);
            modelHandover.addRow(new Object[]{
                    formatLabelDropdown(keyPending, "MENUNGGU"), "", "",
                    "MENUNGGU DITERIMA (" + grupPending.size() + ")", "", "", ""
            });
            if (!isGrupTerlipat(keyPending)) {
                if (grupPending.isEmpty()) {
                    barisHandoverMap.add(null);
                    grupKeyHandoverMap.add("");
                    modelHandover.addRow(new Object[]{"-", "-", "-", "Tidak ada handover yang menunggu diterima.", "-", "-", "-"});
                } else {
                    for (Handover h : grupPending) tambahBarisHandover(h);
                }
            }
        }

        if (tampilDiterima) {
            String keyDiterima = "HO_DITERIMA";
            barisHandoverMap.add(null);
            grupKeyHandoverMap.add(keyDiterima);
            modelHandover.addRow(new Object[]{
                    formatLabelDropdown(keyDiterima, "DITERIMA"), "", "",
                    "SUDAH DITERIMA (" + grupDiterima.size() + ")", "", "", ""
            });
            if (!isGrupTerlipat(keyDiterima)) {
                if (grupDiterima.isEmpty()) {
                    barisHandoverMap.add(null);
                    grupKeyHandoverMap.add("");
                    modelHandover.addRow(new Object[]{"-", "-", "-", "Belum ada handover yang diterima.", "-", "-", "-"});
                } else {
                    for (Handover h : grupDiterima) tambahBarisHandover(h);
                }
            }
        }

        sinkronkanTombolHandover();
        perbaruiPreviewHandover();
    }

    private String namaPetugasHandover(Handover h) {
        Pengguna pembuat = mapPengguna.get(h.getIdPembuat());
        String namaPembuat = pembuat != null ? pembuat.getNama() : ("User #" + h.getIdPembuat());
        if (h.getStatus() == StatusHandover.DITERIMA) {
            String penerima = invokableString(h, "getNamaPenerima", "getPenerima");
            if (penerima == null || penerima.trim().isEmpty()) {
                String idPenerimaStr = invokableString(h, "getIdPenerima", "getIdUserPenerima");
                if (idPenerimaStr != null) {
                    try {
                        Pengguna pRec = mapPengguna.get(Integer.parseInt(idPenerimaStr));
                        if (pRec != null) penerima = pRec.getNama();
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            if (penerima != null && !penerima.trim().isEmpty()) {
                return namaPembuat + " -> " + penerima.trim();
            }
        }
        return namaPembuat;
    }

    private String formatJamHandover(Handover h) {
        String waktuRaw = invokableString(h, "getDibuat", "getWaktu", "getWaktuBuat");
        if (waktuRaw != null && waktuRaw.length() >= 16) {
            int idxT = waktuRaw.indexOf('T');
            if (idxT < 0) idxT = waktuRaw.indexOf(' ');
            if (idxT >= 0 && waktuRaw.length() >= idxT + 6) {
                return waktuRaw.substring(idxT + 1, idxT + 6) + " WIB";
            }
        }
        return formatRentangJamShift(h.getNamaShiftAsal());
    }

    private void tambahBarisHandover(Handover h) {
        barisHandoverMap.add(h);
        grupKeyHandoverMap.add(h.getStatus() == StatusHandover.DITERIMA ? "HO_DITERIMA" : "HO_PENDING");
        String asal = h.getNamaShiftAsal() != null ? h.getNamaShiftAsal() : ("Shift #" + h.getIdShiftAsal());
        String tujuan = h.getNamaShiftTujuan() != null ? h.getNamaShiftTujuan() : ("Shift #" + h.getIdShiftTujuan());
        modelHandover.addRow(new Object[]{
                namaHariSingkat(h.getTanggal()),
                h.getTanggal().toString(),
                formatJamHandover(h),
                asal + " -> " + tujuan,
                namaPetugasHandover(h),
                h.getRingkasanKerja(),
                h.getStatus().name()
        });
    }

    private Handover getHandoverTerpilih() {
        int row = tblHandover.getSelectedRow();
        if (row < 0 || isHeaderGrup(row, barisHandoverMap)) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih baris data handover (bukan baris pembatas).",
                    "Pilih Handover", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return barisHandoverMap.get(row);
    }

    private void filterTabelTiket() {
        String keyword = txtCariTiket.getText().trim().toLowerCase();
        String rentang = (String) cbFilterRentang.getSelectedItem();
        String modeTampil = (String) cbFilterStatus.getSelectedItem();
        LocalDateTime sekarang = LocalDateTime.now();

        LocalDateTime batasMulai = null;
        if ("Hari Ini (1 Hari)".equals(rentang)) {
            batasMulai = LocalDate.now().atStartOfDay();
        } else if ("7 Hari Terakhir".equals(rentang)) {
            batasMulai = sekarang.minusDays(7);
        } else if ("14 Hari Terakhir".equals(rentang)) {
            batasMulai = sekarang.minusDays(14);
        } else if ("1 Bulan (30 Hari)".equals(rentang)) {
            batasMulai = sekarang.minusDays(30);
        }

        List<Tiket> daftarBelumSelesai = new ArrayList<>();
        List<Tiket> daftarSudahSelesai = new ArrayList<>();

        for (Tiket t : cacheTiket) {
            if (batasMulai != null && t.getDibuat() != null && t.getDibuat().isBefore(batasMulai)) {
                continue;
            }

            String pembuat = ambilUsernamePembuatTiket(t).toLowerCase();
            boolean matchText = keyword.isEmpty()
                    || t.getKode().toLowerCase().contains(keyword)
                    || t.getJudul().toLowerCase().contains(keyword)
                    || pembuat.contains(keyword)
                    || (t.getNamaClient() != null && t.getNamaClient().toLowerCase().contains(keyword))
                    || (t.getNamaKategori() != null && t.getNamaKategori().toLowerCase().contains(keyword));

            if (!matchText) continue;

            if (t.getStatus() == StatusTiket.SELESAI) {
                daftarSudahSelesai.add(t);
            } else {
                daftarBelumSelesai.add(t);
            }
        }

        modelTiket.setRowCount(0);
        barisTiketMap.clear();
        grupKeyTiketMap.clear();

        boolean tampilBelum = !"Hanya Sudah Selesai".equals(modeTampil);
        boolean tampilSelesai = !"Hanya Belum Selesai".equals(modeTampil);

        if (tampilBelum) {
            String keyBelum = "TIKET_BELUM_SELESAI";
            barisTiketMap.add(null);
            grupKeyTiketMap.add(keyBelum);
            modelTiket.addRow(new Object[]{
                    formatLabelDropdown(keyBelum, "BELUM SELESAI"), "",
                    "KATEGORI: BELUM SELESAI PADA PERIODE INI (" + daftarBelumSelesai.size() + " TIKET)",
                    "", "", "", "", "", ""
            });

            if (!isGrupTerlipat(keyBelum)) {
                if (daftarBelumSelesai.isEmpty()) {
                    barisTiketMap.add(null);
                    grupKeyTiketMap.add("");
                    modelTiket.addRow(new Object[]{"-", "-", "Tidak ada tiket yang belum selesai pada jangka waktu ini.", "-", "-", "-", "-", "-", "-"});
                } else {
                    for (Tiket t : daftarBelumSelesai) {
                        tambahBarisTiketKeTabel(t, sekarang);
                    }
                }
            }
        }

        if (tampilSelesai) {
            String keySelesai = "TIKET_SELESAI";
            barisTiketMap.add(null);
            grupKeyTiketMap.add(keySelesai);
            modelTiket.addRow(new Object[]{
                    formatLabelDropdown(keySelesai, "SUDAH SELESAI"), "",
                    "KATEGORI: SUDAH SELESAI PADA PERIODE INI (" + daftarSudahSelesai.size() + " TIKET)",
                    "", "", "", "", "", ""
            });

            if (!isGrupTerlipat(keySelesai)) {
                if (daftarSudahSelesai.isEmpty()) {
                    barisTiketMap.add(null);
                    grupKeyTiketMap.add("");
                    modelTiket.addRow(new Object[]{"-", "-", "Belum ada tiket yang selesai pada jangka waktu ini.", "-", "-", "-", "-", "-", "-"});
                } else {
                    for (Tiket t : daftarSudahSelesai) {
                        tambahBarisTiketKeTabel(t, sekarang);
                    }
                }
            }
        }
    }

    private void tambahBarisTiketKeTabel(Tiket t, LocalDateTime sekarang) {
        String labelKategori = t.getNamaKategori() != null ? t.getNamaKategori() : "-";

        barisTiketMap.add(t);
        grupKeyTiketMap.add(t.getStatus() == StatusTiket.SELESAI ? "TIKET_SELESAI" : "TIKET_BELUM_SELESAI");
        modelTiket.addRow(new Object[]{
                t.getKode(),
                labelKategori,
                t.getJudul(),
                t.getNamaClient(),
                ambilUsernamePembuatTiket(t),
                t.getPrioritas().name(),
                t.getStatus().name(),
                t.getNamaEngineer() != null ? t.getNamaEngineer() : "Belum di-assign",
                t.getDibuat() != null ? t.getDibuat().format(fmtWaktu) : "-"
        });
    }

    // =========================================================================
    // AKSI & DIALOG TIKET (BUAT, EDIT, HAPUS, DETAIL)
    // =========================================================================
    private Tiket getTiketTerpilih() {
        int row = tblTiket.getSelectedRow();
        if (row < 0 || isHeaderGrup(row, barisTiketMap)) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih baris data tiket (bukan baris pembatas kategori).",
                    "Pilih Tiket", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return barisTiketMap.get(row);
    }

    private void bukaDialogEditTiket(Tiket t) {
        if (t == null) return;
        if (!cekIzinAtauTolak(AksiPriv.EDIT_TIKET, t,
                "Anda tidak memiliki izin untuk mengedit tiket ini (atau tiket sudah SELESAI).")) {
            return;
        }

        try {
            List<Client> clients = clientDAO.ambilSemuaAktif();
            List<KategoriTiket> kategoris = kategoriDAO.ambilSemua();

            JDialog dlg = new JDialog(this, "Edit Tiket — " + t.getKode(), true);
            dlg.setSize(540, 560);
            dlg.setLocationRelativeTo(this);

            JPanel root = new JPanel(new BorderLayout(0, 12));
            root.setBackground(UITheme.BG_CARD);
            root.setBorder(new EmptyBorder(18, 22, 18, 22));

            JLabel lblHeader = new JLabel("Edit Detail & Prioritas Tiket");
            lblHeader.setFont(UITheme.FONT_SUBTITLE);
            lblHeader.setForeground(UITheme.TEXT_PRIMARY);
            root.add(lblHeader, BorderLayout.NORTH);

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JComboBox<Client> cbClient = new JComboBox<>(clients.toArray(new Client[0]));
            cbClient.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Client c) setText(c.getNamaPerusahaan());
                    return this;
                }
            });
            for (int i = 0; i < clients.size(); i++) {
                if (clients.get(i).getId() == t.getIdClient()) {
                    cbClient.setSelectedIndex(i);
                    break;
                }
            }

            JComboBox<KategoriTiket> cbKat = new JComboBox<>(kategoris.toArray(new KategoriTiket[0]));
            cbKat.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof KategoriTiket k) setText(k.getJenis());
                    return this;
                }
            });
            for (int i = 0; i < kategoris.size(); i++) {
                if (kategoris.get(i).getId() == t.getIdKategori()) {
                    cbKat.setSelectedIndex(i);
                    break;
                }
            }

            JComboBox<Prioritas> cbPrio = new JComboBox<>(Prioritas.values());
            cbPrio.setSelectedItem(t.getPrioritas());

            JTextField fJudul = new JTextField(t.getJudul() != null ? t.getJudul() : "");
            fJudul.setPreferredSize(new Dimension(0, 34));

            JTextArea fDesk = new JTextArea(t.getDeskripsi() != null ? t.getDeskripsi() : "", 6, 25);
            fDesk.setLineWrap(true);
            fDesk.setWrapStyleWord(true);
            fDesk.setFont(UITheme.FONT_BODY);
            JScrollPane spDesk = new JScrollPane(fDesk);
            spDesk.setPreferredSize(new Dimension(0, 130));

            UITheme.styleInputField(cbClient);
            UITheme.styleInputField(cbKat);
            UITheme.styleInputField(cbPrio);
            UITheme.styleInputField(fJudul);
            UITheme.styleInputField(fDesk);

            Object[][] rows = {
                    {"Client / Mitra", cbClient},
                    {"Kategori Tiket", cbKat},
                    {"Prioritas", cbPrio},
                    {"Judul Tiket", fJudul},
                    {"Deskripsi / Catatan Penanganan", spDesk}
            };

            int r = 0;
            for (Object[] item : rows) {
                JLabel lbl = new JLabel((String) item[0]);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setForeground(UITheme.TEXT_PRIMARY);
                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 3, 0);
                form.add(lbl, gbc);

                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 9, 0);
                form.add((Component) item[1], gbc);
            }

            root.add(form, BorderLayout.CENTER);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnRow.setOpaque(false);
            JButton btnBatal = UITheme.secondaryButton("Batal");
            JButton btnSimpan = UITheme.primaryButton("Simpan Perubahan");
            btnRow.add(btnBatal);
            btnRow.add(btnSimpan);
            root.add(btnRow, BorderLayout.SOUTH);

            btnBatal.addActionListener(e -> dlg.dispose());
            btnSimpan.addActionListener(e -> {
                if (fJudul.getText().trim().isEmpty() || fDesk.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Judul dan deskripsi wajib diisi!");
                    return;
                }
                try {
                    Client c = (Client) cbClient.getSelectedItem();
                    KategoriTiket k = (KategoriTiket) cbKat.getSelectedItem();
                    Prioritas prioBaru = (Prioritas) cbPrio.getSelectedItem();

                    t.setIdClient(c.getId());
                    t.setIdKategori(k.getId());
                    t.setPrioritas(prioBaru);
                    t.setJudul(fJudul.getText().trim());
                    t.setDeskripsi(fDesk.getText().trim());

                    boolean updated = false;
                    try {
                        updated = panggilMethodDao(tiketDAO,
                                new String[]{"updateTiket", "ubahTiket", "perbaruiTiket", "simpanEditTiket"},
                                new Class<?>[]{Tiket.class, int.class},
                                new Object[]{t, userLogin.getId()});
                    } catch (NoSuchMethodException ignored) {
                        updated = panggilMethodDao(tiketDAO,
                                new String[]{"updateTiket", "ubahTiket", "perbaruiTiket", "simpanEditTiket"},
                                new Class<?>[]{Tiket.class},
                                new Object[]{t});
                    }

                    if (!updated) {
                        tiketDAO.simpanPerubahanStatus(t, userLogin.getId(), AksiRiwayat.STATUS_DIUBAH,
                                t.getStatus(), "Perubahan detail tiket " + t.getKode());
                    }

                    dlg.dispose();
                    muatSemuaData();
                    JOptionPane.showMessageDialog(this, "Tiket " + t.getKode() + " berhasil diperbarui.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Gagal mengedit tiket: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            dlg.setContentPane(root);
            dlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka form edit tiket: " + ex.getMessage());
        }
    }

    private void aksiHapusTiket() {
        if (!cekIzinAtauTolak(AksiPriv.HAPUS_TIKET, null, "Hanya ADMIN yang berhak menghapus tiket.")) {
            return;
        }
        Tiket t = getTiketTerpilih();
        if (t == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus tiket " + t.getKode() + " (" + t.getJudul() + ")?\n"
                        + "Riwayat tiket dan relasi handover terkait juga akan ikut terhapus.",
                "Konfirmasi Hapus Tiket", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = panggilMethodDao(tiketDAO,
                    new String[]{"hapusTiket", "deleteTiket", "hapusById", "hapus"},
                    new Class<?>[]{int.class},
                    new Object[]{t.getId()});
            if (!deleted) {
                throw new IllegalStateException("Method hapus tiket belum tersedia pada DAO.");
            }
            muatSemuaData();
            JOptionPane.showMessageDialog(this,
                    "Tiket " + t.getKode() + " berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus tiket:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void posisikanDialogDiKananLayar(JDialog dlg) {
        GraphicsConfiguration gc = getGraphicsConfiguration();
        Rectangle screenBounds;
        Insets screenInsets;

        if (gc != null) {
            screenBounds = gc.getBounds();
            screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        } else {
            Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
            screenBounds = new Rectangle(0, 0, d.width, d.height);
            screenInsets = new Insets(0, 0, 0, 0);
        }

        int usableX = screenBounds.x + screenInsets.left;
        int usableY = screenBounds.y + screenInsets.top;
        int usableW = screenBounds.width - screenInsets.left - screenInsets.right;
        int usableH = screenBounds.height - screenInsets.top - screenInsets.bottom;

        int drawerWidth = Math.max(580, Math.min(usableW - 120, (int) (usableW * 0.50)));
        int x = usableX + usableW - drawerWidth;
        int y = usableY;

        dlg.setMinimumSize(new Dimension(Math.min(540, drawerWidth), Math.min(620, usableH)));
        dlg.setBounds(x, y, drawerWidth, usableH);
    }

    private void bukaDialogBuatTiket() {
        if (!cekIzinAtauTolak(AksiPriv.BUAT_TIKET, null, "Anda tidak memiliki izin membuat tiket.")) {
            return;
        }
        try {
            List<Client> clients = clientDAO.ambilSemuaAktif();
            List<KategoriTiket> kategoris = kategoriDAO.ambilSemua();
            List<Pengguna> allUsers = penggunaDAO.ambilSemua();

            List<Pengguna> opsiEngineer = new ArrayList<>();
            opsiEngineer.add(null);
            for (Pengguna p : allUsers) {
                if (p.isAktif()) {
                    opsiEngineer.add(p);
                }
            }

            JDialog dlg = new JDialog(this, "Buat Tiket NOC Baru", true);
            posisikanDialogDiKananLayar(dlg);
            dlg.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentShown(ComponentEvent e) {
                    posisikanDialogDiKananLayar(dlg);
                }
            });

            JPanel root = new JPanel(new BorderLayout(0, 12));
            root.setBackground(UITheme.BG_CARD);
            root.setBorder(new EmptyBorder(18, 22, 18, 22));

            JPanel headerBox = new JPanel(new BorderLayout(0, 3));
            headerBox.setOpaque(false);
            JLabel lblHeader = new JLabel("Form Input Tiket & Evidence");
            lblHeader.setFont(UITheme.FONT_SUBTITLE);
            lblHeader.setForeground(UITheme.TEXT_PRIMARY);
            JLabel lblPembuatInfo = new JLabel("Dibuat oleh pegawai: " + userLogin.getNama() + " (@" + userLogin.getUsername() + ")");
            lblPembuatInfo.setFont(UITheme.FONT_SMALL);
            lblPembuatInfo.setForeground(UITheme.BLUE_LIGHT_ACC);
            headerBox.add(lblHeader, BorderLayout.NORTH);
            headerBox.add(lblPembuatInfo, BorderLayout.SOUTH);
            root.add(headerBox, BorderLayout.NORTH);

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JTextField fPembuat = new JTextField(userLogin.getNama() + " (@" + userLogin.getUsername() + ")");
            fPembuat.setEditable(false);
            fPembuat.setPreferredSize(new Dimension(0, 34));

            JComboBox<Client> cbClient = new JComboBox<>(clients.toArray(new Client[0]));
            cbClient.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Client c) {
                        String pic = (c.getPic() != null && !c.getPic().isEmpty()) ? " (" + c.getPic() + ")" : "";
                        setText(c.getNamaPerusahaan() + pic);
                    }
                    return this;
                }
            });

            JComboBox<KategoriTiket> cbKat = new JComboBox<>(kategoris.toArray(new KategoriTiket[0]));
            cbKat.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof KategoriTiket k) {
                        setText(k.getJenis());
                    }
                    return this;
                }
            });

            JComboBox<Prioritas> cbPrio = new JComboBox<>(Prioritas.values());
            JComboBox<SumberLaporan> cbSumber = new JComboBox<>(SumberLaporan.values());

            JComboBox<Pengguna> cbEngineer = new JComboBox<>(opsiEngineer.toArray(new Pengguna[0]));
            cbEngineer.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value == null) {
                        setText("-- Belum di-assign --");
                    } else if (value instanceof Pengguna p) {
                        setText(p.getNama() + " (" + p.getPeran().getLabel() + ")");
                    }
                    return this;
                }
            });

            JTextField fJudul = new JTextField();
            fJudul.setPreferredSize(new Dimension(0, 34));

            JTextArea fDesk = new JTextArea(5, 25);
            fDesk.setLineWrap(true);
            fDesk.setWrapStyleWord(true);
            fDesk.setFont(UITheme.FONT_BODY);
            JScrollPane spDesk = new JScrollPane(fDesk);
            spDesk.setPreferredSize(new Dimension(0, 110));

            UITheme.styleInputField(fPembuat);
            UITheme.styleInputField(cbClient);
            UITheme.styleInputField(cbKat);
            UITheme.styleInputField(cbPrio);
            UITheme.styleInputField(cbSumber);
            UITheme.styleInputField(cbEngineer);
            UITheme.styleInputField(fJudul);
            UITheme.styleInputField(fDesk);

            final List<File> daftarEvidence = new ArrayList<>();
            final Runnable[] refreshEvidenceHolder = new Runnable[1];

            JPanel evidenceCard = new JPanel(new BorderLayout(0, 8));
            evidenceCard.setBackground(UITheme.isDarkMode ? new Color(33, 150, 243, 24) : new Color(240, 249, 255));
            evidenceCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BLUE_LIGHT_ACC, 2, true),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            JPanel evTopRow = new JPanel(new BorderLayout(8, 0));
            evTopRow.setOpaque(false);

            JButton btnUploadEv = UITheme.accentButton("+ Upload Evidence (Maks 3)");
            JLabel lblEvidenceInfo = new JLabel("0 / 3 bukti • Bisa Ctrl+V di Deskripsi");
            lblEvidenceInfo.setFont(UITheme.FONT_SMALL);
            lblEvidenceInfo.setForeground(UITheme.TEXT_PRIMARY);

            evTopRow.add(btnUploadEv, BorderLayout.WEST);
            evTopRow.add(lblEvidenceInfo, BorderLayout.CENTER);

            JPanel evThumbsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            evThumbsRow.setOpaque(false);

            refreshEvidenceHolder[0] = () -> {
                evThumbsRow.removeAll();
                int count = daftarEvidence.size();
                btnUploadEv.setEnabled(count < MAX_EVIDENCE_FILES);
                lblEvidenceInfo.setText(count + " / " + MAX_EVIDENCE_FILES + " bukti"
                        + (count >= MAX_EVIDENCE_FILES ? " (Batas maksimal tercapai)" : " • Paste (Ctrl+V) di Deskripsi"));

                for (int i = 0; i < count; i++) {
                    final int idx = i;
                    File f = daftarEvidence.get(i);
                    JPanel itemBox = new JPanel(new BorderLayout(4, 2));
                    itemBox.setOpaque(true);
                    itemBox.setBackground(UITheme.BG_CARD);
                    itemBox.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
                            new EmptyBorder(4, 4, 4, 4)
                    ));

                    JLabel thumbLbl = new JLabel();
                    thumbLbl.setPreferredSize(new Dimension(68, 48));
                    thumbLbl.setHorizontalAlignment(SwingConstants.CENTER);
                    try {
                        BufferedImage raw = ImageIO.read(f);
                        if (raw != null) {
                            thumbLbl.setIcon(new ImageIcon(raw.getScaledInstance(66, 46, Image.SCALE_SMOOTH)));
                        } else {
                            thumbLbl.setText(f.getName());
                        }
                    } catch (Exception ignored) {
                        thumbLbl.setText(f.getName());
                    }

                    JButton btnRemove = new JButton("Hapus");
                    btnRemove.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    btnRemove.setMargin(new Insets(1, 5, 1, 5));
                    btnRemove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    btnRemove.addActionListener(ev -> {
                        daftarEvidence.remove(idx);
                        if (refreshEvidenceHolder[0] != null) {
                            refreshEvidenceHolder[0].run();
                        }
                    });

                    itemBox.add(thumbLbl, BorderLayout.CENTER);
                    itemBox.add(btnRemove, BorderLayout.SOUTH);
                    evThumbsRow.add(itemBox);
                }

                evThumbsRow.revalidate();
                evThumbsRow.repaint();
                evidenceCard.revalidate();
                evidenceCard.repaint();
            };

            Runnable tambahEvidenceDariClipboard = () -> {
                if (daftarEvidence.size() >= MAX_EVIDENCE_FILES) {
                    JOptionPane.showMessageDialog(dlg,
                            "Maksimal " + MAX_EVIDENCE_FILES + " gambar evidence per tiket.",
                            "Batas Evidence", JOptionPane.INFORMATION_MESSAGE);
                    evidenceCard.scrollRectToVisible(new Rectangle(0, 0, evidenceCard.getWidth(), evidenceCard.getHeight()));
                    return;
                }
                try {
                    Transferable t = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
                    if (t != null && t.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                        Image imgObj = (Image) t.getTransferData(DataFlavor.imageFlavor);
                        BufferedImage bImg = new BufferedImage(
                                imgObj.getWidth(null), imgObj.getHeight(null), BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g2 = bImg.createGraphics();
                        g2.drawImage(imgObj, 0, 0, null);
                        g2.dispose();

                        File saved = simpanBufferedImageKeEvidence(bImg, "paste_" + (daftarEvidence.size() + 1));
                        daftarEvidence.add(saved);
                        if (refreshEvidenceHolder[0] != null) {
                            refreshEvidenceHolder[0].run();
                        }

                        evidenceCard.scrollRectToVisible(new Rectangle(0, 0, evidenceCard.getWidth(), evidenceCard.getHeight()));
                        btnUploadEv.requestFocusInWindow();
                    }
                } catch (Exception exClip) {
                    JOptionPane.showMessageDialog(dlg, "Gagal menempel gambar dari clipboard: " + exClip.getMessage());
                }
            };

            KeyStroke pasteKs = KeyStroke.getKeyStroke(
                    KeyEvent.VK_V, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
            fDesk.getInputMap(JComponent.WHEN_FOCUSED).put(pasteKs, "pasteEvidenceOrText");
            fDesk.getActionMap().put("pasteEvidenceOrText", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Transferable t = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
                    if (t != null && t.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                        tambahEvidenceDariClipboard.run();
                    } else {
                        fDesk.paste();
                    }
                }
            });

            btnUploadEv.addActionListener(e -> {
                if (daftarEvidence.size() >= MAX_EVIDENCE_FILES) {
                    JOptionPane.showMessageDialog(dlg, "Maksimal " + MAX_EVIDENCE_FILES + " gambar evidence.");
                    return;
                }
                JFileChooser chooser = new JFileChooser();
                chooser.setMultiSelectionEnabled(true);
                chooser.setDialogTitle("Pilih Gambar Evidence (Maksimal " + MAX_EVIDENCE_FILES + ")");
                chooser.setFileFilter(new FileNameExtensionFilter(
                        "Gambar (PNG, JPG, JPEG, GIF, BMP)", "png", "jpg", "jpeg", "gif", "bmp"
                ));
                if (chooser.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    for (File selected : chooser.getSelectedFiles()) {
                        if (daftarEvidence.size() >= MAX_EVIDENCE_FILES) {
                            JOptionPane.showMessageDialog(dlg,
                                    "Hanya " + MAX_EVIDENCE_FILES + " gambar pertama yang diambil (batas maksimal 3 bukti).");
                            break;
                        }
                        daftarEvidence.add(selected);
                    }
                    if (refreshEvidenceHolder[0] != null) {
                        refreshEvidenceHolder[0].run();
                    }
                }
            });

            evidenceCard.add(evTopRow, BorderLayout.NORTH);
            evidenceCard.add(evThumbsRow, BorderLayout.CENTER);
            if (refreshEvidenceHolder[0] != null) {
                refreshEvidenceHolder[0].run();
            }

            JPanel rowClientWrap = new JPanel(new BorderLayout(8, 0));
            rowClientWrap.setOpaque(false);
            rowClientWrap.add(cbClient, BorderLayout.CENTER);
            if (boleh(AksiPriv.KELOLA_MASTER_DATA)) {
                JButton btnQuickClient = UITheme.secondaryButton("+ Mitra");
                btnQuickClient.addActionListener(e -> {
                    bukaDialogFormClient(null);
                    try {
                        List<Client> fresh = clientDAO.ambilSemuaAktif();
                        cbClient.setModel(new DefaultComboBoxModel<>(fresh.toArray(new Client[0])));
                        UITheme.styleInputField(cbClient);
                    } catch (Exception ignored) {
                    }
                });
                rowClientWrap.add(btnQuickClient, BorderLayout.EAST);
            }

            JPanel rowKatWrap = new JPanel(new BorderLayout(8, 0));
            rowKatWrap.setOpaque(false);
            rowKatWrap.add(cbKat, BorderLayout.CENTER);

            Object[][] rows = {
                    {"Pegawai Pembuat Tiket (Otomatis)", fPembuat},
                    {"Client / Mitra", rowClientWrap},
                    {"Kategori Tiket", rowKatWrap},
                    {"Prioritas", cbPrio},
                    {"Sumber Laporan", cbSumber},
                    {"Assign Engineer", cbEngineer},
                    {"Judul Tiket", fJudul},
                    {"Deskripsi Masalah", spDesk},
                    {"Evidence (Gambar)", evidenceCard}
            };

            int r = 0;
            for (Object[] item : rows) {
                JLabel lbl = new JLabel((String) item[0]);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setForeground(UITheme.TEXT_PRIMARY);
                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 3, 0);
                form.add(lbl, gbc);

                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 9, 0);
                form.add((Component) item[1], gbc);
            }

            JScrollPane spForm = new JScrollPane(form);
            spForm.setBorder(null);
            spForm.getViewport().setOpaque(false);
            spForm.setOpaque(false);
            root.add(spForm, BorderLayout.CENTER);

            JPanel footerPanel = new JPanel(new BorderLayout(0, 8));
            footerPanel.setOpaque(false);

            JLabel lblApplyStatus = new JLabel("Belum di-apply");
            lblApplyStatus.setFont(UITheme.FONT_SMALL);
            lblApplyStatus.setForeground(UITheme.TEXT_SECONDARY);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnRow.setOpaque(false);

            JButton btnApply = UITheme.secondaryButton("Apply");
            JButton btnOkSimpan = UITheme.primaryButton("OK (Simpan Tiket)");
            btnRow.add(btnApply);
            btnRow.add(btnOkSimpan);

            footerPanel.add(lblApplyStatus, BorderLayout.WEST);
            footerPanel.add(btnRow, BorderLayout.EAST);
            root.add(footerPanel, BorderLayout.SOUTH);

            BooleanSupplier validasiForm = () -> {
                if (cbClient.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(dlg, "Client / Mitra wajib dipilih!");
                    return false;
                }
                if (cbKat.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(dlg, "Kategori Tiket wajib dipilih!");
                    return false;
                }
                if (fJudul.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Judul tiket wajib diisi!");
                    return false;
                }
                if (fDesk.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Deskripsi masalah wajib diisi!");
                    return false;
                }
                return true;
            };

            btnApply.addActionListener(e -> {
                if (!validasiForm.getAsBoolean()) return;
                String engNama = cbEngineer.getSelectedItem() != null
                        ? ((Pengguna) cbEngineer.getSelectedItem()).getNama()
                        : "Belum di-assign";
                lblApplyStatus.setText("Applied • Pembuat: @" + userLogin.getUsername() + " • Engineer: " + engNama + " • Evidence: " + daftarEvidence.size() + "/3");
                lblApplyStatus.setForeground(UITheme.SUCCESS);
            });

            btnOkSimpan.addActionListener(e -> {
                if (!validasiForm.getAsBoolean()) return;
                try {
                    Client c = (Client) cbClient.getSelectedItem();
                    KategoriTiket k = (KategoriTiket) cbKat.getSelectedItem();
                    Pengguna engTerpilih = (Pengguna) cbEngineer.getSelectedItem();

                    String usernamePembuat = userLogin.getUsername();
                    String deskripsiFinal = fDesk.getText().trim();
                    if (!deskripsiFinal.contains("[Dibuat oleh]:")) {
                        deskripsiFinal = deskripsiFinal + "\n\n[Dibuat oleh]: @" + usernamePembuat;
                    }

                    List<String> savedPaths = new ArrayList<>();
                    for (File evFile : daftarEvidence) {
                        if (savedPaths.size() >= MAX_EVIDENCE_FILES) break;
                        File tersimpan = salinFileKeEvidence(evFile);
                        savedPaths.add(tersimpan.getPath());
                    }
                    if (!savedPaths.isEmpty()) {
                        deskripsiFinal = deskripsiFinal + "\n[Evidence]: " + String.join(" | ", savedPaths);
                    }

                    Tiket baru = TiketFactory.buatUntukKategori(k.getId());
                    baru.setJudul(fJudul.getText().trim());
                    baru.setDeskripsi(deskripsiFinal);
                    baru.setIdClient(c.getId());
                    baru.setIdKategori(k.getId());
                    baru.setPrioritas((Prioritas) cbPrio.getSelectedItem());
                    baru.setSumber((SumberLaporan) cbSumber.getSelectedItem());

                    setOptionalIntProperty(baru, userLogin.getId(), "setIdPembuat", "setIdUserPembuat", "setCreatedBy");
                    setOptionalStringProperty(baru, usernamePembuat, "setUsernamePembuat", "setPembuatUsername", "setDibuatOleh");
                    setOptionalStringProperty(baru, userLogin.getNama(), "setNamaPembuat");

                    tiketDAO.buatTiket(baru, userLogin.getId());

                    if (engTerpilih != null) {
                        StatusTiket statusSebelumAssign = baru.getStatus();
                        baru.assign(engTerpilih.getId(), engTerpilih.getNama(), LocalDateTime.now());
                        tiketDAO.simpanPerubahanStatus(
                                baru,
                                userLogin.getId(),
                                AksiRiwayat.ENGINEER_DIASSIGN,
                                statusSebelumAssign,
                                "Di-assign saat pembuatan tiket oleh @" + usernamePembuat + " ke " + engTerpilih.getNama()
                        );
                    }

                    dlg.dispose();
                    muatSemuaData();
                    JOptionPane.showMessageDialog(this,
                            "Tiket berhasil dibuat oleh @" + usernamePembuat + " dengan kode: " + baru.getKode());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
                }
            });

            dlg.setContentPane(root);
            posisikanDialogDiKananLayar(dlg);
            dlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka form: " + ex.getMessage());
        }
    }

    private void bukaDialogDetailTiket(Tiket tiketAwal) {
        final Tiket[] currentTiket = new Tiket[]{tiketAwal};

        JDialog dlg = new JDialog(this, "Detail Tiket — " + currentTiket[0].getKode(), true);
        dlg.setSize(900, 730);
        dlg.setMinimumSize(new Dimension(760, 580));
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UITheme.BG_APP);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new BorderLayout(12, 8));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblKodeJenis = new JLabel();
        lblKodeJenis.setFont(UITheme.FONT_BADGE);
        lblKodeJenis.setForeground(UITheme.BLUE_LIGHT_ACC);

        JLabel lblJudul = new JLabel();
        lblJudul.setFont(UITheme.FONT_TITLE);
        lblJudul.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lblMeta = new JLabel();
        lblMeta.setFont(UITheme.FONT_SMALL);
        lblMeta.setForeground(UITheme.TEXT_SECONDARY);

        titleBox.add(lblKodeJenis);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblMeta);

        JPanel badgeBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        badgeBox.setOpaque(false);
        JLabel lblBadgeStatus = new JLabel();
        for (JLabel b : new JLabel[]{lblBadgeStatus}) {
            b.setOpaque(true);
            b.setFont(UITheme.FONT_BADGE);
            b.setBorder(new EmptyBorder(5, 10, 5, 10));
        }
        badgeBox.add(lblBadgeStatus);

        topCard.add(titleBox, BorderLayout.CENTER);
        topCard.add(badgeBox, BorderLayout.EAST);

        JPanel stepperCard = UITheme.createCardPanel();
        stepperCard.setLayout(new BorderLayout(0, 8));

        JLabel lblStepperTitle = new JLabel("ALUR PROGRESS PENANGANAN TIKET");
        lblStepperTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStepperTitle.setForeground(UITheme.TEXT_SECONDARY);

        final StatusTiket[] statusAktif = new StatusTiket[]{currentTiket[0].getStatus()};
        JPanel stepperCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                StatusTiket st = statusAktif[0];

                boolean step1Done = true;
                boolean step2Active = (st == StatusTiket.IN_PROGRESS || st == StatusTiket.PENDING || st == StatusTiket.SELESAI);
                boolean step3Done = (st == StatusTiket.SELESAI);
                boolean isPending = (st == StatusTiket.PENDING);

                String[] labels = {"1. Pengajuan (Baru)", "2. In Progress", "3. Selesai"};
                boolean[] states = {step1Done, step2Active, step3Done};

                int marginX = Math.max(85, w / 7);
                int usableW = Math.max(240, w - (marginX * 2));
                int[] xs = {marginX, marginX + usableW / 2, marginX + usableW};
                int cy = 26;
                int r = 13;

                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(step2Active ? UITheme.BLUE_PRIMARY : UITheme.BORDER_COLOR);
                g2.drawLine(xs[0] + r, cy, xs[1] - r, cy);
                g2.setColor(step3Done ? UITheme.SUCCESS : UITheme.BORDER_COLOR);
                g2.drawLine(xs[1] + r, cy, xs[2] - r, cy);

                if (isPending) {
                    int yJeda = cy + 36;
                    g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            1f, new float[]{6f, 5f}, 0f));
                    g2.setColor(UITheme.WARNING);
                    g2.drawLine(xs[1], cy + r, xs[1], yJeda - 9);

                    String teksJeda = "DIJEDA / DITUNDA (PENDING)";
                    g2.setFont(UITheme.FONT_BADGE);
                    FontMetrics fmJ = g2.getFontMetrics();
                    int pillW = fmJ.stringWidth(teksJeda) + 22;
                    int pillH = 22;
                    int pillX = xs[1] - (pillW / 2);
                    int pillY = yJeda - 8;

                    g2.setColor(new Color(245, 158, 11, 45));
                    g2.fillRoundRect(pillX, pillY, pillW, pillH, 12, 12);
                    g2.setColor(UITheme.WARNING);
                    g2.drawRoundRect(pillX, pillY, pillW, pillH, 12, 12);
                    g2.drawString(teksJeda, pillX + 11, pillY + 15);
                }

                for (int i = 0; i < 3; i++) {
                    Color nodeColor;
                    if (i == 2 && step3Done) {
                        nodeColor = UITheme.SUCCESS;
                    } else if (i == 1 && isPending) {
                        nodeColor = UITheme.WARNING;
                    } else if (states[i]) {
                        nodeColor = UITheme.BLUE_PRIMARY;
                    } else {
                        nodeColor = UITheme.BORDER_COLOR;
                    }

                    g2.setColor(nodeColor);
                    g2.fillOval(xs[i] - r, cy - r, r * 2, r * 2);

                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    String num = (i == 2 && step3Done) ? "OK" : String.valueOf(i + 1);
                    FontMetrics fmNum = g2.getFontMetrics();
                    g2.drawString(num, xs[i] - (fmNum.stringWidth(num) / 2), cy + 4);

                    g2.setColor(states[i] ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
                    g2.setFont(states[i] ? UITheme.FONT_BOLD : UITheme.FONT_SMALL);
                    FontMetrics fmLbl = g2.getFontMetrics();
                    int lblW = fmLbl.stringWidth(labels[i]);
                    int lblY = (h > 80) ? (h - 6) : (cy + r + 16);
                    g2.drawString(labels[i], xs[i] - (lblW / 2), lblY);
                }

                g2.dispose();
            }
        };
        stepperCanvas.setOpaque(false);
        stepperCanvas.setPreferredSize(new Dimension(0, 92));

        stepperCard.add(lblStepperTitle, BorderLayout.NORTH);
        stepperCard.add(stepperCanvas, BorderLayout.CENTER);

        JPanel northStack = new JPanel(new BorderLayout(0, 12));
        northStack.setOpaque(false);
        northStack.add(topCard, BorderLayout.NORTH);
        northStack.add(stepperCard, BorderLayout.CENTER);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerSplit.setResizeWeight(0.58);
        centerSplit.setDividerSize(10);
        centerSplit.setBorder(null);
        centerSplit.setOpaque(false);

        JPanel infoCard = UITheme.createCardPanel();
        infoCard.setLayout(new BorderLayout(0, 8));
        JLabel lblInfoHead = new JLabel("Informasi Tiket & Riwayat Audit");
        lblInfoHead.setFont(UITheme.FONT_SUBTITLE);
        lblInfoHead.setForeground(UITheme.TEXT_PRIMARY);

        JTextArea txtDetail = new JTextArea();
        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);
        txtDetail.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtDetail.setBackground(Color.WHITE);
        txtDetail.setForeground(UITheme.BLACK_INK);
        txtDetail.setCaretColor(UITheme.BLACK_INK);
        txtDetail.setBorder(new EmptyBorder(10, 12, 10, 12));

        infoCard.add(lblInfoHead, BorderLayout.NORTH);
        infoCard.add(new JScrollPane(txtDetail), BorderLayout.CENTER);

        JPanel evCard = UITheme.createCardPanel();
        evCard.setLayout(new BorderLayout(0, 8));
        JLabel lblEvHead = new JLabel("Bukti Gambar (Evidence — Maks 3)");
        lblEvHead.setFont(UITheme.FONT_SUBTITLE);
        lblEvHead.setForeground(UITheme.TEXT_PRIMARY);

        JPanel evGalleryGrid = new JPanel(new GridLayout(3, 1, 0, 8));
        evGalleryGrid.setOpaque(false);

        evCard.add(lblEvHead, BorderLayout.NORTH);
        evCard.add(evGalleryGrid, BorderLayout.CENTER);

        centerSplit.setLeftComponent(infoCard);
        centerSplit.setRightComponent(evCard);

        JPanel actionBar = UITheme.createCardPanel();
        actionBar.setLayout(new BorderLayout());

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);

        JButton btnAssign = UITheme.secondaryButton("Assign");
        JButton btnPending = UITheme.warningButton("Pending (Dijeda / Ditunda)");
        JButton btnLanjut = UITheme.secondaryButton("Lanjut");
        JButton btnSelesai = UITheme.successButton("Selesai");

        leftActions.add(btnAssign);
        leftActions.add(btnPending);
        leftActions.add(btnLanjut);
        leftActions.add(btnSelesai);

        JButton btnDownloadPdf = UITheme.secondaryButton("Download Tiket (PDF)");
        btnDownloadPdf.addActionListener(e -> unduhPdfTiket(currentTiket[0], dlg));

        JButton btnTutup = UITheme.primaryButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.add(btnDownloadPdf);
        rightActions.add(btnTutup);
        actionBar.add(leftActions, BorderLayout.WEST);
        actionBar.add(rightActions, BorderLayout.EAST);

        Runnable refreshDetailView = () -> {
            Tiket t = currentTiket[0];
            statusAktif[0] = t.getStatus();
            stepperCanvas.repaint();

            lblKodeJenis.setText(t.getKode() + "  •  " + (t.getNamaKategori() != null ? t.getNamaKategori() : "-"));
            lblJudul.setText(t.getJudul());
            lblMeta.setText("Client: " + (t.getNamaClient() != null ? t.getNamaClient() : "-")
                    + "   |   Pembuat: " + ambilUsernamePembuatTiket(t)
                    + "   |   Prioritas: " + t.getPrioritas().name()
                    + "   |   Engineer: " + (t.getNamaEngineer() != null ? t.getNamaEngineer() : "Belum di-assign"));

            lblBadgeStatus.setText("STATUS: " + t.getStatus().name());
            lblBadgeStatus.setBackground(t.getStatus() == StatusTiket.SELESAI
                    ? new Color(16, 185, 129, 55)
                    : (t.getStatus() == StatusTiket.PENDING ? new Color(245, 158, 11, 55) : new Color(33, 150, 243, 60)));
            lblBadgeStatus.setForeground(t.getStatus() == StatusTiket.SELESAI
                    ? new Color(110, 231, 183)
                    : (t.getStatus() == StatusTiket.PENDING ? new Color(253, 224, 71) : UITheme.BLUE_LIGHT_ACC));

            evGalleryGrid.removeAll();
            List<File> daftarBukti = cariSemuaFileEvidence(t.getDeskripsi(), t.getPenyebab(), t.getRingkasanSolusi());
            if (daftarBukti.isEmpty()) {
                JLabel emptyLbl = new JLabel("Tidak ada gambar bukti terlampir", SwingConstants.CENTER);
                emptyLbl.setForeground(UITheme.TEXT_SECONDARY);
                emptyLbl.setFont(UITheme.FONT_SMALL);
                emptyLbl.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true));
                evGalleryGrid.add(emptyLbl);
            } else {
                for (int i = 0; i < daftarBukti.size(); i++) {
                    final File bukti = daftarBukti.get(i);
                    JPanel slot = new JPanel(new BorderLayout(8, 0));
                    slot.setOpaque(true);
                    slot.setBackground(UITheme.BG_APP);
                    slot.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
                            new EmptyBorder(4, 6, 4, 6)
                    ));

                    JLabel thumb = new JLabel("Bukti #" + (i + 1), SwingConstants.CENTER);
                    thumb.setPreferredSize(new Dimension(92, 62));
                    thumb.setFont(UITheme.FONT_SMALL);
                    thumb.setForeground(UITheme.TEXT_SECONDARY);
                    try {
                        BufferedImage rawImg = ImageIO.read(bukti);
                        if (rawImg != null) {
                            thumb.setText("");
                            thumb.setIcon(new ImageIcon(rawImg.getScaledInstance(88, 58, Image.SCALE_SMOOTH)));
                        }
                    } catch (Exception ignored) {
                    }

                    JLabel namaFile = new JLabel("<html><b>Bukti #" + (i + 1) + "</b><br><font size='2'>" + bukti.getName() + "</font></html>");
                    namaFile.setForeground(UITheme.TEXT_PRIMARY);

                    JButton btnZoom = UITheme.secondaryButton("Lihat");
                    btnZoom.setMargin(new Insets(2, 8, 2, 8));
                    btnZoom.addActionListener(ev -> tampilkanPreviewGambarPenuh(dlg, currentTiket[0].getKode(), bukti));

                    slot.add(thumb, BorderLayout.WEST);
                    slot.add(namaFile, BorderLayout.CENTER);
                    slot.add(btnZoom, BorderLayout.EAST);
                    evGalleryGrid.add(slot);
                }
            }
            evGalleryGrid.revalidate();
            evGalleryGrid.repaint();

            boolean bolehAksi = boleh(AksiPriv.UBAH_STATUS_TIKET, t);
            boolean sudahSelesai = (t.getStatus() == StatusTiket.SELESAI);
            boolean sedangPending = (t.getStatus() == StatusTiket.PENDING);
            btnAssign.setEnabled(bolehAksi && !sudahSelesai);
            btnPending.setEnabled(bolehAksi && !sudahSelesai && !sedangPending);
            btnLanjut.setEnabled(bolehAksi && sedangPending);
            btnSelesai.setEnabled(bolehAksi && !sudahSelesai);

            try {
                DetailTiket detail = tiketDAO.ambilDetailById(t.getId());
                List<TiketRiwayat> riwayat = tiketDAO.ambilRiwayat(t.getId());
                DateTimeFormatter fmtDetail = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
                StringBuilder sb = new StringBuilder();
                sb.append("KODE TIKET       : ").append(detail.getKode()).append("\n");
                sb.append("JUDUL            : ").append(detail.getJudul()).append("\n");
                sb.append("DESKRIPSI        : ").append(detail.getDeskripsi() == null ? "-" : detail.getDeskripsi()).append("\n\n");
                sb.append("CLIENT           : ").append(detail.getClient()).append("\n");
                sb.append("PIC CLIENT       : ").append(detail.getPic() == null ? "-" : detail.getPic()).append("\n");
                sb.append("KATEGORI         : ").append(detail.getKategori()).append("\n");
                sb.append("SUMBER LAPORAN   : ").append(detail.getSumberLaporan()).append("\n");
                sb.append("PEMBUAT          : ").append(detail.getPembuat()).append("\n");
                sb.append("ENGINEER         : ").append(detail.getEngineer() == null ? "-" : detail.getEngineer()).append("\n");
                sb.append("PRIORITAS        : ").append(detail.getPrioritas()).append("\n");
                sb.append("STATUS           : ").append(detail.getStatus()).append("\n");
                sb.append("DIBUAT           : ").append(detail.getDibuat() == null ? "-" : detail.getDibuat().format(fmtDetail)).append("\n");
                sb.append("WAKTU RESPONS    : ").append(detail.getResponPada() == null ? "-" : detail.getResponPada().format(fmtDetail)).append("\n");
                sb.append("WAKTU SELESAI    : ").append(detail.getSelesaiPada() == null ? "-" : detail.getSelesaiPada().format(fmtDetail)).append("\n");
                sb.append("ALASAN PENDING   : ").append(detail.getAlasanPending() == null ? "-" : detail.getAlasanPending()).append("\n");
                sb.append("PENYEBAB         : ").append(detail.getPenyebab() == null ? "-" : detail.getPenyebab()).append("\n");
                sb.append("RINGKASAN SOLUSI : ").append(detail.getRingkasanSolusi() == null ? "-" : detail.getRingkasanSolusi()).append("\n");
                sb.append("TOTAL JEDA       : ").append(t.getTotalJedaMenit()).append(" menit\n");
                sb.append("\n=== RIWAYAT AUDIT ===\n");
                for (TiketRiwayat r : riwayat) {
                    sb.append("[").append(r.getWaktu() == null ? "-" : r.getWaktu().format(fmtWaktu)).append("] ")
                            .append(r.getAksi()).append(" - ").append(r.getKeterangan() == null ? "-" : r.getKeterangan()).append("\n");
                }
                txtDetail.setText(sb.toString());
                txtDetail.setCaretPosition(0);
            } catch (Exception ex) {
                txtDetail.setText("Gagal memuat detail tiket: " + ex.getMessage());
            }
        };

        btnAssign.addActionListener(e -> {
            if (!cekIzinAtauTolak(AksiPriv.UBAH_STATUS_TIKET, currentTiket[0], "Anda tidak memiliki izin assign tiket.")) return;
            if (jalankanAssignPadaTiket(dlg, currentTiket[0])) {
                currentTiket[0] = muatUlangSatuTiket(currentTiket[0]);
                refreshDetailView.run();
            }
        });

        btnPending.addActionListener(e -> {
            if (!cekIzinAtauTolak(AksiPriv.UBAH_STATUS_TIKET, currentTiket[0], "Anda tidak memiliki izin mengubah status tiket.")) return;
            if (jalankanPendingPadaTiket(dlg, currentTiket[0])) {
                currentTiket[0] = muatUlangSatuTiket(currentTiket[0]);
                refreshDetailView.run();
            }
        });

        btnLanjut.addActionListener(e -> {
            if (!cekIzinAtauTolak(AksiPriv.UBAH_STATUS_TIKET, currentTiket[0], "Anda tidak memiliki izin melanjutkan tiket.")) return;
            if (jalankanLanjutPadaTiket(dlg, currentTiket[0])) {
                currentTiket[0] = muatUlangSatuTiket(currentTiket[0]);
                refreshDetailView.run();
            }
        });

        btnSelesai.addActionListener(e -> {
            if (!cekIzinAtauTolak(AksiPriv.UBAH_STATUS_TIKET, currentTiket[0], "Anda tidak memiliki izin menyelesaikan tiket.")) return;
            if (jalankanSelesaiPadaTiket(dlg, currentTiket[0])) {
                currentTiket[0] = muatUlangSatuTiket(currentTiket[0]);
                refreshDetailView.run();
            }
        });

        refreshDetailView.run();

        root.add(northStack, BorderLayout.NORTH);
        root.add(centerSplit, BorderLayout.CENTER);
        root.add(actionBar, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void unduhPdfTiket(Tiket tiket, Component parent) {
        if (tiket == null) return;

        String kodeAwal = tiket.getKode() != null && !tiket.getKode().isBlank()
                ? tiket.getKode()
                : String.valueOf(tiket.getId());

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Detail Tiket sebagai PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("Tiket_" + kodeAwal + ".pdf"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File rawFile = chooser.getSelectedFile();
        final File tujuan = rawFile.getName().toLowerCase().endsWith(".pdf")
                ? rawFile
                : new File(rawFile.getParentFile(), rawFile.getName() + ".pdf");
        if (tujuan.exists()) {
            int konfirmasi = JOptionPane.showConfirmDialog(parent, "File sudah ada. Ganti file tersebut?",
                    "Konfirmasi Simpan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (konfirmasi != JOptionPane.YES_OPTION) return;
        }

        Window win = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        Cursor prevCursor = win != null ? win.getCursor() : null;
        if (win != null) {
            win.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        final int tiketId = tiket.getId();
        new SwingWorker<Path, Void>() {
            @Override
            protected Path doInBackground() throws Exception {
                DetailTiket detail = tiketDAO.ambilDetailById(tiketId);
                Path outPath = tujuan.toPath();
                PDFTiketExporter.simpan(detail, outPath);
                return outPath;
            }

            @Override
            protected void done() {
                if (win != null) {
                    win.setCursor(prevCursor != null ? prevCursor : Cursor.getDefaultCursor());
                }
                try {
                    Path saved = get();
                    JOptionPane.showMessageDialog(parent, "PDF berhasil dibuat:\n" + saved.toAbsolutePath(),
                            "Download Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(parent, "Gagal membuat PDF tiket: " + cause.getMessage(),
                            "Download Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private Tiket muatUlangSatuTiket(Tiket fallback) {
        try {
            return tiketDAO.cariByKode(fallback.getKode());
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private void tampilkanPreviewGambarPenuh(Component parent, String kodeTiket, File fileGambar) {
        try {
            BufferedImage img = ImageIO.read(fileGambar);
            if (img == null) {
                JOptionPane.showMessageDialog(parent, "Format gambar tidak dapat dibaca.");
                return;
            }
            JDialog imgDlg = new JDialog(SwingUtilities.getWindowAncestor(parent),
                    "Bukti Gambar — " + kodeTiket + " (" + fileGambar.getName() + ")",
                    Dialog.ModalityType.APPLICATION_MODAL);
            imgDlg.setSize(760, 560);
            imgDlg.setLocationRelativeTo(parent);

            int maxW = 700, maxH = 480;
            double scale = Math.min(1.0, Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight()));
            int w = Math.max(1, (int) (img.getWidth() * scale));
            int h = Math.max(1, (int) (img.getHeight() * scale));

            JLabel lblImg = new JLabel(new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
            lblImg.setHorizontalAlignment(SwingConstants.CENTER);

            JPanel wrap = new JPanel(new BorderLayout(0, 10));
            wrap.setBackground(UITheme.BG_CARD);
            wrap.setBorder(new EmptyBorder(14, 14, 14, 14));
            wrap.add(new JScrollPane(lblImg), BorderLayout.CENTER);

            JButton btnClose = UITheme.primaryButton("Tutup");
            btnClose.addActionListener(ev -> imgDlg.dispose());
            JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            foot.setOpaque(false);
            foot.add(btnClose);
            wrap.add(foot, BorderLayout.SOUTH);

            imgDlg.setContentPane(wrap);
            imgDlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Gagal membuka gambar: " + ex.getMessage());
        }
    }

    private boolean jalankanAssignPadaTiket(Component parent, Tiket t) {
        try {
            List<Pengguna> all = penggunaDAO.ambilSemua();
            List<Pengguna> aktifList = new ArrayList<>();
            for (Pengguna p : all) if (p.isAktif()) aktifList.add(p);
            if (aktifList.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Tidak ada akun pegawai aktif.");
                return false;
            }

            Pengguna dipilih = (Pengguna) JOptionPane.showInputDialog(
                    parent, "Pilih Petugas / Engineer untuk tiket " + t.getKode() + ":",
                    "Assign Petugas", JOptionPane.QUESTION_MESSAGE, null,
                    aktifList.toArray(), aktifList.get(0));

            if (dipilih != null) {
                StatusTiket lama = t.getStatus();
                t.assign(dipilih.getId(), dipilih.getNama(), LocalDateTime.now());
                tiketDAO.simpanPerubahanStatus(t, userLogin.getId(), AksiRiwayat.ENGINEER_DIASSIGN, lama,
                        "Di-assign ke " + dipilih.getNama());
                muatSemuaData();
                return true;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Gagal assign: " + ex.getMessage());
        }
        return false;
    }

    private boolean jalankanPendingPadaTiket(Component parent, Tiket t) {
        AlasanPending alasan = (AlasanPending) JOptionPane.showInputDialog(
                parent, "Pilih alasan penundaan tiket (Pending):", "Jeda / Tunda Tiket",
                JOptionPane.QUESTION_MESSAGE, null, AlasanPending.values(), AlasanPending.MENUNGGU_VENDOR);
        if (alasan != null) {
            try {
                StatusTiket lama = t.getStatus();
                t.jeda(alasan, LocalDateTime.now());
                tiketDAO.simpanPerubahanStatus(t, userLogin.getId(), AksiRiwayat.STATUS_DIUBAH, lama,
                        "Pending (Dijeda / Ditunda): " + alasan.getKode());
                muatSemuaData();
                return true;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage(), "Tidak Valid", JOptionPane.WARNING_MESSAGE);
            }
        }
        return false;
    }

    private boolean jalankanLanjutPadaTiket(Component parent, Tiket t) {
        try {
            StatusTiket lama = t.getStatus();
            t.lanjutkan(LocalDateTime.now());
            tiketDAO.simpanPerubahanStatus(t, userLogin.getId(), AksiRiwayat.STATUS_DIUBAH, lama,
                    "Dilanjutkan kembali dari status pending/jeda/tunda");
            muatSemuaData();
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
        return false;
    }

    private boolean jalankanSelesaiPadaTiket(Component parent, Tiket t) {
        JTextField fPenyebab = new JTextField(t.getPenyebab() != null ? t.getPenyebab() : "");
        JTextArea fSolusi = new JTextArea(4, 28);
        fSolusi.setLineWrap(true);
        fSolusi.setWrapStyleWord(true);
        if (t.getRingkasanSolusi() != null) fSolusi.setText(t.getRingkasanSolusi());
        UITheme.styleInputField(fPenyebab);
        UITheme.styleInputField(fSolusi);

        Object[] msg = (t.getJenis() == JenisTiket.GANGGUAN)
                ? new Object[]{"Penyebab Gangguan (Root Cause):", fPenyebab, "Ringkasan Solusi:", new JScrollPane(fSolusi)}
                : new Object[]{"Ringkasan Penyelesaian / Tindakan:", new JScrollPane(fSolusi)};

        if (JOptionPane.showConfirmDialog(parent, msg, "Selesaikan Tiket " + t.getKode(),
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                StatusTiket lama = t.getStatus();
                if (t.getJenis() == JenisTiket.GANGGUAN) {
                    t.setPenyebab(fPenyebab.getText().trim());
                }
                t.setRingkasanSolusi(fSolusi.getText().trim());
                t.selesaikan(LocalDateTime.now());

                tiketDAO.simpanPerubahanStatus(t, userLogin.getId(), AksiRiwayat.STATUS_DIUBAH, lama,
                        "Selesai: " + t.getRingkasanSolusi());
                muatSemuaData();
                return true;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, ex.getMessage(), "Validasi Penutupan Tiket", JOptionPane.WARNING_MESSAGE);
            }
        }
        return false;
    }

    // =========================================================================
    // DIALOG & AKSI: JADWAL SHIFT (1 HARI 3 SESI — TAMPILAN MODERN & INTERAKTIF)
    // =========================================================================
    private void bukaDialogTambahJadwal() {
        bukaDialogTambahJadwal(tanggalAcuanJadwal != null ? tanggalAcuanJadwal : LocalDate.now());
    }

    private void bukaDialogTambahJadwal(LocalDate tanggalDefault) {
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_JADWAL, null,
                "Hanya ADMIN dan Lead NOC yang berhak mengatur jadwal shift. Untuk tukar shift, silakan hubungi Admin/Lead NOC melalui WhatsApp.")) {
            return;
        }
        try {
            LocalDate tglAwal = tanggalDefault != null ? tanggalDefault : LocalDate.now();
            List<Pengguna> daftarNoc = penggunaDAO.ambilAktifByPeran(List.of(Peran.LEAD_NOC, Peran.NOC));
            List<Pengguna> daftarEngineer = penggunaDAO.ambilAktifByPeran(List.of(Peran.LEAD_ENGINEER, Peran.ENGINEER));

            JDialog dlg = new JDialog(this, "Input Jadwal Shift Harian (3 Sesi)", true);
            dlg.setSize(820, 620);
            dlg.setMinimumSize(new Dimension(680, 520));
            dlg.setLocationRelativeTo(this);

            JPanel root = new JPanel(new BorderLayout(0, 14));
            root.setBackground(UITheme.BG_APP);
            root.setBorder(new EmptyBorder(18, 22, 18, 22));

            JPanel headerCard = UITheme.createCardPanel();
            headerCard.setLayout(new BorderLayout(16, 10));

            JPanel titleBox = new JPanel();
            titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
            titleBox.setOpaque(false);

            JLabel lblTitle = new JLabel("Penjadwalan Shift Harian");
            lblTitle.setFont(UITheme.FONT_SUBTITLE);
            lblTitle.setForeground(UITheme.TEXT_PRIMARY);

            JLabel lblSub = new JLabel("Atur penugasan tim NOC & Engineer untuk sesi Pagi, Sore, dan Malam");
            lblSub.setFont(UITheme.FONT_SMALL);
            lblSub.setForeground(UITheme.TEXT_SECONDARY);

            titleBox.add(lblTitle);
            titleBox.add(Box.createVerticalStrut(2));
            titleBox.add(lblSub);

            JPanel dateBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            dateBox.setOpaque(false);

            JLabel lblTgl = new JLabel("Tanggal:");
            lblTgl.setFont(UITheme.FONT_BOLD);
            lblTgl.setForeground(UITheme.TEXT_PRIMARY);

            JTextField fTanggal = new JTextField(tglAwal.toString(), 11);
            fTanggal.setPreferredSize(new Dimension(125, 34));
            UITheme.styleInputField(fTanggal);

            JLabel lblHariBadge = new JLabel(namaHariSingkat(tglAwal));
            lblHariBadge.setOpaque(true);
            lblHariBadge.setFont(UITheme.FONT_BADGE);
            lblHariBadge.setBackground(UITheme.isDarkMode ? new Color(33, 150, 243, 55) : new Color(219, 234, 254));
            lblHariBadge.setForeground(UITheme.isDarkMode ? UITheme.BLUE_LIGHT_ACC : new Color(29, 78, 216));
            lblHariBadge.setBorder(new EmptyBorder(7, 12, 7, 12));
            lblHariBadge.putClientProperty(FlatClientProperties.STYLE, "arc: 10");

            fTanggal.getDocument().addDocumentListener(new DocumentListener() {
                private void updateHari() {
                    try {
                        LocalDate parsed = LocalDate.parse(fTanggal.getText().trim());
                        lblHariBadge.setText(namaHariSingkat(parsed));
                        lblHariBadge.setForeground(UITheme.isDarkMode ? UITheme.BLUE_LIGHT_ACC : new Color(29, 78, 216));
                    } catch (Exception ignored) {
                        lblHariBadge.setText("Format YYYY-MM-DD");
                        lblHariBadge.setForeground(UITheme.DANGER);
                    }
                }
                @Override public void insertUpdate(DocumentEvent e) { updateHari(); }
                @Override public void removeUpdate(DocumentEvent e) { updateHari(); }
                @Override public void changedUpdate(DocumentEvent e) { updateHari(); }
            });

            dateBox.add(lblTgl);
            dateBox.add(fTanggal);
            dateBox.add(lblHariBadge);

            headerCard.add(titleBox, BorderLayout.WEST);
            headerCard.add(dateBox, BorderLayout.EAST);
            root.add(headerCard, BorderLayout.NORTH);

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(UITheme.FONT_BOLD);
            tabs.setOpaque(true);
            tabs.setBackground(UITheme.BG_CARD);
            tabs.setForeground(UITheme.TEXT_PRIMARY);

            Map<Integer, Map<Integer, JCheckBox>> checklistPerShift = new LinkedHashMap<>();
            List<Runnable> refreshTabBadges = new ArrayList<>();
            int[] shiftIds = {1, 2, 3};
            String[] shiftTitles = {"Pagi", "Sore", "Malam"};
            String[] shiftTimes = {"07:00 - 15:00 WIB", "15:00 - 23:00 WIB", "23:00 - 07:00 WIB"};

            JLabel lblTotalTerpilih = new JLabel("Total terpilih: 0 petugas");
            lblTotalTerpilih.setFont(UITheme.FONT_BOLD);
            lblTotalTerpilih.setForeground(UITheme.BLUE_LIGHT_ACC);

            Runnable updateGlobalCounter = () -> {
                int total = 0;
                for (Map<Integer, JCheckBox> map : checklistPerShift.values()) {
                    for (JCheckBox cb : map.values()) {
                        if (cb.isSelected()) total++;
                    }
                }
                lblTotalTerpilih.setText("Total terpilih: " + total + " petugas");
                lblTotalTerpilih.setForeground(total > 0 ? UITheme.SUCCESS : UITheme.TEXT_SECONDARY);
                for (Runnable r : refreshTabBadges) r.run();
            };

            for (int i = 0; i < shiftIds.length; i++) {
                final int tabIndex = i;
                int idShift = shiftIds[i];
                Map<Integer, JCheckBox> boxMap = new LinkedHashMap<>();
                checklistPerShift.put(idShift, boxMap);

                JPanel tabPanel = new JPanel(new BorderLayout(0, 10));
                tabPanel.setOpaque(true);
                tabPanel.setBackground(UITheme.BG_CARD);
                tabPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

                JPanel sessionBar = new JPanel(new BorderLayout(8, 0));
                sessionBar.setOpaque(false);

                JLabel lblSesiInfo = new JLabel("Sesi " + shiftTitles[i] + "  •  " + shiftTimes[i]);
                lblSesiInfo.setFont(UITheme.FONT_BOLD);
                lblSesiInfo.setForeground(UITheme.TEXT_PRIMARY);

                JLabel lblCountSesi = new JLabel("0 dipilih");
                lblCountSesi.setFont(UITheme.FONT_SMALL);
                lblCountSesi.setForeground(UITheme.TEXT_SECONDARY);

                JPanel leftSesi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                leftSesi.setOpaque(false);
                leftSesi.add(lblSesiInfo);
                leftSesi.add(lblCountSesi);

                JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                quickBtns.setOpaque(false);

                List<JCheckBox> nocBoxes = new ArrayList<>();
                List<JCheckBox> engBoxes = new ArrayList<>();

                JButton btnAllNoc = UITheme.secondaryButton("Semua NOC");
                btnAllNoc.setMargin(new Insets(3, 8, 3, 8));
                btnAllNoc.setFont(UITheme.FONT_SMALL);
                btnAllNoc.addActionListener(e -> {
                    for (JCheckBox cb : nocBoxes) cb.setSelected(true);
                    updateGlobalCounter.run();
                });

                JButton btnAllEng = UITheme.secondaryButton("Semua Engineer");
                btnAllEng.setMargin(new Insets(3, 8, 3, 8));
                btnAllEng.setFont(UITheme.FONT_SMALL);
                btnAllEng.addActionListener(e -> {
                    for (JCheckBox cb : engBoxes) cb.setSelected(true);
                    updateGlobalCounter.run();
                });

                JButton btnClear = UITheme.secondaryButton("Bersihkan");
                btnClear.setMargin(new Insets(3, 8, 3, 8));
                btnClear.setFont(UITheme.FONT_SMALL);
                btnClear.addActionListener(e -> {
                    for (JCheckBox cb : boxMap.values()) cb.setSelected(false);
                    updateGlobalCounter.run();
                });

                quickBtns.add(btnAllNoc);
                quickBtns.add(btnAllEng);
                quickBtns.add(btnClear);

                sessionBar.add(leftSesi, BorderLayout.WEST);
                sessionBar.add(quickBtns, BorderLayout.EAST);
                tabPanel.add(sessionBar, BorderLayout.NORTH);

                JPanel gridTeams = new JPanel(new GridLayout(1, 2, 14, 0));
                gridTeams.setOpaque(false);

                JPanel panelNoc = new JPanel();
                panelNoc.setLayout(new BoxLayout(panelNoc, BoxLayout.Y_AXIS));
                panelNoc.setOpaque(true);
                panelNoc.setBackground(Color.WHITE);
                panelNoc.setBorder(new EmptyBorder(8, 8, 8, 8));

                for (Pengguna p : daftarNoc) {
                    JCheckBox cb = buatCheckboxKartuPetugas(p, new Color(29, 78, 216), new Color(239, 246, 255), updateGlobalCounter);
                    boxMap.put(p.getId(), cb);
                    nocBoxes.add(cb);
                    panelNoc.add(cb);
                    panelNoc.add(Box.createVerticalStrut(6));
                }

                JScrollPane spNoc = new JScrollPane(panelNoc);
                spNoc.getViewport().setBackground(Color.WHITE);
                spNoc.setBackground(Color.WHITE);
                TitledBorder tbNoc = BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(UITheme.BLUE_PRIMARY, 1, true),
                        "  NOC / Lead NOC (" + daftarNoc.size() + ")  "
                );
                tbNoc.setTitleFont(UITheme.FONT_BOLD);
                tbNoc.setTitleColor(UITheme.BLUE_PRIMARY);
                spNoc.setBorder(tbNoc);

                JPanel panelEng = new JPanel();
                panelEng.setLayout(new BoxLayout(panelEng, BoxLayout.Y_AXIS));
                panelEng.setOpaque(true);
                panelEng.setBackground(Color.WHITE);
                panelEng.setBorder(new EmptyBorder(8, 8, 8, 8));

                for (Pengguna p : daftarEngineer) {
                    JCheckBox cb = buatCheckboxKartuPetugas(p, new Color(21, 128, 61), new Color(240, 253, 244), updateGlobalCounter);
                    boxMap.put(p.getId(), cb);
                    engBoxes.add(cb);
                    panelEng.add(cb);
                    panelEng.add(Box.createVerticalStrut(6));
                }

                JScrollPane spEng = new JScrollPane(panelEng);
                spEng.getViewport().setBackground(Color.WHITE);
                spEng.setBackground(Color.WHITE);
                TitledBorder tbEng = BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(UITheme.SUCCESS, 1, true),
                        "  Engineer / Lead Engineer (" + daftarEngineer.size() + ")  "
                );
                tbEng.setTitleFont(UITheme.FONT_BOLD);
                tbEng.setTitleColor(new Color(16, 185, 129));
                spEng.setBorder(tbEng);

                gridTeams.add(spNoc);
                gridTeams.add(spEng);
                tabPanel.add(gridTeams, BorderLayout.CENTER);

                tabs.addTab(shiftTitles[i] + " (0)", tabPanel);

                refreshTabBadges.add(() -> {
                    int nSel = 0, eSel = 0;
                    for (JCheckBox cb : nocBoxes) if (cb.isSelected()) nSel++;
                    for (JCheckBox cb : engBoxes) if (cb.isSelected()) eSel++;
                    int sum = nSel + eSel;
                    tabs.setTitleAt(tabIndex, shiftTitles[tabIndex] + " (" + sum + ")");
                    lblCountSesi.setText("NOC: " + nSel + " • Engineer: " + eSel);
                });
            }

            root.add(tabs, BorderLayout.CENTER);

            JPanel footerCard = UITheme.createCardPanel();
            footerCard.setLayout(new BorderLayout(12, 0));
            footerCard.add(lblTotalTerpilih, BorderLayout.WEST);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btns.setOpaque(false);
            JButton btnBatal = UITheme.secondaryButton("Batal");
            JButton btnSimpan = UITheme.primaryButton("Simpan 3 Sesi");

            btnBatal.addActionListener(e -> dlg.dispose());
            btnSimpan.addActionListener(e -> {
                try {
                    LocalDate tgl = LocalDate.parse(fTanggal.getText().trim());
                    Map<Integer, List<Integer>> payload = new LinkedHashMap<>();
                    int totalDipilih = 0;

                    for (int idShift : shiftIds) {
                        List<Integer> ids = new ArrayList<>();
                        for (Map.Entry<Integer, JCheckBox> entry : checklistPerShift.get(idShift).entrySet()) {
                            if (entry.getValue().isSelected()) {
                                ids.add(entry.getKey());
                                totalDipilih++;
                            }
                        }
                        payload.put(idShift, ids);
                    }

                    if (totalDipilih == 0) {
                        JOptionPane.showMessageDialog(dlg, "Pilih minimal satu petugas pada salah satu sesi shift.");
                        return;
                    }

                    jadwalDAO.simpanJadwalHarian(tgl, payload);
                    dlg.dispose();
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Gagal menyimpan jadwal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            btns.add(btnBatal);
            btns.add(btnSimpan);
            footerCard.add(btns, BorderLayout.EAST);
            root.add(footerCard, BorderLayout.SOUTH);

            dlg.setContentPane(root);
            dlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka dialog jadwal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JCheckBox buatCheckboxKartuPetugas(Pengguna p, Color accentColor, Color selectedBg, Runnable onToggle) {
        String peranLabel = p.getPeran() != null ? p.getPeran().getLabel() : "-";
        JCheckBox cb = new JCheckBox("<html><b>" + p.getNama() + "</b> <font color='#64748B'>• " + peranLabel + "</font></html>");
        cb.setFont(UITheme.FONT_BODY);
        cb.setForeground(UITheme.BLACK_INK);
        cb.setOpaque(true);
        cb.setBackground(Color.WHITE);
        cb.setFocusPainted(false);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cb.setPreferredSize(new Dimension(240, 40));

        Runnable syncVisual = () -> {
            boolean sel = cb.isSelected();
            cb.setBackground(sel ? selectedBg : Color.WHITE);
            cb.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(sel ? accentColor : new Color(226, 232, 240), sel ? 2 : 1, true),
                    new EmptyBorder(6, 10, 6, 10)
            ));
        };
        syncVisual.run();

        cb.addActionListener(e -> {
            syncVisual.run();
            if (onToggle != null) onToggle.run();
        });
        return cb;
    }

    private void bukaDialogEditJadwal(JadwalShift editJadwal) {
        if (editJadwal == null) return;
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_JADWAL, editJadwal,
                "Hanya ADMIN dan Lead NOC yang berhak mengedit jadwal shift. Untuk tukar shift, silakan hubungi Admin/Lead NOC melalui WhatsApp.")) {
            return;
        }

        try {
            List<Pengguna> users = penggunaDAO.ambilSemua();
            List<Pengguna> aktifUsers = new ArrayList<>();
            for (Pengguna p : users) {
                if (p.isAktif() || p.getId() == editJadwal.getIdPengguna()) aktifUsers.add(p);
            }
            List<Shift> shifts = cacheShifts.isEmpty() ? shiftDAO.ambilSemuaShift() : cacheShifts;

            JDialog dlg = new JDialog(this, "Edit Jadwal Shift", true);
            dlg.setSize(490, 410);
            dlg.setLocationRelativeTo(this);

            JPanel root = new JPanel(new BorderLayout(0, 14));
            root.setBackground(UITheme.BG_CARD);
            root.setBorder(new EmptyBorder(18, 22, 18, 22));

            JLabel lblHeader = new JLabel("Ubah Jadwal Shift Petugas");
            lblHeader.setFont(UITheme.FONT_SUBTITLE);
            lblHeader.setForeground(UITheme.TEXT_PRIMARY);
            root.add(lblHeader, BorderLayout.NORTH);

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JTextField fTanggal = new JTextField(editJadwal.getTanggal() != null ? editJadwal.getTanggal().toString() : LocalDate.now().toString());
            fTanggal.setPreferredSize(new Dimension(0, 36));

            JComboBox<Pengguna> cbUser = new JComboBox<>(aktifUsers.toArray(new Pengguna[0]));
            cbUser.setPreferredSize(new Dimension(0, 36));
            cbUser.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Pengguna p) setText(p.getNama() + " (" + p.getPeran().getLabel() + ")");
                    return this;
                }
            });
            for (int i = 0; i < aktifUsers.size(); i++) {
                if (aktifUsers.get(i).getId() == editJadwal.getIdPengguna()) {
                    cbUser.setSelectedIndex(i);
                    break;
                }
            }

            JComboBox<Shift> cbShift = new JComboBox<>(shifts.toArray(new Shift[0]));
            cbShift.setPreferredSize(new Dimension(0, 36));
            cbShift.setRenderer(buatRendererShift());
            for (int i = 0; i < shifts.size(); i++) {
                if (shifts.get(i).getId() == editJadwal.getIdShift()) {
                    cbShift.setSelectedIndex(i);
                    break;
                }
            }

            UITheme.styleInputField(fTanggal);
            UITheme.styleInputField(cbUser);
            UITheme.styleInputField(cbShift);

            Object[][] rows = {
                    {"Tanggal Jaga (YYYY-MM-DD)", fTanggal},
                    {"Petugas NOC / Engineer", cbUser},
                    {"Sesi Shift", cbShift}
            };

            int r = 0;
            for (Object[] item : rows) {
                JLabel lbl = new JLabel((String) item[0]);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setForeground(UITheme.TEXT_PRIMARY);
                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 4, 0);
                form.add(lbl, gbc);

                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 12, 0);
                form.add((Component) item[1], gbc);
            }

            root.add(form, BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btns.setOpaque(false);
            JButton btnBatal = UITheme.secondaryButton("Batal");
            JButton btnSimpan = UITheme.primaryButton("Simpan Perubahan");
            btns.add(btnBatal);
            btns.add(btnSimpan);
            root.add(btns, BorderLayout.SOUTH);

            btnBatal.addActionListener(e -> dlg.dispose());
            btnSimpan.addActionListener(e -> {
                try {
                    LocalDate tgl = LocalDate.parse(fTanggal.getText().trim());
                    Pengguna u = (Pengguna) cbUser.getSelectedItem();
                    Shift s = (Shift) cbShift.getSelectedItem();

                    editJadwal.setTanggal(tgl);
                    editJadwal.setIdPengguna(u.getId());
                    editJadwal.setIdShift(s.getId());

                    boolean updated = false;
                    try {
                        updated = panggilMethodDao(jadwalDAO,
                                new String[]{"updateJadwal", "ubahJadwal", "perbaruiJadwal", "editJadwal"},
                                new Class<?>[]{JadwalShift.class},
                                new Object[]{editJadwal});
                    } catch (NoSuchMethodException ignored) {
                        updated = panggilMethodDao(jadwalDAO,
                                new String[]{"updateJadwal", "ubahJadwal", "perbaruiJadwal"},
                                new Class<?>[]{int.class, LocalDate.class, int.class, int.class},
                                new Object[]{editJadwal.getId(), tgl, u.getId(), s.getId()});
                    }

                    if (!updated) {
                        throw new IllegalStateException("Method update jadwal belum tersedia pada DAO terkait.");
                    }

                    dlg.dispose();
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Gagal mengedit jadwal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            dlg.setContentPane(root);
            dlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka form edit jadwal: " + ex.getMessage());
        }
    }

    private void aksiHapusJadwal() {
        if (!cekIzinAtauTolak(AksiPriv.HAPUS_JADWAL, null,
                "Hanya ADMIN dan Lead NOC yang berhak menghapus jadwal shift. Untuk tukar shift, silakan hubungi Admin/Lead NOC melalui WhatsApp.")) {
            return;
        }
        JadwalShift j = getJadwalTerpilih();
        if (j == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus jadwal shift berikut?\n"
                        + "Tanggal : " + j.getTanggal() + "\n"
                        + "Sesi    : " + j.getNamaShift() + "\n"
                        + "Petugas : " + j.getNamaPengguna(),
                "Konfirmasi Hapus Jadwal Shift", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = panggilMethodDao(jadwalDAO,
                    new String[]{"hapusJadwal", "deleteJadwal", "hapusById", "hapus"},
                    new Class<?>[]{int.class},
                    new Object[]{j.getId()});
            if (!deleted) {
                throw new IllegalStateException("Method hapus jadwal belum tersedia pada DAO.");
            }
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Jadwal shift berhasil dihapus.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus jadwal shift:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // DIALOG HANDOVER BARU (LEBIH MENARIK, INTERAKTIF & TERSTRUKTUR)
    // =========================================================================
    private void bukaDialogBuatHandover() {
        if (!cekIzinAtauTolak(AksiPriv.BUAT_HANDOVER, null, "Anda tidak memiliki izin membuat handover.")) {
            return;
        }
        try {
            List<Shift> shifts = cacheShifts.isEmpty() ? shiftDAO.ambilSemuaShift() : cacheShifts;
            if (shifts.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Data master shift kosong.");
                return;
            }

            JDialog dlg = new JDialog(this, "Buat Catatan Handover Antar Shift", true);
            dlg.setSize(640, 620);
            dlg.setMinimumSize(new Dimension(560, 540));
            dlg.setLocationRelativeTo(this);

            JPanel root = new JPanel(new BorderLayout(0, 14));
            root.setBackground(UITheme.BG_APP);
            root.setBorder(new EmptyBorder(18, 22, 18, 22));

            JPanel headerCard = UITheme.createCardPanel();
            headerCard.setLayout(new BorderLayout(12, 6));

            JPanel titleBox = new JPanel();
            titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
            titleBox.setOpaque(false);

            JLabel lblHeader = new JLabel("Form Serah Terima Shift (Handover)");
            lblHeader.setFont(UITheme.FONT_SUBTITLE);
            lblHeader.setForeground(UITheme.TEXT_PRIMARY);

            JLabel lblSub = new JLabel("Petugas: " + userLogin.getNama() + " (@" + userLogin.getUsername()
                    + ")  •  Tanggal: " + namaHariSingkat(LocalDate.now()) + ", " + LocalDate.now());
            lblSub.setFont(UITheme.FONT_SMALL);
            lblSub.setForeground(UITheme.TEXT_SECONDARY);

            titleBox.add(lblHeader);
            titleBox.add(Box.createVerticalStrut(2));
            titleBox.add(lblSub);

            JLabel lblFlowBadge = new JLabel();
            lblFlowBadge.setOpaque(true);
            lblFlowBadge.setFont(UITheme.FONT_BADGE);
            lblFlowBadge.setBackground(UITheme.isDarkMode ? new Color(33, 150, 243, 55) : new Color(219, 234, 254));
            lblFlowBadge.setForeground(UITheme.isDarkMode ? UITheme.BLUE_LIGHT_ACC : new Color(29, 78, 216));
            lblFlowBadge.setBorder(new EmptyBorder(7, 12, 7, 12));
            lblFlowBadge.putClientProperty(FlatClientProperties.STYLE, "arc: 10");

            headerCard.add(titleBox, BorderLayout.CENTER);
            headerCard.add(lblFlowBadge, BorderLayout.EAST);
            root.add(headerCard, BorderLayout.NORTH);

            JPanel bodyCard = UITheme.createCardPanel();
            bodyCard.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JComboBox<Shift> cbAsal = new JComboBox<>(shifts.toArray(new Shift[0]));
            cbAsal.setPreferredSize(new Dimension(0, 36));
            cbAsal.setRenderer(buatRendererShift());

            JComboBox<Shift> cbTujuan = new JComboBox<>(shifts.toArray(new Shift[0]));
            cbTujuan.setPreferredSize(new Dimension(0, 36));
            cbTujuan.setRenderer(buatRendererShift());
            cbTujuan.setSelectedIndex(indexShiftBerikutnya(shifts, 0));

            Runnable syncFlowBadge = () -> {
                Shift a = (Shift) cbAsal.getSelectedItem();
                Shift t = (Shift) cbTujuan.getSelectedItem();
                String na = a != null ? a.getNamaShift() : "-";
                String nt = t != null ? t.getNamaShift() : "-";
                lblFlowBadge.setText(na + "  ->  " + nt);
            };
            syncFlowBadge.run();

            cbAsal.addActionListener(ev -> {
                int idx = cbAsal.getSelectedIndex();
                if (idx >= 0) {
                    cbTujuan.setSelectedIndex(indexShiftBerikutnya(shifts, idx));
                }
                syncFlowBadge.run();
            });
            cbTujuan.addActionListener(ev -> syncFlowBadge.run());

            JPanel sesiGrid = new JPanel(new GridLayout(1, 2, 12, 0));
            sesiGrid.setOpaque(false);

            JPanel asalWrap = new JPanel(new BorderLayout(0, 4));
            asalWrap.setOpaque(false);
            JLabel lblAsal = new JLabel("Sesi Asal (Menyerahkan)");
            lblAsal.setFont(UITheme.FONT_BOLD);
            lblAsal.setForeground(UITheme.TEXT_PRIMARY);
            asalWrap.add(lblAsal, BorderLayout.NORTH);
            asalWrap.add(cbAsal, BorderLayout.CENTER);

            JPanel tujuanWrap = new JPanel(new BorderLayout(0, 4));
            tujuanWrap.setOpaque(false);
            JLabel lblTujuan = new JLabel("Sesi Tujuan (Menerima)");
            lblTujuan.setFont(UITheme.FONT_BOLD);
            lblTujuan.setForeground(UITheme.TEXT_PRIMARY);
            tujuanWrap.add(lblTujuan, BorderLayout.NORTH);
            tujuanWrap.add(cbTujuan, BorderLayout.CENTER);

            sesiGrid.add(asalWrap);
            sesiGrid.add(tujuanWrap);

            JPanel checklistCard = new JPanel(new GridLayout(1, 3, 8, 0));
            checklistCard.setOpaque(true);
            checklistCard.setBackground(UITheme.isDarkMode ? UITheme.NAVY_CARD_DARK : new Color(248, 250, 252));
            checklistCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
                    new EmptyBorder(8, 10, 8, 10)
            ));
            checklistCard.putClientProperty(FlatClientProperties.STYLE, "arc: 10");

            JCheckBox chkTiket = new JCheckBox("Tiket dicek", true);
            JCheckBox chkLink = new JCheckBox("Link/Node aman", true);
            JCheckBox chkAlert = new JCheckBox("Alert dicatat", false);
            for (JCheckBox c : new JCheckBox[]{chkTiket, chkLink, chkAlert}) {
                c.setOpaque(false);
                c.setFont(UITheme.FONT_SMALL);
                c.setForeground(UITheme.TEXT_PRIMARY);
                checklistCard.add(c);
            }

            JPanel templateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            templateRow.setOpaque(false);

            JTextArea fRingkasan = new JTextArea(6, 28);
            fRingkasan.setLineWrap(true);
            fRingkasan.setWrapStyleWord(true);
            fRingkasan.setFont(UITheme.FONT_BODY);
            fRingkasan.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                    "Catat tiket yang masih berjalan, status link/node, alert jaringan, dan tindak lanjut untuk sesi berikutnya...");
            JScrollPane spRingkasan = new JScrollPane(fRingkasan);
            spRingkasan.setPreferredSize(new Dimension(0, 150));

            JButton btnTplNormal = UITheme.secondaryButton("Tpl: Normal");
            btnTplNormal.setFont(UITheme.FONT_SMALL);
            btnTplNormal.setMargin(new Insets(3, 8, 3, 8));
            btnTplNormal.addActionListener(ev -> fRingkasan.setText(
                    "Kondisi jaringan stabil, seluruh link core & distribusi normal. Tidak ada insiden kritis yang menggantung."
            ));

            JButton btnTplTiket = UITheme.secondaryButton("Tpl: Tiket Aktif");
            btnTplTiket.setFont(UITheme.FONT_SMALL);
            btnTplTiket.setMargin(new Insets(3, 8, 3, 8));
            btnTplTiket.addActionListener(ev -> fRingkasan.setText(
                    "Terdapat tiket aktif/pending yang perlu dipantau lanjut oleh shift berikutnya. Cek detail di menu Tiket & koordinasi engineer."
            ));

            JButton btnSisipChecklist = UITheme.secondaryButton("+ Sisipkan Checklist");
            btnSisipChecklist.setFont(UITheme.FONT_SMALL);
            btnSisipChecklist.setMargin(new Insets(3, 8, 3, 8));
            btnSisipChecklist.addActionListener(ev -> {
                String line = "[Checklist: "
                        + (chkTiket.isSelected() ? "OK " : "NO ") + "Tiket | "
                        + (chkLink.isSelected() ? "OK " : "NO ") + "Link | "
                        + (chkAlert.isSelected() ? "ADA " : "NIHIL ") + "Alert]";
                String cur = fRingkasan.getText().trim();
                fRingkasan.setText(cur.isEmpty() ? line : cur + "\n" + line);
            });

            templateRow.add(btnTplNormal);
            templateRow.add(btnTplTiket);
            templateRow.add(btnSisipChecklist);

            JLabel lblCharCount = new JLabel("0 karakter");
            lblCharCount.setFont(UITheme.FONT_SMALL);
            lblCharCount.setForeground(UITheme.TEXT_SECONDARY);
            fRingkasan.getDocument().addDocumentListener(new DocumentListener() {
                private void update() {
                    int n = fRingkasan.getText().trim().length();
                    lblCharCount.setText(n + " karakter");
                }
                @Override public void insertUpdate(DocumentEvent e) { update(); }
                @Override public void removeUpdate(DocumentEvent e) { update(); }
                @Override public void changedUpdate(DocumentEvent e) { update(); }
            });

            UITheme.styleInputField(cbAsal);
            UITheme.styleInputField(cbTujuan);
            UITheme.styleInputField(fRingkasan);

            gbc.gridy = 0;
            gbc.insets = new Insets(0, 0, 12, 0);
            bodyCard.add(sesiGrid, gbc);

            JLabel lblChk = new JLabel("Checklist Verifikasi Shift");
            lblChk.setFont(UITheme.FONT_BOLD);
            lblChk.setForeground(UITheme.TEXT_PRIMARY);
            gbc.gridy = 1;
            gbc.insets = new Insets(0, 0, 4, 0);
            bodyCard.add(lblChk, gbc);

            gbc.gridy = 2;
            gbc.insets = new Insets(0, 0, 12, 0);
            bodyCard.add(checklistCard, gbc);

            JPanel ringkasanHead = new JPanel(new BorderLayout());
            ringkasanHead.setOpaque(false);
            JLabel lblRingkasan = new JLabel("Ringkasan Operasional");
            lblRingkasan.setFont(UITheme.FONT_BOLD);
            lblRingkasan.setForeground(UITheme.TEXT_PRIMARY);
            ringkasanHead.add(lblRingkasan, BorderLayout.WEST);
            ringkasanHead.add(lblCharCount, BorderLayout.EAST);

            gbc.gridy = 3;
            gbc.insets = new Insets(0, 0, 4, 0);
            bodyCard.add(ringkasanHead, gbc);

            gbc.gridy = 4;
            gbc.insets = new Insets(0, 0, 6, 0);
            bodyCard.add(templateRow, gbc);

            gbc.gridy = 5;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.insets = new Insets(0, 0, 0, 0);
            bodyCard.add(spRingkasan, gbc);

            root.add(bodyCard, BorderLayout.CENTER);

            JPanel footer = UITheme.createCardPanel();
            footer.setLayout(new BorderLayout(8, 0));
            JLabel lblStatus = new JLabel("Belum di-apply");
            lblStatus.setFont(UITheme.FONT_SMALL);
            lblStatus.setForeground(UITheme.TEXT_SECONDARY);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btns.setOpaque(false);
            JButton btnBatal = UITheme.secondaryButton("Batal");
            JButton btnApply = UITheme.secondaryButton("Apply");
            JButton btnSimpan = UITheme.primaryButton("OK (Simpan Handover)");
            btns.add(btnBatal);
            btns.add(btnApply);
            btns.add(btnSimpan);

            footer.add(lblStatus, BorderLayout.WEST);
            footer.add(btns, BorderLayout.EAST);
            root.add(footer, BorderLayout.SOUTH);

            BooleanSupplier validasi = () -> {
                Shift asal = (Shift) cbAsal.getSelectedItem();
                Shift tujuan = (Shift) cbTujuan.getSelectedItem();
                if (asal == null || tujuan == null) {
                    JOptionPane.showMessageDialog(dlg, "Sesi Asal dan Sesi Tujuan wajib dipilih!");
                    return false;
                }
                if (fRingkasan.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Ringkasan operasional wajib diisi!");
                    return false;
                }
                if (asal.getId() == tujuan.getId()) {
                    int konf = JOptionPane.showConfirmDialog(dlg,
                            "Sesi Asal dan Sesi Tujuan sama (" + asal.getNamaShift() + "). Lanjutkan?",
                            "Konfirmasi Sesi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    return konf == JOptionPane.YES_OPTION;
                }
                return true;
            };

            btnBatal.addActionListener(e -> dlg.dispose());
            btnApply.addActionListener(e -> {
                if (!validasi.getAsBoolean()) return;
                Shift asal = (Shift) cbAsal.getSelectedItem();
                Shift tujuan = (Shift) cbTujuan.getSelectedItem();
                lblStatus.setText("Applied • " + asal.getNamaShift() + " -> " + tujuan.getNamaShift());
                lblStatus.setForeground(UITheme.SUCCESS);
            });

            btnSimpan.addActionListener(e -> {
                if (!validasi.getAsBoolean()) return;
                try {
                    Handover h = new Handover();
                    h.setTanggal(LocalDate.now());
                    h.setIdShiftAsal(((Shift) cbAsal.getSelectedItem()).getId());
                    h.setIdShiftTujuan(((Shift) cbTujuan.getSelectedItem()).getId());
                    h.setIdPembuat(userLogin.getId());
                    h.setRingkasanKerja(fRingkasan.getText().trim());
                    h.setStatus(StatusHandover.DISERAHKAN);
                    handoverDAO.simpanHandoverBaru(h);
                    dlg.dispose();
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Gagal membuat handover: " + ex.getMessage());
                }
            });

            dlg.setContentPane(root);
            dlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka form handover: " + ex.getMessage());
        }
    }

    private void bukaDialogEditHandover(Handover h) {
        if (h == null) return;
        if (!cekIzinAtauTolak(AksiPriv.EDIT_HANDOVER, h,
                "Anda tidak memiliki izin mengedit handover ini (atau handover sudah diterima / bukan milik Anda).")) {
            return;
        }

        try {
            List<Shift> shifts = cacheShifts.isEmpty() ? shiftDAO.ambilSemuaShift() : cacheShifts;

            JDialog dlg = new JDialog(this, "Edit Catatan Handover #" + h.getId(), true);
            dlg.setSize(580, 500);
            dlg.setLocationRelativeTo(this);

            JPanel root = new JPanel(new BorderLayout(0, 14));
            root.setBackground(UITheme.BG_APP);
            root.setBorder(new EmptyBorder(18, 22, 18, 22));

            JPanel headCard = UITheme.createCardPanel();
            headCard.setLayout(new BorderLayout(8, 2));
            JLabel lblHeader = new JLabel("Edit Catatan Serah Terima Shift #" + h.getId());
            lblHeader.setFont(UITheme.FONT_SUBTITLE);
            lblHeader.setForeground(UITheme.TEXT_PRIMARY);
            JLabel lblSub = new JLabel("Tanggal: " + namaHariSingkat(h.getTanggal()) + ", " + h.getTanggal());
            lblSub.setFont(UITheme.FONT_SMALL);
            lblSub.setForeground(UITheme.TEXT_SECONDARY);
            headCard.add(lblHeader, BorderLayout.NORTH);
            headCard.add(lblSub, BorderLayout.SOUTH);
            root.add(headCard, BorderLayout.NORTH);

            JPanel form = UITheme.createCardPanel();
            form.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            JComboBox<Shift> cbAsal = new JComboBox<>(shifts.toArray(new Shift[0]));
            cbAsal.setPreferredSize(new Dimension(0, 36));
            cbAsal.setRenderer(buatRendererShift());
            for (int i = 0; i < shifts.size(); i++) {
                if (shifts.get(i).getId() == h.getIdShiftAsal()) {
                    cbAsal.setSelectedIndex(i);
                    break;
                }
            }

            JComboBox<Shift> cbTujuan = new JComboBox<>(shifts.toArray(new Shift[0]));
            cbTujuan.setPreferredSize(new Dimension(0, 36));
            cbTujuan.setRenderer(buatRendererShift());
            for (int i = 0; i < shifts.size(); i++) {
                if (shifts.get(i).getId() == h.getIdShiftTujuan()) {
                    cbTujuan.setSelectedIndex(i);
                    break;
                }
            }

            JTextArea fRingkasan = new JTextArea(h.getRingkasanKerja() != null ? h.getRingkasanKerja() : "", 6, 28);
            fRingkasan.setLineWrap(true);
            fRingkasan.setWrapStyleWord(true);
            fRingkasan.setFont(UITheme.FONT_BODY);
            JScrollPane spRingkasan = new JScrollPane(fRingkasan);
            spRingkasan.setPreferredSize(new Dimension(0, 150));

            UITheme.styleInputField(cbAsal);
            UITheme.styleInputField(cbTujuan);
            UITheme.styleInputField(fRingkasan);

            Object[][] rows = {
                    {"Sesi Asal (Menyerahkan)", cbAsal},
                    {"Sesi Tujuan (Menerima)", cbTujuan},
                    {"Ringkasan Operasional", spRingkasan}
            };

            int r = 0;
            for (Object[] item : rows) {
                JLabel lbl = new JLabel((String) item[0]);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setForeground(UITheme.TEXT_PRIMARY);
                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 4, 0);
                form.add(lbl, gbc);

                gbc.gridy = r++;
                gbc.insets = new Insets(0, 0, 11, 0);
                form.add((Component) item[1], gbc);
            }

            root.add(form, BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btns.setOpaque(false);
            JButton btnBatal = UITheme.secondaryButton("Batal");
            JButton btnSimpan = UITheme.primaryButton("Simpan Perubahan");
            btns.add(btnBatal);
            btns.add(btnSimpan);
            root.add(btns, BorderLayout.SOUTH);

            btnBatal.addActionListener(e -> dlg.dispose());
            btnSimpan.addActionListener(e -> {
                if (fRingkasan.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Ringkasan operasional wajib diisi!");
                    return;
                }
                Shift asal = (Shift) cbAsal.getSelectedItem();
                Shift tujuan = (Shift) cbTujuan.getSelectedItem();
                if (asal != null && tujuan != null && asal.getId() == tujuan.getId()) {
                    int konf = JOptionPane.showConfirmDialog(dlg,
                            "Sesi Asal dan Sesi Tujuan sama (" + asal.getNamaShift() + "). Lanjutkan?",
                            "Konfirmasi Sesi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (konf != JOptionPane.YES_OPTION) return;
                }
                try {
                    h.setIdShiftAsal(asal.getId());
                    h.setIdShiftTujuan(tujuan.getId());
                    h.setRingkasanKerja(fRingkasan.getText().trim());

                    boolean updated = panggilMethodDao(handoverDAO,
                            new String[]{"updateHandover", "ubahHandover", "perbaruiHandover", "editHandover"},
                            new Class<?>[]{Handover.class},
                            new Object[]{h});
                    if (!updated) {
                        throw new IllegalStateException("Method update handover belum tersedia pada DAO terkait.");
                    }

                    dlg.dispose();
                    muatSemuaData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Gagal mengedit handover: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            dlg.setContentPane(root);
            dlg.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka form edit handover: " + ex.getMessage());
        }
    }

    private void aksiHapusHandover() {
        if (!cekIzinAtauTolak(AksiPriv.HAPUS_HANDOVER, null, "Hanya ADMIN yang berhak menghapus handover.")) {
            return;
        }
        Handover h = getHandoverTerpilih();
        if (h == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus catatan handover #" + h.getId()
                        + " tanggal " + h.getTanggal()
                        + " (" + h.getNamaShiftAsal() + " -> " + h.getNamaShiftTujuan() + ")?",
                "Konfirmasi Hapus Handover", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = panggilMethodDao(handoverDAO,
                    new String[]{"hapusHandover", "deleteHandover", "hapusById", "hapus"},
                    new Class<?>[]{int.class},
                    new Object[]{h.getId()});
            if (!deleted) {
                throw new IllegalStateException("Method hapus handover belum tersedia pada DAO.");
            }
            muatSemuaData();
            JOptionPane.showMessageDialog(this,
                    "Catatan handover #" + h.getId() + " berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus handover:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTerimaHandover() {
        if (!cekIzinAtauTolak(AksiPriv.TERIMA_HANDOVER, null, "Anda tidak memiliki izin menerima handover.")) {
            return;
        }
        Handover h = getHandoverTerpilih();
        if (h == null) return;
        if (h.getStatus() == StatusHandover.DITERIMA) {
            JOptionPane.showMessageDialog(this, "Handover ini sudah diterima sebelumnya.");
            return;
        }
        int konf = JOptionPane.showConfirmDialog(this,
                "Terima serah terima shift (" + h.getNamaShiftAsal() + " -> " + h.getNamaShiftTujuan() + ") sebagai " + userLogin.getNama() + "?",
                "Konfirmasi Terima Handover", JOptionPane.YES_NO_OPTION);
        if (konf != JOptionPane.YES_OPTION) return;

        try {
            h.terima(userLogin.getId(), LocalDateTime.now());
            handoverDAO.updateStatusHandover(h);
            muatSemuaData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // =========================================================================
    // AKSI & DIALOG KNOWLEDGE BASE
    // =========================================================================
    private void aksiBacaKB() {
        int row = tblKB.getSelectedRow();
        if (row < 0) { pesanPilihBaris(); return; }
        Troubleshooting tr = cacheKB.get(row);
        String teks = "JUDUL   : " + tr.getJudul() + "\n"
                + "PENULIS : " + tr.getNamaPenulis() + "\n\n"
                + "GEJALA:\n" + tr.getGejala() + "\n\n"
                + "LANGKAH PENANGANAN:\n" + tr.getLangkah() + "\n\n"
                + "SOLUSI AKHIR:\n" + tr.getSolusi();
        JTextArea area = new JTextArea(teks, 16, 48);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        UITheme.styleInputField(area);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Panduan Knowledge Base", JOptionPane.INFORMATION_MESSAGE);
    }

    private void bukaDialogTambahKB() {
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_KB, null, "Anda tidak memiliki izin menambah artikel KB.")) {
            return;
        }
        JTextField fJudul = new JTextField();
        JTextArea fGejala = new JTextArea(3, 25);
        JTextArea fLangkah = new JTextArea(4, 25);
        JTextArea fSolusi = new JTextArea(3, 25);
        UITheme.styleInputField(fJudul);
        UITheme.styleInputField(fGejala);
        UITheme.styleInputField(fLangkah);
        UITheme.styleInputField(fSolusi);

        Object[] msg = {
                "Judul Artikel:", fJudul,
                "Gejala Masalah:", new JScrollPane(fGejala),
                "Langkah Troubleshooting:", new JScrollPane(fLangkah),
                "Solusi Akhir:", new JScrollPane(fSolusi)
        };
        if (JOptionPane.showConfirmDialog(this, msg, "Tambah Knowledge Base", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Troubleshooting tr = new Troubleshooting();
                tr.setIdPenulis(userLogin.getId());
                tr.setJudul(fJudul.getText().trim());
                tr.setGejala(fGejala.getText().trim());
                tr.setLangkah(fLangkah.getText().trim());
                tr.setSolusi(fSolusi.getText().trim());
                troubleshootingDAO.tambahTroubleshooting(tr);
                muatSemuaData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan KB: " + ex.getMessage());
            }
        }
    }

    // =========================================================================
    // DIALOG CRUD KHUSUS ADMIN
    // =========================================================================
    private void bukaDialogFormPengguna(Pengguna editUser) {
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_MASTER_DATA, null, "Hanya ADMIN yang berhak mengelola pengguna.")) {
            return;
        }
        boolean isEdit = editUser != null;
        JTextField fNama = new JTextField(isEdit ? editUser.getNama() : "");
        JTextField fUser = new JTextField(isEdit ? editUser.getUsername() : "");
        fUser.setEditable(!isEdit);
        JTextField fEmail = new JTextField(isEdit ? editUser.getEmail() : "");
        JPasswordField fPass = new JPasswordField();

        JComboBox<Peran> cbPeran = new JComboBox<>(Peran.values());
        if (isEdit) cbPeran.setSelectedItem(editUser.getPeran());

        JComboBox<StatusPegawai> cbStatusPeg = new JComboBox<>(StatusPegawai.values());
        if (isEdit) cbStatusPeg.setSelectedItem(editUser.getStatusPegawai());

        JComboBox<StatusAkun> cbStatusAkun = new JComboBox<>(StatusAkun.values());
        if (isEdit) cbStatusAkun.setSelectedItem(editUser.getStatusAkun());

        UITheme.styleInputField(fNama);
        UITheme.styleInputField(fUser);
        UITheme.styleInputField(fEmail);
        UITheme.styleInputField(fPass);
        UITheme.styleInputField(cbPeran);
        UITheme.styleInputField(cbStatusPeg);
        UITheme.styleInputField(cbStatusAkun);

        Object[] msg = isEdit
                ? new Object[]{"Nama Lengkap:", fNama, "Username:", fUser, "Email:", fEmail,
                "Password Baru (kosongkan jika tetap):", fPass,
                "Jabatan / Peran:", cbPeran, "Kategori Pegawai:", cbStatusPeg, "Status Akun:", cbStatusAkun}
                : new Object[]{"Nama Lengkap:", fNama, "Username:", fUser, "Email:", fEmail,
                "Password Awal:", fPass,
                "Jabatan / Peran:", cbPeran, "Kategori Pegawai:", cbStatusPeg};

        if (JOptionPane.showConfirmDialog(this, msg, isEdit ? "Edit Pengguna" : "Tambah Pengguna Baru",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String pass = new String(fPass.getPassword());
                if (isEdit) {
                    penggunaDAO.updatePengguna(editUser.getId(), fNama.getText().trim(), fEmail.getText().trim(),
                            (Peran) cbPeran.getSelectedItem(), (StatusPegawai) cbStatusPeg.getSelectedItem(),
                            (StatusAkun) cbStatusAkun.getSelectedItem(), pass);
                } else {
                    if (pass.isEmpty()) { JOptionPane.showMessageDialog(this, "Password awal wajib diisi!"); return; }
                    penggunaDAO.tambahPenggunaOlehAdmin(fNama.getText().trim(), fUser.getText().trim(),
                            pass, fEmail.getText().trim(), (Peran) cbPeran.getSelectedItem(),
                            (StatusPegawai) cbStatusPeg.getSelectedItem(), userLogin.getId());
                }
                muatSemuaData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void aksiUbahStatusUser(boolean setujui) {
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_MASTER_DATA, null, "Hanya ADMIN yang berhak mengubah status akun.")) {
            return;
        }
        int row = tblAdminUser.getSelectedRow();
        if (row < 0) { pesanPilihBaris(); return; }
        Pengguna p = cacheUsers.get(row);
        try {
            if (setujui) penggunaDAO.setujuiAkun(p.getId(), userLogin.getId());
            else penggunaDAO.tolakAkun(p.getId(), userLogin.getId());
            muatSemuaData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void aksiHapusPegawai() {
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_MASTER_DATA, null, "Hanya ADMIN yang berhak menghapus data pegawai.")) {
            return;
        }
        int row = tblAdminUser.getSelectedRow();
        if (row < 0) {
            pesanPilihBaris();
            return;
        }
        Pengguna p = cacheUsers.get(row);
        if (p.getId() == userLogin.getId()) {
            JOptionPane.showMessageDialog(this,
                    "Anda tidak dapat menghapus akun admin yang sedang digunakan.",
                    "Tidak Diizinkan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Nonaktifkan akun pegawai '" + p.getNama() + "' (@" + p.getUsername()
                        + ")? Data dan riwayat pegawai tetap disimpan.",
                "Konfirmasi Nonaktifkan Pegawai", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            panggilMethodDao(penggunaDAO,
                    new String[]{"hapusPengguna", "deletePengguna", "hapusById", "hapus"},
                    new Class<?>[]{int.class},
                    new Object[]{p.getId()});
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Akun pegawai '" + p.getNama()
                    + "' berhasil dinonaktifkan. Data dan riwayat tetap tersimpan.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus pegawai:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bukaDialogFormClient(Client editClient) {
        if (!cekIzinAtauTolak(AksiPriv.KELOLA_MASTER_DATA, null, "Hanya ADMIN yang berhak mengelola data client.")) {
            return;
        }
        boolean isEdit = editClient != null;
        JTextField fNama = new JTextField(isEdit ? editClient.getNamaPerusahaan() : "");
        JTextField fPic = new JTextField(isEdit ? editClient.getPic() : "");
        JTextField fKontak = new JTextField(isEdit ? editClient.getKontak() : "");
        JTextField fEmail = new JTextField(isEdit ? editClient.getEmail() : "");
        JCheckBox chkAktif = new JCheckBox("Mitra Aktif", !isEdit || editClient.isAktif());

        UITheme.styleInputField(fNama);
        UITheme.styleInputField(fPic);
        UITheme.styleInputField(fKontak);
        UITheme.styleInputField(fEmail);

        Object[] msg = {
                "Nama Perusahaan:", fNama,
                "Nama PIC:", fPic,
                "No. Telepon / WA:", fKontak,
                "Email:", fEmail,
                chkAktif
        };

        if (JOptionPane.showConfirmDialog(this, msg, isEdit ? "Edit Client" : "Tambah Mitra / Client",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Client c = isEdit ? editClient : new Client();
                c.setNamaPerusahaan(fNama.getText().trim());
                c.setPic(fPic.getText().trim());
                c.setKontak(fKontak.getText().trim());
                c.setEmail(fEmail.getText().trim());
                c.setAktif(chkAktif.isSelected());

                if (isEdit) clientDAO.updateClient(c);
                else clientDAO.tambahClient(c);
                muatSemuaData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void pesanPilihBaris() {
        JOptionPane.showMessageDialog(this, "Silakan pilih salah satu baris pada tabel terlebih dahulu.",
                "Pilih Data", JOptionPane.INFORMATION_MESSAGE);
    }

    private void perbaruiRangkumanDashboard(List<JadwalShift> daftarJadwal) {
        LocalDate hariIni = LocalDate.now();

        int tiketAktif = 0;
        int tiketPending = 0;
        for (Tiket tiket : cacheTiket) {
            if (tiket.getStatus() != StatusTiket.SELESAI) {
                tiketAktif++;
                if (tiket.getStatus() == StatusTiket.PENDING) tiketPending++;
            }
        }

        int shiftHariIni = 0;
        for (JadwalShift jadwal : daftarJadwal) {
            if (hariIni.equals(jadwal.getTanggal())) shiftHariIni++;
        }

        if (modelDashLaporanTiket != null) {
            modelDashLaporanTiket.setRowCount(0);
            for (LaporanTiket lap : cacheLaporanTiket) {
                modelDashLaporanTiket.addRow(new Object[]{
                        lap.getKode() != null ? lap.getKode() : "-",
                        lap.getJudul() != null ? lap.getJudul() : "-",
                        lap.getNamaClient() != null ? lap.getNamaClient() : "-",
                        lap.getNamaKategori() != null ? lap.getNamaKategori() : "-",
                        lap.getPrioritas() != null ? lap.getPrioritas().toUpperCase() : "-",
                        lap.getStatus() != null ? lap.getStatus().toUpperCase() : "-",
                        lap.getNamaPembuat() != null ? lap.getNamaPembuat() : "-",
                        lap.getNamaEngineer() != null ? lap.getNamaEngineer() : "Belum di-assign"
                });
            }
        }

        dashKpiTotal.setText(String.valueOf(cacheTiket.size()));
        dashKpiAktif.setText(String.valueOf(tiketAktif));
        dashKpiPending.setText(String.valueOf(tiketPending));
        dashKpiShiftHariIni.setText(String.valueOf(shiftHariIni));
    }
}