# WearIQ POS — AI-Powered Clothing Store Point of Sale & Inventory

![Platform](https://img.shields.io/badge/Platform-Android%20(minSdk%2030%20%7C%20targetSdk%2037)-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20(Material%203)-4285F4?logo=jetpackcompose&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Node.js%20%2B%20Express%20%2B%20PostgreSQL-339933?logo=nodedotjs&logoColor=white)
![AI](https://img.shields.io/badge/AI%20Engine-Gemini%20%26%20OpenAI%20Failover-FF6B4A)

**WearIQ POS** adalah aplikasi Android native (100% Jetpack Compose) untuk manajemen **Point of Sale (Kasir)**, **Inventaris Varian Busana**, dan **Analisis Bisnis Berbasis Multi-Model AI** yang dirancang khusus untuk toko pakaian/butik dengan kontrol akses dua peran (**Owner** & **Kasir**).

> **Repositori Terkait:**
> - Aplikasi Android: [`rafiammar014/0027_WearIQPOS`](https://github.com/rafiammar014/0027_WearIQPOS.git)
> - Backend REST API (Node.js + PostgreSQL + Multi-Model AI): [https://github.com/rafiammar014/0027_API_WearIQPOS](https://github.com/rafiammar014/0027_API_WearIQPOS) (Port `8000`)

---

## 1. Informasi Proyek & Pengembang

| Atribut | Keterangan |
| :--- | :--- |
| **Nama Aplikasi** | WearIQ POS |
| **Pengembang** | Rafi Ammar Dinata |
| **NIM** | `20240140027` |
| **Program Studi** | Teknologi Informasi — Universitas Muhammadiyah Yogyakarta (PAM 2026) |
| **Application ID** | `com.example.finalproject` |
| **Minimum / Target SDK** | `minSdk = 30` (Android 11) · `compileSdk = 37` · `targetSdk = 37` |
| **Arsitektur** | MVVM (`Screen` + `ViewModel` + `WearIqRepository`) dengan `StateFlow` & `Channel`/`SharedFlow` |
| **Desain UI/UX** | 100% Jetpack Compose (Material 3) bergaya artistik **Uixiqbal** (*Twilight Navy*, *Sunset Coral*, *Glassmorphism*, *Scenic Header*, & *Micro-Interactions*) |

---

## 2. Fitur Utama & Matriks Hak Akses (RBAC)

Aplikasi menegakkan **Role-Based Access Control (RBAC)** pada **dua lapis**: penyembunyian menu/aksi & penjaga rute di `WearIqNavGraph` pada sisi Android, serta middleware `requireRole(['OWNER'])` (`403 Forbidden`) pada sisi backend Express.

### Matriks Hak Akses (`OWNER` vs `KASIR`)

| Fitur / Modul | `OWNER` | `KASIR` |
| :--- | :---: | :---: |
| **Autentikasi (Login, Register & Refresh JWT)** | Ya | Ya |
| **Dashboard Omzet & Ringkasan Harian** | Penuh (Seluruh Toko) | Terbatas (tanpa AI Banner & Akses Khusus Owner) |
| **Kasir / Point of Sale (`PosScreen` & `CartCheckoutBottomSheet`)** | Penuh | Penuh |
| **Riwayat Transaksi & Struk Digital (PDF & TXT)** | Penuh + Pembatalan Atomik | Lihat, Cari, Edit Catatan & Cetak Struk |
| **Katalog Produk & Varian (CRUDS + Foto Lokal JPG/PNG)** | Penuh + Harga Modal & Margin | Lihat & Cari (`harga_modal` tersembunyi) |
| **Manajemen Kategori Busana (CRUDS)** | Penuh | Hanya Lihat |
| **Manajemen Restock Cepat (`RestockScreen` & `RestockDialog`)** | Penuh + Tambah Stok Atomik | Hanya Pantau Status Stok |
| **WearIQ AI Insights (Multi-Model AI: Gemini 1/2 & OpenAI)** | Penuh (Generate, Edit Catatan, Hapus) | Diblokir (Tab tersembunyi & `403`) |
| **Ekspor & Arsip Laporan Penjualan Lokal (CSV)** | Penuh (Ekspor & Tabel 10 Kolom) | Diblokir (Menu tersembunyi & `403`) |
| **Manajemen Staf & Pengguna (CRUDS + Soft Delete)** | Penuh | Diblokir (Menu tersembunyi & `403`) |

### Ringkasan 5 Fitur CRUDS & Penyimpanan Lokal
1. **CRUDS Users (`UserManagementScreen`):** Kelola akun staf & owner, filter peran, aktivasi/nonaktif (`is_active`), proteksi edit/hapus akun sendiri (`400`), serta *soft delete* bila memiliki riwayat transaksi/AI.
2. **CRUDS Categories (`CategoryManagerSheet`):** Kelola kategori busana beserta agregasi `total_produk`, serta proteksi `409 Conflict` bila kategori masih memiliki produk aktif.
3. **CRUDS Product Variants & Restock (`CatalogScreen`, `ProductFormSheet`, `RestockScreen`, `RestockDialog`):** Kelola varian SKU (`XS`–`XXL`), warna, *live profit margin preview*, foto lokal terkompres (`JPG`/`PNG`), *animated stock progress bar*, dan restock cepat dengan *live final stock preview*.
4. **CRUDS Transactions (`PosScreen`, `CartCheckoutBottomSheet`, `TransactionHistoryScreen`, `ReceiptScreen`):** Checkout atomik (SQL Transaction + auto-potong stok + invoice `INV-YYYYMMDD-XXX`), ubah pelanggan/catatan, pembatalan pengembalian stok (`OWNER`), serta cetak/baca struk lokal **PDF & TXT**.
5. **CRUDS AI Insights (`AiInsightScreen`):** Analisis data 30 hari terakhir (`RESTOCK_PREDICTION`, `BESTSELLER_TREND`, `REVENUE_SUMMARY`) melalui **Auto-Failover Multi-Model AI** (`GEMINI_1` -> `GEMINI_2` -> `OPENAI`) dengan `readTimeout(50s)`.
6. **Penyimpanan File Lokal (`FileStorageHelper` di `Context.filesDir`):**
   - `product_images/` — Foto katalog produk (`JPG` / `PNG`) dibaca melalui Coil dengan *placeholder fallback*.
   - `receipts/` — Struk digital kasir dalam format `.pdf` (`PdfDocument`) & `.txt` lengkap dengan dialog arsip & pratinjau.
   - `reports/` — Ekspor & arsip pembacaan laporan penjualan `.csv` (RFC 4180) dengan pratinjau tabel 10 kolom di `CsvTableViewerSheet`.

---

## 3. Arsitektur, Tech Stack & Struktur Proyek

### Tech Stack
- **Android Core & UI:** Kotlin `2.2.10`, Jetpack Compose BOM `2026.02.01`, Material 3, Material Icons Extended, Navigation Compose `2.8.8`, Coil Compose `2.7.0`.
- **Networking & Auth:** Retrofit `2.11.0`, OkHttp `4.12.0` (`HostFallbackInterceptor`, `AuthInterceptor`, `TokenAuthenticator` dengan auto-refresh HTTP `401`), Gson `2.11.0`.
- **Local Persistence:** Jetpack DataStore Preferences `1.1.3` (`TokenManager`), Internal File Storage (`FileStorageHelper`) — **tanpa Room/SQLite dan tanpa XML layout**.
- **Backend & Database:** Node.js / Express.js REST API (`0027_API_WearIQPOS`), PostgreSQL (5 entitas relasional: `users`, `categories`, `product_variants`, `transactions` + `transaction_items`, `ai_insight_logs`), Google Gemini API & OpenAI API.

### Struktur Direktori Aplikasi Android
```text
app/src/main/java/com/example/finalproject/
├── MainActivity.kt
├── data/
│   ├── model/              # User, Category, ProductVariant, Transaction, AiInsight, DashboardSummary, CsvReport
│   ├── remote/             # ApiClient, HostFallbackInterceptor, AuthInterceptor, TokenAuthenticator, ApiService
│   └── repository/         # WearIqRepository (single source of truth ke REST API & TokenManager)
├── ui/
│   ├── components/         # AmbientBackground, UixiqbalScenicBackground, GlassCard, AnimatedControls, WearIqSnackbarHost
│   ├── navigation/         # Screen (10 rute), WearIqNavGraph (RBAC guard & Floating Bottom Dock)
│   ├── theme/              # Color, Theme, Type (Uixiqbal Twilight Navy & Sunset Coral)
│   └── screens/
│       ├── auth/           # AuthScreen, AuthViewModel
│       ├── dashboard/      # DashboardScreen, DashboardViewModel
│       ├── pos/            # PosScreen, PosViewModel, components/CartCheckoutBottomSheet
│       ├── catalog/        # CatalogScreen, CatalogViewModel, components/{ProductFormSheet, CategoryManagerSheet, RestockDialog}
│       ├── restock/        # RestockScreen, RestockViewModel
│       ├── transaction/    # TransactionHistoryScreen, TransactionHistoryViewModel
│       ├── receipt/        # ReceiptScreen (PDF & TXT generator + arsip)
│       ├── report/         # SalesReportScreen, SalesReportViewModel, components/CsvTableViewerSheet
│       ├── users/          # UserManagementScreen, UserManagementViewModel, components/UserFormSheet
│       └── ai_insight/     # AiInsightScreen, AiInsightViewModel
└── utils/                  # TokenManager, FileStorageHelper, CurrencyFormatter, DateFormatter
```

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **WearIQ POS** yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 / Pertemuan 9–10 (11 November 2026 - 14 November 2026)**
- **Inisialisasi & Setup Proyek** (`8a395e0`, `1ae399e`, `12a95d3`): Initial commit, konfigurasi dependensi Compose/Retrofit/Navigation/DataStore, pengaturan `deviceManager`, dan kerangka awal `AiInsightViewModel`.
- **Pondasi Data, Storage & Networking** (`11b844a`, `df40dbc`, `4bff624`): Pembuatan model data bisnis, `ApiClient` & interceptor autentikasi, `TokenManager` (DataStore), `FileStorageHelper`, `WearIqRepository`, serta kerangka navigasi dan layar awal (`Auth`, `Dashboard`, `Catalog`, `POS`, `Restock`, `AiInsight`).
- **Dokumen PRD & Backend Awal** (`e9aa51e`, `c948923`, `1c79e36`): Penyusunan `PRD.md`, pembuatan backend REST API Node.js + PostgreSQL + Google Gemini API, implementasi awal Login-Register dengan tema 60-30-10, serta `HostFallbackInterceptor` (`127.0.0.1` & `10.0.2.2`).

📅 **Minggu 2 / Pertemuan 11–12 (19 November 2026)**
- **Pembaruan Spesifikasi Arsitektur** (`825ffbe`): Pembaruan `PRD.md` dengan rincian skema relasional, kontrak endpoint, dan strategi demo.
- **Sistem Tema & Redesign Layar Inti** (`47a390d`, `f81acb3`, `77c5be2`, `31fcc81`): Implementasi sistem tema Dark Navy + Glassmorphism (`GlassCard`), redesign halaman `Auth` dengan *segmented pill*, penerapan *Asymmetric Bento Grid* & *persistent floating bottom bar* di `Dashboard`, serta dukungan *scrollable gesture* dan optimasi koneksi API client.

📅 **Minggu 3 / Pertemuan 13–14 (25 November 2026 - 26 November 2026)**
- **Skema DB & Keamanan Backend API** (`af4c359`, `20d8a49`, `eb140e2`, `3255b29`, `09894f9`): Migrasi kolom `is_active` PostgreSQL & templat `.env`, implementasi refresh token JWT + validasi akun aktif + logout, proteksi RBAC `OWNER`, *soft delete* produk/user, serta endpoint dashboard, transaksi atomik WIB, ekspor CSV, dan Multi-Model AI failover.
- **Layer Data & Auto-Refresh JWT Android** (`b55c309`, `98c4b93`): Pembaruan model data, formatter Rupiah/WIB, penyimpanan foto & CSV lokal, serta implementasi `TokenAuthenticator` untuk auto-refresh HTTP `401`.
- **Implementasi Penuh Seluruh Modul Layar & RBAC** (`ecfe381`, `facac01`, `b2cb2ad`, `a9ae359`, `fbbd50a`, `0b0d330`, `97881d5`): Penyambungan data real-time & *pull-to-refresh* di `DashboardScreen`, CRUDS `Catalog` + `CategoryManagerSheet` + `RestockScreen`, kasir `POS` + `CartCheckoutBottomSheet` + `ReceiptScreen` (PDF/TXT), `TransactionHistory` + arsip `SalesReport` (`CsvTableViewerSheet`), `UserManagement` + `AiInsightScreen`, pembersihan tombol demo Auth, serta proteksi rute RBAC & auto-logout di `NavGraph`.
- **Pemisahan Repositori Backend** (`11830c0`): Pemisahan `weariq-backend` ke repositori terpisah `0027_API_WearIQPOS`.

📅 **Minggu 4 / Pertemuan 15–16 (3 Desember 2026 - 17 Desember 2026)**
- **Sistem Desain Uixiqbal & Kontrol Animasi** (`73d1a79`): Pembaruan palet **Uixiqbal** (*Twilight Navy*, *Sunset Coral*, *Sunset Peach*, *Sky Azure*), `UixiqbalScenicHeader` beranimasi (`SUNSET` & `MOONLIGHT`), dan `AnimatedControls` (`bounceClick`, `bouncePress`, `AnimatedSearchBar`, `ShimmerCtaButton`).
- **Perombakan UI/UX & Micro-Interaction Seluruh Layar** (`fc7d9da`, `30e1bfe`, `a1f120d`, `e4937b5`): Penyempurnaan `AuthScreen`, `DashboardScreen`, *Floating Bottom Dock*, `PosScreen`, `CartCheckoutBottomSheet`, `TransactionHistoryScreen`, `ReceiptScreen`, `CatalogScreen`, `ProductFormSheet` (*live profit margin preview*), `RestockDialog` (*live final stock preview*), `CategoryManagerSheet`, `RestockScreen` (*sliding segmented pill* & *stock progress bar*), `AiInsightScreen`, `SalesReportScreen`, dan `UserManagementScreen` serta penghapusan seluruh *layout overlap*.
- **Dokumentasi Lengkap Aplikasi & README** (`6659069`, `bfca512`): Penambahan `DOKUMENTASI_WEARIQ_POS.md` (20 tangkapan layar aplikasi + rincian fungsi seluruh modul) serta penyusunan `README.md` proyek.
- **Penyelarasan Dokumentasi & Unit Test Utilitas** (`ba749c1`, `29df10d`): Pembaruan tautan repositori backend & label pertemuan PAM 2026 di `README.md`, penyelarasan palet Uixiqbal & RBAC pada `DOKUMENTASI_WEARIQ_POS.md`, serta penambahan unit test utilitas (`CurrencyFormatter`, `DateFormatter`, `ProductVariant`).
- **Gelombang Akhir Penyempurnaan UI/UX Uixiqbal** (`1302365`, `df62d22`, `9233551`, `b2e081a`): Penerapan `ShimmerCtaButton`, `AnimatedSearchBar`, `bounceClick`, top status bar scrim, tema gelap header tabel CSV, dan penghapusan bulan sabit tumpang-tindih pada `AiInsightScreen`, `UserManagementScreen`, `SalesReportScreen`, serta `TransactionHistoryScreen`.
- **Perapian Responsif & Insets Akhir** (`bde1bd4`, `b0e6f7e`, `cd3e56b`, `6186cef`, `604f9d7`, `1d68a1c`): Penggantian filter chip `LazyRow` menjadi `FlowRow` di `AiInsightScreen` & `SalesReportScreen`, deduplikasi chip kategori pada `ProductFormSheet`, pembatasan teks anti-tumpang-tindih di `TransactionHistoryScreen`, `UserManagementScreen`, & `ReceiptScreen`, penghapusan grafik bulan pada `ReceiptScreen`, serta penyeragaman `contentWindowInsets` dan *drag handle* `ModalBottomSheet`.

---

## 5. Panduan Instalasi & Menjalankan Aplikasi

### Prasyarat
- **Android Studio** (terbaru, mendukung AGP `9.5.2` & JDK `11`+)
- **Android Emulator** atau perangkat fisik dengan Android 11+ (`minSdk = 30`)
- **Node.js** & **PostgreSQL** lokal (untuk menjalankan server backend `0027_API_WearIQPOS`)

### Langkah Menjalankan
1. **Jalankan Backend (`0027_API_WearIQPOS`):**
   - Pastikan database PostgreSQL aktif dan file `.env` pada backend sudah diisi (`DATABASE_URL`, `JWT_SECRET`, `GEMINI_API_KEY`, dll.).
   - Jalankan server:
     ```bash
     npm install
     npm start
     ```
   - Server akan aktif di `http://localhost:8000` (akses emulator: `http://10.0.2.2:8000/api/`).
2. **Aktifkan Port Forwarding ADB (Opsional, direkomendasikan untuk koneksi tercepat via `127.0.0.1`):**
   ```bash
   adb reverse tcp:8000 tcp:8000
   ```
3. **Buka & Jalankan Aplikasi Android:**
   - Clone repositori ini, buka di **Android Studio**, lakukan **Gradle Sync**, lalu klik **Run** (`app`).
   - Atau build APK debug melalui Gradle:
     ```bash
     ./gradlew :app:assembleDebug
     ```

---

## 6. Pengujian & Dokumentasi Tambahan

- **Unit Test Android:**
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
  Status terbaru: `:app:assembleDebug` dan `:app:testDebugUnitTest` berjalan sukses (`Build finished successfully`).
- **Dokumen Teknis Terkait:**
  - [PRD.md](./PRD.md) — *Product Requirements Document*, skema 5 entitas PostgreSQL, dan kontrak REST API.
  - [DOKUMENTASI_WEARIQ_POS.md](./DOKUMENTASI_WEARIQ_POS.md) — Dokumentasi lengkap 10 layar aplikasi beserta tangkapan layar dari emulator.
