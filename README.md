# KlikkoMarketplace

Aplikasi desktop **manajemen produk toko elektronik** berbasis **Java Swing** dan **JDBC** yang terhubung ke database **MySQL**. Aplikasi ini memungkinkan pengguna melihat, mencari, menambah, mengubah, dan menghapus data produk melalui antarmuka grafis yang modern.

![Java](https://img.shields.io/badge/Java-Swing-orange)
![Database](https://img.shields.io/badge/Database-MySQL-blue)
![JDBC](https://img.shields.io/badge/Connector-JDBC-green)

---

## Daftar Isi

- [Fitur](#fitur)
- [Teknologi](#teknologi)
- [Struktur Proyek](#struktur-proyek)
- [Struktur Database](#struktur-database)
- [Persiapan Database](#persiapan-database)
- [Cara Menjalankan](#cara-menjalankan)
- [Cara Penggunaan](#cara-penggunaan)
- [Konfigurasi Koneksi](#konfigurasi-koneksi)
- [Pemecahan Masalah](#pemecahan-masalah)
- [Rencana Pengembangan](#rencana-pengembangan)
- [Penulis](#penulis)

---

## Fitur

| Fitur | Keterangan |
|-------|------------|
| **Lihat data** | Daftar produk tampil dalam tabel dengan baris selang-seling agar mudah dibaca |
| **Tambah produk** | Input ID, nama, kategori, supplier, dan harga dengan validasi field kosong dan angka |
| **Update produk** | Pilih baris di tabel, ubah datanya, lalu simpan. ID produk dikunci agar tidak berubah |
| **Hapus produk** | Dilengkapi dialog konfirmasi sebelum data benar-benar dihapus |
| **Pencarian langsung** | Tabel terfilter otomatis saat mengetik (nama, ID, kategori, atau supplier) |
| **Format Rupiah** | Harga ditampilkan sebagai `Rp 10.000.000` dan rata kanan |
| **Urut kolom** | Klik header kolom untuk mengurutkan data |
| **Status bar** | Menampilkan jumlah total produk |
| **Keamanan query** | Menggunakan `PreparedStatement` sehingga aman dari SQL injection |

## Teknologi

- **Bahasa:** Java (JDK 17 atau lebih baru disarankan)
- **GUI:** Java Swing
- **Database:** MySQL / MariaDB
- **Konektor:** MySQL Connector/J (JDBC)
- **Editor yang dipakai:** Visual Studio Code

## Struktur Proyek

```
KlikkoMarketplace/
├── ProdukGUI.java      # Aplikasi utama (antarmuka + operasi CRUD)
├── TesKoneksi.java     # Program kecil untuk menguji koneksi database
└── README.md           # Dokumentasi proyek
```

Selain file di atas, letakkan juga file `mysql-connector-j-x.x.x.jar` di folder yang sama saat menjalankan aplikasi (lihat [Cara Menjalankan](#cara-menjalankan)).

## Struktur Database

- **Nama database:** `toko_elektronik`
- **Nama tabel:** `produk`

| Kolom | Tipe | Keterangan |
|-------|------|------------|
| `id_produk` | `VARCHAR(10)` | Primary key, contoh `PR001` |
| `nama_produk` | `VARCHAR(100)` | Nama produk |
| `id_kategori` | `VARCHAR(10)` | Kode kategori, contoh `KT001` |
| `id_supplier` | `VARCHAR(10)` | Kode supplier, contoh `SP001` |
| `harga` | `DECIMAL(12,2)` | Harga produk dalam Rupiah |

> Tipe kolom di atas adalah contoh. Sesuaikan dengan tabel yang Anda miliki. Hal yang penting: `id_produk`, `id_kategori`, dan `id_supplier` berupa **teks** (bukan angka), dan `harga` berupa **desimal**.

## Persiapan Database

Jalankan skrip SQL berikut di phpMyAdmin atau MySQL client untuk membuat database, tabel, dan data contoh:

```sql
CREATE DATABASE IF NOT EXISTS toko_elektronik;
USE toko_elektronik;

CREATE TABLE IF NOT EXISTS produk (
    id_produk   VARCHAR(10)   PRIMARY KEY,
    nama_produk VARCHAR(100)  NOT NULL,
    id_kategori VARCHAR(10)   NOT NULL,
    id_supplier VARCHAR(10)   NOT NULL,
    harga       DECIMAL(12,2) NOT NULL
);

INSERT INTO produk (id_produk, nama_produk, id_kategori, id_supplier, harga) VALUES
('PR001', 'Laptop ASUS VivoBook',   'KT001', 'SP001', 10000000.00),
('PR002', 'Laptop Lenovo IdeaPad',  'KT001', 'SP002',  6800000.00),
('PR003', 'Mouse Logitech M170',    'KT002', 'SP003',   125000.00),
('PR004', 'Keyboard Mechanical',    'KT002', 'SP003',   350000.00),
('PR005', 'Monitor Samsung 24 Inch','KT003', 'SP001',  1850000.00),
('PR006', 'Printer Epson L3210',    'KT004', 'SP002',  2200000.00),
('PR007', 'Flashdisk Sandisk 32GB', 'KT005', 'SP004',    75000.00),
('PR008', 'Harddisk Eksternal 1TB', 'KT005', 'SP004',   850000.00),
('PR009', 'Headset JBL',            'KT007', 'SP003',   275000.00),
('PR010', 'Webcam Logitech C270',   'KT003', 'SP001',   450000.00);
```

> Jika tabel `produk` Anda memakai foreign key ke tabel kategori dan supplier, pastikan data kategori dan supplier tersebut sudah ada sebelum menambah produk.

## Cara Menjalankan

### Prasyarat

1. **JDK** terpasang (cek dengan `java -version` dan `javac -version`, keduanya sebaiknya versi yang sama)
2. **MySQL** aktif (misalnya lewat XAMPP atau Laragon)
3. **MySQL Connector/J** (`.jar`), unduh dari situs resmi MySQL: https://dev.mysql.com/downloads/connector/j/
4. Database dan tabel sudah dibuat ([Persiapan Database](#persiapan-database))

### Langkah 1: Unduh proyek

```bash
git clone https://github.com/Miftahurrahman-byte/KlikkoMarketplace.git
cd KlikkoMarketplace
```

Letakkan file `mysql-connector-j-x.x.x.jar` ke folder ini.

### Langkah 2: Sesuaikan konfigurasi koneksi

Buka `ProdukGUI.java` dan cek tiga baris berikut (lihat [Konfigurasi Koneksi](#konfigurasi-koneksi)):

```java
private static final String URL  = "jdbc:mysql://localhost:3306/toko_elektronik";
private static final String USER = "root";
private static final String PASS = "";
```

### Langkah 3: Uji koneksi (opsional, disarankan)

**Windows (PowerShell):**

```powershell
javac TesKoneksi.java
java -cp ".;mysql-connector-j-x.x.x.jar" TesKoneksi
```

**macOS / Linux:**

```bash
javac TesKoneksi.java
java -cp ".:mysql-connector-j-x.x.x.jar" TesKoneksi
```

Jika berhasil, akan muncul `Koneksi berhasil!` diikuti daftar produk.

### Langkah 4: Jalankan aplikasi

**Windows (PowerShell):**

```powershell
javac ProdukGUI.java
java -cp ".;mysql-connector-j-x.x.x.jar" ProdukGUI
```

**macOS / Linux:**

```bash
javac ProdukGUI.java
java -cp ".:mysql-connector-j-x.x.x.jar" ProdukGUI
```

Ganti `x.x.x` dengan versi jar yang Anda miliki. Di PowerShell, bagian classpath **wajib diberi tanda kutip**.

### Menjalankan lewat VS Code

1. Buka folder proyek (`File > Open Folder`), pastikan folder yang dibuka adalah folder yang berisi file `.java`.
2. Di panel **Java Projects**, buka **Referenced Libraries**, klik tanda **+**, lalu pilih file `.jar` MySQL Connector.
3. Buka `ProdukGUI.java`, lalu klik tombol **Run** di pojok kanan atas.

Alternatif: tambahkan file `.vscode/settings.json`:

```json
{
  "java.project.referencedLibraries": [
    "mysql-connector-j-x.x.x.jar"
  ]
}
```

## Cara Penggunaan

| Aksi | Langkah |
|------|---------|
| **Menambah produk** | Isi semua field (ID Produk harus unik), lalu klik **Tambah** |
| **Mengubah produk** | Klik baris di tabel, ubah isi form, lalu klik **Update** |
| **Menghapus produk** | Klik baris di tabel, klik **Hapus**, lalu konfirmasi |
| **Mencari produk** | Ketik kata kunci pada kolom **Cari** di atas tabel |
| **Mengosongkan form** | Klik **Bersihkan** |
| **Memuat ulang data** | Klik **Refresh** |

## Konfigurasi Koneksi

| Konstanta | Nilai bawaan | Keterangan |
|-----------|--------------|------------|
| `URL` | `jdbc:mysql://localhost:3306/toko_elektronik` | Alamat server, port, dan nama database |
| `USER` | `root` | Username MySQL |
| `PASS` | `""` (kosong) | Password MySQL. Pastikan tidak ada spasi di dalam tanda kutip |

> **Catatan keamanan:** repository ini bersifat publik. Jangan menuliskan password database yang sebenarnya langsung di kode yang diunggah ke GitHub.

## Pemecahan Masalah

| Pesan error | Penyebab | Solusi |
|-------------|----------|--------|
| `Could not find or load main class ...` | Dijalankan dari folder yang salah, atau file belum dikompilasi | Buka terminal di folder yang berisi file `.java`, jalankan `javac` dulu |
| `UnsupportedClassVersionError` | Versi `javac` dan `java` berbeda | Samakan versi JDK, atau kompilasi dengan `javac --release 8` |
| `No suitable driver found` | File `.jar` belum masuk classpath | Tambahkan jar lewat `-cp`, atau lewat Referenced Libraries di VS Code |
| `Communications link failure` | MySQL belum aktif | Nyalakan MySQL di XAMPP/Laragon |
| `Unknown database '...'` | Nama database di `URL` tidak sesuai | Samakan dengan nama database di phpMyAdmin |
| `Access denied for user 'root'` | Username atau password salah | Periksa `USER` dan `PASS` |
| `Duplicate entry 'PRxxx'` | ID produk sudah ada | Gunakan ID yang belum dipakai |
| `Cannot add or update a child row` | Foreign key kategori atau supplier belum ada | Tambahkan data kategori atau supplier terlebih dahulu |

## Rencana Pengembangan

- [ ] Halaman terpisah untuk kategori dan supplier
- [ ] Tampilan nama kategori dan supplier (join tabel) pada daftar produk
- [ ] Ekspor data ke CSV atau PDF
- [ ] Fitur login pengguna
- [ ] Pengaturan koneksi lewat file konfigurasi

## Penulis

**Miftahurrahman**
GitHub: [@Miftahurrahman-byte](https://github.com/Miftahurrahman-byte)

Proyek ini dibuat sebagai bagian dari pembelajaran Pemrograman Berorientasi Objek (PBO) dan basis data.
