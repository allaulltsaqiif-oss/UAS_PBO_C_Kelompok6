<div align="center">

<img src="ikon.png" alt="Ikon Sistem Penilaian Mahasiswa" width="110">

# Sistem Penilaian Mahasiswa

**Aplikasi desktop berbasis Java Swing untuk mengelola dan merekap nilai mahasiswa.**

Kelompok 6 · Fakultas MIPA · Universitas Syiah Kuala

![Java](https://img.shields.io/badge/Java-8%2B-orange) ![GUI](https://img.shields.io/badge/GUI-Swing-blue) ![Status](https://img.shields.io/badge/Data-In--memory-lightgrey)

</div>

---

## Anggota Kelompok

| No | Nama | NIM |
|----|------|-----|
| 1 | Al Aul Tsaqif | 250810701100034 |
| 2 | M Farras Munawwir | 250810701100004 |
| 3 | Imam Assadiq | 250810701100079 |
| 4 | Syella Zikra Arifa | 250810701100014 |

## Tentang Aplikasi

Sistem Penilaian Mahasiswa membantu dosen atau asisten mencatat nilai tugas, UTS, dan UAS, menghitung nilai akhir berbobot, menentukan grade, serta melihat ringkasan kelas dalam satu tampilan yang rapi.

## Tampilan

| Dashboard | Data Mahasiswa |
|:---:|:---:|
| ![Dashboard](tangkapan/dashboard.png) | ![Data Mahasiswa](tangkapan/data-mahasiswa.png) |

| Rekap Kelas | Tambah Mahasiswa |
|:---:|:---:|
| ![Rekap Kelas](tangkapan/rekap-kelas.png) | ![Tambah Mahasiswa](tangkapan/tambah-mahasiswa.png) |

## Fitur

- **Dashboard**: kartu statistik (total mahasiswa, rata-rata, nilai tertinggi, nilai terendah), grafik distribusi grade, dan lima peringkat teratas.
- **Tambah mahasiswa**: formulir dengan pratinjau nilai akhir dan grade secara langsung.
- **Validasi input**:
  - **Nama**: hanya huruf, spasi, titik, apostrof, dan strip; maksimal 50 karakter.
  - **NIM**: hanya angka; maksimal 15 digit; tidak boleh kosong dan tidak boleh ganda.
  - **Nilai (Tugas, UTS, UAS)**: hanya angka 0–100 dengan maksimal 2 desimal (titik atau koma).
  - Karakter yang tidak sesuai langsung ditolak saat diketik maupun ditempel, dan penghitung karakter tampil di kolom nama dan NIM.
- **Data mahasiswa**: tabel dengan pencarian nama atau NIM, filter grade A–E, dan pengurutan kolom.
- **Edit dan hapus data**:
  - **Edit**: pilih satu baris lalu klik *Edit*, klik dua kali pada baris, tekan `F2`, atau klik kanan lalu *Edit data*. Formulir terisi data lama dan memakai aturan validasi yang sama dengan tambah data.
  - **Hapus**: pilih satu atau beberapa baris (`Ctrl`/`Shift` + klik) lalu klik *Hapus* atau tekan `Delete`.
  - **Hapus semua**: menghapus seluruh data mahasiswa.
  - Setiap penghapusan meminta konfirmasi (tombol bawaan adalah *Batal*), dan tombol aksi otomatis nonaktif bila tidak ada baris yang sesuai.
- **Rekap kelas**: jumlah mahasiswa, rata-rata nilai akhir, rata-rata tiap komponen, serta nilai tertinggi dan terendah beserta namanya.
- **Perhitungan otomatis**: nilai akhir berbobot dan konversi grade A–E.
- **Antarmuka modern**: ikon vektor yang tajam di semua ukuran layar, kartu bersudut membulat, dan notifikasi singkat setelah data tersimpan.

## Rumus Nilai Akhir

```
Nilai Akhir = (30% x Tugas) + (35% x UTS) + (35% x UAS)
```

## Aturan Grade

| Grade | Rentang Nilai | Keterangan |
|:-----:|:-------------:|------------|
| A | 80 – 100 | Sangat baik |
| B | 70 – < 80 | Baik |
| C | 60 – < 70 | Cukup |
| D | 50 – < 60 | Kurang |
| E | < 50 | Sangat kurang |

## Struktur Proyek

```
SistemPenilaianMahasiswa/
├── Main.java                     # Antarmuka Swing: sidebar, dashboard, tabel, rekap, dialog
├── Mahasiswa.java                # Entitas, enkapsulasi, validasi, perhitungan nilai
├── Tema.java                     # Warna, font, dan komponen kustom (kartu, tombol, kolom, tabel)
├── Ikon.java                     # Ikon vektor dan ikon aplikasi (digambar dengan Java2D)
├── ikon.png                      # Ikon aplikasi 256 px
├── CATATAN_DATA_MAHASISWA.txt    # Data contoh dan panduan pengujian
└── tangkapan/                    # Tangkapan layar untuk dokumentasi
```

## Kebutuhan

JDK 8 atau lebih baru.

## Menjalankan

Buka terminal di folder proyek, lalu jalankan:

```bash
javac -encoding UTF-8 Mahasiswa.java Ikon.java Tema.java Main.java
java Main
```

## Catatan Penting

Data aplikasi disimpan sementara di memori. Data yang dimasukkan akan hilang ketika aplikasi ditutup. File `CATATAN_DATA_MAHASISWA.txt` hanya berfungsi sebagai dokumentasi dan panduan pengujian, tidak otomatis dimuat ke aplikasi.
