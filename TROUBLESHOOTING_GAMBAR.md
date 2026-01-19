# Troubleshooting: Masalah Gambar Tidak Tampil (Error 404)

## 🔍 Masalah
Gambar tidak tampil dengan error `HTTP 404 Not Found` meskipun folder `uploads` sudah ada di server.

## ✅ Langkah Troubleshooting

### 1. Periksa Struktur Folder di Server

Pastikan struktur folder di server sesuai dengan salah satu format berikut:

```
htdocs/
├── pim-api/
│   ├── uploads/
│   │   ├── bayblade.jpg
│   │   ├── yoyo.jpg
│   │   └── gunting.png
│   └── tools.php
```

**ATAU**

```
htdocs/
├── uploads/
│   ├── bayblade.jpg
│   ├── yoyo.jpg
│   └── gunting.png
└── pim-api/
    └── tools.php
```

### 2. Periksa Data di Database

Buka database dan periksa kolom `gambar_url` atau `gambar` di tabel alat:

```sql
SELECT nomor_alat, nama_alat, gambar_url FROM alat LIMIT 5;
```

**Kemungkinan format data di database:**

1. **Hanya nama file:**
   ```
   bayblade.jpg
   yoyo.jpg
   ```

2. **Dengan path relatif:**
   ```
   uploads/bayblade.jpg
   pim-api/uploads/bayblade.jpg
   ```

3. **Full URL:**
   ```
   http://192.168.1.12/pim-api/uploads/bayblade.jpg
   ```

### 3. Test URL Langsung di Browser

Coba akses langsung URL gambar di browser untuk memastikan file bisa diakses:

**Coba semua kemungkinan URL ini:**

```
http://192.168.1.12/pim-api/uploads/bayblade.jpg
http://192.168.1.12/uploads/bayblade.jpg
http://192.168.1.12/pim-api/images/bayblade.jpg
http://192.168.1.12/images/bayblade.jpg
```

**Jika salah satu berhasil**, catat URL yang benar dan sesuaikan di aplikasi atau database.

### 4. Periksa Permission Folder

Pastikan folder `uploads` memiliki permission yang benar (biasanya `755` atau `777`):

```bash
# Di server Linux
chmod 755 uploads/
chmod 644 uploads/*.jpg
chmod 644 uploads/*.png
```

### 5. Periksa .htaccess (jika menggunakan Apache)

Pastikan file `.htaccess` tidak memblokir akses ke folder `uploads`:

Buat file `.htaccess` di folder `uploads/` jika belum ada:

```apache
Options -Indexes
<FilesMatch "\.(jpg|jpeg|png|gif|webp)$">
    Order Allow,Deny
    Allow from all
</FilesMatch>
```

### 6. Periksa Nama File (Case Sensitive)

Di Linux, nama file **case-sensitive**. Pastikan nama file di database sama persis dengan nama file di server:

- ✅ `bayblade.jpg` ≠ `Bayblade.jpg`
- ✅ `yoyo.jpg` ≠ `YOYO.jpg`

### 7. Periksa Ekstensi File

Pastikan ekstensi file di database sesuai dengan file sebenarnya:

- ✅ `bayblade.jpg` ≠ `bayblade.png`
- ✅ `yoyo.jpg` ≠ `yoyo.JPG` (pada beberapa sistem)

### 8. Cek Log Aplikasi Android

Setelah menjalankan aplikasi, periksa Logcat untuk melihat:
- Format data gambar dari API (`Gambar RAW`)
- URL final yang dicoba (`Gambar FINAL`)
- Error detail jika gagal load

**Contoh log yang diharapkan:**

```
D/AlatAdapter: ===== ITEM 0 =====
D/AlatAdapter: Nama Alat   : Bayblade
D/AlatAdapter: Nomor Alat  : ALAT001
D/AlatAdapter: Gambar RAW  : 'uploads/bayblade.jpg'
D/AlatAdapter: Original gambar: 'uploads/bayblade.jpg'
D/AlatAdapter: Cleaned gambar: 'uploads/bayblade.jpg'
D/AlatAdapter: Base URL: 'http://192.168.1.12/pim-api/'
D/AlatAdapter: Path dengan direktori: http://192.168.1.12/pim-api/uploads/bayblade.jpg
D/AlatAdapter: Gambar FINAL: 'http://192.168.1.12/pim-api/uploads/bayblade.jpg'
```

### 9. Solusi: Update Path di Database

Jika path di database tidak sesuai dengan struktur folder sebenarnya, update dengan salah satu cara:

**Opsi A: Update ke format relatif sederhana (hanya nama file)**

```sql
UPDATE alat 
SET gambar_url = 'bayblade.jpg' 
WHERE nomor_alat = 'ALAT001';
```

**Opsi B: Update ke format dengan direktori**

```sql
UPDATE alat 
SET gambar_url = 'uploads/bayblade.jpg' 
WHERE nomor_alat = 'ALAT001';
```

**Opsi C: Update ke full URL (tidak disarankan, kurang fleksibel)**

```sql
UPDATE alat 
SET gambar_url = 'http://192.168.1.12/pim-api/uploads/bayblade.jpg' 
WHERE nomor_alat = 'ALAT001';
```

### 10. Solusi: Update PHP API (tools.php)

Jika path di database hanya nama file, pastikan API mengembalikan path yang benar:

```php
<?php
// tools.php
header('Content-Type: application/json');

require_once 'config/database.php';

$query = "SELECT 
    nomor_alat,
    nama_alat,
    kategori,
    stok,
    CONCAT('uploads/', gambar_url) as gambar_url  -- Tambahkan path 'uploads/'
FROM alat";

$result = mysqli_query($conn, $query);
$data = [];

while ($row = mysqli_fetch_assoc($result)) {
    $data[] = [
        'nomor_alat' => $row['nomor_alat'],
        'nama_alat' => $row['nama_alat'],
        'kategori' => $row['kategori'],
        'stok' => (int)$row['stok'],
        'gambar_url' => $row['gambar_url']
    ];
}

echo json_encode([
    'status' => true,
    'data' => $data
]);
?>
```

## 🎯 Checklist Cepat

- [ ] Folder `uploads` ada di lokasi yang benar
- [ ] File gambar ada di folder `uploads`
- [ ] Nama file di database sama dengan nama file sebenarnya (case-sensitive)
- [ ] Ekstensi file di database sesuai dengan file sebenarnya
- [ ] Permission folder `uploads` sudah benar (755 atau 777)
- [ ] File gambar bisa diakses langsung via browser
- [ ] Path di database sesuai dengan struktur folder
- [ ] API mengembalikan path yang benar

## 💡 Tips

1. **Selalu gunakan format relatif** (misalnya: `uploads/bayblade.jpg`) daripada full URL agar lebih fleksibel jika IP berubah.

2. **Standarisasi nama file** - Gunakan lowercase dan tanpa spasi:
   - ✅ `bayblade.jpg`
   - ❌ `Bayblade.jpg` atau `bay blade.jpg`

3. **Test di browser terlebih dahulu** sebelum testing di aplikasi untuk memastikan file bisa diakses.

4. **Gunakan logging** di aplikasi untuk melihat path yang sebenarnya dicoba.

---

**Jika masalah masih terjadi**, kirimkan:
- Struktur folder di server
- Contoh data dari database (kolom gambar_url)
- URL yang berhasil diakses via browser
- Log dari Logcat aplikasi








