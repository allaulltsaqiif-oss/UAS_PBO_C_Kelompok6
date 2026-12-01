import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Kumpulan ikon vektor yang digambar dengan Java2D,
 * sehingga tajam di semua ukuran layar dan tidak membutuhkan file gambar.
 */
public class Ikon implements Icon {

    public enum Jenis {
        TOPI, DASHBOARD, TAMBAH, DATA, REKAP, CARI, PENGGUNA,
        RATA, PIALA, TURUN, SUKSES, PERINGATAN, INFO, EDIT, HAPUS
    }

    private final Jenis jenis;
    private final int ukuran;
    private final Color warna;

    public Ikon(Jenis jenis, int ukuran, Color warna) {
        this.jenis = jenis;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    @Override public int getIconWidth() { return ukuran; }
    @Override public int getIconHeight() { return ukuran; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double s = ukuran / 24.0;
        g2.scale(s, s);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gambar(g2);
        g2.dispose();
    }

    private void gambar(Graphics2D g) {
        switch (jenis) {
            case TOPI: {
                Path2D atas = new Path2D.Double();
                atas.moveTo(12, 4); atas.lineTo(22, 9); atas.lineTo(12, 14); atas.lineTo(2, 9);
                atas.closePath();
                g.fill(atas);
                Path2D bawah = new Path2D.Double();
                bawah.moveTo(6, 12.5); bawah.lineTo(6, 16.5);
                bawah.quadTo(12, 21, 18, 16.5); bawah.lineTo(18, 12.5);
                g.draw(bawah);
                g.drawLine(22, 9, 22, 15);
                break;
            }
            case DASHBOARD:
                g.draw(new RoundRectangle2D.Double(3.5, 3.5, 7, 9, 2, 2));
                g.draw(new RoundRectangle2D.Double(13.5, 3.5, 7, 5, 2, 2));
                g.draw(new RoundRectangle2D.Double(13.5, 12.5, 7, 8, 2, 2));
                g.draw(new RoundRectangle2D.Double(3.5, 16.5, 7, 4, 2, 2));
                break;
            case TAMBAH:
                g.drawLine(12, 5, 12, 19);
                g.drawLine(5, 12, 19, 12);
                break;
            case DATA:
                g.draw(new RoundRectangle2D.Double(3.5, 4.5, 17, 15, 3, 3));
                g.drawLine(4, 10, 20, 10);
                g.drawLine(4, 15, 20, 15);
                g.drawLine(9, 10, 9, 19);
                break;
            case REKAP:
                g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(6, 19, 6, 13);
                g.drawLine(12, 19, 12, 5);
                g.drawLine(18, 19, 18, 10);
                break;
            case CARI:
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.drawLine(14, 14, 20, 20);
                break;
            case PENGGUNA:
                g.draw(new Ellipse2D.Double(8.5, 4, 7, 7));
                g.draw(new Arc2D.Double(5, 14, 14, 12, 0, 180, Arc2D.OPEN));
                break;
            case RATA: {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 17); p.lineTo(9, 11); p.lineTo(13, 14); p.lineTo(21, 6);
                g.draw(p);
                g.drawLine(21, 6, 16, 6);
                g.drawLine(21, 6, 21, 11);
                break;
            }
            case PIALA: {
                Path2D cup = new Path2D.Double();
                cup.moveTo(7, 4); cup.lineTo(17, 4); cup.lineTo(17, 9);
                cup.quadTo(17, 14, 12, 14); cup.quadTo(7, 14, 7, 9);
                cup.closePath();
                g.draw(cup);
                Path2D kiri = new Path2D.Double();
                kiri.moveTo(7, 6); kiri.lineTo(4, 6); kiri.quadTo(4, 10, 7, 10);
                g.draw(kiri);
                Path2D kanan = new Path2D.Double();
                kanan.moveTo(17, 6); kanan.lineTo(20, 6); kanan.quadTo(20, 10, 17, 10);
                g.draw(kanan);
                g.drawLine(12, 14, 12, 18);
                g.drawLine(8, 20, 16, 20);
                break;
            }
            case TURUN: {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 7); p.lineTo(9, 13); p.lineTo(13, 10); p.lineTo(21, 18);
                g.draw(p);
                g.drawLine(21, 18, 16, 18);
                g.drawLine(21, 18, 21, 13);
                break;
            }
            case SUKSES: {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D cek = new Path2D.Double();
                cek.moveTo(7.8, 12.4); cek.lineTo(10.8, 15.4); cek.lineTo(16.4, 9.2);
                g.draw(cek);
                break;
            }
            case PERINGATAN: {
                Path2D t = new Path2D.Double();
                t.moveTo(12, 3.5); t.lineTo(21.5, 20); t.lineTo(2.5, 20);
                t.closePath();
                g.draw(t);
                g.draw(new java.awt.geom.Line2D.Double(12, 9.5, 12, 14));
                g.fill(new Ellipse2D.Double(11, 16.2, 2, 2));
                break;
            }
            case EDIT: {
                Path2D pensil = new Path2D.Double();
                pensil.moveTo(4, 20); pensil.lineTo(5.2, 14.8); pensil.lineTo(15.8, 4.2);
                pensil.lineTo(19.8, 8.2); pensil.lineTo(9.2, 18.8); pensil.closePath();
                g.draw(pensil);
                g.drawLine(13, 7, 17, 11);
                break;
            }
            case HAPUS: {
                g.drawLine(4, 7, 20, 7);
                Path2D pegangan = new Path2D.Double();
                pegangan.moveTo(9, 7); pegangan.lineTo(9, 4); pegangan.lineTo(15, 4); pegangan.lineTo(15, 7);
                g.draw(pegangan);
                Path2D badan = new Path2D.Double();
                badan.moveTo(6, 7); badan.lineTo(7, 20); badan.lineTo(17, 20); badan.lineTo(18, 7);
                g.draw(badan);
                g.drawLine(10, 11, 10, 16);
                g.drawLine(14, 11, 14, 16);
                break;
            }
            case INFO:
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.drawLine(12, 11, 12, 17);
                g.fill(new Ellipse2D.Double(11, 6.8, 2, 2));
                break;
            default:
                break;
        }
    }

    /** Ikon aplikasi: kotak membulat bergradasi biru–indigo dengan topi toga. */
    public static BufferedImage ikonAplikasi(int ukuran) {
        BufferedImage img = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double radius = ukuran * 0.26;
        g.setPaint(new GradientPaint(0, 0, new Color(56, 130, 246), ukuran, ukuran, new Color(99, 79, 229)));
        g.fill(new RoundRectangle2D.Double(0, 0, ukuran, ukuran, radius, radius));
        g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 70), 0, ukuran * 0.55f, new Color(255, 255, 255, 0)));
        g.fill(new RoundRectangle2D.Double(0, 0, ukuran, ukuran, radius, radius));
        int isi = (int) Math.round(ukuran * 0.60);
        int pos = (ukuran - isi) / 2;
        new Ikon(Jenis.TOPI, isi, Color.WHITE).paintIcon(null, g, pos, pos);
        g.dispose();
        return img;
    }

    /** Menghasilkan ikon.png (256 px) bila dijalankan langsung: java Ikon */
    public static void main(String[] args) throws Exception {
        javax.imageio.ImageIO.write(ikonAplikasi(256), "png", new java.io.File("ikon.png"));
        System.out.println("ikon.png dibuat.");
    }
}
