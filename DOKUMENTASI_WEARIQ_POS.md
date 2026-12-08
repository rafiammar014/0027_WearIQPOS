# Dokumentasi Lengkap Tampilan & Fungsi Aplikasi — WearIQ POS

Dokumentasi ini disusun berdasarkan implementasi aktual pada kode sumber proyek Android **WearIQ POS** (`com.example.finalproject`) dan dilengkapi dengan **20 tangkapan layar langsung** dari aplikasi yang berjalan pada emulator **Pixel 10 Pro XL** (terhubung ke backend `0027_API_WearIQPOS` & PostgreSQL).

---

## 1. Ringkasan Arsitektur & Infrastruktur Teknis

| Komponen | Implementasi Aktual di Kode |
| :--- | :--- |
| **Platform & SDK** | Android Native (Kotlin), Jetpack Compose + Material 3, `minSdk = 30`, `targetSdk = 37`, `compileSdk = 37` |
| **Pola Arsitektur** | MVVM (`Screen` + `ViewModel` + `WearIqRepository`), State reaktif via `StateFlow`, one-time event via `Channel` / `SharedFlow` |
| **Navigasi** | Navigation Compose (`WearIqNavGraph`, `Screen`) dengan transisi `fadeIn`/`fadeOut` 200ms di atas kanvas solid `TwilightNavy` (`#0D1B2A`) |
| **Networking** | Retrofit2 + OkHttp3 + Gson (`ApiClient`, `ApiService`) |
| **Konektivitas Otomatis** | `HostFallbackInterceptor` memprioritaskan `127.0.0.1` (`adb reverse tcp:8000 tcp:8000`) lalu fallback ke `10.0.2.2:8000/api/` |
| **Autentikasi JWT** | `AuthInterceptor` menyisipkan `Bearer <access_token>`; `TokenAuthenticator` otomatis refresh via `POST /api/auth/refresh` saat HTTP `401` (maks. 1x retry, lalu auto-logout via `sessionExpiredEvent`) |
| **Timeout AI** | `aiApiService` menggunakan `readTimeout(50, TimeUnit.SECONDS)` untuk mendukung proses multi-agent failover |
| **Penyimpanan Lokal** | `DataStore Preferences` (`TokenManager` untuk token & profil sesi) dan Internal File Storage (`FileStorageHelper` di `Context.filesDir`: `product_images/`, `receipts/`, `reports/`) |
| **Sistem Desain Visual** | Uixiqbal (`TwilightNavy #0D1B2A`, `TwilightSurface #15263C`, `SunsetCoral #FF6B4A`, `SunsetPeach #FF9666`, `SkyAzure #38BDF8`), Glassmorphism (`GlassCard`, `AmbientBackground`, `UixiqbalScenicHeader`, `WearIqSnackbarHost`) |

---

## 2. Peta Navigasi & Kontrol Akses (`NavGraph` & `Screen`)

Aplikasi memiliki **10 route layar** yang didefinisikan dalam `Screen.kt` dan diatur oleh `WearIqNavGraph` (`NavGraph.kt`):

```mermaid
flowchart TD
    Auth["AuthScreen (auth)"] -->|Login / Register Sukses| Dashboard["DashboardScreen (dashboard)"]
    Dashboard --> Pos["PosScreen (pos)"]
    Dashboard --> Catalog["CatalogScreen (catalog)"]
    Dashboard --> Ai["AiInsightScreen (ai_insight)"]
    Dashboard --> Restock["RestockScreen (restock)"]
    Dashboard --> History["TransactionHistoryScreen (transaction_history)"]
    Dashboard -->|Owner Only| Users["UserManagementScreen (user_management)"]
    Dashboard -->|Owner Only| Report["SalesReportScreen (sales_report)"]
    Pos --> History
    Pos -->|Checkout Sukses| Receipt["ReceiptScreen (receipt)"]
    History -->|Pilih Transaksi| Receipt
    History -->|Owner Only| Report
```

### Floating Glass Bottom Navigation Bar
Ditampilkan persisten di bagian bawah pada **4 rute utama**:
1. **Beranda** (`Screen.Dashboard`)
2. **Kasir** (`Screen.Pos`)
3. **Katalog** (`Screen.Catalog`)
4. **AI Insights** (`Screen.AiInsight`)

### Penegakan Role-Based Access Control (RBAC) di UI
- **Hanya `OWNER`:**
  - Shortcut `Arsip Laporan CSV` & `Manajemen Staf` di `DashboardScreen`.
  - Penjaga rute di `NavGraph.kt` untuk `UserManagement` & `SalesReport` (otomatis `popBackStack()` jika bukan `OWNER`).
  - Tombol tambah, edit, hapus, restock produk, serta mutasi kategori di `CatalogScreen` & `CategoryManagerSheet`.
  - Tombol `Restock` pada `RestockScreen`.
  - Tombol pembatalan/hapus transaksi & tombol ekspor `CSV` di `TransactionHistoryScreen`.
- **Untuk `KASIR`:** Dapat mengakses `Auth`, `Dashboard`, `Pos`, `Catalog` (lihat & cari produk/kategori tanpa harga modal), `Restock` (hanya lihat status stok), `TransactionHistory` (lihat, cari, edit pelanggan/catatan), dan `Receipt`.

---

## 3. Dokumentasi Seluruh Tampilan & Fungsinya

### 3.1. Layar Autentikasi — `AuthScreen` (`auth`)
- **File:** `AuthScreen.kt`, `AuthViewModel.kt`

| Tab Masuk | Tab Daftar Baru | Error Banner Koneksi |
| :---: | :---: | :---: |
| ![AuthScreen — Tab Masuk](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/81/media_0.png) | ![AuthScreen — Tab Daftar Baru](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/87/media_0.png) | ![AuthScreen — Error Banner](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/113/media_0.png) |

- **Komponen Tampilan:**
  - **Header Kiri:** Badge `FASHION POS`, judul `WearIQ POS`, subjudul deskriptif.
  - **Mode Switcher (Segmented Pill):** Beralih antara tab **Masuk** dan **Daftar Baru**.
  - **Error Banner:** Muncul secara animatif ketika validasi/API gagal (termasuk panduan diagnostik jika port `8000` belum terhubung).
  - **Tab Masuk:** Input *Email atau Username*, *Kata Sandi* (dengan tombol tampilkan/sembunyikan sandi), tombol CTA **Masuk ke Sistem** (menampilkan spinner *"Menghubungkan..."* saat loading dan menonaktifkan input).
  - **Tab Daftar Baru:** Input *Nama Lengkap*, *Username*, *Email*, *Kata Sandi*, dua kartu pemilihan peran (**Kasir** / **Owner**), dan tombol **Daftarkan Akun**.
- **Fungsi Utama (`AuthViewModel`):**
  - `login(email, password)`: Mengirim `POST /api/auth/login`, lalu menyimpan `access_token`, `refresh_token`, `role`, `user_id`, `nama_lengkap`, dan `username` ke `TokenManager`.
  - `register(fullName, username, email, password, role)`: Mengirim `POST /api/auth/register` dan langsung menyimpan sesi login.
  - `clearError()`: Menghapus pesan error saat pengguna berpindah tab.

---

### 3.2. Beranda / Dashboard — `DashboardScreen` (`dashboard`)
- **File:** `DashboardScreen.kt`, `DashboardViewModel.kt`

![DashboardScreen — Tampilan Utama Owner](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/121/media_0.png)

- **Komponen Tampilan:**
  - **Fixed Top Bar:** Judul *WearIQ Boutique* dan tombol **Logout** (`Keluar Akun`).
  - **Pull-to-Refresh (`PullToRefreshBox`):** Menarik layar ke bawah untuk memuat ulang metrik secara manual (juga otomatis refresh setiap kali tab dibuka via `LaunchedEffect`).
  - **Hero Card (Warm Cream Solid):** Menampilkan *Penjualan Hari Ini* (`todayRevenue` format Rupiah), badge persentase tren (`trendPercent` dengan warna Emerald/Red), jumlah transaksi selesai (`todayTxCount`), dan tombol CTA **Buka Kasir (POS)**.
  - **Bento Grid 2 Kolom:**
    - Kartu **Katalog:** Menampilkan total varian SKU aktif (`totalVariants`), menavigasi ke `CatalogScreen`.
    - Kartu **Restock:** Menampilkan badge angka merah jika ada stok kritis (`criticalStockCount`), status *"Stok menipis"* / *"Stok aman"*, menavigasi ke `RestockScreen`.
  - **Banner WearIQ AI Insight:** Menampilkan judul & ringkasan insight AI terbaru (tag enum otomatis dibersihkan), menavigasi ke `AiInsightScreen`.
  - **Akses Khusus Owner (hanya `OWNER`):** Kartu **Arsip Laporan CSV** (`SalesReportScreen`) dan **Manajemen Staf** (`UserManagementScreen`).
  - **Transaksi Terakhir:** Daftar 3 transaksi terbaru (nama pelanggan/invoice, jumlah pcs, jam WIB, nominal Rupiah) + tautan **Lihat Semua** ke `TransactionHistoryScreen`.
- **Fungsi Utama (`DashboardViewModel`):**
  - `loadData(isRefresh)`: Mengambil ringkasan dari `GET /api/dashboard/summary` dan highlight AI dari `GET /api/ai-insights`.
  - `logout(onLoggedOut)`: Memanggil `POST /api/auth/logout` lalu membersihkan sesi lokal di `TokenManager`.

---

### 3.3. Kasir / Point of Sale — `PosScreen` & `CartCheckoutBottomSheet` (`pos`)
- **File:** `PosScreen.kt`, `PosViewModel.kt`, `CartCheckoutBottomSheet.kt`

| Keranjang Kosong | Sticky Checkout Bar | Modal Pembayaran |
| :---: | :---: | :---: |
| ![PosScreen — Keranjang Kosong](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/175/media_0.png) | ![PosScreen — Sticky Checkout Bar](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/180/media_0.png) | ![CartCheckoutBottomSheet](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/184/media_0.png) |

- **Komponen Tampilan (`PosScreen`):**
  - **Top Header:** Judul *Kasir (POS)* + tombol ikon menuju **Riwayat Transaksi**.
  - **Search Bar & Chip Kategori:** Pencarian real-time berdasarkan nama pakaian atau SKU, serta baris chip kategori (*Semua* + kategori dari backend).
  - **Grid Produk 2 Kolom (`PosProductCard`):** Foto rasio 4:3 (dari file lokal atau ikon fallback), badge ukuran & warna, badge status stok (`Habis` / `pcs`), nama produk, harga jual, tombol **+ Tambah** (nonaktif jika stok 0), atau stepper **`[- qty +]`** jika sudah ada di keranjang.
  - **Sticky Floating Checkout Bar:** Muncul animatif di atas bottom navigation bar saat keranjang berisi ≥ 1 item; menampilkan total pcs, total harga, dan tombol **Bayar** untuk membuka `CartCheckoutBottomSheet`.
- **Komponen Tampilan (`CartCheckoutBottomSheet`):**
  - **Daftar Item Keranjang:** Stepper tambah/kurang kuantitas dan tombol hapus item.
  - **Data Pelanggan & Catatan:** Input *Nama Pelanggan* (default `"Umum"`) dan *Catatan* (opsional).
  - **Metode Pembayaran (Segmented Pill):** `TUNAI`, `QRIS`, atau `DEBIT`.
  - **Input Uang Tunai (khusus `TUNAI`):** Input angka dengan pemisah ribuan (`ThousandSeparatorVisualTransformation`) serta 3 chip cepat (**Uang Pas**, **+50.000**, **+100.000**).
  - **Ringkasan Pembayaran:** Menampilkan *Total Tagihan*, *Uang Bayar*, dan *Kembalian* / *Kurang* secara real-time.
  - **Tombol Proses Transaksi:** Aktif hanya jika `amountPaid >= totalAmount` dan tidak sedang submitting.
- **Fungsi Utama (`PosViewModel` via `PosIntent`):**
  - Pencarian dengan `delay(300L)` (debounce) dan filter kategori via `GET /api/products/variants`.
  - Manajemen keranjang (`AddToCart`, `IncrementCart`, `DecrementCart`, `RemoveFromCart`, `ClearCart`) dengan validasi agar kuantitas tidak melebihi stok tersedia.
  - `Checkout`: Mengirim `POST /api/transactions`, mengosongkan keranjang, memicu navigasi ke `ReceiptScreen`, dan me-refresh stok produk.

---

### 3.4. Katalog Pakaian & Kategori — `CatalogScreen` (`catalog`)
- **File:** `CatalogScreen.kt`, `CatalogViewModel.kt`, `ProductFormSheet.kt`, `CategoryManagerSheet.kt`, `RestockDialog.kt`

| Grid Katalog Pakaian | Kelola Kategori Busana | Form Tambah/Edit Varian |
| :---: | :---: | :---: |
| ![CatalogScreen](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/206/media_0.png) | ![CategoryManagerSheet](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/210/media_0.png) | ![ProductFormSheet](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/216/media_0.png) |

- **Komponen Tampilan (`CatalogScreen`):**
  - **Top Header:** Judul *Katalog Pakaian* + tombol ikon **Kelola Kategori**.
  - **Search Bar & Filter Bar:** Pencarian multi-field (produk, SKU, warna, ukuran) serta chip *Semua*, kategori dari API, dan chip khusus **Stok Menipis**.
  - **State UI Lengkap:** Skeleton loading grid, Error state dengan tombol *Coba Lagi*, dan Empty state dengan *Reset Semua Filter* / *Tambah Produk Sekarang*.
  - **Grid Produk 2 Kolom (`ProductGridCard`):** Foto lokal/fallback, badge ukuran, badge stok semantik (Emerald/Amber/Red), nama, warna & SKU, harga jual; **khusus `OWNER`** menampilkan *Harga Modal*, tombol **+ Restock**, dan menu titik tiga (`Edit Varian` & `Hapus Varian`), serta **FAB Tambah Varian** dan dialog konfirmasi hapus.
- **Sub-Tampilan Modal:**
  - **`ProductFormSheet`:** Form tambah/edit varian lengkap dengan pemilih gambar dari galeri (`ActivityResultContracts.GetContent`), chip kategori, Nama Produk, SKU (auto-uppercase), pilihan ukuran (`XS`–`XXL`), Warna, Harga Modal & Harga Jual (dengan peringatan jika harga jual < harga modal), Stok Awal, dan Batas Minimum.
  - **`CategoryManagerSheet`:** Khusus `OWNER` menampilkan form *Tambah Kategori Baru* dan tombol Edit/Hapus per kategori (disertai badge jumlah produk); `KASIR` hanya melihat daftar kategori.
  - **`RestockDialog`:** Menampilkan stok saat ini vs batas minimum, 4 chip preset (`+5`, `+10`, `+20`, `+50`), dan input jumlah kustom (> 0).
- **Fungsi Utama (`CatalogViewModel` via `CatalogIntent`):**
  - CRUDS Produk (`GET /api/products/variants`, `POST /api/products`, `PUT /api/products/:id`, `DELETE /api/products/:id`) dan penyimpanan foto lokal terkompres JPEG 80% ke `filesDir/product_images/` via `FileStorageHelper.saveProductImage()`.
  - Restock cepat via `PATCH /api/products/:id/restock`.
  - CRUDS Kategori (`GET`, `POST`, `PUT`, `DELETE /api/categories`).

---

### 3.5. Manajemen Restock — `RestockScreen` (`restock`)
- **File:** `RestockScreen.kt`, `RestockViewModel.kt`

| Daftar Stok Menipis & Habis | Dialog Tambah Stok Cepat (`RestockDialog`) |
| :---: | :---: |
| ![RestockScreen](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/125/media_0.png) | ![RestockDialog](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/129/media_0.png) |

- **Komponen Tampilan:**
  - **Top Bar:** Tombol Kembali, judul *Manajemen Restock*, tombol Refresh.
  - **Kartu Ringkasan (2 Kolom):** Jumlah varian **Stok Habis (0)** dan **Stok Menipis**.
  - **Search Bar & Tab Filter:** Pencarian nama/SKU/warna + toggle tab **Stok Menipis** vs **Semua Produk**.
  - **Daftar Varian (`RestockProductCard`):** Diurutkan dari stok terkecil, menampilkan badge status (`Habis (0 pcs)`, `Menipis (x/min)`, `Aman (x pcs)`), detail ukuran/warna, harga, dan tombol **Restock** (khusus `OWNER`; untuk `KASIR` menampilkan label *"Restock: Owner"*). Membuka `RestockDialog` saat ditekan.
- **Fungsi Utama (`RestockViewModel`):**
  - Kombinasi reaktif `combine(searchQueryFlow.debounce(300L), showLowStockOnlyFlow)` untuk mengambil data dari `GET /api/products/variants`.
  - `restockProduct(variantId, addedQty)` memanggil `PATCH /api/products/:id/restock` dan me-refresh daftar.

---

### 3.6. WearIQ AI Insights — `AiInsightScreen` (`ai_insight`)
- **File:** `AiInsightScreen.kt`, `AiInsightViewModel.kt`

| Generator & Riwayat Analisis AI | Detail & Edit Catatan Insight |
| :---: | :---: |
| ![AiInsightScreen](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/202/media_0.png) | ![AiInsightDetailSheet](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/198/media_0.png) |

- **Komponen Tampilan:**
  - **Top Bar:** Judul *WearIQ AI Insights*, subjudul *"Analisis cerdas data 30 hari • Multi-Agent AI"*, tombol Refresh.
  - **Kartu Generator Analisis AI:**
    - Pilihan **Tipe Analisis Bisnis**: `Prediksi Restock` (`RESTOCK_PREDICTION`), `Tren Terlaris` (`BESTSELLER_TREND`), `Ringkasan Omzet` (`REVENUE_SUMMARY`).
    - Pilihan **Mesin AI**: `Otomatis (Cadangan)` (`AUTO`), `Gemini 1` (`GEMINI_1`), `Gemini 2` (`GEMINI_2`), `OpenAI` (`OPENAI`).
    - Tombol CTA **Generate Analisis AI** (loading state *"Menganalisis data 30 hari..."*).
  - **Search & Filter Riwayat:** Pencarian judul/isi analisis (debounce 300ms) + chip filter (`Semua`, `Restock`, `Terlaris`, `Omzet`).
  - **Daftar Kartu Insight (`AiInsightCard`):** Badge tipe, tanggal WIB, judul, ringkasan hingga 4 baris, catatan owner (jika ada), model AI yang digunakan, dan tautan *Baca Selengkapnya →*.
  - **Modal Bottom Sheet Detail & Edit:** Menampilkan teks analisis lengkap, badge model AI, input ubah **Judul Insight** dan **Catatan Tindak Lanjut Owner**, tombol **Simpan Catatan**, serta tombol **Hapus** (dengan dialog konfirmasi).
- **Fungsi Utama (`AiInsightViewModel`):**
  - `generate(type)`: `POST /api/ai-insights/generate` (menggunakan timeout 50 detik).
  - `load(q, f)`: `GET /api/ai-insights` dengan query & filter tipe.
  - `save(item, title, note)`: `PUT /api/ai-insights/:id`.
  - `delete(item)`: `DELETE /api/ai-insights/:id`.

---

### 3.7. Riwayat Transaksi — `TransactionHistoryScreen` (`transaction_history`)
- **File:** `TransactionHistoryScreen.kt`, `TransactionHistoryViewModel.kt`

![TransactionHistoryScreen — Daftar & Ringkasan Transaksi](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/163/media_0.png)

- **Komponen Tampilan:**
  - **Top Bar:** Tombol Kembali, judul *Riwayat Transaksi*, tombol **CSV** (khusus `OWNER`, menuju `SalesReportScreen`), tombol Refresh.
  - **Kartu Ringkasan Omzet:** Total nominal penjualan, jumlah transaksi selesai, dan total pcs busana sesuai filter aktif.
  - **Search Bar & Filter Metode Bayar:** Pencarian nomor invoice/pelanggan (debounce 300ms) + chip `Semua Metode`, `TUNAI`, `QRIS`, `DEBIT`.
  - **Daftar Transaksi (`TransactionHistoryCard`):** Nomor invoice, tanggal WIB, badge metode bayar berwarna semantik, nama pelanggan & kasir, preview maksimal 2 item belanja, catatan, total penjualan & jumlah pcs, tombol **Lihat Struk**, dan menu `MoreVert` (**Lihat Struk Digital**, **Edit Catatan / Pelanggan**, dan khusus `OWNER`: **Batalkan Transaksi**).
  - **Dialog:** Dialog edit pelanggan/catatan dan dialog konfirmasi pembatalan transaksi yang menginformasikan pengembalian stok otomatis.
- **Fungsi Utama (`TransactionHistoryViewModel` via `TransactionHistoryIntent`):**
  - `loadTransactions()`: `GET /api/transactions?q=...`.
  - `submitEdit()`: `PUT /api/transactions/:id` (mengubah pelanggan & catatan).
  - `deleteTransaction()`: `DELETE /api/transactions/:id` (pembatalan atomik & pengembalian stok di backend).

---

### 3.8. Struk Digital — `ReceiptScreen` (`receipt`)
- **File:** `ReceiptScreen.kt`

![ReceiptScreen — Struk Pembelian Digital](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/167/media_0.png)

- **Komponen Tampilan:**
  - **Top Bar:** Tombol Kembali, judul *Struk Pembelian Digital*, tombol **Arsip Struk** (ikon folder).
  - **Kartu Struk Thermal Modern (Cream Solid):** Header *WEARIQ BOUTIQUE*, metadata (*No. Invoice, Tanggal WIB, Kasir, Pelanggan*), rincian item belanja, total belanja, metode bayar, uang diterima, kembalian, dan catatan.
  - **Tombol Penyimpanan Lokal:** **Simpan PDF** dan **Simpan TXT** ke penyimpanan internal perangkat.
  - **Tombol Selesai & Transaksi Baru:** Kembali ke layar sebelumnya.
  - **Dialog Arsip Struk Lokal & Pratinjau:** Daftar file `.pdf` / `.txt` di `filesDir/receipts/` dan penampil isi struk teks dalam font monospace.
- **Fungsi Utama (`FileStorageHelper`):**
  - `saveSimplePdfReceipt()`: Membuat file PDF via `android.graphics.pdf.PdfDocument`.
  - `saveTxtReceipt()`: Menyimpan berkas `.txt` terformat.
  - `listSavedReceipts()` & `readTxtReceipt()`: Membaca arsip struk lokal.

---

### 3.9. Arsip Laporan Lokal (CSV) — `SalesReportScreen` & `CsvTableViewerSheet` (`sales_report`, Owner Only)
- **File:** `SalesReportScreen.kt`, `SalesReportViewModel.kt`, `CsvTableViewerSheet.kt`

| Status Kosong | Daftar Berkas CSV | Pratinjau Tabel 10 Kolom |
| :---: | :---: | :---: |
| ![SalesReportScreen — Empty](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/137/media_0.png) | ![SalesReportScreen — Daftar CSV](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/145/media_0.png) | ![CsvTableViewerSheet](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/141/media_0.png) |

- **Komponen Tampilan:**
  - **Top Bar:** Tombol Kembali, judul *Arsip Laporan Lokal (CSV)*, tombol Refresh.
  - **Panel Ekspor Laporan:** Pemilihan periode (`Semua`, `Hari Ini`, `7 Hari`, `30 Hari`) dan tombol **Ekspor Laporan CSV**.
  - **Daftar Berkas CSV Tersimpan (`CsvArchiveFileCard`):** Nama file (`laporan_yyyyMMdd_HHmmss.csv`), waktu modifikasi, jumlah baris transaksi, ukuran file (B/KB), tombol **Lihat Tabel**, dan tombol **Hapus** (dengan dialog konfirmasi).
  - **`CsvTableViewerSheet`:** Modal bottom sheet yang menampilkan ringkasan total transaksi, total pcs, dan total omzet hasil parsing CSV, lalu merender tabel 10 kolom (*Kode Invoice, Tanggal, Pelanggan, Kasir, Total Item, Total Harga, Metode Bayar, Uang Bayar, Kembalian, Catatan*) dengan scroll horizontal & vertikal.
- **Fungsi Utama (`SalesReportViewModel` & `FileStorageHelper`):**
  - `exportSalesReport(period)`: Mengambil data dari `GET /api/transactions/export`, menulis CSV standar RFC 4180 ke `filesDir/reports/` (`saveSalesReportCsv()`), lalu otomatis membuka tabel pratinjau.
  - `openReport()` & `deleteReport()`: Membaca/mem-parsing file CSV lokal (`readAndParseCsvReport()`) dan menghapus file lokal secara aman (`deleteCsvReport()`).

---

### 3.10. Manajemen Pengguna & Staf — `UserManagementScreen` & `UserFormSheet` (`user_management`, Owner Only)
- **File:** `UserManagementScreen.kt`, `UserManagementViewModel.kt`, `UserFormSheet.kt`

| Daftar Akun Staf & Owner | Form Tambah/Edit Data Staf |
| :---: | :---: |
| ![UserManagementScreen](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/151/media_0.png) | ![UserFormSheet](file:///C:/Users/rafia/.gemini/antigravity-acp/brain/21f3bbaf-3d42-4017-aa24-6d36a3807d4a/.system_generated/steps/155/media_0.png) |

- **Komponen Tampilan:**
  - **Top Bar:** Tombol Kembali, judul *Manajemen Staf*, jumlah akun terdaftar, tombol Refresh, dan tombol **Tambah Staf**.
  - **Search Bar & Filter Peran:** Pencarian nama/username/email (debounce 300ms) + chip filter `Semua`, `Owner`, `Kasir`.
  - **Daftar Staf (`UserStaffCard`):** Avatar inisial, nama lengkap, `@username • email`, badge peran (`OWNER` / `KASIR`), badge status (`Aktif` / `Nonaktif`), tombol **Edit** dan **Hapus** (dengan dialog konfirmasi soft/hard delete).
  - **`UserFormSheet`:** Form tambah/edit staf (Nama Lengkap, Username tanpa spasi, Email, Password min. 6 karakter / opsional saat edit, pilihan peran `Kasir (POS)` / `Owner (Penuh)`, dan Switch `Status Akun` saat edit) dengan validasi input di sisi klien & tampilan error server.
- **Fungsi Utama (`UserManagementViewModel`):**
  - `load(q, r)`: `GET /api/users?search=&role=&include_inactive=true`.
  - `save(...)`: `POST /api/users` (buat akun) atau `PUT /api/users/:id` (perbarui profil/role/password/status aktif).
  - `delete(id)`: `DELETE /api/users/:id` (soft delete jika memiliki riwayat transaksi/AI insight, hard delete jika belum).

---

## 4. Hasil Eksekusi Test

1. **Android Unit Test (`:app:testDebugUnitTest`):**
   - Perintah: `:app:testDebugUnitTest --info`
   - Status: **Berhasil (`Build finished successfully`)**
   - Ringkasan: **`1 passed, 0 skipped, 0 failed`** (`ExampleUnitTest.addition_isCorrect`).
2. **Backend Node.js (`npm test` di `D:/AndroidStudioProject/0027_API_WearIQPOS`):**
   - Konfigurasi pada `package.json`: `"test": "echo \"Error: no test specified\" && exit 1"`
   - Status: **Belum memiliki test suite (`exit code 1`)** — server backend berjalan normal melalui `npm start` pada `http://localhost:8000` dan terhubung ke PostgreSQL.
