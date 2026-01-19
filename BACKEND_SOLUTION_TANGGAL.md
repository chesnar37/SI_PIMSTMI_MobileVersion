# Solusi Backend: Menambahkan Field Tanggal Peminjaman

Dokumen ini berisi panduan untuk menambahkan dukungan field `tanggal` di backend PHP.

## 📋 Deskripsi Perubahan

Aplikasi Android sekarang mengirim field `tanggal` dalam format `YYYY-MM-DD` (contoh: `2024-12-20`) ke endpoint `pinjam.php`.

## 🔧 Perubahan yang Diperlukan di Backend

### 1. Update Database Schema

Tambahkan kolom `tanggal` ke tabel peminjaman (jika belum ada):

```sql
-- Jika tabel belum memiliki kolom tanggal
ALTER TABLE peminjaman 
ADD COLUMN tanggal DATE NOT NULL AFTER nip;

-- Atau jika ingin nullable (opsional)
ALTER TABLE peminjaman 
ADD COLUMN tanggal DATE NULL AFTER nip;
```

**Catatan:** 
- Tipe data `DATE` cocok untuk format `YYYY-MM-DD`
- Posisikan kolom setelah `nip` atau sesuai struktur tabel Anda
- Jika sudah ada kolom `tanggal`, skip langkah ini

### 2. Update File `pinjam.php`

Modifikasi file backend untuk menerima dan menyimpan field `tanggal`:

#### Sebelum:
```php
<?php
// Contoh struktur sebelum
$nim = $_POST['nim'] ?? '';
$nama_dosen_pengampu = $_POST['nama_dosen_pengampu'] ?? '';
$mata_kuliah = $_POST['mata_kuliah'] ?? '';
$nip = $_POST['nip'] ?? '';
$waktu_pinjam = $_POST['waktu_pinjam'] ?? '';
$waktu_kembali = $_POST['waktu_kembali'] ?? '';
```

#### Sesudah:
```php
<?php
// Tambahkan baris ini untuk menerima field tanggal
$tanggal = $_POST['tanggal'] ?? '';
// atau jika menggunakan JSON (dari @Body request)
// $data = json_decode(file_get_contents('php://input'), true);
// $tanggal = $data['tanggal'] ?? '';

// Validasi format tanggal (opsional tapi disarankan)
if (!empty($tanggal) && !preg_match('/^\d{4}-\d{2}-\d{2}$/', $tanggal)) {
    echo json_encode([
        'status' => false,
        'message' => 'Format tanggal tidak valid. Gunakan format YYYY-MM-DD'
    ]);
    exit;
}
```

### 3. Update Query INSERT

Tambahkan field `tanggal` ke query INSERT:

#### Jika menggunakan Prepared Statement (Disarankan):
```php
$stmt = $conn->prepare("
    INSERT INTO peminjaman (
        nim, 
        nama_dosen_pengampu, 
        mata_kuliah, 
        nip, 
        tanggal,
        waktu_pinjam, 
        waktu_kembali
    ) VALUES (?, ?, ?, ?, ?, ?, ?)
");

$stmt->bind_param(
    "sssssss",  // 7 string parameters
    $nim,
    $nama_dosen_pengampu,
    $mata_kuliah,
    $nip,
    $tanggal,  // Tambahkan ini
    $waktu_pinjam,
    $waktu_kembali
);
```

#### Jika menggunakan Query Manual:
```php
$sql = "INSERT INTO peminjaman (
    nim, 
    nama_dosen_pengampu, 
    mata_kuliah, 
    nip, 
    tanggal,
    waktu_pinjam, 
    waktu_kembali
) VALUES (
    '" . mysqli_real_escape_string($conn, $nim) . "',
    '" . mysqli_real_escape_string($conn, $nama_dosen_pengampu) . "',
    '" . mysqli_real_escape_string($conn, $mata_kuliah) . "',
    '" . mysqli_real_escape_string($conn, $nip) . "',
    '" . mysqli_real_escape_string($conn, $tanggal) . "',
    '" . mysqli_real_escape_string($conn, $waktu_pinjam) . "',
    '" . mysqli_real_escape_string($conn, $waktu_kembali) . "'
)";
```

### 4. Contoh File `pinjam.php` Lengkap (Menggunakan JSON)

```php
<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

require_once 'config/database.php'; // Sesuaikan path Anda

// Mendapatkan data dari body request (JSON)
$data = json_decode(file_get_contents('php://input'), true);

if (!$data) {
    echo json_encode([
        'status' => false,
        'message' => 'Data tidak valid'
    ]);
    exit;
}

// Extract data
$nim = $data['nim'] ?? '';
$nama_dosen_pengampu = $data['nama_dosen_pengampu'] ?? '';
$mata_kuliah = $data['mata_kuliah'] ?? '';
$nip = $data['nip'] ?? '';
$tanggal = $data['tanggal'] ?? '';  // BARU
$waktu_pinjam = $data['waktu_pinjam'] ?? '';
$waktu_kembali = $data['waktu_kembali'] ?? '';
$tools = $data['tools'] ?? [];

// Validasi input
if (empty($nim) || empty($tanggal) || empty($waktu_pinjam) || empty($waktu_kembali)) {
    echo json_encode([
        'status' => false,
        'message' => 'Field wajib tidak boleh kosong'
    ]);
    exit;
}

// Validasi format tanggal
if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $tanggal)) {
    echo json_encode([
        'status' => false,
        'message' => 'Format tanggal tidak valid. Gunakan format YYYY-MM-DD'
    ]);
    exit;
}

// Insert data peminjaman
$stmt = $conn->prepare("
    INSERT INTO peminjaman (
        nim, 
        nama_dosen_pengampu, 
        mata_kuliah, 
        nip, 
        tanggal,
        waktu_pinjam, 
        waktu_kembali,
        created_at
    ) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())
");

$stmt->bind_param(
    "sssssss",
    $nim,
    $nama_dosen_pengampu,
    $mata_kuliah,
    $nip,
    $tanggal,
    $waktu_pinjam,
    $waktu_kembali
);

if ($stmt->execute()) {
    $peminjaman_id = $conn->insert_id;
    
    // Insert tools
    if (!empty($tools)) {
        $toolStmt = $conn->prepare("
            INSERT INTO peminjaman_tools (
                peminjaman_id, 
                nomor_alat, 
                qty
            ) VALUES (?, ?, ?)
        ");
        
        foreach ($tools as $tool) {
            $toolStmt->bind_param("isi", 
                $peminjaman_id,
                $tool['nomor_alat'],
                $tool['qty']
            );
            $toolStmt->execute();
        }
        $toolStmt->close();
    }
    
    echo json_encode([
        'status' => true,
        'message' => 'Peminjaman berhasil disimpan',
        'data' => [
            'id' => $peminjaman_id,
            'no_pinjam' => 'PINJAM-' . str_pad($peminjaman_id, 6, '0', STR_PAD_LEFT),
            'nim' => $nim,
            'status' => 'pending'
        ]
    ]);
} else {
    echo json_encode([
        'status' => false,
        'message' => 'Gagal menyimpan peminjaman: ' . $conn->error
    ]);
}

$stmt->close();
$conn->close();
?>
```

### 5. Update Query SELECT (Jika perlu menampilkan tanggal)

Jika Anda perlu menampilkan tanggal saat mengambil data peminjaman:

```php
$sql = "SELECT 
    id,
    nim,
    nama_dosen_pengampu,
    mata_kuliah,
    nip,
    tanggal,  -- Tambahkan ini
    waktu_pinjam,
    waktu_kembali,
    status,
    created_at
FROM peminjaman 
WHERE nim = ?";
```

## 📝 Format Data yang Dikirim dari Android

Android mengirim data dalam format JSON:

```json
{
    "nim": "123456789",
    "nama_dosen_pengampu": "Dr. John Doe",
    "mata_kuliah": "Pemrograman Mobile",
    "nip": "PLP001",
    "tanggal": "2024-12-20",
    "waktu_pinjam": "2024-12-20 08:00:00",
    "waktu_kembali": "2024-12-20 10:00:00",
    "tools": [
        {
            "nomor_alat": "ALAT001",
            "qty": 2
        }
    ]
}
```

## ⚠️ Catatan Penting

1. **Format Tanggal**: Android mengirim tanggal dalam format `YYYY-MM-DD` (ISO 8601)
2. **Validasi**: Disarankan untuk memvalidasi format tanggal di backend
3. **Database**: Pastikan kolom `tanggal` menggunakan tipe data `DATE` atau `DATETIME`
4. **Backward Compatibility**: Jika database lama belum memiliki kolom `tanggal`, buat nullable atau beri nilai default

## 🔍 Testing

Setelah update backend, test dengan:

1. **Cek Database**: Pastikan kolom `tanggal` sudah ada
2. **Test API**: Kirim request dengan field `tanggal`
3. **Verifikasi Data**: Pastikan data `tanggal` tersimpan dengan benar di database

## 📞 Troubleshooting

### Error: "Unknown column 'tanggal' in 'field list'"
**Solusi**: Jalankan query ALTER TABLE untuk menambahkan kolom `tanggal`

### Error: "Incorrect date value"
**Solusi**: Pastikan format tanggal yang diterima adalah `YYYY-MM-DD`

### Field tanggal tidak tersimpan
**Solusi**: 
- Pastikan query INSERT sudah termasuk kolom `tanggal`
- Cek apakah parameter binding sudah benar
- Pastikan nama field di database sama dengan yang di query

---

**Last Updated**: 2024-12-20
**Author**: Android Development Team

