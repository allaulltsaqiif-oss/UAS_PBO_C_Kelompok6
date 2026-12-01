import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;

/** Warna, font, dan komponen kustom yang dipakai di seluruh antarmuka. */
public final class Tema {
    private Tema() { }

    public static final Color NAVY = new Color(15, 23, 42);
    public static final Color NAVY_2 = new Color(30, 41, 92);
    public static final Color BIRU = new Color(37, 99, 235);
    public static final Color BIRU_HOVER = new Color(29, 78, 216);
    public static final Color HIJAU = new Color(16, 160, 120);
    public static final Color JINGGA = new Color(234, 148, 20);
    public static final Color MERAH = new Color(225, 70, 85);
    public static final Color UNGU = new Color(124, 77, 230);
    public static final Color LATAR = new Color(242, 245, 250);
    public static final Color TEKS = new Color(30, 41, 59);
    public static final Color TEKS_REDUP = new Color(100, 116, 139);
    public static final Color GARIS = new Color(226, 232, 240);
    public static final Color BARIS_GANJIL = new Color(250, 252, 254);
    public static final Color PILIH = new Color(224, 235, 255);

    private static final String KELUARGA = pilihKeluarga();

    private static String pilihKeluarga() {
        String[] kandidat = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Open Sans"};
        for (String k : kandidat) {
            if (new Font(k, Font.PLAIN, 12).getFamily().equalsIgnoreCase(k)) return k;
        }
        return "SansSerif";
    }

    public static Font font(int gaya, float ukuran) {
        return new Font(KELUARGA, gaya, 12).deriveFont(gaya, ukuran);
    }

    /** Campuran warna dengan putih untuk latar yang lembut. */
    public static Color lembut(Color c) {
        double t = 0.13;
        return new Color((int) (255 - (255 - c.getRed()) * t),
                (int) (255 - (255 - c.getGreen()) * t),
                (int) (255 - (255 - c.getBlue()) * t));
    }

    public static Color warnaGrade(String grade) {
        if ("A".equals(grade)) return HIJAU;
        if ("B".equals(grade)) return BIRU;
        if ("C".equals(grade)) return JINGGA;
        if ("D".equals(grade)) return new Color(234, 106, 36);
        return MERAH;
    }

    private static void kualitas(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // ------------------------------------------------------------------ Kartu

    /** Panel putih bersudut membulat dengan bayangan halus. */
    public static class Kartu extends JPanel {
        public Kartu(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(18, 20, 23, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kualitas(g2);
            int w = getWidth() - 1, h = getHeight() - 5;
            for (int i = 4; i >= 1; i--) {
                g2.setColor(new Color(15, 23, 42, 7));
                g2.fill(new RoundRectangle2D.Double(i, i, w - 2 * i + 1, h, 20, 20));
            }
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 18, 18));
            g2.setColor(GARIS);
            g2.draw(new RoundRectangle2D.Double(0, 0, w, h, 18, 18));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ----------------------------------------------------------------- Tombol

    public enum Gaya { UTAMA, LEMBUT, MENU, CHIP, BAHAYA, BAHAYA_PENUH }

    /** Tombol datar bersudut membulat dengan efek hover. */
    public static class Tombol extends JButton {
        private final Gaya gaya;
        private final Icon ikonNormal, ikonAktif;
        private boolean hover, aktif;

        public Tombol(String teks, Icon ikonNormal, Icon ikonAktif, Gaya gaya) {
            super(teks);
            this.gaya = gaya;
            this.ikonNormal = ikonNormal;
            this.ikonAktif = ikonAktif;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setIcon(ikonNormal);
            setIconTextGap(12);
            setFont(font(Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (gaya == Gaya.MENU) {
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 16, 0, 10));
                setFont(font(Font.PLAIN, 13));
            } else if (gaya == Gaya.CHIP) {
                setBorder(new EmptyBorder(7, 15, 7, 15));
                setFont(font(Font.BOLD, 12));
            } else {
                setBorder(new EmptyBorder(11, 18, 11, 20));
            }
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = isEnabled(); repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
            warnai();
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            warnai();
            repaint();
        }

        private void warnai() {
            if (!isEnabled() && gaya != Gaya.MENU) {
                setForeground(new Color(160, 172, 190));
                return;
            }
            switch (gaya) {
                case UTAMA: case BAHAYA_PENUH: setForeground(Color.WHITE); break;
                case LEMBUT: setForeground(TEKS); break;
                case BAHAYA: setForeground(new Color(190, 40, 55)); break;
                case MENU:
                    setForeground(aktif ? Color.WHITE : new Color(170, 184, 208));
                    setFont(font(aktif ? Font.BOLD : Font.PLAIN, 13));
                    if (ikonAktif != null) setIcon(aktif ? ikonAktif : ikonNormal);
                    break;
                default: setForeground(aktif ? Color.WHITE : TEKS_REDUP); break;
            }
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            if (!b) hover = false;
            warnai();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kualitas(g2);
            int w = getWidth(), h = getHeight();
            Color bg = null;
            int r = 12;
            boolean sorot = hover && isEnabled();
            if (!isEnabled() && gaya != Gaya.MENU) {
                g2.setColor(new Color(243, 246, 250));
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, r, r));
                g2.dispose();
                super.paintComponent(g);
                return;
            }
            switch (gaya) {
                case BAHAYA:
                    bg = sorot ? new Color(254, 205, 211) : new Color(254, 226, 230);
                    break;
                case BAHAYA_PENUH:
                    bg = sorot ? new Color(190, 35, 55) : MERAH;
                    break;
                case UTAMA:
                    g2.setPaint(new GradientPaint(0, 0, hover ? BIRU_HOVER : BIRU, w, h,
                            hover ? new Color(79, 60, 205) : new Color(99, 79, 229)));
                    g2.fill(new RoundRectangle2D.Double(0, 0, w, h, r, r));
                    break;
                case LEMBUT:
                    bg = hover ? new Color(226, 232, 240) : new Color(238, 242, 248);
                    break;
                case MENU:
                    if (aktif) bg = new Color(59, 100, 220, 235);
                    else if (hover) bg = new Color(255, 255, 255, 22);
                    break;
                default:
                    r = h;
                    if (aktif) bg = BIRU;
                    else bg = hover ? new Color(226, 232, 240) : new Color(238, 242, 248);
                    break;
            }
            if (bg != null) {
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, r, r));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ Kolom

    /** Kolom teks bersudut membulat dengan petunjuk (placeholder) dan ikon opsional. */
    public static class Kolom extends JTextField {
        /** Jenis isian yang diizinkan pada sebuah kolom. */
        public enum Jenis { BEBAS, HURUF, ANGKA, NILAI }

        private final String petunjuk;
        private final Icon ikon;
        private int maksKarakter = 0;
        private boolean tampilPenghitung = false;

        public Kolom(String petunjuk, Icon ikon) {
            this.petunjuk = petunjuk;
            this.ikon = ikon;
            setOpaque(false);
            setFont(font(Font.PLAIN, 13));
            setForeground(TEKS);
            setCaretColor(BIRU);
            setBorder(new EmptyBorder(10, ikon != null ? 40 : 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kualitas(g2);
            int w = getWidth() - 1, h = getHeight() - 1;
            boolean fokus = hasFocus();
            g2.setColor(fokus ? Color.WHITE : new Color(247, 249, 252));
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
            if (fokus) {
                g2.setColor(new Color(37, 99, 235, 45));
                g2.setStroke(new BasicStroke(4f));
                g2.draw(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
            }
            g2.setStroke(new BasicStroke(fokus ? 1.6f : 1f));
            g2.setColor(fokus ? BIRU : new Color(210, 218, 230));
            g2.draw(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
            if (ikon != null) ikon.paintIcon(this, g2, 13, (getHeight() - ikon.getIconHeight()) / 2);
            if (tampilPenghitung) {
                int n = getText().length();
                g2.setFont(font(Font.PLAIN, 11));
                g2.setColor(n >= maksKarakter ? MERAH : new Color(148, 163, 184));
                String s = n + "/" + maksKarakter;
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(s, getWidth() - 12 - fm.stringWidth(s),
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty() && petunjuk != null) {
                Graphics2D p = (Graphics2D) g.create();
                kualitas(p);
                p.setColor(new Color(148, 163, 184));
                p.setFont(getFont());
                FontMetrics fm = p.getFontMetrics();
                p.drawString(petunjuk, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                p.dispose();
            }
        }

        /**
         * Membatasi isian kolom.
         * HURUF : huruf, spasi, titik, apostrof, dan strip (maks. {@code maks} karakter)
         * ANGKA : hanya digit 0-9 (maks. {@code maks} karakter)
         * NILAI : angka 0-100 dengan maksimal dua desimal (titik atau koma)
         * BEBAS : semua karakter (hanya dibatasi panjangnya)
         */
        public Kolom batasi(Jenis jenis, int maks) {
            this.maksKarakter = maks;
            this.tampilPenghitung = (jenis == Jenis.HURUF || jenis == Jenis.ANGKA || jenis == Jenis.BEBAS) && maks > 0;
            if (tampilPenghitung) {
                setBorder(new EmptyBorder(10, ikon != null ? 40 : 14, 10, 58));
            }
            ((AbstractDocument) getDocument()).setDocumentFilter(new Penyaring(jenis, maks));
            return this;
        }

        /** Penyaring dokumen: menolak karakter tidak valid dan memotong isian yang kepanjangan. */
        private static final class Penyaring extends DocumentFilter {
            private final Jenis jenis;
            private final int maks;

            Penyaring(Jenis jenis, int maks) {
                this.jenis = jenis;
                this.maks = maks;
            }

            private String bersihkan(String s) {
                if (s == null) return "";
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < s.length(); i++) {
                    char ch = s.charAt(i);
                    switch (jenis) {
                        case HURUF:
                            if (Character.isLetter(ch) || ch == ' ' || ch == '.' || ch == '\'' || ch == '-') sb.append(ch);
                            break;
                        case ANGKA:
                            if (ch >= '0' && ch <= '9') sb.append(ch);
                            break;
                        case NILAI:
                            if ((ch >= '0' && ch <= '9') || ch == '.' || ch == ',') sb.append(ch);
                            break;
                        default:
                            if (!Character.isISOControl(ch)) sb.append(ch);
                    }
                }
                return sb.toString();
            }

            /** Memeriksa apakah isian nilai yang dihasilkan masih sah (0-100, maks. 2 desimal). */
            private boolean nilaiSah(String s) {
                if (s.isEmpty()) return true;
                if (!s.matches("\\d{0,3}([.,]\\d{0,2})?")) return false;
                try {
                    return Double.parseDouble(s.replace(',', '.')) <= 100;
                } catch (NumberFormatException ex) {
                    return s.equals(".") || s.equals(",");
                }
            }

            private void terapkan(FilterBypass fb, int offset, int hapus, String teks, AttributeSet a)
                    throws BadLocationException {
                String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
                String sisip = bersihkan(teks);
                if (jenis == Jenis.HURUF || jenis == Jenis.BEBAS) {
                    // tidak boleh diawali spasi dan tidak boleh ada spasi ganda
                    String awal = lama.substring(0, offset);
                    StringBuilder sb = new StringBuilder();
                    char sebelum = awal.isEmpty() ? ' ' : awal.charAt(awal.length() - 1);
                    boolean awalKosong = awal.isEmpty();
                    for (int i = 0; i < sisip.length(); i++) {
                        char ch = sisip.charAt(i);
                        if (ch == ' ' && (awalKosong && sb.length() == 0 || sebelum == ' ')) continue;
                        sb.append(ch);
                        sebelum = ch;
                    }
                    sisip = sb.toString();
                }
                String hasil = lama.substring(0, offset) + sisip + lama.substring(offset + hapus);
                if (jenis == Jenis.NILAI) {
                    if (!nilaiSah(hasil)) return;
                } else if (maks > 0 && hasil.length() > maks) {
                    int ruang = maks - (lama.length() - hapus);
                    if (ruang <= 0) { if (hapus == 0) return; sisip = ""; }
                    else sisip = sisip.substring(0, Math.min(ruang, sisip.length()));
                    if (sisip.isEmpty() && hapus == 0) return;
                }
                super.replace(fb, offset, hapus, sisip, a);
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String teks, AttributeSet a)
                    throws BadLocationException {
                terapkan(fb, offset, 0, teks, a);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int panjang, String teks, AttributeSet a)
                    throws BadLocationException {
                terapkan(fb, offset, panjang, teks, a);
            }
        }

        public void saatBerubah(final Runnable aksi) {
            getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { aksi.run(); }
                @Override public void removeUpdate(DocumentEvent e) { aksi.run(); }
                @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
            });
        }
    }

    // -------------------------------------------------- Lencana & Lingkaran

    /** Pil kecil berisi huruf grade. */
    public static class Lencana extends JComponent {
        private String grade;
        private final int lebar, tinggi;

        public Lencana(String grade, int lebar, int tinggi) {
            this.grade = grade;
            this.lebar = lebar;
            this.tinggi = tinggi;
        }

        public void setGrade(String grade) { this.grade = grade; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(lebar, tinggi); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override
        protected void paintComponent(Graphics g) {
            if (grade == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            kualitas(g2);
            Color c = warnaGrade(grade);
            int x = (getWidth() - lebar) / 2, y = (getHeight() - tinggi) / 2;
            g2.setColor(lembut(c));
            g2.fill(new RoundRectangle2D.Double(x, y, lebar, tinggi, tinggi, tinggi));
            g2.setColor(c);
            g2.setFont(font(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(grade, x + (lebar - fm.stringWidth(grade)) / 2,
                    y + (tinggi - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Lingkaran berlatar lembut berisi ikon. */
    public static class Lingkaran extends JComponent {
        private final Ikon.Jenis jenis;
        private final Color warna;
        private final int ukuran;

        public Lingkaran(Ikon.Jenis jenis, Color warna, int ukuran) {
            this.jenis = jenis;
            this.warna = warna;
            this.ukuran = ukuran;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(ukuran, ukuran); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            kualitas(g2);
            g2.setColor(lembut(warna));
            g2.fill(new Ellipse2D.Double(0, 0, ukuran - 1, ukuran - 1));
            int isi = (int) Math.round(ukuran * 0.46);
            new Ikon(jenis, isi, warna).paintIcon(this, g2, (ukuran - isi) / 2, (ukuran - isi) / 2);
            g2.dispose();
        }
    }

    // ------------------------------------------------------- Tabel & Scroll

    /** Renderer sel tabel: baris selang-seling, perataan, dan format angka. */
    public static class RendererSel extends DefaultTableCellRenderer {
        private final int rata;
        private final boolean tebal, nomor;
        private final DecimalFormat fmt = new DecimalFormat("0.00");

        public RendererSel(int rata, boolean tebal, boolean nomor) {
            this.rata = rata;
            this.tebal = tebal;
            this.nomor = nomor;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int r, int c) {
            String teks = nomor ? String.valueOf(r + 1) : (v instanceof Double ? fmt.format(v) : String.valueOf(v));
            super.getTableCellRendererComponent(t, teks, sel, false, r, c);
            setHorizontalAlignment(rata);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setFont(font(tebal ? Font.BOLD : Font.PLAIN, 13));
            if (sel) {
                setBackground(PILIH);
                setForeground(NAVY);
            } else {
                setBackground(r % 2 == 0 ? Color.WHITE : BARIS_GANJIL);
                setForeground(tebal ? NAVY : TEKS);
            }
            return this;
        }
    }

    /** Renderer kolom grade: pil berwarna sesuai grade. */
    public static class RendererGrade extends DefaultTableCellRenderer {
        private String grade = "";

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int r, int c) {
            super.getTableCellRendererComponent(t, "", sel, false, r, c);
            grade = String.valueOf(v);
            setBackground(sel ? PILIH : (r % 2 == 0 ? Color.WHITE : BARIS_GANJIL));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            kualitas(g2);
            Color c = warnaGrade(grade);
            int w = 40, h = 24, x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
            g2.setColor(lembut(c));
            g2.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
            g2.setColor(c);
            g2.setFont(font(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(grade, x + (w - fm.stringWidth(grade)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Scrollbar tipis dengan sudut membulat. */
    public static void gayaScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        for (JScrollBar sb : new JScrollBar[]{sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
            sb.setUI(new BasicScrollBarUI() {
                @Override protected void configureScrollBarColors() {
                    thumbColor = new Color(203, 213, 225);
                    trackColor = Color.WHITE;
                }
                @Override protected JButton createDecreaseButton(int o) { return kosong(); }
                @Override protected JButton createIncreaseButton(int o) { return kosong(); }
                @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                    g.setColor(Color.WHITE);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }
                @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    kualitas(g2);
                    g2.setColor(thumbColor);
                    g2.fill(new RoundRectangle2D.Double(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
                    g2.dispose();
                }
            });
            sb.setPreferredSize(new Dimension(12, 12));
            sb.setUnitIncrement(16);
        }
    }

    private static JButton kosong() {
        JButton b = new JButton();
        Dimension d = new Dimension(0, 0);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
        return b;
    }
}
