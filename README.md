<div align="center">

<img src="p/ikon.png" alt="Ikon Sistem Penilaian Mahasiswa" width="110">

# Sistem Penilaian Mahasiswa

**Aplikasi desktop berbasis Java Swing untuk mengelola dan merekap nilai mahasiswa.**

Kelompok 6 · Fakultas MIPA · Universitas Syiah Kuala

![Java](https://img.shields.io/badge/Java-8%2B-orange) ![GUI](https://img.shields.io/badge/GUI-Swing-blue) ![Status](https://img.shields.io/badge/Data-In--memory-lightgrey)

</div>

---

## Daftar Isi

- [Anggota Kelompok](#anggota-kelompok)
- [Tentang Aplikasi](#tentang-aplikasi)
- [Tampilan](#tampilan)
- [Fitur](#fitur)
- [Panduan Penggunaan](#panduan-penggunaan)
- [Aturan Pengisian Data](#aturan-pengisian-data)
- [Rumus Nilai Akhir](#rumus-nilai-akhir)
- [Aturan Grade](#aturan-grade)
- [Struktur Proyek](#struktur-proyek)
- [Kebutuhan dan Cara Menjalankan](#kebutuhan-dan-cara-menjalankan)
- [Catatan Penting](#catatan-penting)

## Anggota Kelompok

| No | Nama | NIM |
|----|------|-----|
| 1 | Al Aul Tsaqif | 250810701100034 |
| 2 | M Farras Munawwir | 250810701100004 |
| 3 | Imam Assadiq | 250810701100079 |
| 4 | Syella Zikra Arifa | 250810701100014 |

## Tentang Aplikasi

Sistem Penilaian Mahasiswa membantu dosen atau asisten mencatat nilai tugas, UTS, dan UAS, menghitung nilai akhir berbobot, menentukan grade, serta melihat ringkasan kelas dalam satu tampilan yang rapi. Data dapat ditambah, diubah, dan dihapus langsung dari aplikasi.

## Tampilan

| Dashboard | Data Mahasiswa |
|:---:|:---:|
| ![Dashboard](p/tangkapan/tangkapan/dashboard.png) | ![Data Mahasiswa](p/tangkapan/tangkapan/data-mahasiswa.png) |

| Rekap Kelas | Tambah Mahasiswa |
|:---:|:---:|
| ![Rekap Kelas](p/tangkapan/tangkapan/rekap-kelas.png) | ![Tambah Mahasiswa](p/tangkapan/tangkapan/tambah-mahasiswa.png) |

---

| Fitur | Keterangan |
|-------|------------|
| **Dashboard** | Kartu statistik (total mahasiswa, rata-rata, nilai tertinggi dan terendah), grafik distribusi grade, dan lima peringkat teratas. |
| **Tambah mahasiswa** | Formulir dengan pratinjau nilai akhir dan grade secara langsung. |
| **Edit data** | Mengubah nama, NIM, atau nilai mahasiswa yang sudah tersimpan. |
| **Hapus data** | Menghapus satu atau beberapa mahasiswa sekaligus, atau seluruh data, dengan konfirmasi. |
| **Validasi input** | Kolom hanya menerima karakter yang sesuai dan dibatasi panjangnya (lihat [aturan pengisian data](#aturan-pengisian-data)). |
| **Data mahasiswa** | Tabel dengan pencarian nama atau NIM, filter grade A–E, dan pengurutan kolom. |
| **Rekap kelas** | Jumlah mahasiswa, rata-rata nilai akhir, rata-rata tiap komponen, serta nilai tertinggi dan terendah beserta namanya. |
| **Perhitungan otomatis** | Nilai akhir berbobot dan konversi grade A–E. |
| **Antarmuka modern** | Ikon vektor yang tajam di semua ukuran layar, kartu bersudut membulat, dan notifikasi singkat setelah data berubah. |

## Panduan Penggunaan

### Menambah mahasiswa

1. Klik **Tambah Mahasiswa** (di sidebar atau di pojok kanan atas halaman Data Mahasiswa).
2. Isi nama, NIM, serta nilai Tugas, UTS, dan UAS. Pratinjau nilai akhir dan grade muncul otomatis.
3. Klik **Simpan Data**. Jika ada isian yang tidak valid, pesan kesalahan tampil di atas tombol.

### Mengedit data

Buka menu **Data Mahasiswa**, lalu pilih satu baris dan lakukan salah satu cara berikut:

- klik tombol **Edit**,
- klik dua kali pada baris,
- tekan `F2`, atau
- klik kanan pada baris lalu pilih **Edit data**.

Formulir terbuka dengan data lama. Ubah isian yang perlu, lalu klik **Simpan Perubahan**. NIM boleh dibiarkan sama, tetapi tidak boleh sama dengan NIM mahasiswa lain.

### Menghapus data

- **Hapus satu atau beberapa baris**: pilih baris (tahan `Ctrl` atau `Shift` untuk memilih banyak), lalu klik **Hapus** atau tekan `Delete`. Pada pencarian atau filter yang aktif, hanya baris yang terlihat yang ikut terhapus.
- **Hapus semua**: klik **Hapus Semua** untuk mengosongkan seluruh data.

Setiap penghapusan meminta konfirmasi, dan tombol bawaan (`Enter`) adalah **Batal** agar data tidak terhapus secara tidak sengaja. Penghapusan tidak dapat dibatalkan.

### Mencari dan menyaring

- Ketik nama atau NIM pada kolom pencarian.
- Klik chip grade (**A** sampai **E**) untuk menampilkan grade tertentu, atau **Semua** untuk menampilkan semuanya.
- Klik judul kolom untuk mengurutkan.

### Pintasan keyboard

| Tombol | Fungsi |
|:------:|--------|
| `F2` | Edit baris terpilih |
| `Delete` | Hapus baris terpilih |
| `Ctrl` / `Shift` + klik | Memilih beberapa baris |
| `Enter` | Menjalankan tombol bawaan dialog |
| `Esc` | Menutup dialog |

## Aturan Pengisian Data

Karakter yang tidak sesuai langsung ditolak saat diketik maupun saat ditempel (*paste*). Kolom nama, NIM, dan pencarian menampilkan penghitung karakter, misalnya `12/50`, yang berubah merah saat penuh.

| Kolom | Karakter yang diizinkan | Batas |
|-------|-------------------------|-------|
| **Nama** | Huruf, spasi, titik, apostrof, dan strip | Maksimal 50 karakter; tidak boleh diawali spasi atau berspasi ganda |
| **NIM** | Hanya angka (0–9) | Maksimal 15 digit; tidak boleh kosong; tidak boleh sama dengan NIM lain |
| **Tugas, UTS, UAS** | Angka dengan titik atau koma desimal | Nilai 0–100; maksimal 2 desimal |
| **Pencarian** | Bebas | Maksimal 50 karakter |

Aturan yang sama diperiksa ulang di kelas `Mahasiswa`, sehingga data yang tidak sah tetap ditolak walaupun berasal dari jalur lain.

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

Program untuk mengelola data mahasiswa, **menghitung nilai akhir berbobot** secara otomatis, dan **mengonversinya menjadi huruf mutu**. Data disimpan sementara di memori selama program berjalan.

Tersedia dalam **dua tampilan**: 🖥️ GUI (Swing) dan ⌨️ konsol.

## ✨ Fitur

| Ikon | Fitur | Keterangan |
|:---:|---|---|
| ➕ | Tambah mahasiswa | Nama, NIM, nilai tugas, UTS, dan UAS |
| ✅ | Validasi input | Nilai harus 0 sampai 100, NIM tidak boleh ganda |
| 🧮 | Hitung otomatis | Nilai akhir berbobot dan huruf mutu A sampai E |
| 📋 | Tabel daftar | Huruf mutu diberi warna agar mudah dibaca |
| 📊 | Rekap kelas | Jumlah, rata-rata, nilai tertinggi, dan terendah |
| 🗑️ | Hapus data | Hapus baris terpilih (versi GUI) |

## 🧠 Konsep OOP yang Diterapkan

- 🧱 **Class & Object**: `Mahasiswa` sebagai cetak biru data
- 🔒 **Encapsulation**: atribut `private`, akses lewat getter dan setter
- 🏗️ **Constructor**: atribut langsung terisi saat objek dibuat
- ⚙️ **Method**: `hitungNilaiAkhir()` dan `hitungGrade()`

## 📁 Struktur Proyek

```
SistemPenilaianMahasiswa/
├── Main.java                     # Antarmuka Swing: sidebar, dashboard, tabel, rekap, dialog tambah/edit/hapus
├── Mahasiswa.java                # Entitas, enkapsulasi, validasi, perhitungan nilai
├── Tema.java                     # Warna, font, dan komponen kustom (kartu, tombol, kolom berfilter, tabel)
├── Ikon.java                     # Ikon vektor dan ikon aplikasi (digambar dengan Java2D)
├── *.class                       # Hasil kompilasi (dapat dibuat ulang dengan javac)
├── ikon.png                      # Ikon aplikasi 256 px
├── CATATAN_DATA_MAHASISWA.txt    # Data contoh dan panduan pengujian
└── tangkapan/                    # Tangkapan layar untuk dokumentasi
```

## Kebutuhan dan Cara Menjalankan

**Kebutuhan:** JDK 8 atau lebih baru.

Buka terminal di folder proyek, lalu jalankan:

```bash
javac -encoding UTF-8 Mahasiswa.java Ikon.java Tema.java Main.java
java Main
```

Perintah `javac` perlu dijalankan ulang setiap kali file `.java` diubah.

## Catatan Penting

- Data aplikasi disimpan sementara di memori. Data yang dimasukkan, diubah, atau dihapus hanya berlaku selama aplikasi berjalan dan akan hilang ketika aplikasi ditutup.
- File `CATATAN_DATA_MAHASISWA.txt` hanya berfungsi sebagai dokumentasi dan panduan pengujian, tidak otomatis dimuat ke aplikasi. Gunakan datanya untuk mencoba fitur tambah, edit, dan hapus.
