# Contoh JSON Response dari Server PHP

Dokumen ini berisi contoh format JSON yang harus dikembalikan oleh API server PHP.

## 1. Login API

**Endpoint:** `POST /login.php`

**Request Body:**
```json
{
  "nim": "1234567890",
  "tanggal_lahir": "2000-01-15"
}
```

**Response Success:**
```json
{
  "success": true,
  "message": "Login berhasil",
  "data": {
    "nim": "1234567890",
    "nama": "John Doe",
    "tanggal_lahir": "2000-01-15"
  }
}
```

**Response Error:**
```json
{
  "success": false,
  "message": "NIM atau tanggal lahir salah",
  "data": null
}
```

## 2. Get Alat API

**Endpoint:** `GET /alat.php`

**Response Success:**
```json
{
  "success": true,
  "message": "Data berhasil diambil",
  "data": [
    {
      "id": 1,
      "nama": "Multimeter Digital",
      "gambar": "http://192.168.1.100/pim-api/images/multimeter.jpg",
      "stok": 10,
      "deskripsi": "Alat untuk mengukur tegangan, arus, dan resistansi"
    },
    {
      "id": 2,
      "nama": "Oscilloscope",
      "gambar": "http://192.168.1.100/pim-api/images/oscilloscope.jpg",
      "stok": 5,
      "deskripsi": "Alat untuk melihat bentuk gelombang sinyal"
    },
    {
      "id": 3,
      "nama": "Power Supply",
      "gambar": "http://192.168.1.100/pim-api/images/power_supply.jpg",
      "stok": 8,
      "deskripsi": "Sumber tegangan DC yang dapat diatur"
    }
  ]
}
```

**Response Error:**
```json
{
  "success": false,
  "message": "Gagal memuat data alat",
  "data": []
}
```

## 3. Create Peminjaman API

**Endpoint:** `POST /peminjaman.php`

**Request Body:**
```json
{
  "nim": "1234567890",
  "items": [
    {
      "alat_id": 1,
      "qty": 2
    },
    {
      "alat_id": 2,
      "qty": 1
    }
  ]
}
```

**Response Success:**
```json
{
  "success": true,
  "message": "Peminjaman berhasil dibuat",
  "data": {
    "id": 100,
    "nim": "1234567890",
    "status": "menunggu persetujuan",
    "tanggal_pinjam": "2024-01-15 10:30:00",
    "items": [
      {
        "id": 1,
        "alat_id": 1,
        "nama_alat": "Multimeter Digital",
        "qty": 2
      },
      {
        "id": 2,
        "alat_id": 2,
        "nama_alat": "Oscilloscope",
        "qty": 1
      }
    ]
  }
}
```

**Response Error:**
```json
{
  "success": false,
  "message": "Stok tidak mencukupi",
  "data": null
}
```

## 4. Get Riwayat API

**Endpoint:** `GET /riwayat.php?nim=1234567890`

**Response Success:**
```json
{
  "success": true,
  "message": "Data berhasil diambil",
  "data": [
    {
      "id": 100,
      "nim": "1234567890",
      "status": "telah meminjam",
      "tanggal_pinjam": "2024-01-15 10:30:00",
      "tanggal_kembali": "2024-01-20 14:00:00",
      "items": [
        {
          "id": 1,
          "alat_id": 1,
          "nama_alat": "Multimeter Digital",
          "qty": 2
        }
      ]
    },
    {
      "id": 99,
      "nim": "1234567890",
      "status": "menunggu persetujuan",
      "tanggal_pinjam": "2024-01-14 09:00:00",
      "tanggal_kembali": null,
      "items": [
        {
          "id": 2,
          "alat_id": 2,
          "nama_alat": "Oscilloscope",
          "qty": 1
        }
      ]
    }
  ]
}
```

**Response Error:**
```json
{
  "success": false,
  "message": "Gagal memuat riwayat",
  "data": []
}
```

## Catatan Penting

1. **Base URL:** Ganti `BASE_URL` di file `RetrofitClient.kt` sesuai dengan URL server Anda
   - Untuk emulator Android: `http://10.0.2.2/pim-api/`
   - Untuk device fisik: `http://192.168.x.x/pim-api/` (sesuaikan dengan IP server)

2. **CORS:** Pastikan server PHP mengizinkan request dari Android dengan header:
   ```php
   header("Access-Control-Allow-Origin: *");
   header("Content-Type: application/json");
   ```

3. **Content-Type:** Semua response harus menggunakan `Content-Type: application/json`

4. **Error Handling:** Server harus selalu mengembalikan format JSON yang konsisten, bahkan untuk error


















