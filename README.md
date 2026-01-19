# Sistem Informasi Peminjaman Alat Praktikum Sektor PIM

Aplikasi Android berbasis Kotlin untuk sistem peminjaman alat praktikum di STMI (Sektor PIM - Proses Industri Manufaktur).

## Fitur

1. **Login** - Login menggunakan NIM dan Tanggal Lahir
2. **Halaman Beranda** - Tampilan daftar alat praktikum dengan style e-commerce
3. **Keranjang** - Menyimpan dan mengelola alat yang dipilih
4. **Proses Peminjaman** - Mengirim permintaan peminjaman ke server
5. **Riwayat Peminjaman** - Melihat daftar peminjaman yang telah dilakukan

## Teknologi yang Digunakan

- **Kotlin** - Bahasa pemrograman utama
- **Retrofit** - HTTP client untuk komunikasi dengan API
- **RecyclerView** - Untuk menampilkan daftar data
- **MVVM Architecture** - ViewModel + Repository pattern
- **SharedPreferences** - Untuk menyimpan session user
- **Glide** - Untuk loading gambar
- **Material Design Components** - UI components

## Struktur Project

```
app/src/main/java/com/example/projekpim/
├── data/
│   ├── api/              # Retrofit API service
│   ├── model/            # Data models
│   └── repository/        # Repository layer
├── ui/
│   ├── adapter/          # RecyclerView adapters
│   ├── login/            # Login screen
│   ├── beranda/          # Home screen
│   ├── keranjang/        # Cart screen
│   └── riwayat/          # History screen
└── utils/                # Utility classes
```

Lihat [STRUCTURE.md](STRUCTURE.md) untuk detail lengkap struktur folder.

## Konfigurasi

### 1. Update Base URL API

Edit file `app/src/main/java/com/example/projekpim/data/api/RetrofitClient.kt`:

```kotlin
private const val BASE_URL = "http://YOUR_SERVER_IP/pim-api/"
```

**Catatan:**
- Untuk emulator Android: gunakan `http://10.0.2.2/pim-api/`
- Untuk device fisik: gunakan IP server lokal Anda, contoh: `http://192.168.1.100/pim-api/`

### 2. Internet Permission

Pastikan file `AndroidManifest.xml` sudah memiliki permission internet (sudah termasuk).

### 3. Backend API

Pastikan backend PHP Anda mengembalikan response dalam format JSON sesuai dengan contoh di [API_EXAMPLES.md](API_EXAMPLES.md).

## Cara Menjalankan

1. Clone atau download project ini
2. Buka project di Android Studio
3. Update `BASE_URL` di `RetrofitClient.kt` sesuai dengan server Anda
4. Pastikan backend PHP sudah berjalan
5. Build dan run aplikasi

## Format API Response

Lihat file [API_EXAMPLES.md](API_EXAMPLES.md) untuk contoh format JSON response yang diperlukan dari server.

### Endpoint yang Diperlukan:

1. `POST /login.php` - Login user
2. `GET /alat.php` - Mendapatkan daftar alat
3. `POST /peminjaman.php` - Membuat peminjaman baru
4. `GET /riwayat.php?nim=xxx` - Mendapatkan riwayat peminjaman

## Arsitektur MVVM

Aplikasi menggunakan arsitektur MVVM dengan struktur berikut:

- **Model**: Data classes untuk representasi data
- **Repository**: Layer untuk mengakses data dari API
- **ViewModel**: Mengelola UI state dan logika bisnis
- **View**: Activity dan Layout XML

## Session Management

Aplikasi menggunakan `SharedPreferences` untuk menyimpan session user setelah login. Session akan tetap tersimpan sampai user melakukan logout.

## Migrasi ke Laravel

Aplikasi ini dirancang agar mudah dimigrasi ke Laravel. Yang perlu dilakukan:

1. Pastikan endpoint API tetap sama
2. Pastikan format JSON response tetap sama
3. Update `BASE_URL` jika diperlukan
4. Tidak ada perubahan pada kode Android

## Requirements

- Android Studio Hedgehog atau lebih baru
- Min SDK: 24 (Android 7.0)
- Target SDK: 36
- Kotlin 2.0+

## Dependencies

Semua dependencies sudah dikonfigurasi di `app/build.gradle.kts`:

- Retrofit 2.9.0
- Gson Converter 2.9.0
- Glide 4.16.0
- Material Components 1.11.0
- Lifecycle & ViewModel 2.7.0

## Catatan Penting

1. **Tidak menggunakan Firebase** - Aplikasi ini menggunakan REST API lokal
2. **Full Online** - Tidak ada mode offline/SQLite
3. **User Only** - Aplikasi ini hanya untuk user (peminjam), admin menggunakan aplikasi desktop/web terpisah

## Troubleshooting

### Error: "Unable to resolve host"
- Pastikan `BASE_URL` sudah benar
- Pastikan device/emulator terhubung ke jaringan yang sama dengan server
- Untuk emulator, gunakan `10.0.2.2` sebagai IP localhost

### Error: "CLEARTEXT communication not permitted"
- Pastikan `android:usesCleartextTraffic="true"` ada di AndroidManifest.xml (sudah termasuk)

### API tidak terhubung
- Pastikan server PHP sudah berjalan
- Pastikan server mengizinkan CORS dengan header yang sesuai
- Cek log di Logcat untuk detail error

## Kontribusi

Silakan buat issue atau pull request jika ada perbaikan atau fitur baru.

## Lisensi

Project ini dibuat untuk keperluan akademik di STMI.


















