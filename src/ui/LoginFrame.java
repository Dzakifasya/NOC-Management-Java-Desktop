package ui;

import com.formdev.flatlaf.FlatClientProperties;
import dao.PenggunaDAOInterface;
import dao.PenggunaDAOImpl;
import model.Pengguna;
import model.Peran;
import model.StatusPegawai;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final PenggunaDAOInterface penggunaDAO = new PenggunaDAOImpl();
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnToggleTheme;

    public LoginFrame() {
        UITheme.applyTheme(UITheme.isDarkMode);
        setTitle("PRACNET NOC — Login Pegawai");
        setIconImage(UITheme.loadPracnetLogo(64).getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));
        root.setBackground(UITheme.BG_APP);

        // =====================================================================
        // PANEL KIRI: BRANDING PRACNET NOC (BIRU TUA + AKSEN BIRU MUDA)
        // =====================================================================
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(UITheme.BG_SIDEBAR);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER_COLOR),
                new EmptyBorder(32, 36, 28, 36)
        ));

        // Top Brand Bar (Logo + Nama PRACNET)
        JPanel topBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topBrand.setOpaque(false);

        JLabel lblLogo = new JLabel(UITheme.loadPracnetLogo(60));
        JLabel lblBrandName = new JLabel("PRACNET");
        lblBrandName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrandName.setForeground(Color.WHITE);

        topBrand.add(lblLogo);
        topBrand.add(lblBrandName);

        // Center Hero Copy
        JPanel heroBox = new JPanel();
        heroBox.setLayout(new BoxLayout(heroBox, BoxLayout.Y_AXIS));
        heroBox.setOpaque(false);
        heroBox.setBorder(new EmptyBorder(24, 0, 0, 0));

        JLabel lblHeroTitle = new JLabel("<html>Network Operations<br>Command Center</html>");
        lblHeroTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeroTitle.setForeground(Color.WHITE);
        lblHeroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(UITheme.BLUE_PRIMARY);
        accentBar.setMaximumSize(new Dimension(44, 3));
        accentBar.setPreferredSize(new Dimension(44, 3));
        accentBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHeroDesc = new JLabel(
                "<html>Platform terpadu untuk mengelola tiket insiden, mengelola kategori tiket, " +
                        "mengatur jadwal shift, handover, dan troubleshooting tim PRACNET NOC.</html>"
        );
        lblHeroDesc.setFont(UITheme.FONT_BODY);
        lblHeroDesc.setForeground(UITheme.GRAY_LIGHT_TEXT);
        lblHeroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        heroBox.add(lblHeroTitle);
        heroBox.add(Box.createVerticalStrut(14));
        heroBox.add(accentBar);
        heroBox.add(Box.createVerticalStrut(14));
        heroBox.add(lblHeroDesc);
        heroBox.add(Box.createVerticalStrut(22));
        heroBox.add(buatPoinFitur("Monitoring tiket, status, dan tindak lanjut secara real-time"));
        heroBox.add(Box.createVerticalStrut(8));
        heroBox.add(buatPoinFitur("Jadwal shift, handover antar shift, dan manajemen engineer"));
        heroBox.add(Box.createVerticalStrut(8));
        heroBox.add(buatPoinFitur("Knowledge base SOP dan panduan troubleshooting tersedia"));

        JLabel lblFooterLeft = new JLabel("PRACNET • Network Infrastructure");
        lblFooterLeft.setFont(UITheme.FONT_SMALL);
        lblFooterLeft.setForeground(UITheme.GRAY_MUTED);

        leftPanel.add(topBrand, BorderLayout.NORTH);
        leftPanel.add(heroBox, BorderLayout.CENTER);
        leftPanel.add(lblFooterLeft, BorderLayout.SOUTH);

        // =====================================================================
        // PANEL KANAN: TOGGLE TEMA + FORM LOGIN
        // =====================================================================
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(UITheme.BG_APP);
        rightPanel.setBorder(new EmptyBorder(20, 28, 24, 28));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);

        btnToggleTheme = UITheme.secondaryButton(UITheme.isDarkMode ? "Mode Terang" : "Mode Malam");
        btnToggleTheme.addActionListener(e -> {
            UITheme.applyTheme(!UITheme.isDarkMode);
            SwingUtilities.updateComponentTreeUI(this);
            getContentPane().removeAll();
            initUI();
            revalidate();
            repaint();
        });
        topBar.add(btnToggleTheme);

        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setOpaque(false);

        JPanel formBox = new JPanel();
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setOpaque(false);
        formBox.setPreferredSize(new Dimension(380, 390));
        formBox.setMaximumSize(new Dimension(400, 420));

        JLabel lblMasuk = new JLabel("Masuk");
        lblMasuk.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblMasuk.setForeground(UITheme.TEXT_PRIMARY);
        lblMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMasukSub = new JLabel("Masuk untuk memantau dan menangani tiket NOC.");
        lblMasukSub.setFont(UITheme.FONT_SMALL);
        lblMasukSub.setForeground(UITheme.TEXT_SECONDARY);
        lblMasukSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username atau Email");
        lblUser.setFont(UITheme.FONT_BOLD);
        lblUser.setForeground(UITheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUsername.setPreferredSize(new Dimension(360, 40));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan username atau email");
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        UITheme.styleInputField(txtUsername);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setForeground(UITheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPassword.setPreferredSize(new Dimension(360, 40));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        UITheme.styleInputField(txtPassword);

        btnLogin = UITheme.primaryButton("Masuk ke Sistem");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnRegister = UITheme.secondaryButton("Daftar Akun Pegawai Baru");
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(lblMasuk);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(lblMasukSub);
        formBox.add(Box.createVerticalStrut(24));
        formBox.add(lblUser);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(txtUsername);
        formBox.add(Box.createVerticalStrut(14));
        formBox.add(lblPass);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(txtPassword);
        formBox.add(Box.createVerticalStrut(22));
        formBox.add(btnLogin);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(btnRegister);

        formWrap.add(formBox);

        rightPanel.add(topBar, BorderLayout.NORTH);
        rightPanel.add(formWrap, BorderLayout.CENTER);

        root.add(leftPanel);
        root.add(rightPanel);
        setContentPane(root);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        btnRegister.addActionListener(e -> bukaDialogRegistrasi());
    }

    private JLabel buatPoinFitur(String teks) {
        JLabel lbl = new JLabel("- " + teks);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(Color.WHITE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username/email dan password wajib diisi!",
                    "Validasi Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnLogin.setEnabled(false);
        try {
            Pengguna pengguna = penggunaDAO.login(user, pass);
            dispose();
            new DashboardFrame(pengguna).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Gagal Masuk", JOptionPane.ERROR_MESSAGE);
        } finally {
            btnLogin.setEnabled(true);
        }
    }

    private void bukaDialogRegistrasi() {
        JDialog dlg = new JDialog(this, "Registrasi Akun Pegawai PRACNET", true);
        dlg.setSize(450, 540);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JTextField fNama = new JTextField();
        JTextField fUser = new JTextField();
        JTextField fEmail = new JTextField();
        JPasswordField fPass = new JPasswordField();
        JComboBox<Peran> cbPeran = new JComboBox<>(new Peran[]{
                Peran.NOC, Peran.LEAD_NOC, Peran.ENGINEER, Peran.LEAD_ENGINEER
        });
        JComboBox<StatusPegawai> cbKategori = new JComboBox<>(new StatusPegawai[]{
                StatusPegawai.KONTRAK, StatusPegawai.MAGANG, StatusPegawai.PKL
        });

        Dimension fieldSize = new Dimension(Integer.MAX_VALUE, 34);
        fNama.setMaximumSize(fieldSize);
        fUser.setMaximumSize(fieldSize);
        fEmail.setMaximumSize(fieldSize);
        fPass.setMaximumSize(fieldSize);
        cbPeran.setMaximumSize(fieldSize);
        cbKategori.setMaximumSize(fieldSize);

        addField(panel, "Nama Lengkap", fNama);
        addField(panel, "Username", fUser);
        addField(panel, "Email", fEmail);
        addField(panel, "Password", fPass);
        addField(panel, "Jabatan / Peran", cbPeran);
        addField(panel, "Kategori Pegawai", cbKategori);

        panel.add(Box.createVerticalStrut(12));
        JButton btnKirim = UITheme.primaryButton("Kirim Pendaftaran");
        btnKirim.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnKirim.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(btnKirim);

        UITheme.applyInputFieldTheme(panel);

        btnKirim.addActionListener(e -> {
            String nama = fNama.getText().trim();
            String username = fUser.getText().trim();
            String email = fEmail.getText().trim();
            String password = new String(fPass.getPassword());

            if (nama.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Semua kolom wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                penggunaDAO.registrasi(
                        nama,
                        username,
                        password,
                        email,
                        (Peran) cbPeran.getSelectedItem(),
                        (StatusPegawai) cbKategori.getSelectedItem()
                );
                JOptionPane.showMessageDialog(dlg,
                        "Pendaftaran berhasil! Akun Anda menunggu persetujuan (ACC) dari Admin.",
                        "Menunggu Persetujuan", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Gagal Mendaftar", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void addField(JPanel container, String labelText, JComponent input) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        container.add(lbl);
        container.add(Box.createVerticalStrut(4));
        container.add(input);
        container.add(Box.createVerticalStrut(9));
    }

    public static void main(String[] args) {
        UITheme.setup();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

}