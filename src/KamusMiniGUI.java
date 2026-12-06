import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.LinkedList;
import java.util.List;

/**
 * Aplikasi GUI "Kamus Mini" (Inggris -> Indonesia) - Tema Universitas Muhammadiyah Malang.
 * Tugas Struktur Data - Pertemuan 12 (HashMap).
 *
 * Fitur tampilan:
 *  - Tema UMM: merah, biru navy, dan aksen emas (+ logo opsional logo-umm.png)
 *  - Header gradasi + komponen rounded (digambar sendiri dengan Java2D)
 *  - Saran kata otomatis (chip) saat mengetik, klik untuk menerjemahkan
 *  - Hasil terjemahan muncul dengan efek mengetik
 *  - Efek jendela bergetar saat kata tidak ditemukan
 *  - Riwayat pencarian & tombol "Kata Acak"
 */
public class KamusMiniGUI extends JFrame {

    // ===================== PALET WARNA & FONT =====================
    static final Color BG        = new Color(0xF5F5F9);
    static final Color MERAH     = new Color(0xC1272D);   // merah UMM
    static final Color MERAH_TUA = new Color(0x8E1B22);
    static final Color NAVY      = new Color(0x1B2A6B);   // biru navy UMM
    static final Color EMAS      = new Color(0xF2B705);   // aksen emas
    static final Color INK       = new Color(0x1F2340);
    static final Color MUTED     = new Color(0x74788F);
    static final Color FIELD_BG  = new Color(0xF1F2F8);
    static final Color CHIP_BG   = new Color(0xFCEBEC);
    static final Color OK        = new Color(0x16A34A);
    static final Color ERR       = new Color(0xE11D48);

    static Font f(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static void initTampilan() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", f(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", f(Font.BOLD, 13));
        UIManager.put("OptionPane.messageForeground", INK);
    }

    // ===================== JENDELA UTAMA =====================
    public KamusMiniGUI() {
        super("Kamus Mini - Universitas Muhammadiyah Malang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new KamusPanel());
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        initTampilan();
        SwingUtilities.invokeLater(() -> new KamusMiniGUI().setVisible(true));
    }

    // ===================== PANEL ISI =====================
    static class KamusPanel extends JPanel {

        private final Kamus kamus = new Kamus();

        private final RoundedField fieldKata =
                new RoundedField("ketik kata Inggris, mis. book");
        private final RoundedField fieldTerjemahan =
                new RoundedField("arti akan muncul di sini");
        private final PillButton tombolTerjemah =
                new PillButton("Terjemahkan", PillButton.GRADIENT);
        private final PillButton tombolAcak =
                new PillButton("Kata Acak", PillButton.OUTLINE);
        private final JLabel labelStatus = new JLabel(" ");
        private final JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        private final JPanel riwayatPanel = new JPanel();
        private final LinkedList<String[]> riwayat = new LinkedList<>();
        private Timer timerKetik;

        KamusPanel() {
            super(new BorderLayout());
            setBackground(BG);

            add(new GradientHeader(kamus.jumlahKata()), BorderLayout.NORTH);

            JPanel body = new JPanel();
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBorder(new EmptyBorder(10, 14, 0, 14));
            body.add(buatKartuCari());
            body.add(Box.createVerticalStrut(4));
            body.add(buatKartuRiwayat());
            add(body, BorderLayout.CENTER);

            JLabel footer = new JLabel(
                    "<html><div style='text-align:center'>Struktur Data  \u2022  HashMap  \u2022  "
                            + "Informatika UMM<br>"
                            + "Dibuat oleh Ghazi &amp; Rasya</div></html>",
                    SwingConstants.CENTER);
            footer.setFont(f(Font.PLAIN, 11));
            footer.setForeground(MUTED);
            footer.setBorder(new EmptyBorder(6, 0, 14, 0));
            add(footer, BorderLayout.SOUTH);

            // ----- event -----
            tombolTerjemah.addActionListener(e -> terjemahkan());
            fieldKata.addActionListener(e -> terjemahkan());      // tekan Enter
            tombolAcak.addActionListener(e -> {
                String kata = kamus.kataAcak(1).get(0);
                fieldKata.setText(kata);
                terjemahkan();
            });
            fieldKata.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e)  { perbaruiSaran(); }
                public void removeUpdate(DocumentEvent e)  { perbaruiSaran(); }
                public void changedUpdate(DocumentEvent e) { perbaruiSaran(); }
            });

            perbaruiSaran();
            perbaruiRiwayat();
        }

        // ---------- kartu pencarian ----------
        private JPanel buatKartuCari() {
            Card c = new Card();
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

            c.add(label("Kata"));
            c.add(Box.createVerticalStrut(6));

            JPanel baris = new JPanel(new BorderLayout(10, 0));
            baris.setOpaque(false);
            baris.setAlignmentX(Component.LEFT_ALIGNMENT);
            fieldKata.setPreferredSize(new Dimension(100, 46));
            tombolTerjemah.setPreferredSize(new Dimension(132, 46));
            baris.add(fieldKata, BorderLayout.CENTER);
            baris.add(tombolTerjemah, BorderLayout.EAST);
            baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            c.add(baris);

            chipPanel.setOpaque(false);
            chipPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            chipPanel.setPreferredSize(new Dimension(100, 40));
            chipPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            c.add(Box.createVerticalStrut(4));
            c.add(chipPanel);

            c.add(label("Terjemahan"));
            c.add(Box.createVerticalStrut(6));

            fieldTerjemahan.setEditable(false);
            fieldTerjemahan.setFont(f(Font.BOLD, 22));
            fieldTerjemahan.setForeground(NAVY);
            fieldTerjemahan.setAlignmentX(Component.LEFT_ALIGNMENT);
            fieldTerjemahan.setPreferredSize(new Dimension(100, 54));
            fieldTerjemahan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            c.add(fieldTerjemahan);

            c.add(Box.createVerticalStrut(10));
            labelStatus.setFont(f(Font.PLAIN, 12));
            labelStatus.setForeground(MUTED);
            labelStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
            labelStatus.setPreferredSize(new Dimension(100, 20));
            labelStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
            c.add(labelStatus);
            return c;
        }

        // ---------- kartu riwayat ----------
        private JPanel buatKartuRiwayat() {
            Card c = new Card();
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

            JPanel kepala = new JPanel(new BorderLayout());
            kepala.setOpaque(false);
            kepala.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel judul = label("Riwayat Pencarian");
            kepala.add(judul, BorderLayout.WEST);
            tombolAcak.setPreferredSize(new Dimension(112, 30));
            kepala.add(tombolAcak, BorderLayout.EAST);
            kepala.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            c.add(kepala);
            c.add(Box.createVerticalStrut(8));

            riwayatPanel.setOpaque(false);
            riwayatPanel.setLayout(new BoxLayout(riwayatPanel, BoxLayout.Y_AXIS));
            riwayatPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            riwayatPanel.setPreferredSize(new Dimension(100, 4 * 26));
            riwayatPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4 * 26));
            c.add(riwayatPanel);
            return c;
        }

        private static JLabel label(String teks) {
            JLabel l = new JLabel(teks);
            l.setFont(f(Font.BOLD, 13));
            l.setForeground(MUTED);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            return l;
        }

        // ================= LOGIKA =================

        /** Inti program: mencari kata lewat HashMap.get(k) dan menangani exception. */
        void terjemahkan() {
            String kata = fieldKata.getText().trim();

            if (kata.isEmpty()) {
                kosongkanHasil();
                setStatus("Silakan masukkan kata terlebih dahulu.", ERR);
                getarkan(() -> JOptionPane.showMessageDialog(this,
                        "Kata tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE));
                return;
            }

            try {
                String arti = kamus.terjemahkan(kata);          // get(k)
                ketikkan(arti);
                setStatus("Kata ditemukan", OK);
                tambahRiwayat(kata.toLowerCase(), arti);
            } catch (WordNotFoundException ex) {                 // get(k) == null
                kosongkanHasil();
                setStatus("\"" + kata + "\" tidak ditemukan", ERR);
                getarkan(() -> JOptionPane.showMessageDialog(this,
                        ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE));
            }
        }

        private void setStatus(String teks, Color warna) {
            labelStatus.setIcon(new DotIcon(warna));
            labelStatus.setIconTextGap(8);
            labelStatus.setText(teks);
        }

        private void kosongkanHasil() {
            if (timerKetik != null) timerKetik.stop();
            fieldTerjemahan.setText("");
        }

        /** Efek mengetik: huruf arti muncul satu per satu. */
        private void ketikkan(String arti) {
            kosongkanHasil();
            final int[] i = {0};
            timerKetik = new Timer(38, null);
            timerKetik.addActionListener(e -> {
                i[0]++;
                fieldTerjemahan.setText(arti.substring(0, i[0]));
                if (i[0] >= arti.length()) timerKetik.stop();
            });
            timerKetik.start();
        }

        /** Efek jendela bergetar, lalu jalankan aksi (mis. dialog peringatan). */
        private void getarkan(Runnable sesudahnya) {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w == null) { sesudahnya.run(); return; }
            final Point asal = w.getLocation();
            final int total = 18;
            final int[] tick = {0};
            Timer t = new Timer(18, null);
            t.addActionListener(e -> {
                tick[0]++;
                if (tick[0] >= total) {
                    t.stop();
                    w.setLocation(asal);
                    sesudahnya.run();
                    return;
                }
                double redam = 1.0 - tick[0] / (double) total;
                int dx = (int) Math.round(Math.sin(tick[0] * 1.6) * 11 * redam);
                w.setLocation(asal.x + dx, asal.y);
            });
            t.start();
        }

        /** Chip saran: kata yang diawali huruf yang sedang diketik. */
        private void perbaruiSaran() {
            chipPanel.removeAll();
            String prefix = fieldKata.getText().trim();
            List<String> daftar;
            if (prefix.isEmpty()) {
                chipPanel.add(redup("Coba:"));
                daftar = kamus.kataAcak(4);
            } else {
                daftar = kamus.cariAwalan(prefix, 5);
                if (daftar.isEmpty()) chipPanel.add(redup("tidak ada saran kata"));
            }
            for (String kata : daftar) {
                PillButton chip = new PillButton(kata, PillButton.CHIP);
                chip.addActionListener(e -> {
                    fieldKata.setText(kata);
                    terjemahkan();
                });
                chipPanel.add(chip);
            }
            chipPanel.revalidate();
            chipPanel.repaint();
        }

        private JLabel redup(String teks) {
            JLabel l = new JLabel(teks);
            l.setFont(f(Font.ITALIC, 12));
            l.setForeground(MUTED);
            l.setBorder(new EmptyBorder(0, 2, 0, 4));
            return l;
        }

        private void tambahRiwayat(String kata, String arti) {
            riwayat.removeIf(r -> r[0].equals(kata));
            riwayat.addFirst(new String[]{kata, arti});
            while (riwayat.size() > 4) riwayat.removeLast();
            perbaruiRiwayat();
        }

        private void perbaruiRiwayat() {
            riwayatPanel.removeAll();
            if (riwayat.isEmpty()) {
                riwayatPanel.add(redup("Belum ada pencarian. Coba ketik sebuah kata!"));
            }
            for (String[] r : riwayat) {
                JLabel l = new JLabel("<html><b>" + esc(r[0]) + "</b>&nbsp; "
                        + "<font color='#9AA0B8'>\u2192</font>&nbsp; " + esc(r[1]) + "</html>");
                l.setFont(f(Font.PLAIN, 14));
                l.setForeground(INK);
                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                l.setBorder(new EmptyBorder(3, 2, 3, 2));
                l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                l.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) {
                        fieldKata.setText(r[0]);
                        terjemahkan();
                    }
                });
                riwayatPanel.add(l);
            }
            riwayatPanel.revalidate();
            riwayatPanel.repaint();
        }
    }

    // ===================== KOMPONEN KUSTOM =====================

    /** Ikon bulatan berwarna untuk label status. */
    static class DotIcon implements Icon {
        private final Color warna;
        DotIcon(Color warna) { this.warna = warna; }
        public int getIconWidth()  { return 10; }
        public int getIconHeight() { return 10; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, 10, 10);
            g2.dispose();
        }
    }

    /** Header bertema UMM: gradasi navy-merah, ornamen bintang segi-8, strip emas. */
    static class GradientHeader extends JPanel {
        private final int jumlah;
        private final BufferedImage logo;

        GradientHeader(int jumlah) {
            this.jumlah = jumlah;
            this.logo = muatLogo();
            setPreferredSize(new Dimension(480, 144));
            setOpaque(true);
        }

        /** Mencari logo-umm.png (opsional) di classpath atau folder kerja. */
        private static BufferedImage muatLogo() {
            try {
                java.net.URL url = KamusMiniGUI.class.getResource("/logo-umm.png");
                if (url != null) return ImageIO.read(url);
                File file = new File("logo-umm.png");
                if (file.exists()) return ImageIO.read(file);
            } catch (Exception ignored) { }
            return null;
        }

        private static void bintang(Graphics2D g2, double cx, double cy,
                                    double rLuar, double rDalam, Color warna) {
            Path2D.Double p = new Path2D.Double();
            for (int i = 0; i < 16; i++) {
                double r = (i % 2 == 0) ? rLuar : rDalam;
                double a = Math.PI * i / 8 - Math.PI / 2;
                double x = cx + r * Math.cos(a), y = cy + r * Math.sin(a);
                if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
            }
            p.closePath();
            g2.setColor(warna);
            g2.fill(p);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth(), h = getHeight();

            // latar gradasi navy -> merah
            g2.setPaint(new GradientPaint(0, 0, NAVY, w, h, MERAH));
            g2.fillRect(0, 0, w, h);

            // ornamen bintang segi-8
            bintang(g2, w - 62, 52, 100, 66, new Color(255, 255, 255, 26));
            bintang(g2, w - 190, 128, 56, 37, new Color(255, 255, 255, 18));
            bintang(g2, 16, h - 6, 62, 41, new Color(255, 255, 255, 16));

            // strip emas
            g2.setColor(EMAS);
            g2.fillRect(0, h - 5, w, 5);

            // badge logo (lingkaran putih)
            int bx = 26, by = 26, bs = 64;
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Float(bx, by, bs, bs));
            if (logo != null) {
                double skala = Math.min((bs - 14.0) / logo.getWidth(), (bs - 14.0) / logo.getHeight());
                int lw = (int) (logo.getWidth() * skala), lh = (int) (logo.getHeight() * skala);
                g2.drawImage(logo, bx + (bs - lw) / 2, by + (bs - lh) / 2, lw, lh, null);
            } else {                                              // cadangan: wordmark UMM
                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(new Ellipse2D.Float(bx + 3, by + 3, bs - 6, bs - 6));
                g2.setFont(f(Font.BOLD, 19));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(MERAH);
                g2.drawString("UMM", bx + (bs - fm.stringWidth("UMM")) / 2,
                        by + (bs - fm.getHeight()) / 2 + fm.getAscent());
            }

            // judul
            int tx = 106;
            g2.setColor(Color.WHITE);
            g2.setFont(f(Font.BOLD, 31));
            g2.drawString("Kamus Mini", tx, 58);
            g2.setColor(new Color(255, 255, 255, 225));
            g2.setFont(f(Font.PLAIN, 13));
            g2.drawString("Universitas Muhammadiyah Malang", tx + 1, 80);

            // pill jumlah kata + arah terjemahan
            String teks = jumlah + " kosakata";
            g2.setFont(f(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int pw = fm.stringWidth(teks) + 22, ph = 24, py = 94;
            g2.setColor(new Color(255, 255, 255, 48));
            g2.fill(new RoundRectangle2D.Float(tx, py, pw, ph, ph, ph));
            g2.setColor(Color.WHITE);
            g2.drawString(teks, tx + 11, py + (ph - fm.getHeight()) / 2 + fm.getAscent());
            g2.setColor(EMAS);
            g2.setFont(f(Font.BOLD, 12));
            g2.drawString("English  \u2192  Indonesia", tx + pw + 12,
                    py + (ph - fm.getHeight()) / 2 + fm.getAscent());

            // badge EN -> ID
            g2.setFont(f(Font.BOLD, 13));
            fm = g2.getFontMetrics();
            String badge = "EN \u2192 ID";
            int bw = fm.stringWidth(badge) + 26, bh = 30, bxx = w - bw - 24, byy = 26;
            g2.setColor(new Color(255, 255, 255, 238));
            g2.fill(new RoundRectangle2D.Float(bxx, byy, bw, bh, bh, bh));
            g2.setColor(MERAH);
            g2.drawString(badge, bxx + 13, byy + (bh - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Kartu putih membulat dengan bayangan lembut. */
    static class Card extends JPanel {
        Card() {
            setOpaque(false);
            setBorder(new EmptyBorder(20, 24, 26, 24));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = 6, y = 4, w = getWidth() - 12, h = getHeight() - 14;
            for (int i = 6; i >= 1; i--) {                        // bayangan berlapis
                g2.setColor(new Color(50, 50, 120, 9));
                g2.fill(new RoundRectangle2D.Float(x - i, y - i + 4, w + 2 * i, h + 2 * i, 24 + i, 24 + i));
            }
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(x, y, w, h, 24, 24));
            g2.dispose();
        }
    }

    /** Text field membulat dengan placeholder dan outline saat fokus. */
    static class RoundedField extends JTextField {
        private final String hint;

        RoundedField(String hint) {
            this.hint = hint;
            setOpaque(false);
            setFont(f(Font.PLAIN, 16));
            setForeground(INK);
            setCaretColor(MERAH);
            setSelectionColor(new Color(0xF3C9CB));
            setBorder(new EmptyBorder(8, 16, 8, 16));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e)   { repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(FIELD_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
            if (isFocusOwner() && isEditable()) {
                g2.setColor(MERAH);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 16, 16));
            }
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && hint != null) {           // placeholder
                Graphics2D h2 = (Graphics2D) g.create();
                h2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                h2.setColor(new Color(0xA3A8C2));
                h2.setFont(f(Font.PLAIN, 14));
                FontMetrics fm = h2.getFontMetrics();
                h2.drawString(hint, getInsets().left, (h - fm.getHeight()) / 2 + fm.getAscent());
                h2.dispose();
            }
        }
    }

    /** Tombol membulat: gradasi (utama), outline, atau chip kecil (saran). */
    static class PillButton extends JButton {
        static final int GRADIENT = 0, OUTLINE = 1, CHIP = 2;
        private final int gaya;

        PillButton(String teks, int gaya) {
            super(teks);
            this.gaya = gaya;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(f(gaya == CHIP ? Font.PLAIN : Font.BOLD, gaya == CHIP ? 12 : 14));
        }

        @Override public Dimension getPreferredSize() {
            if (gaya == CHIP) {
                return new Dimension(getFontMetrics(getFont()).stringWidth(getText()) + 24, 28);
            }
            return super.getPreferredSize();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean hover = getModel().isRollover(), press = getModel().isPressed();
            float arc = (gaya == GRADIENT) ? 16 : h;
            Color teks;

            if (gaya == GRADIENT) {
                Color c1 = press ? MERAH_TUA : (hover ? new Color(0xE0353C) : MERAH);
                Color c2 = press ? MERAH_TUA.darker() : (hover ? MERAH : MERAH_TUA);
                g2.setPaint(new GradientPaint(0, 0, c1, w, 0, c2));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
                teks = Color.WHITE;
            } else if (gaya == OUTLINE) {
                g2.setColor(hover ? FIELD_BG : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));
                teks = NAVY;
            } else {
                g2.setColor(hover ? MERAH : CHIP_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
                teks = hover ? Color.WHITE : MERAH;
            }

            g2.setFont(getFont());
            g2.setColor(teks);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}