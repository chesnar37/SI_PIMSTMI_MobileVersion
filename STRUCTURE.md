# Struktur Folder Aplikasi Android

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/projekpim/
│   │   │   ├── data/
│   │   │   │   ├── api/
│   │   │   │   │   ├── ApiService.kt          # Interface Retrofit untuk API calls
│   │   │   │   │   └── RetrofitClient.kt     # Konfigurasi Retrofit client
│   │   │   │   ├── model/
│   │   │   │   │   ├── User.kt               # Model untuk User dan Login
│   │   │   │   │   ├── Alat.kt               # Model untuk Alat Praktikum
│   │   │   │   │   ├── Keranjang.kt          # Model untuk Keranjang dan Peminjaman
│   │   │   │   │   └── Riwayat.kt            # Model untuk Riwayat Peminjaman
│   │   │   │   └── repository/
│   │   │   │       └── PimRepository.kt      # Repository pattern untuk data layer
│   │   │   ├── ui/
│   │   │   │   ├── adapter/
│   │   │   │   │   ├── AlatAdapter.kt        # Adapter untuk RecyclerView daftar alat
│   │   │   │   │   ├── KeranjangAdapter.kt   # Adapter untuk RecyclerView keranjang
│   │   │   │   │   └── RiwayatAdapter.kt    # Adapter untuk RecyclerView riwayat
│   │   │   │   ├── login/
│   │   │   │   │   ├── LoginActivity.kt      # Activity untuk halaman login
│   │   │   │   │   └── LoginViewModel.kt     # ViewModel untuk login
│   │   │   │   ├── beranda/
│   │   │   │   │   ├── BerandaActivity.kt    # Activity untuk halaman beranda
│   │   │   │   │   └── BerandaViewModel.kt   # ViewModel untuk beranda
│   │   │   │   ├── keranjang/
│   │   │   │   │   ├── KeranjangActivity.kt  # Activity untuk halaman keranjang
│   │   │   │   │   └── KeranjangViewModel.kt # ViewModel untuk keranjang
│   │   │   │   └── riwayat/
│   │   │   │       ├── RiwayatActivity.kt    # Activity untuk halaman riwayat
│   │   │   │       └── RiwayatViewModel.kt   # ViewModel untuk riwayat
│   │   │   ├── utils/
│   │   │   │   └── PreferencesManager.kt     # Utility untuk SharedPreferences
│   │   │   └── PimApplication.kt             # Application class
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_login.xml        # Layout untuk halaman login
│   │   │   │   ├── activity_beranda.xml       # Layout untuk halaman beranda
│   │   │   │   ├── activity_keranjang.xml     # Layout untuk halaman keranjang
│   │   │   │   ├── activity_riwayat.xml      # Layout untuk halaman riwayat
│   │   │   │   ├── item_alat.xml             # Layout item untuk RecyclerView alat
│   │   │   │   ├── item_keranjang.xml        # Layout item untuk RecyclerView keranjang
│   │   │   │   └── item_riwayat.xml          # Layout item untuk RecyclerView riwayat
│   │   │   ├── menu/
│   │   │   │   └── menu_beranda.xml          # Menu untuk toolbar beranda
│   │   │   └── values/
│   │   │       ├── strings.xml               # String resources
│   │   │       ├── colors.xml                # Color resources
│   │   │       └── themes.xml                # Theme resources
│   │   └── AndroidManifest.xml               # Android manifest
│   └── build.gradle.kts                      # Build configuration
```

## Arsitektur MVVM

Aplikasi menggunakan arsitektur MVVM (Model-View-ViewModel) dengan struktur berikut:

### Model Layer (`data/model/`)
- Data classes yang merepresentasikan struktur data dari API
- Semua model menggunakan `data class` Kotlin

### Repository Layer (`data/repository/`)
- `PimRepository`: Menyediakan akses ke data dari API
- Mengabstraksi sumber data dari ViewModel

### ViewModel Layer (`ui/*/ViewModel.kt`)
- Mengelola data UI dan logika bisnis
- Berkomunikasi dengan Repository untuk mendapatkan data
- Menyediakan LiveData untuk observasi oleh Activity

### View Layer (`ui/*/Activity.kt`)
- Activity dan Layout XML
- Mengobservasi ViewModel dan menampilkan data ke user
- Menangani interaksi user

### API Layer (`data/api/`)
- `ApiService`: Interface Retrofit untuk mendefinisikan endpoint API
- `RetrofitClient`: Singleton object untuk konfigurasi Retrofit

## Dependencies

- **Retrofit**: HTTP client untuk API calls
- **Gson**: JSON serialization/deserialization
- **Glide**: Image loading library
- **Material Components**: UI components
- **Lifecycle & ViewModel**: MVVM architecture components
- **RecyclerView**: Untuk menampilkan list data


















