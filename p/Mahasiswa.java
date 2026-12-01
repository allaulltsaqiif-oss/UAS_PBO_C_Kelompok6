import java.text.DecimalFormat;

/**
 * Entitas mahasiswa dan seluruh logika penilaian.
 * Sesuai rancangan OOP pada README.
 */
public class Mahasiswa {
    public static final int MAKS_NAMA = 50;
    public static final int MAKS_NIM = 15;

    private String nama;
    private String nim;
    private double nilaiTugas;
    private double nilaiUTS;
    private double nilaiUAS;

    public Mahasiswa(String nama, String nim, double nilaiTugas,
                     double nilaiUTS, double nilaiUAS) {
        setNama(nama);
        setNim(nim);
        setNilaiTugas(nilaiTugas);
        setNilaiUTS(nilaiUTS);
        setNilaiUAS(nilaiUAS);
    }

    public double hitungNilaiAkhir() {
        return (0.30 * nilaiTugas) + (0.35 * nilaiUTS) + (0.35 * nilaiUAS);
    }

    public String hitungGrade() {
        double nilai = hitungNilaiAkhir();
        if (nilai >= 80) return "A";
        if (nilai >= 70) return "B";
        if (nilai >= 60) return "C";
        if (nilai >= 50) return "D";
        return "E";
    }

    private void validasiNilai(double nilai) {
        if (Double.isNaN(nilai) || nilai < 0 || nilai > 100) {
            throw new IllegalArgumentException("Nilai harus berada di antara 0 sampai 100.");
        }
    }

    public String getNama() { return nama; }
    public String getNim() { return nim; }
    public double getNilaiTugas() { return nilaiTugas; }
    public double getNilaiUTS() { return nilaiUTS; }
    public double getNilaiUAS() { return nilaiUAS; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        String bersih = nama.trim().replaceAll("\\s+", " ");
        if (bersih.length() > MAKS_NAMA) {
            throw new IllegalArgumentException("Nama maksimal " + MAKS_NAMA + " karakter.");
        }
        if (!bersih.matches("[\\p{L}][\\p{L} .'\\-]*")) {
            throw new IllegalArgumentException("Nama hanya boleh berisi huruf, spasi, titik, apostrof, dan strip.");
        }
        this.nama = bersih;
    }

    public void setNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong.");
        }
        String bersih = nim.trim();
        if (!bersih.matches("\\d+")) {
            throw new IllegalArgumentException("NIM hanya boleh berisi angka.");
        }
        if (bersih.length() > MAKS_NIM) {
            throw new IllegalArgumentException("NIM maksimal " + MAKS_NIM + " digit.");
        }
        this.nim = bersih;
    }

    public void setNilaiTugas(double nilaiTugas) {
        validasiNilai(nilaiTugas);
        this.nilaiTugas = nilaiTugas;
    }

    public void setNilaiUTS(double nilaiUTS) {
        validasiNilai(nilaiUTS);
        this.nilaiUTS = nilaiUTS;
    }

    public void setNilaiUAS(double nilaiUAS) {
        validasiNilai(nilaiUAS);
        this.nilaiUAS = nilaiUAS;
    }

    public String formatNilaiAkhir() {
        return new DecimalFormat("0.00").format(hitungNilaiAkhir());
    }
}
