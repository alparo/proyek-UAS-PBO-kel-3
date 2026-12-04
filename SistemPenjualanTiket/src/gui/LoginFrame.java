package gui;

import database.Koneksi;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.User;
import service.AuthService;

/** Layar login + registrasi pembeli. */
public class LoginFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel halaman = new JPanel(cardLayout);

    // Form Login
    private final JTextField txtEmail = Tema.input();
    private final JPasswordField txtPass = new JPasswordField();
    private final JLabel lblError = Tema.label(" ", Tema.FONT, Tema.DANGER);

    // Form Registrasi
    private final JTextField txtNamaDaftar = Tema.input();
    private final JTextField txtEmailDaftar = Tema.input();
    private final JPasswordField txtPassDaftar = new JPasswordField();
    private final JLabel lblErrorDaftar = Tema.label(" ", Tema.FONT, Tema.DANGER);

    public LoginFrame() {
        super("KonserKu — Sistem Penjualan Tiket");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(900, 650));

        JPanel latar = new JPanel(new GridBagLayout());
        latar.setBackground(new Color(0xF7F4FB));

        halaman.setOpaque(false);
        halaman.add(buatKartuLogin(), "LOGIN");
        halaman.add(buatKartuRegistrasi(), "REGISTRASI");

        latar.add(halaman);
        setContentPane(latar);

        txtPass.addActionListener(e -> prosesLogin());
        txtPassDaftar.addActionListener(e -> prosesRegistrasi());
    }

    // =====================================================
    // KARTU LOGIN
    // =====================================================

    private JPanel buatKartuLogin() {

        Tema.Kartu k = new Tema.Kartu(new GridBagLayout());
        k.setBorder(new EmptyBorder(28, 30, 28, 30));
        k.setPreferredSize(new Dimension(430, 600));

        Tema.styleInput(txtPass);

        JPanel isi = buatIsi();

        isi.add(rata(Tema.label(
            "<html><span style='color:#E73569'>◆</span> KonserKu</html>",
            new Font("SansSerif", Font.BOLD, 24),
            Tema.NAVY
        )));

        isi.add(Box.createVerticalStrut(14));

        isi.add(rata(Tema.judul("Selamat datang!")));

        isi.add(rata(Tema.muted(
            "Masuk untuk mengelola atau membeli tiket event."
        )));

        isi.add(Box.createVerticalStrut(18));

        isi.add(rata(labelForm("Email")));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(txtEmail));

        isi.add(Box.createVerticalStrut(12));

        isi.add(rata(labelForm("Password")));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(txtPass));

        isi.add(Box.createVerticalStrut(6));
        isi.add(rata(lblError));
        isi.add(Box.createVerticalStrut(8));

        JButton btnMasuk = Tema.utama("Masuk");
        JButton btnDaftar = Tema.sekunder("Belum punya akun? Daftar");

        btnMasuk.addActionListener(e -> prosesLogin());
        btnDaftar.addActionListener(e -> tampilRegistrasi());

        isi.add(rata(btnMasuk));
        isi.add(Box.createVerticalStrut(8));
        isi.add(rata(btnDaftar));

        isi.add(Box.createVerticalStrut(18));

        JLabel hint = Tema.label(
            "<html><b>Akun demo</b><br>"
            + "Admin: admin@konserku.id / admin123<br>"
            + "Pembeli: demo@konserku.id / demo123</html>",
            new Font("SansSerif", Font.PLAIN, 12),
            new Color(0x657086)
        );

        hint.setOpaque(true);
        hint.setBackground(Tema.BG);
        hint.setBorder(new EmptyBorder(10, 12, 10, 12));

        isi.add(rata(hint));
        isi.add(Box.createVerticalStrut(10));

        boolean db = Koneksi.isTersedia();

        JLabel status = Tema.label(
            "<html>● "
            + (db ? "Mode database MySQL" : "Mode memori (tanpa database)")
            + "<br><span style='color:#788196'>"
            + Koneksi.getPesanStatus()
            + "</span></html>",
            new Font("SansSerif", Font.PLAIN, 11),
            db ? Tema.TEAL : Tema.DANGER
        );

        isi.add(rata(status));

        pasangIsi(k, isi);
        return k;
    }

    // =====================================================
    // KARTU REGISTRASI
    // =====================================================

    private JPanel buatKartuRegistrasi() {

        Tema.Kartu k = new Tema.Kartu(new GridBagLayout());
        k.setBorder(new EmptyBorder(28, 30, 28, 30));
        k.setPreferredSize(new Dimension(430, 600));

        Tema.styleInput(txtNamaDaftar);
        Tema.styleInput(txtEmailDaftar);
        Tema.styleInput(txtPassDaftar);

        JPanel isi = buatIsi();

        isi.add(rata(Tema.label(
            "<html><span style='color:#E73569'>◆</span> KonserKu</html>",
            new Font("SansSerif", Font.BOLD, 24),
            Tema.NAVY
        )));

        isi.add(Box.createVerticalStrut(14));

        isi.add(rata(Tema.judul("Buat Akun Baru")));

        isi.add(rata(Tema.muted(
            "Daftar untuk mulai membeli tiket event favoritmu."
        )));

        isi.add(Box.createVerticalStrut(24));

        isi.add(rata(labelForm("Nama Lengkap")));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(txtNamaDaftar));

        isi.add(Box.createVerticalStrut(14));

        isi.add(rata(labelForm("Email")));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(txtEmailDaftar));

        isi.add(Box.createVerticalStrut(14));

        isi.add(rata(labelForm("Password (minimal 6 karakter)")));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(txtPassDaftar));

        isi.add(Box.createVerticalStrut(8));
        isi.add(rata(lblErrorDaftar));
        isi.add(Box.createVerticalStrut(12));

        JButton btnBuatAkun = Tema.utama("Buat Akun");
        JButton btnKembali = Tema.sekunder("Sudah punya akun? Masuk");

        btnBuatAkun.addActionListener(e -> prosesRegistrasi());
        btnKembali.addActionListener(e -> tampilLogin());

        isi.add(rata(btnBuatAkun));
        isi.add(Box.createVerticalStrut(8));
        isi.add(rata(btnKembali));

        pasangIsi(k, isi);
        return k;
    }

    // =====================================================
    // KOMPONEN BANTUAN
    // =====================================================

    private JPanel buatIsi() {

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        return isi;
    }

    private void pasangIsi(JPanel kartu, JPanel isi) {

        kartu.add(
            isi,
            new GridBagConstraints(
                0, 0, 1, 1,
                1, 1,
                GridBagConstraints.NORTH,
                GridBagConstraints.HORIZONTAL,
                new Insets(0, 0, 0, 0),
                0, 0
            )
        );
    }

    private JLabel labelForm(String teks) {

        return Tema.label(
            teks,
            new Font("SansSerif", Font.BOLD, 11),
            Tema.MUTED
        );
    }

    private JComponent rata(JComponent c) {

        c.setAlignmentX(Component.LEFT_ALIGNMENT);

        c.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                c.getPreferredSize().height
                + (c instanceof JTextField ? 8 : 0)
            )
        );

        return c;
    }

    // =====================================================
    // PINDAH HALAMAN
    // =====================================================

    private void tampilRegistrasi() {

        lblErrorDaftar.setText(" ");
        cardLayout.show(halaman, "REGISTRASI");
    }

    private void tampilLogin() {

        lblError.setText(" ");
        cardLayout.show(halaman, "LOGIN");
    }

    // =====================================================
    // PROSES LOGIN
    // =====================================================

    private void prosesLogin() {

        lblError.setText(" ");

        try {

            User u = AuthService.login(
                txtEmail.getText(),
                new String(txtPass.getPassword())
            );

            new DashboardFrame(u).setVisible(true);
            dispose();

        } catch (IllegalArgumentException ex) {

            lblError.setText(ex.getMessage());
        }
    }

    // =====================================================
    // PROSES REGISTRASI
    // =====================================================

    private void prosesRegistrasi() {

        lblErrorDaftar.setText(" ");

        try {

            AuthService.register(
                txtNamaDaftar.getText(),
                txtEmailDaftar.getText(),
                new String(txtPassDaftar.getPassword())
            );

            txtEmail.setText(txtEmailDaftar.getText().trim());
            txtPass.setText("");

            txtNamaDaftar.setText("");
            txtEmailDaftar.setText("");
            txtPassDaftar.setText("");

            tampilLogin();

            lblError.setForeground(Tema.TEAL);
            lblError.setText("Registrasi berhasil! Silakan login.");

            txtEmail.requestFocusInWindow();

        } catch (IllegalArgumentException ex) {

            lblErrorDaftar.setText(ex.getMessage());

        } catch (RuntimeException ex) {

            Tema.error(
                this,
                "Gagal menyimpan akun: " + ex.getMessage()
            );
        }
    }
}
