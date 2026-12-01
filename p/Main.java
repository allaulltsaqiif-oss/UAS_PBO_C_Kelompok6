import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aplikasi GUI Sistem Penilaian Mahasiswa.
 * Data disimpan di memori dan akan hilang ketika aplikasi ditutup,
 * sesuai batasan pada README.
 */
public class Main extends JFrame {
    private static final Color REDUP = new Color(148, 163, 184);
    private static final String[] GRADE = {"A", "B", "C", "D", "E"};
    private static final String[] RENTANG = {"80 – 100", "70 – < 80", "60 – < 70", "50 – < 60", "< 50"};
    private static final String[] MAKNA = {"Sangat baik", "Baik", "Cukup", "Kurang", "Sangat kurang"};

    private final List<Mahasiswa> daftar = new ArrayList<Mahasiswa>();
    private final DecimalFormat df = new DecimalFormat("0.00");

    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JLabel lblJumlah = new JLabel("0");
    private final JLabel lblRata = new JLabel("0,00");
    private final JLabel lblTertinggi = new JLabel("-");
    private final JLabel lblTerendah = new JLabel("-");
    private final JLabel ketTertinggi = new JLabel("Belum ada data");
    private final JLabel ketTerendah = new JLabel("Belum ada data");
    private final JLabel rJumlah = new JLabel("0"), rRata = new JLabel("-"), rTugas = new JLabel("-"),
            rUts = new JLabel("-"), rUas = new JLabel("-"), rTinggi = new JLabel("-"), rRendah = new JLabel("-");

    private final GrafikGrade grafik = new GrafikGrade();
    private final JPanel panelPeringkat = new JPanel();

    private final CardLayout susunan = new CardLayout();
    private final JPanel halaman = new JPanel(susunan);
    private final JLabel lblJudul = new JLabel();
    private final JLabel lblDeskripsi = new JLabel();
    private final Map<String, Tema.Tombol> menu = new LinkedHashMap<String, Tema.Tombol>();

    private Tema.Kolom cari;
    private final List<Tema.Tombol> chips = new ArrayList<Tema.Tombol>();
    private String filterGrade = "Semua";
    private final CardLayout susunanData = new CardLayout();
    private final JPanel areaData = new JPanel(susunanData);
    private final JLabel kosongJudul = new JLabel();
    private final JLabel kosongDeskripsi = new JLabel();
    private final JLabel infoTabel = new JLabel();
    private final JLabel infoPilihan = new JLabel();
    private Tema.Tombol btnEdit, btnHapus, btnHapusSemua;
    private final JMenuItem menuEdit = new JMenuItem("Edit data");
    private final JMenuItem menuHapus = new JMenuItem("Hapus data");

    private final Timer waktuNotif;
    private final JLabel notif = new JLabel() {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.lembut(Tema.HIJAU));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    };

    public Main() {
        setTitle("Sistem Penilaian Mahasiswa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImages(Arrays.asList(Ikon.ikonAplikasi(16), Ikon.ikonAplikasi(32), Ikon.ikonAplikasi(64),
                Ikon.ikonAplikasi(128), Ikon.ikonAplikasi(256)));
        setSize(1200, 780);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);

        modelTabel = new DefaultTableModel(
            new Object[]{"No", "NIM", "Nama Mahasiswa", "Tugas", "UTS", "UAS", "Nilai Akhir", "Grade"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0) return Integer.class;
                return (c >= 3 && c <= 6) ? Double.class : String.class;
            }
        };
        tabel = new JTable(modelTabel);
        sorter = new TableRowSorter<DefaultTableModel>(modelTabel);
        siapkanTabel();

        notif.setIcon(new Ikon(Ikon.Jenis.SUKSES, 18, Tema.HIJAU));
        notif.setIconTextGap(8);
        notif.setFont(Tema.font(Font.BOLD, 12));
        notif.setForeground(new Color(8, 105, 78));
        notif.setBorder(new EmptyBorder(9, 14, 9, 18));
        notif.setVisible(false);
        getLayeredPane().add(notif, JLayeredPane.POPUP_LAYER);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                if (notif.isVisible()) posisiNotif();
            }
        });
        waktuNotif = new Timer(3500, e -> notif.setVisible(false));
        waktuNotif.setRepeats(false);

        halaman.setOpaque(false);
        halaman.add(buatDashboard(), "dashboard");
        halaman.add(buatHalamanData(), "data");
        halaman.add(buatHalamanRekap(), "rekap");

        setLayout(new BorderLayout());
        add(buatSidebar(), BorderLayout.WEST);
        add(buatKonten(), BorderLayout.CENTER);
        tampilkan("dashboard");
        perbaruiSemua();
    }

    // ================================================================ Tabel

    private void siapkanTabel() {
        tabel.setRowSorter(sorter);
        tabel.setRowHeight(46);
        tabel.setShowGrid(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(new Color(241, 245, 249));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionBackground(Tema.PILIH);
        tabel.setBorder(null);
        tabel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) perbaruiAksi();
        });

        final JPopupMenu popup = new JPopupMenu();
        menuEdit.setIcon(new Ikon(Ikon.Jenis.EDIT, 16, Tema.BIRU));
        menuHapus.setIcon(new Ikon(Ikon.Jenis.HAPUS, 16, Tema.MERAH));
        menuEdit.setFont(Tema.font(Font.PLAIN, 13));
        menuHapus.setFont(Tema.font(Font.PLAIN, 13));
        menuEdit.addActionListener(e -> editTerpilih());
        menuHapus.addActionListener(e -> hapusTerpilih());
        popup.add(menuEdit);
        popup.add(menuHapus);
        tabel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { munculkan(e); }
            @Override public void mouseReleased(MouseEvent e) { munculkan(e); }
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && tabel.rowAtPoint(e.getPoint()) >= 0) {
                    editTerpilih();
                }
            }
            private void munculkan(MouseEvent e) {
                if (!e.isPopupTrigger()) return;
                int baris = tabel.rowAtPoint(e.getPoint());
                if (baris < 0) return;
                if (!tabel.isRowSelected(baris)) tabel.setRowSelectionInterval(baris, baris);
                popup.show(tabel, e.getX(), e.getY());
            }
        });
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusBaris");
        tabel.getActionMap().put("hapusBaris", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { hapusTerpilih(); }
        });
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "editBaris");
        tabel.getActionMap().put("editBaris", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { editTerpilih(); }
        });

        int[] lebar = {56, 160, 280, 90, 90, 90, 120, 100};
        int[] rata = {SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER,
            SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER};
        for (int i = 0; i < lebar.length; i++) {
            javax.swing.table.TableColumn k = tabel.getColumnModel().getColumn(i);
            k.setPreferredWidth(lebar[i]);
            if (i == 7) k.setCellRenderer(new Tema.RendererGrade());
            else k.setCellRenderer(new Tema.RendererSel(rata[i], i == 2 || i == 6, i == 0));
        }
        tabel.getColumnModel().getColumn(0).setMaxWidth(64);

        JTableHeader kepala = tabel.getTableHeader();
        kepala.setReorderingAllowed(false);
        kepala.setPreferredSize(new Dimension(0, 46));
        kepala.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String teks = String.valueOf(v).toUpperCase();
                int model = t.convertColumnIndexToModel(c);
                List<? extends RowSorter.SortKey> kunci = t.getRowSorter().getSortKeys();
                if (!kunci.isEmpty() && kunci.get(0).getColumn() == model
                        && kunci.get(0).getSortOrder() != SortOrder.UNSORTED) {
                    teks += kunci.get(0).getSortOrder() == SortOrder.ASCENDING ? "  ▲" : "  ▼";
                }
                super.getTableCellRendererComponent(t, teks, false, false, r, c);
                setBackground(new Color(248, 250, 252));
                setForeground(Tema.TEKS_REDUP);
                setFont(Tema.font(Font.BOLD, 11));
                setHorizontalAlignment(model == 1 || model == 2 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(1, 0, 1, 0, Tema.GARIS), new EmptyBorder(0, 14, 0, 14)));
                return this;
            }
        });
    }

    // ============================================================== Sidebar

    private JPanel buatSidebar() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.NAVY, 0, getHeight(), Tema.NAVY_2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        side.setPreferredSize(new Dimension(250, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(30, 20, 22, 20));

        JPanel merek = new JPanel(new BorderLayout(13, 0));
        merek.setOpaque(false);
        merek.setAlignmentX(Component.LEFT_ALIGNMENT);
        merek.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        merek.add(new JLabel(new ImageIcon(Ikon.ikonAplikasi(44))), BorderLayout.WEST);
        JPanel namaMerek = new JPanel();
        namaMerek.setOpaque(false);
        namaMerek.setLayout(new BoxLayout(namaMerek, BoxLayout.Y_AXIS));
        namaMerek.add(Box.createVerticalGlue());
        namaMerek.add(teks("AKADEMIK", Font.BOLD, 18, Color.WHITE));
        namaMerek.add(Box.createVerticalStrut(1));
        namaMerek.add(teks("Sistem Penilaian", Font.PLAIN, 11, new Color(160, 176, 205)));
        namaMerek.add(Box.createVerticalGlue());
        merek.add(namaMerek, BorderLayout.CENTER);
        side.add(merek);
        side.add(Box.createVerticalStrut(38));

        JLabel bagian = teks("MENU UTAMA", Font.BOLD, 10, new Color(118, 135, 170));
        bagian.setBorder(new EmptyBorder(0, 6, 12, 0));
        side.add(bagian);

        tambahMenu(side, "dashboard", "Dashboard", Ikon.Jenis.DASHBOARD);
        tambahMenu(side, "data", "Data Mahasiswa", Ikon.Jenis.DATA);
        tambahMenu(side, "rekap", "Rekap Kelas", Ikon.Jenis.REKAP);

        JLabel aksi = teks("AKSI CEPAT", Font.BOLD, 10, new Color(118, 135, 170));
        aksi.setBorder(new EmptyBorder(24, 6, 12, 0));
        side.add(aksi);
        Tema.Tombol tambah = tombolMenu("Tambah Mahasiswa", Ikon.Jenis.TAMBAH);
        tambah.addActionListener(e -> dialogTambah());
        side.add(tambah);
        side.add(Box.createVerticalGlue());

        JPanel kaki = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.setColor(new Color(255, 255, 255, 26));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        kaki.setOpaque(false);
        kaki.setLayout(new BoxLayout(kaki, BoxLayout.Y_AXIS));
        kaki.setBorder(new EmptyBorder(14, 16, 14, 16));
        kaki.add(teks("Kelompok 6", Font.BOLD, 13, Color.WHITE));
        kaki.add(Box.createVerticalStrut(5));
        kaki.add(teks("Fakultas MIPA", Font.PLAIN, 11, new Color(170, 184, 208)));
        kaki.add(teks("Universitas Syiah Kuala", Font.PLAIN, 11, new Color(170, 184, 208)));
        side.add(kunci(kaki));
        return side;
    }

    private void tambahMenu(JPanel side, final String kunci, String label, Ikon.Jenis jenis) {
        Tema.Tombol b = tombolMenu(label, jenis);
        b.addActionListener(e -> tampilkan(kunci));
        menu.put(kunci, b);
        side.add(b);
        side.add(Box.createVerticalStrut(6));
    }

    private Tema.Tombol tombolMenu(String label, Ikon.Jenis jenis) {
        Tema.Tombol b = new Tema.Tombol(label, new Ikon(jenis, 19, new Color(170, 184, 208)),
                new Ikon(jenis, 19, Color.WHITE), Tema.Gaya.MENU);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setPreferredSize(new Dimension(210, 46));
        return b;
    }

    private void tampilkan(String kunci) {
        susunan.show(halaman, kunci);
        for (Map.Entry<String, Tema.Tombol> e : menu.entrySet()) e.getValue().setAktif(e.getKey().equals(kunci));
        if ("dashboard".equals(kunci)) {
            lblJudul.setText("Dashboard Penilaian");
            lblDeskripsi.setText("Pantau ringkasan hasil akademik mahasiswa dalam satu tempat.");
        } else if ("data".equals(kunci)) {
            lblJudul.setText("Data Mahasiswa");
            lblDeskripsi.setText("Cari, saring, dan urutkan seluruh data nilai mahasiswa.");
        } else {
            lblJudul.setText("Rekap Kelas");
            lblDeskripsi.setText("Ringkasan statistik nilai beserta rumus dan aturan grade.");
        }
    }

    // ============================================================== Konten

    private JPanel buatKonten() {
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(Tema.LATAR);
        root.setBorder(new EmptyBorder(28, 32, 20, 32));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        lblJudul.setFont(Tema.font(Font.BOLD, 26));
        lblJudul.setForeground(Tema.NAVY);
        lblDeskripsi.setFont(Tema.font(Font.PLAIN, 13));
        lblDeskripsi.setForeground(Tema.TEKS_REDUP);
        lblDeskripsi.setBorder(new EmptyBorder(5, 1, 0, 0));
        judul.add(lblJudul);
        judul.add(lblDeskripsi);

        Tema.Tombol btnTambah = new Tema.Tombol("Tambah Mahasiswa", new Ikon(Ikon.Jenis.TAMBAH, 18, Color.WHITE),
                null, Tema.Gaya.UTAMA);
        btnTambah.setIconTextGap(9);
        btnTambah.addActionListener(e -> dialogTambah());

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        kanan.add(btnTambah, c);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(judul, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(halaman, BorderLayout.CENTER);
        return root;
    }

    // ============================================================ Dashboard

    private JPanel buatDashboard() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);

        JPanel stat = new JPanel(new GridLayout(1, 4, 16, 0));
        stat.setOpaque(false);
        stat.add(kartuStat("TOTAL MAHASISWA", lblJumlah, new JLabel("Terdaftar"), Tema.BIRU, Ikon.Jenis.PENGGUNA));
        stat.add(kartuStat("RATA-RATA KELAS", lblRata, new JLabel("Rata-rata nilai akhir"), Tema.HIJAU, Ikon.Jenis.RATA));
        stat.add(kartuStat("NILAI TERTINGGI", lblTertinggi, ketTertinggi, Tema.JINGGA, Ikon.Jenis.PIALA));
        stat.add(kartuStat("NILAI TERENDAH", lblTerendah, ketTerendah, Tema.MERAH, Ikon.Jenis.TURUN));

        Tema.Kartu kartuGrade = new Tema.Kartu(new BorderLayout(0, 8));
        kartuGrade.add(judulKartu("Distribusi Grade", "Sebaran grade seluruh mahasiswa"), BorderLayout.NORTH);
        grafik.setBorder(new EmptyBorder(14, 0, 0, 0));
        kartuGrade.add(grafik, BorderLayout.CENTER);
        JLabel bobot = teks("Bobot: Tugas 30%  |  UTS 35%  |  UAS 35%", Font.PLAIN, 12, Tema.TEKS_REDUP);
        bobot.setIcon(new Ikon(Ikon.Jenis.INFO, 16, REDUP));
        bobot.setIconTextGap(8);
        kartuGrade.add(bobot, BorderLayout.SOUTH);

        Tema.Kartu kartuRank = new Tema.Kartu(new BorderLayout(0, 6));
        kartuRank.add(judulKartu("Peringkat Teratas", "Lima mahasiswa dengan nilai akhir tertinggi"), BorderLayout.NORTH);
        panelPeringkat.setOpaque(false);
        panelPeringkat.setLayout(new BoxLayout(panelPeringkat, BoxLayout.Y_AXIS));
        kartuRank.add(panelPeringkat, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 18, 0));
        bawah.setOpaque(false);
        bawah.add(kartuGrade);
        bawah.add(kartuRank);

        p.add(stat, BorderLayout.NORTH);
        p.add(bawah, BorderLayout.CENTER);
        return p;
    }

    private JPanel kartuStat(String judul, JLabel nilai, JLabel ket, Color warna, Ikon.Jenis jenis) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(10, 0));
        k.setBorder(new EmptyBorder(17, 20, 22, 18));
        JLabel kepala = teks(judul, Font.BOLD, 11, Tema.TEKS_REDUP);
        nilai.setFont(Tema.font(Font.BOLD, 30));
        nilai.setForeground(warna);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        ket.setFont(Tema.font(Font.PLAIN, 12));
        ket.setForeground(REDUP);
        ket.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.add(kepala);
        isi.add(Box.createVerticalStrut(8));
        isi.add(nilai);
        isi.add(Box.createVerticalStrut(3));
        isi.add(ket);
        JPanel ikon = new JPanel(new BorderLayout());
        ikon.setOpaque(false);
        ikon.add(new Tema.Lingkaran(jenis, warna, 48), BorderLayout.NORTH);
        k.add(isi, BorderLayout.CENTER);
        k.add(ikon, BorderLayout.EAST);
        return k;
    }

    private JPanel judulKartu(String judul, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(teks(judul, Font.BOLD, 17, Tema.NAVY));
        p.add(Box.createVerticalStrut(4));
        p.add(teks(sub, Font.PLAIN, 12, Tema.TEKS_REDUP));
        return p;
    }

    // ========================================================= Halaman Data

    private JPanel buatHalamanData() {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 16));

        cari = new Tema.Kolom("Cari nama atau NIM...", new Ikon(Ikon.Jenis.CARI, 18, REDUP));
        cari.setColumns(24);
        cari.batasi(Tema.Kolom.Jenis.BEBAS, 50);
        cari.saatBerubah(() -> terapkanFilter());

        JPanel panelChip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        panelChip.setOpaque(false);
        panelChip.add(teks("Grade", Font.BOLD, 12, Tema.TEKS_REDUP));
        for (final String g : new String[]{"Semua", "A", "B", "C", "D", "E"}) {
            final Tema.Tombol chip = new Tema.Tombol(g, null, null, Tema.Gaya.CHIP);
            chip.setAktif("Semua".equals(g));
            chip.addActionListener(e -> {
                filterGrade = g;
                for (Tema.Tombol t : chips) t.setAktif(t == chip);
                terapkanFilter();
            });
            chips.add(chip);
            panelChip.add(chip);
        }
        JPanel kananBar = new JPanel(new GridBagLayout());
        kananBar.setOpaque(false);
        kananBar.add(panelChip);

        JPanel bar = new JPanel(new BorderLayout(14, 0));
        bar.setOpaque(false);
        bar.add(cari, BorderLayout.WEST);
        bar.add(kananBar, BorderLayout.EAST);

        btnEdit = new Tema.Tombol("Edit", new Ikon(Ikon.Jenis.EDIT, 16, Tema.BIRU), null, Tema.Gaya.LEMBUT);
        btnHapus = new Tema.Tombol("Hapus", new Ikon(Ikon.Jenis.HAPUS, 16, new Color(190, 40, 55)), null,
            Tema.Gaya.BAHAYA);
        btnHapusSemua = new Tema.Tombol("Hapus Semua", null, null, Tema.Gaya.LEMBUT);
        for (Tema.Tombol b : new Tema.Tombol[]{btnEdit, btnHapus, btnHapusSemua}) {
            b.setIconTextGap(8);
            b.setBorder(new EmptyBorder(8, 14, 8, 16));
        }
        btnEdit.setToolTipText("Ubah data mahasiswa terpilih (klik dua kali baris atau tekan F2)");
        btnHapus.setToolTipText("Hapus mahasiswa terpilih (tekan Delete)");
        btnHapusSemua.setToolTipText("Hapus seluruh data mahasiswa");
        btnEdit.addActionListener(e -> editTerpilih());
        btnHapus.addActionListener(e -> hapusTerpilih());
        btnHapusSemua.addActionListener(e -> hapusSemua());
        infoPilihan.setFont(Tema.font(Font.PLAIN, 12));
        infoPilihan.setForeground(Tema.TEKS_REDUP);

        JPanel kiriAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiriAksi.setOpaque(false);
        kiriAksi.add(btnEdit);
        kiriAksi.add(btnHapus);
        kiriAksi.add(Box.createHorizontalStrut(6));
        kiriAksi.add(infoPilihan);
        JPanel kananAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kananAksi.setOpaque(false);
        kananAksi.add(btnHapusSemua);
        JPanel aksi = new JPanel(new BorderLayout(10, 0));
        aksi.setOpaque(false);
        aksi.add(kiriAksi, BorderLayout.CENTER);
        aksi.add(kananAksi, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(bar, BorderLayout.NORTH);
        atas.add(aksi, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(tabel);
        Tema.gayaScroll(scroll);
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        bungkus.add(scroll, BorderLayout.CENTER);

        JPanel kosong = new JPanel(new GridBagLayout());
        kosong.setBackground(Color.WHITE);
        kosong.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        JPanel isiKosong = new JPanel();
        isiKosong.setOpaque(false);
        isiKosong.setLayout(new BoxLayout(isiKosong, BoxLayout.Y_AXIS));
        Tema.Lingkaran lingkaran = new Tema.Lingkaran(Ikon.Jenis.DATA, Tema.BIRU, 72);
        lingkaran.setAlignmentX(Component.CENTER_ALIGNMENT);
        kosongJudul.setFont(Tema.font(Font.BOLD, 17));
        kosongJudul.setForeground(Tema.NAVY);
        kosongJudul.setAlignmentX(Component.CENTER_ALIGNMENT);
        kosongDeskripsi.setFont(Tema.font(Font.PLAIN, 13));
        kosongDeskripsi.setForeground(Tema.TEKS_REDUP);
        kosongDeskripsi.setAlignmentX(Component.CENTER_ALIGNMENT);
        isiKosong.add(lingkaran);
        isiKosong.add(Box.createVerticalStrut(16));
        isiKosong.add(kosongJudul);
        isiKosong.add(Box.createVerticalStrut(6));
        isiKosong.add(kosongDeskripsi);
        kosong.add(isiKosong);

        areaData.setOpaque(false);
        areaData.add(bungkus, "tabel");
        areaData.add(kosong, "kosong");

        infoTabel.setFont(Tema.font(Font.PLAIN, 12));
        infoTabel.setForeground(Tema.TEKS_REDUP);

        k.add(atas, BorderLayout.NORTH);
        k.add(areaData, BorderLayout.CENTER);
        k.add(infoTabel, BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(k, BorderLayout.CENTER);
        return p;
    }

    private void terapkanFilter() {
        final String q = cari.getText().trim().toLowerCase();
        final String g = filterGrade;
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                if (!"Semua".equals(g) && !g.equals(e.getStringValue(7))) return false;
                return q.isEmpty() || e.getStringValue(1).toLowerCase().contains(q)
                    || e.getStringValue(2).toLowerCase().contains(q);
            }
        });
        int tampil = sorter.getViewRowCount();
        infoTabel.setText("Menampilkan " + tampil + " dari " + daftar.size() + " mahasiswa");
        if (tampil == 0) {
            boolean kosongSemua = daftar.isEmpty();
            kosongJudul.setText(kosongSemua ? "Belum ada data mahasiswa" : "Data tidak ditemukan");
            kosongDeskripsi.setText(kosongSemua
                ? "Klik \"Tambah Mahasiswa\" untuk mulai memasukkan data nilai."
                : "Coba ubah kata kunci pencarian atau filter grade.");
            susunanData.show(areaData, "kosong");
        } else {
            susunanData.show(areaData, "tabel");
        }
    }

    // ======================================================== Halaman Rekap

    private JPanel buatHalamanRekap() {
        JPanel p = new JPanel(new GridLayout(1, 2, 18, 0));
        p.setOpaque(false);

        Tema.Kartu kiri = new Tema.Kartu(new BorderLayout(0, 14));
        kiri.add(judulKartu("Ringkasan Kelas", "Statistik nilai seluruh mahasiswa"), BorderLayout.NORTH);
        JPanel badanKiri = new JPanel();
        badanKiri.setOpaque(false);
        badanKiri.setLayout(new BoxLayout(badanKiri, BoxLayout.Y_AXIS));
        badanKiri.add(barisRekap("Jumlah mahasiswa", rJumlah));
        badanKiri.add(barisRekap("Rata-rata nilai akhir", rRata));
        badanKiri.add(barisRekap("Rata-rata tugas", rTugas));
        badanKiri.add(barisRekap("Rata-rata UTS", rUts));
        badanKiri.add(barisRekap("Rata-rata UAS", rUas));
        badanKiri.add(barisRekap("Nilai tertinggi", rTinggi));
        badanKiri.add(barisRekap("Nilai terendah", rRendah));
        kiri.add(badanKiri, BorderLayout.CENTER);

        Tema.Kartu kanan = new Tema.Kartu(new BorderLayout(0, 14));
        kanan.add(judulKartu("Rumus dan Aturan Grade", "Dasar perhitungan nilai akhir"), BorderLayout.NORTH);
        JPanel badanKanan = new JPanel();
        badanKanan.setOpaque(false);
        badanKanan.setLayout(new BoxLayout(badanKanan, BoxLayout.Y_AXIS));

        JPanel rumus = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(238, 244, 255));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
            }
        };
        rumus.setOpaque(false);
        rumus.setBorder(new EmptyBorder(14, 16, 14, 16));
        JPanel teksRumus = new JPanel();
        teksRumus.setOpaque(false);
        teksRumus.setLayout(new BoxLayout(teksRumus, BoxLayout.Y_AXIS));
        teksRumus.add(teks("Nilai Akhir", Font.PLAIN, 11, Tema.TEKS_REDUP));
        teksRumus.add(Box.createVerticalStrut(4));
        teksRumus.add(teks("30% Tugas  +  35% UTS  +  35% UAS", Font.BOLD, 15, Tema.BIRU));
        rumus.add(teksRumus, BorderLayout.CENTER);
        badanKanan.add(kunci(rumus));
        badanKanan.add(Box.createVerticalStrut(10));
        for (int i = 0; i < GRADE.length; i++) {
            JPanel baris = new JPanel(new BorderLayout(14, 0));
            baris.setOpaque(false);
            baris.setBorder(new EmptyBorder(9, 0, 9, 0));
            baris.add(new Tema.Lencana(GRADE[i], 42, 26), BorderLayout.WEST);
            baris.add(teks(RENTANG[i], Font.BOLD, 14, Tema.TEKS), BorderLayout.CENTER);
            baris.add(teks(MAKNA[i], Font.PLAIN, 13, Tema.TEKS_REDUP), BorderLayout.EAST);
            badanKanan.add(kunci(baris));
        }
        kanan.add(badanKanan, BorderLayout.CENTER);

        p.add(kiri);
        p.add(kanan);
        JPanel luar = new JPanel(new BorderLayout());
        luar.setOpaque(false);
        luar.add(p, BorderLayout.NORTH);
        return luar;
    }

    private JPanel barisRekap(String label, JLabel nilai) {
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(241, 245, 249)), new EmptyBorder(14, 0, 14, 0)));
        nilai.setFont(Tema.font(Font.BOLD, 14));
        nilai.setForeground(Tema.NAVY);
        baris.add(teks(label, Font.PLAIN, 13, Tema.TEKS_REDUP), BorderLayout.WEST);
        baris.add(nilai, BorderLayout.EAST);
        return kunci(baris);
    }

    // ============================================================ Pembaruan

    private void perbaruiSemua() {
        modelTabel.setRowCount(0);
        int no = 1;
        for (Mahasiswa m : daftar) {
            modelTabel.addRow(new Object[]{no++, m.getNim(), m.getNama(), m.getNilaiTugas(), m.getNilaiUTS(),
                m.getNilaiUAS(), m.hitungNilaiAkhir(), m.hitungGrade()});
        }
        terapkanFilter();
        perbaruiStatistik();
        perbaruiPeringkat();
        perbaruiAksi();
    }

    private void perbaruiStatistik() {
        int jumlah = daftar.size();
        int[] sebaran = new int[5];
        lblJumlah.setText(String.valueOf(jumlah));
        rJumlah.setText(String.valueOf(jumlah));
        if (jumlah == 0) {
            lblRata.setText("0,00");
            lblTertinggi.setText("-");
            lblTerendah.setText("-");
            ketTertinggi.setText("Belum ada data");
            ketTerendah.setText("Belum ada data");
            for (JLabel l : new JLabel[]{rRata, rTugas, rUts, rUas, rTinggi, rRendah}) l.setText("-");
            grafik.setData(sebaran);
            return;
        }
        double total = 0, tugas = 0, uts = 0, uas = 0, max = -1, min = 101;
        Mahasiswa terbaik = null, terendah = null;
        for (Mahasiswa m : daftar) {
            double n = m.hitungNilaiAkhir();
            total += n;
            tugas += m.getNilaiTugas();
            uts += m.getNilaiUTS();
            uas += m.getNilaiUAS();
            if (n > max) { max = n; terbaik = m; }
            if (n < min) { min = n; terendah = m; }
            sebaran[Arrays.asList(GRADE).indexOf(m.hitungGrade())]++;
        }
        lblRata.setText(df.format(total / jumlah));
        lblTertinggi.setText(df.format(max));
        lblTerendah.setText(df.format(min));
        ketTertinggi.setText(potong(terbaik.getNama(), 24));
        ketTerendah.setText(potong(terendah.getNama(), 24));
        rRata.setText(df.format(total / jumlah));
        rTugas.setText(df.format(tugas / jumlah));
        rUts.setText(df.format(uts / jumlah));
        rUas.setText(df.format(uas / jumlah));
        rTinggi.setText(df.format(max) + "  (" + potong(terbaik.getNama(), 22) + ")");
        rRendah.setText(df.format(min) + "  (" + potong(terendah.getNama(), 22) + ")");
        grafik.setData(sebaran);
    }

    private void perbaruiPeringkat() {
        panelPeringkat.removeAll();
        if (daftar.isEmpty()) {
            JLabel kosong = teks("Belum ada data. Tambahkan mahasiswa untuk melihat peringkat.",
                Font.PLAIN, 13, REDUP);
            kosong.setBorder(new EmptyBorder(26, 0, 0, 0));
            panelPeringkat.add(kosong);
        } else {
            List<Mahasiswa> urut = new ArrayList<Mahasiswa>(daftar);
            urut.sort((a, b) -> Double.compare(b.hitungNilaiAkhir(), a.hitungNilaiAkhir()));
            for (int i = 0; i < Math.min(5, urut.size()); i++) panelPeringkat.add(barisPeringkat(i + 1, urut.get(i)));
        }
        panelPeringkat.revalidate();
        panelPeringkat.repaint();
    }

    private JPanel barisPeringkat(int urutan, Mahasiswa m) {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(241, 245, 249)), new EmptyBorder(10, 0, 10, 0)));
        p.add(new Peringkat(urutan), BorderLayout.WEST);

        JPanel nama = new JPanel();
        nama.setOpaque(false);
        nama.setLayout(new BoxLayout(nama, BoxLayout.Y_AXIS));
        nama.add(Box.createVerticalGlue());
        nama.add(teks(potong(m.getNama(), 26), Font.BOLD, 14, Tema.NAVY));
        nama.add(Box.createVerticalStrut(2));
        nama.add(teks(m.getNim(), Font.PLAIN, 12, Tema.TEKS_REDUP));
        nama.add(Box.createVerticalGlue());
        p.add(nama, BorderLayout.CENTER);

        JPanel nilai = new JPanel();
        nilai.setOpaque(false);
        nilai.setLayout(new BoxLayout(nilai, BoxLayout.X_AXIS));
        nilai.add(Box.createHorizontalGlue());
        nilai.add(teks(m.formatNilaiAkhir(), Font.BOLD, 16, Tema.NAVY));
        nilai.add(Box.createHorizontalStrut(12));
        nilai.add(new Tema.Lencana(m.hitungGrade(), 36, 26));
        p.add(nilai, BorderLayout.EAST);
        return kunci(p);
    }

    // ================================================================ Dialog

    private void dialogTambah() { dialogForm(null); }

    /** Dialog form untuk menambah mahasiswa (diedit == null) atau mengubah data yang sudah ada. */
    private void dialogForm(final Mahasiswa diedit) {
        final boolean modeEdit = diedit != null;
        final JDialog d = new JDialog(this, modeEdit ? "Edit Mahasiswa" : "Tambah Mahasiswa", true);
        d.setIconImages(getIconImages());

        final Tema.Kolom nama = new Tema.Kolom("Contoh: Andi Pratama", new Ikon(Ikon.Jenis.PENGGUNA, 18, REDUP));
        final Tema.Kolom nim = new Tema.Kolom("Contoh: 250810701100101", new Ikon(Ikon.Jenis.DATA, 18, REDUP));
        final Tema.Kolom tugas = new Tema.Kolom("0 – 100", null);
        final Tema.Kolom uts = new Tema.Kolom("0 – 100", null);
        final Tema.Kolom uas = new Tema.Kolom("0 – 100", null);

        // Batasan isian: nama = huruf saja, NIM = angka saja, nilai = angka 0-100
        nama.batasi(Tema.Kolom.Jenis.HURUF, Mahasiswa.MAKS_NAMA);
        nim.batasi(Tema.Kolom.Jenis.ANGKA, Mahasiswa.MAKS_NIM);
        tugas.batasi(Tema.Kolom.Jenis.NILAI, 6);
        uts.batasi(Tema.Kolom.Jenis.NILAI, 6);
        uas.batasi(Tema.Kolom.Jenis.NILAI, 6);
        if (modeEdit) {
            nama.setText(diedit.getNama());
            nim.setText(diedit.getNim());
            tugas.setText(teksNilai(diedit.getNilaiTugas()));
            uts.setText(teksNilai(diedit.getNilaiUTS()));
            uas.setText(teksNilai(diedit.getNilaiUAS()));
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3;
        form.add(labelForm("Nama lengkap"), c);
        c.gridy = 1; c.insets = new Insets(6, 0, 0, 0);
        form.add(nama, c);
        c.gridy = 2; c.insets = new Insets(16, 0, 0, 0);
        form.add(labelForm("NIM"), c);
        c.gridy = 3; c.insets = new Insets(6, 0, 0, 0);
        form.add(nim, c);
        c.gridwidth = 1; c.gridy = 4;
        String[] judulNilai = {"Tugas (30%)", "UTS (35%)", "UAS (35%)"};
        Tema.Kolom[] kolomNilai = {tugas, uts, uas};
        for (int i = 0; i < 3; i++) {
            c.gridx = i;
            c.insets = new Insets(16, 0, 0, i < 2 ? 12 : 0);
            form.add(labelForm(judulNilai[i]), c);
        }
        c.gridy = 5;
        for (int i = 0; i < 3; i++) {
            c.gridx = i;
            c.insets = new Insets(6, 0, 0, i < 2 ? 12 : 0);
            form.add(kolomNilai[i], c);
        }

        final JLabel angkaPratinjau = teks("-", Font.BOLD, 26, Tema.BIRU);
        final Tema.Lencana lencana = new Tema.Lencana(null, 40, 28);
        JPanel pratinjau = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(238, 244, 255));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
            }
        };
        pratinjau.setOpaque(false);
        pratinjau.setBorder(new EmptyBorder(14, 18, 14, 18));
        JPanel ketPratinjau = new JPanel();
        ketPratinjau.setOpaque(false);
        ketPratinjau.setLayout(new BoxLayout(ketPratinjau, BoxLayout.Y_AXIS));
        ketPratinjau.add(teks("Pratinjau nilai akhir", Font.BOLD, 13, Tema.NAVY));
        ketPratinjau.add(Box.createVerticalStrut(3));
        ketPratinjau.add(teks("Dihitung otomatis dari ketiga nilai", Font.PLAIN, 12, Tema.TEKS_REDUP));
        JPanel hasil = new JPanel();
        hasil.setOpaque(false);
        hasil.setLayout(new BoxLayout(hasil, BoxLayout.X_AXIS));
        hasil.add(angkaPratinjau);
        hasil.add(Box.createHorizontalStrut(12));
        hasil.add(lencana);
        pratinjau.add(ketPratinjau, BorderLayout.CENTER);
        pratinjau.add(hasil, BorderLayout.EAST);

        final JLabel galat = teks(" ", Font.PLAIN, 12, Tema.MERAH);
        galat.setIconTextGap(8);

        Runnable perbarui = () -> {
            try {
                Mahasiswa tmp = new Mahasiswa("x", "0", angka(tugas, "Nilai tugas"), angka(uts, "Nilai UTS"),
                    angka(uas, "Nilai UAS"));
                angkaPratinjau.setText(tmp.formatNilaiAkhir());
                lencana.setGrade(tmp.hitungGrade());
            } catch (IllegalArgumentException ex) {
                angkaPratinjau.setText("-");
                lencana.setGrade(null);
            }
        };
        tugas.saatBerubah(perbarui);
        uts.saatBerubah(perbarui);
        uas.saatBerubah(perbarui);
        if (modeEdit) perbarui.run();

        Tema.Tombol batal = new Tema.Tombol("Batal", null, null, Tema.Gaya.LEMBUT);
        final Tema.Tombol simpan = new Tema.Tombol(modeEdit ? "Simpan Perubahan" : "Simpan Data", null, null, Tema.Gaya.UTAMA);
        batal.addActionListener(e -> d.dispose());
        simpan.addActionListener(e -> {
            try {
                String nimBaru = nim.getText().trim();
                new Mahasiswa(nama.getText(), nimBaru, 0, 0, 0); // memeriksa nama dan NIM
                for (Mahasiswa lama : daftar) {
                    if (lama != diedit && lama.getNim().equalsIgnoreCase(nimBaru)) {
                        throw new IllegalArgumentException("NIM tersebut sudah terdaftar.");
                    }
                }
                Mahasiswa m = new Mahasiswa(nama.getText(), nimBaru, angka(tugas, "Nilai tugas"),
                    angka(uts, "Nilai UTS"), angka(uas, "Nilai UAS"));
                if (modeEdit) daftar.set(daftar.indexOf(diedit), m);
                else daftar.add(m);
                d.dispose();
                perbaruiSemua();
                if (modeEdit) pilihBaris(m);
                tampilkanNotif(potong(m.getNama(), 28) + (modeEdit ? " diperbarui" : " ditambahkan")
                    + "  |  Nilai " + m.formatNilaiAkhir() + "  |  Grade " + m.hitungGrade());
            } catch (IllegalArgumentException ex) {
                galat.setIcon(new Ikon(Ikon.Jenis.PERINGATAN, 16, Tema.MERAH));
                galat.setText(ex.getMessage());
            }
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        tombol.add(batal);
        tombol.add(simpan);

        JPanel judul = new JPanel(new BorderLayout(14, 0));
        judul.setOpaque(false);
        judul.add(new Tema.Lingkaran(modeEdit ? Ikon.Jenis.EDIT : Ikon.Jenis.TAMBAH, Tema.BIRU, 50), BorderLayout.WEST);
        JPanel teksJudul = new JPanel();
        teksJudul.setOpaque(false);
        teksJudul.setLayout(new BoxLayout(teksJudul, BoxLayout.Y_AXIS));
        teksJudul.add(Box.createVerticalGlue());
        teksJudul.add(teks(modeEdit ? "Edit Mahasiswa" : "Tambah Mahasiswa", Font.BOLD, 19, Tema.NAVY));
        teksJudul.add(Box.createVerticalStrut(3));
        teksJudul.add(teks(modeEdit ? "Ubah data atau nilai, lalu simpan perubahan." : "Lengkapi data dan nilai mahasiswa.",
            Font.PLAIN, 12, Tema.TEKS_REDUP));
        teksJudul.add(Box.createVerticalGlue());
        judul.add(teksJudul, BorderLayout.CENTER);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.add(kunci(judul));
        isi.add(Box.createVerticalStrut(22));
        isi.add(kunci(form));
        isi.add(Box.createVerticalStrut(20));
        isi.add(kunci(pratinjau));
        isi.add(Box.createVerticalStrut(12));
        isi.add(kunci(galat));
        isi.add(Box.createVerticalStrut(10));
        isi.add(kunci(tombol));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(26, 30, 24, 30));
        root.setPreferredSize(new Dimension(520, 520));
        root.add(isi, BorderLayout.CENTER);

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(simpan);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setResizable(false);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // ============================================================ Edit & Hapus

    /** Mahasiswa pada baris tabel yang sedang dipilih (sudah dipetakan dari urutan tampilan). */
    private List<Mahasiswa> terpilih() {
        List<Mahasiswa> hasil = new ArrayList<Mahasiswa>();
        for (int baris : tabel.getSelectedRows()) {
            hasil.add(daftar.get(tabel.convertRowIndexToModel(baris)));
        }
        return hasil;
    }

    private void perbaruiAksi() {
        if (btnEdit == null) return;
        int n = tabel.getSelectedRowCount();
        btnEdit.setEnabled(n == 1);
        btnHapus.setEnabled(n >= 1);
        btnHapus.setText(n > 1 ? "Hapus (" + n + ")" : "Hapus");
        btnHapusSemua.setEnabled(!daftar.isEmpty());
        menuEdit.setEnabled(n == 1);
        menuHapus.setEnabled(n >= 1);
        infoPilihan.setText(n == 0 ? (daftar.isEmpty() ? "" : "Pilih baris untuk mengedit atau menghapus")
                                   : n + " baris dipilih");
    }

    private void pilihBaris(Mahasiswa m) {
        int baris = tabel.convertRowIndexToView(daftar.indexOf(m));
        if (baris >= 0) {
            tabel.setRowSelectionInterval(baris, baris);
            tabel.scrollRectToVisible(tabel.getCellRect(baris, 0, true));
        }
    }

    private void editTerpilih() {
        List<Mahasiswa> dipilih = terpilih();
        if (dipilih.size() == 1) dialogForm(dipilih.get(0));
    }

    private void hapusTerpilih() {
        List<Mahasiswa> dipilih = terpilih();
        if (dipilih.isEmpty()) return;
        String pesan = dipilih.size() == 1
            ? "Data " + dipilih.get(0).getNama() + " (NIM " + dipilih.get(0).getNim() + ") akan dihapus."
            : dipilih.size() + " data mahasiswa terpilih akan dihapus.";
        if (!konfirmasi(dipilih.size() == 1 ? "Hapus Data Mahasiswa?" : "Hapus " + dipilih.size() + " Data?",
                pesan, "Hapus")) return;
        daftar.removeAll(dipilih);
        perbaruiSemua();
        tampilkanNotif(dipilih.size() == 1 ? potong(dipilih.get(0).getNama(), 28) + " dihapus"
                                           : dipilih.size() + " data mahasiswa dihapus");
    }

    private void hapusSemua() {
        if (daftar.isEmpty()) return;
        int jumlah = daftar.size();
        if (!konfirmasi("Hapus Semua Data?", "Seluruh " + jumlah + " data mahasiswa akan dihapus.",
                "Hapus Semua")) return;
        daftar.clear();
        perbaruiSemua();
        tampilkanNotif(jumlah + " data mahasiswa dihapus");
    }

    /** Dialog konfirmasi bergaya aplikasi. Tombol bawaan (Enter) adalah Batal agar tidak terhapus tak sengaja. */
    private boolean konfirmasi(String judul, String pesan, String teksYa) {
        final boolean[] hasil = {false};
        final JDialog d = new JDialog(this, judul, true);
        d.setIconImages(getIconImages());

        Tema.Tombol batal = new Tema.Tombol("Batal", null, null, Tema.Gaya.LEMBUT);
        Tema.Tombol ya = new Tema.Tombol(teksYa, null, null, Tema.Gaya.BAHAYA_PENUH);
        batal.addActionListener(e -> d.dispose());
        ya.addActionListener(e -> { hasil[0] = true; d.dispose(); });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);
        tombol.add(batal);
        tombol.add(ya);

        JPanel teksPanel = new JPanel();
        teksPanel.setOpaque(false);
        teksPanel.setLayout(new BoxLayout(teksPanel, BoxLayout.Y_AXIS));
        teksPanel.add(teks(judul, Font.BOLD, 17, Tema.NAVY));
        teksPanel.add(Box.createVerticalStrut(8));
        JLabel isiPesan = new JLabel("<html><body style='width:270px'>" + pesan
            + "<br><br>Tindakan ini tidak dapat dibatalkan.</body></html>");
        isiPesan.setFont(Tema.font(Font.PLAIN, 13));
        isiPesan.setForeground(Tema.TEKS_REDUP);
        isiPesan.setAlignmentX(Component.LEFT_ALIGNMENT);
        teksPanel.add(isiPesan);

        JPanel atas = new JPanel(new BorderLayout(16, 0));
        atas.setOpaque(false);
        JPanel ikonKotak = new JPanel(new BorderLayout());
        ikonKotak.setOpaque(false);
        ikonKotak.add(new Tema.Lingkaran(Ikon.Jenis.PERINGATAN, Tema.MERAH, 50), BorderLayout.NORTH);
        atas.add(ikonKotak, BorderLayout.WEST);
        atas.add(teksPanel, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(26, 28, 22, 28));
        root.add(atas, BorderLayout.CENTER);
        root.add(tombol, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(batal);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setResizable(false);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
        return hasil[0];
    }

    /** Mengubah angka menjadi teks isian (tanpa nol di belakang koma). */
    private static String teksNilai(double v) {
        return new DecimalFormat("0.##").format(v);
    }

    private static double angka(JTextField f, String label) {
        try {
            return Double.parseDouble(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " harus berupa angka yang valid.");
        }
    }

    private void tampilkanNotif(String pesan) {
        notif.setText(pesan);
        notif.setVisible(true);
        posisiNotif();
        waktuNotif.restart();
    }

    /** Menempatkan notifikasi di pojok kanan bawah jendela. */
    private void posisiNotif() {
        Dimension d = notif.getPreferredSize();
        JLayeredPane lp = getLayeredPane();
        notif.setBounds(lp.getWidth() - d.width - 32, lp.getHeight() - d.height - 28, d.width, d.height);
        lp.repaint();
    }

    // ================================================================ Bantu

    private static JLabel teks(String isi, int gaya, float ukuran, Color warna) {
        JLabel l = new JLabel(isi);
        l.setFont(Tema.font(gaya, ukuran));
        l.setForeground(warna);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel labelForm(String isi) {
        return teks(isi, Font.BOLD, 12, Tema.TEKS);
    }

    /** Menjaga tinggi komponen di BoxLayout vertikal agar tidak melar. */
    private static <T extends JComponent> T kunci(T k) {
        k.setAlignmentX(Component.LEFT_ALIGNMENT);
        k.setMaximumSize(new Dimension(Integer.MAX_VALUE, k.getPreferredSize().height));
        return k;
    }

    private static String potong(String s, int maks) {
        return s.length() <= maks ? s : s.substring(0, maks - 1) + "…";
    }

    // ==================================================== Komponen khusus

    /** Grafik batang horizontal sebaran grade A–E. */
    private static class GrafikGrade extends JComponent {
        private int[] data = new int[5];

        void setData(int[] d) { this.data = d; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(320, 5 * 46); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Insets in = getInsets();
            int x0 = in.left, y0 = in.top, w = getWidth() - in.left - in.right;
            int total = 0;
            for (int n : data) total += n;
            int baris = Math.min(58, Math.max(36, (getHeight() - in.top - in.bottom) / 5));
            int lebarTeks = 92, jalurX = x0 + 52, jalurW = Math.max(40, w - 52 - lebarTeks);
            for (int i = 0; i < 5; i++) {
                int y = y0 + i * baris;
                Color warna = Tema.warnaGrade(GRADE[i]);
                g2.setColor(Tema.lembut(warna));
                g2.fill(new RoundRectangle2D.Double(x0, y + (baris - 26) / 2.0, 40, 26, 26, 26));
                g2.setColor(warna);
                g2.setFont(Tema.font(Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(GRADE[i], x0 + (40 - fm.stringWidth(GRADE[i])) / 2,
                    y + (baris - fm.getHeight()) / 2 + fm.getAscent());
                int tinggi = 12, ty = y + (baris - tinggi) / 2;
                g2.setColor(new Color(238, 242, 248));
                g2.fill(new RoundRectangle2D.Double(jalurX, ty, jalurW, tinggi, tinggi, tinggi));
                double bagian = total == 0 ? 0 : data[i] / (double) total;
                if (data[i] > 0) {
                    g2.setColor(warna);
                    g2.fill(new RoundRectangle2D.Double(jalurX, ty, Math.max(tinggi, jalurW * bagian), tinggi, tinggi, tinggi));
                }
                String persen = Math.round(bagian * 100) + "%";
                g2.setColor(Tema.NAVY);
                g2.setFont(Tema.font(Font.BOLD, 13));
                fm = g2.getFontMetrics();
                int tx = x0 + w - lebarTeks + 14;
                g2.drawString(String.valueOf(data[i]), tx, y + (baris - fm.getHeight()) / 2 + fm.getAscent());
                g2.setColor(Tema.TEKS_REDUP);
                g2.setFont(Tema.font(Font.PLAIN, 12));
                g2.drawString(persen, tx + 26, y + (baris - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    /** Lencana urutan peringkat (emas, perak, perunggu untuk tiga teratas). */
    private static class Peringkat extends JComponent {
        private final int urutan;

        Peringkat(int urutan) { this.urutan = urutan; }

        @Override public Dimension getPreferredSize() { return new Dimension(36, 36); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color[] medali = {new Color(245, 176, 40), new Color(148, 163, 184), new Color(205, 127, 60)};
            Color warna = urutan <= 3 ? medali[urutan - 1] : new Color(203, 213, 225);
            int d = 34, y = (getHeight() - d) / 2;
            g2.setColor(urutan <= 3 ? warna : new Color(241, 245, 249));
            g2.fill(new Ellipse2D.Double(0, y, d, d));
            g2.setColor(urutan <= 3 ? Color.WHITE : Tema.TEKS_REDUP);
            g2.setFont(Tema.font(Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(urutan);
            g2.drawString(s, (d - fm.stringWidth(s)) / 2, y + (d - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
