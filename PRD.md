# PRODUCT REQUIREMENTS DOCUMENT (PRD)
**Project Name:** WearIQ POS (AI-Powered Clothing Store Point of Sale & Inventory)  
**Author / Developer:** Rafi Ammar Dinata (NIM: 20240140027 — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta)  
**Platform:** Android Native (Kotlin | `minSdk = 30`, `targetSdk = 37`, `compileSdk = 37` | `applicationId = com.example.finalproject`)  
**Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern  
**UI Framework:** 100% Jetpack Compose (Material Design 3) + Navigation Compose  
**Backend & Database:** REST API (Node.js v26.13.0 / Express.js, Port `8000`) + PostgreSQL Lokal  
**AI Engine:** Multi-Model AI dengan Auto-Failover & Pilihan Manual — Google Gemini API (`gemini-3.8-flash` & `gemini-flash-latest` via header `X-goog-api-key`) + OpenAI API (`gpt-4o-mini` / endpoint OpenAI-compatible via `.env`)  
**Deployment Environment:** Server Lokal (`http://localhost:8000` | Android Emulator: `http://10.0.2.2:8000/api/` | Perangkat Fisik: IP LAN via `BuildConfig.BASE_URL`)  
**Repository Target:** `0027_WearIQPOS` (Minimal 30 commit bertahap + pembaruan progres mingguan di `README.md`)

---

## 1. STRICT AI AGENT GUARDRAILS (ATURAN WAJIB KODE & ACUAN PEDOMAN PAM 2026)
1. **100% JETPACK COMPOSE (NO XML / NO VIEWS):** Seluruh layar, tata letak, komponen interaktif, bottom sheet, dan dialog wajib dibangun murni menggunakan `@Composable`. Dilarang keras membuat atau menggunakan file layout XML.
2. **NO ROOM DATABASE:** Dilarang menggunakan SQLite/Room di perangkat. Seluruh entitas bisnis dikelola pada PostgreSQL melalui REST API (Retrofit2). Penyimpanan lokal hanya diizinkan untuk `DataStore Preferences` (token & sesi) serta File Storage (foto produk, struk digital, laporan CSV).
3. **STRICT MVVM, STATE HOISTING & ONE-TIME EVENTS:** UI (`Screen`) dilarang memanggil Retrofit/Repository secara langsung. Semua state dikelola di `ViewModel` melalui `StateFlow<UiState<T>>` (`Idle`, `Loading`, `Success`, `Error`), sedangkan aksi sekali jalan (navigasi, Snackbar/Toast, tutup sheet) wajib menggunakan `Channel` / `SharedFlow` (`UiEvent`) agar tidak terpicu ulang saat konfigurasi berubah.
4. **JWT AUTHENTICATION & REFRESH TOKEN:** Wajib menggunakan OkHttp `Interceptor` (`Authorization: Bearer <access_token>`) dan `Authenticator` untuk otomatis memperbarui token via `POST /api/auth/refresh` saat menerima HTTP `401 Unauthorized` (dengan batas retry maksimal 1x agar tidak terjadi *infinite loop* saat refresh token kedaluwarsa, lalu otomatis logout ke halaman Login).
5. **LOCAL FILE STORAGE (SAVE & READ):** Wajib mengimplementasikan simpan dan baca file lokal (`Context.filesDir`) untuk foto produk katalog (**JPG & PNG**), berkas struk digital (**PDF & TXT**), dan ekspor serta arsip pembacaan laporan (**CSV**). Wajib menyediakan *placeholder fallback* jika path file lokal tidak ditemukan.
6. **ISOLASI KUNCI RAHASIA (`.env` ONLY):** Seluruh kredensial (`JWT_SECRET`, koneksi PostgreSQL, `GEMINI_API_KEY`, `GEMINI_API_KEY_2`, `OPENAI_API_KEY`) wajib dibaca dari `weariq-backend/.env` (dikecualikan di `.gitignore`) dan dilarang keras di-hardcode pada file `.js` maupun `.kt`.
7. **EDGE-TO-EDGE, INPUT VALIDATION & ZERO FATAL CRASH:**
    - Wajib menerapkan `statusBarsPadding()`, `navigationBarsPadding()`, dan `imePadding()` pada seluruh layar formulir dan modal sheet agar tombol tidak terpotong *navigation bar* atau tertutup *keyboard*.
    - Semua pencarian real-time wajib menerapkan `debounce(300L)` pada `Flow` di `ViewModel`.
    - Konfigurasi `BASE_URL` wajib diletakkan di `BuildConfig` agar mudah berpindah antara Emulator (`10.0.2.2:8000`) dan perangkat fisik (LAN IP).
    - Tombol pintas akun demo (*Demo Owner* / *Demo Kasir*) bersifat sementara selama pengembangan dan wajib dihapus sebelum rilis final agar 100% selaras dengan SRS.

---

## 2. UI/UX DESIGN SYSTEM (DARK NAVY, CREAM, RED + GLASSMORPHISM)
Terapkan sistem visual editorial modern yang konsisten pada `ui/theme/Color.kt` dan `Theme.kt` (Dark Mode Default, Status Bar Light Content):
- **60% Primary Canvas (`DarkNavy`):**
    - `DarkNavy`: `Color(0xFF0B132B)` (Kanvas latar utama wajib solid di root setiap screen untuk mencegah *ghosting* transisi)
    - `DarkNavySurface`: `Color(0xFF111B36)` (Dasar *bottom bar* dan *modal sheet*)
- **30% Surface & Editorial Contrast (`Glassmorphism` & `Cream`):**
    - `GlassSurface`: `Color(0x14F5EFE6)` dengan *border gradient* `1.dp` (`Cream 25%` -> transparan) untuk kartu Bento, input field, dan chip.
    - `CreamSolid`: `Color(0xFFF5EFE6)` digunakan untuk **Hero Card Dashboard** (teks Dark Navy), indikator *Segmented Pill* aktif, dan teks utama (`TextPrimary`).
    - `CreamMuted`: `Color(0xA6F5EFE6)` (65% alpha) untuk label, ikon input field, dan teks sekunder.
- **10% Accent (`CrimsonRed`):**
    - `CrimsonRed`: `Color(0xFFE63946)` untuk tombol CTA utama (Masuk, Buka Kasir, Bayar, Generate AI), indikator tab aktif, dan *badge* stok kritis.
    - `CrimsonRedLoading`: `Color(0xB3E63946)` saat tombol dalam state loading.
- **Semantic Colors:**
    - `SuccessEmerald`: `Color(0xFF10B981)` (Stok aman, pembayaran lunas, status aktif, tren naik)
    - `WarningAmber`: `Color(0xFFF59E0B)` (Stok mendekati batas minimum)
    - `ErrorRose`: `Color(0xFFFF6B76)` (Pesan validasi error, stok kritis, pembatalan, akun nonaktif)
- **Aturan Anti-Template:**
    - Dilarang menggunakan emoji sistem; gunakan `Icons.Rounded.*`.
    - Layar Login/Daftar menggunakan header rata kiri tanpa kotak pembungkus besar.
    - Dashboard menggunakan **Asymmetric Bento Grid** (Hero Card Cream + 2 Kartu Glass + AI Insight Banner + Akses Cepat khusus `OWNER` + Ringkasan Transaksi Terakhir).
    - **Floating Glass Bottom Navigation Bar** bersifat persisten di level `Scaffold` untuk 4 tab utama (`Beranda`, `Kasir`, `Katalog`, `AI Insights` — tab `AI Insights` disembunyikan untuk role `KASIR`).

---

## 3. ROLE-BASED ACCESS CONTROL (UI & BACKEND ENFORCEMENT)
Otorisasi wajib ditegakkan pada **dua lapis**: penyembunyian menu/field di UI Compose **dan** middleware `requireRole(['OWNER'])` di Express backend (mengembalikan `403 Forbidden` jika dilanggar).

| Fitur / Hak Akses | Role: OWNER | Role: KASIR |
| :--- | :---: | :---: |
| **Login & Register Akun** | Ya | Ya |
| **Dashboard Omzet & Statistik** | Penuh (Seluruh Toko) | Terbatas (Transaksi Shift Sendiri) |
| **Kelola Pengguna & Staf (CRUDS Users)** | Ya (Penuh) | Diblokir (UI tersembunyi & `403`) |
| **Kelola Kategori Pakaian (CRUDS Categories)** | Ya (Penuh) | Hanya Lihat & Cari (Read Only) |
| **Kelola Produk & Varian (CRUDS Products)** | Ya (Penuh + `harga_modal`) | Lihat & Cari (`harga_modal` dihapus dari JSON) |
| **Manajemen Restock Cepat (`RestockScreen` & Dialog)** | Ya (Penuh) | Diblokir (UI tersembunyi & `403`) |
| **Transaksi Kasir / POS (CRUDS Transactions)** | Ya (Semua Transaksi) | Create, Read, Search, Update Catatan |
| **Pembatalan / Hapus Transaksi** | Ya (Otoritas Penuh) | Diblokir (UI tersembunyi & `403`) |
| **WearIQ AI Insights (Multi-Model AI)** | Ya (Penuh) | Diblokir (Tab tersembunyi & `403`) |
| **Simpan & Baca Struk Digital (PDF & TXT)** | Ya | Ya |
| **Ekspor & Baca Arsip Laporan Penjualan (CSV)** | Ya (Penuh) | Diblokir (UI tersembunyi & `403`) |

---

## 4. RELATIONAL DATABASE SCHEMA (POSTGRESQL - 5 ENTITAS UTAMA)

### Entitas 1: `users`
- `id`: SERIAL PRIMARY KEY
- `nama_lengkap`: VARCHAR(100) NOT NULL
- `username`: VARCHAR(50) UNIQUE NOT NULL
- `email`: VARCHAR(100) UNIQUE NOT NULL
- `password_hash`: TEXT NOT NULL (bcrypt)
- `role`: VARCHAR(20) NOT NULL CHECK (`role IN ('OWNER', 'KASIR')`)
- `is_active`: BOOLEAN NOT NULL DEFAULT TRUE *(untuk Soft Delete jika user memiliki riwayat di `transactions` atau `ai_insight_logs`; akun nonaktif ditolak saat login dan refresh token)*
- `refresh_token`: TEXT NULL
- `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

### Entitas 2: `categories`
- `id`: SERIAL PRIMARY KEY
- `nama_kategori`: VARCHAR(100) UNIQUE NOT NULL
- `deskripsi`: TEXT NULL
- `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

### Entitas 3: `product_variants`
- `id`: SERIAL PRIMARY KEY
- `category_id`: INT NOT NULL REFERENCES `categories(id)` ON DELETE RESTRICT
- `kode_sku`: VARCHAR(50) UNIQUE NOT NULL
- `nama_produk`: VARCHAR(150) NOT NULL
- `ukuran`: VARCHAR(10) NOT NULL (`'XS'`, `'S'`, `'M'`, `'L'`, `'XL'`, `'XXL'`)
- `warna`: VARCHAR(50) NOT NULL
- `harga_modal`: NUMERIC(12,2) NOT NULL CHECK (`harga_modal >= 0`)
- `harga_jual`: NUMERIC(12,2) NOT NULL CHECK (`harga_jual >= 0`)
- `stok`: INT NOT NULL DEFAULT 0 CHECK (`stok >= 0`)
- `batas_stok_min`: INT NOT NULL DEFAULT 5 CHECK (`batas_stok_min >= 0`)
- `local_image_uri`: TEXT NULL
- `is_active`: BOOLEAN NOT NULL DEFAULT TRUE *(mencegah error FK saat menghapus produk yang pernah terjual)*
- `updated_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

### Entitas 4: `transactions` & `transaction_items`
- **Tabel `transactions`:**
    - `id`: SERIAL PRIMARY KEY
    - `kode_invoice`: VARCHAR(50) UNIQUE NOT NULL (Format wajib: `INV-YYYYMMDD-XXX`)
    - `user_id`: INT NOT NULL REFERENCES `users(id)` ON DELETE RESTRICT
    - `nama_pelanggan`: VARCHAR(100) DEFAULT `'Umum'`
    - `total_item`: INT NOT NULL
    - `total_harga`: NUMERIC(12,2) NOT NULL
    - `metode_pembayaran`: VARCHAR(30) NOT NULL CHECK (`metode_pembayaran IN ('TUNAI', 'QRIS', 'DEBIT')`)
    - `uang_bayar`: NUMERIC(12,2) NOT NULL
    - `kembalian`: NUMERIC(12,2) NOT NULL
    - `catatan`: TEXT NULL
    - `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP
- **Tabel `transaction_items`:**
    - `id`: SERIAL PRIMARY KEY
    - `transaction_id`: INT NOT NULL REFERENCES `transactions(id)` ON DELETE CASCADE
    - `variant_id`: INT NOT NULL REFERENCES `product_variants(id)` ON DELETE RESTRICT
    - `qty`: INT NOT NULL CHECK (`qty > 0`)
    - `harga_satuan`: NUMERIC(12,2) NOT NULL
    - `subtotal`: NUMERIC(12,2) NOT NULL

### Entitas 5: `ai_insight_logs`
- `id`: SERIAL PRIMARY KEY
- `user_id`: INT NOT NULL REFERENCES `users(id)` ON DELETE RESTRICT
- `tipe_insight`: VARCHAR(50) NOT NULL (`'RESTOCK_PREDICTION'`, `'BESTSELLER_TREND'`, `'REVENUE_SUMMARY'`)
- `judul_insight`: VARCHAR(150) NOT NULL
- `konteks_data_json`: JSONB NOT NULL *(memuat agregasi 30 hari serta metadata `ai_provider_used` dan `ai_model_used`)*
- `hasil_analisis_ai`: TEXT NOT NULL
- `catatan_owner`: TEXT NULL
- `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

---

## 5. SPESIFIKASI 5 FITUR CRUDS PENUH & INTEGRITAS DATA
1. **CRUDS Manajemen Pengguna & Staf (`Users` — Owner Only):**
    - Create, Read (dilarang mengembalikan `password_hash` atau `refresh_token`), Update (termasuk ubah status `is_active` dan reset password opsional), Delete, Search (`nama_lengkap`, `username`, `email`, filter `role`).
    - **Proteksi Integritas:**
        - Owner tidak dapat menghapus, menonaktifkan (`is_active = false`), atau menurunkan role akunnya sendiri yang sedang login (`400 Bad Request`).
        - Jika user memiliki riwayat pada tabel `transactions` **atau** `ai_insight_logs`, lakukan *soft delete* (`is_active = false`, `refresh_token = NULL`); jika belum pernah memiliki riwayat, lakukan *hard delete*.
        - Endpoint `login` dan `refresh` wajib menolak akun dengan `is_active = false` (`403 Forbidden`).
2. **CRUDS Kategori Pakaian (`Categories`):**
    - Create, Read (menyertakan agregasi `total_produk`), Update, Delete, Search (`nama_kategori`).
    - **Proteksi:** Jika kategori masih memiliki produk aktif, kembalikan `409 Conflict` dengan pesan ramah di UI. Peran `KASIR` hanya diizinkan Read & Search (`403` untuk mutasi).
3. **CRUDS Produk, Varian & Sub-Fitur Restock Cepat (`Product Variants`):**
    - Create (dengan foto lokal JPG/PNG), Read (filter kategori, ukuran, & `low_stock`), Update (termasuk sub-fitur *Restock Cepat* atomik melalui `RestockScreen` maupun `RestockDialog` dengan validasi jumlah tambah `> 0`), Delete (*soft delete* jika pernah terjual di `transaction_items`, *hard delete* jika belum), Search multi-parameter (`nama_produk`, `kode_sku`, `ukuran`, `warna`).
    - **Proteksi Data Sensitif:** Hapus field `harga_modal` dari respons JSON jika peminta berstatus `KASIR`.
4. **CRUDS Transaksi Kasir (`Transactions`):**
    - **Create (Atomik):** Menggunakan SQL Transaction (`BEGIN ... COMMIT`). Server memvalidasi ketersediaan stok (`stok >= qty`), menghitung ulang `harga_satuan`, `subtotal`, `total_harga`, dan `kembalian` dari harga DB, membuat `kode_invoice` (`INV-YYYYMMDD-XXX`), lalu memotong stok. Jika ada 1 item stoknya kurang, seluruh transaksi di-*rollback* (`409 Conflict`).
    - **Read & Search:** Daftar transaksi + pencarian `kode_invoice`/`nama_pelanggan` + detail item belanja.
    - **Update:** Mengubah `nama_pelanggan` atau `catatan` tanpa mengubah nilai finansial/stok.
    - **Delete (Pembatalan Atomik — Owner Only):** Menghapus transaksi dalam SQL Transaction sekaligus mengembalikan (`+ qty`) seluruh stok `product_variants` terkait (`CASCADE` ke `transaction_items`).
5. **CRUDS WearIQ AI Insights (`AI Insight Logs` — Owner Only, Multi-Model AI):**
    - **Create (Generate Multi-Model):** Backend mengagregasi data riil 30 hari terakhir (omzet, metode bayar, produk terlaris & *slow-moving*, stok `<= batas_stok_min`), mengirim prompt terstruktur untuk 3 tipe (`RESTOCK_PREDICTION`, `BESTSELLER_TREND`, `REVENUE_SUMMARY`) dengan pilihan `provider`: `AUTO` (failover berurutan `GEMINI_1` -> `GEMINI_2` -> `OPENAI` saat `503`/`429`/timeout), `GEMINI_1` (`gemini-3.8-flash` via header `X-goog-api-key`), `GEMINI_2` (`gemini-flash-latest` via header `X-goog-api-key`), atau `OPENAI` (`gpt-4o-mini` / endpoint `OPENAI_BASE_URL` via Bearer token).
    - Output teks bersih tanpa simbol markdown berantakan; metadata `ai_provider_used` dan `ai_model_used` disimpan pada `konteks_data_json` (JSONB). Kegagalan seluruh agent mengembalikan `502`/`503` tanpa menyimpan log rusak.
    - **Read, Update (`judul_insight` & `catatan_owner`), Delete, Search.**
    - **OkHttp Timeout:** Konfigurasi `readTimeout(50, TimeUnit.SECONDS)` khusus panggilan AI untuk menampung proses failover multi-agent.

---

## 6. FITUR PENYIMPANAN FILE LOKAL (SAVE & READ COMPLIANCE)
1. **Foto Katalog Produk (JPG & PNG):** Disimpan ke `context.filesDir/product_images/<sku>.<jpg|png>` via `ActivityResultContracts.GetContent()`. Dibaca menggunakan **Coil** dengan fallback ikon pakaian (`Icons.Rounded.*`) bila file tidak ditemukan.
2. **Struk Digital Kasir (PDF & TXT):** Di-generate dari layar Detail Transaksi atau pasca-checkout ke `context.filesDir/receipts/` dalam **kedua format**: `<kode_invoice>.pdf` (`android.graphics.pdf.PdfDocument`) dan `<kode_invoice>.txt`, serta dapat dibaca kembali di `ReceiptScreen`.
3. **Ekspor & Arsip Laporan Penjualan (CSV — Owner Only):** Mengompilasi riwayat transaksi ke `context.filesDir/reports/laporan_<timestamp>.csv` dan menampilkan layar *Arsip Laporan Lokal* untuk membaca, mem-parsing, serta merender isi tabel CSV langsung di UI Jetpack Compose.

---

## 7. REST API ENDPOINTS CONTRACT & RESPONSE ENVELOPE
Seluruh endpoint wajib mengembalikan struktur JSON konsisten:
```json
{
  "success": true,
  "message": "Deskripsi singkat status",
  "data": {}
}
```

| Modul | Metode & Endpoint | Hak Akses | Deskripsi |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/register`, `/login`, `/refresh`, `/logout` | Publik / Authenticated | Registrasi, login JWT, perbarui access token (401), tolak akun nonaktif, dan logout. |
| **Dashboard** | `GET /api/dashboard/summary` | `OWNER`, `KASIR` | Ringkasan omzet, jumlah transaksi, stok rendah, dan transaksi terakhir sesuai peran. |
| **Users (CRUDS)** | `GET /api/users`, `POST /api/users`, `PUT /api/users/:id`, `DELETE /api/users/:id` | `OWNER` (`403` utk `KASIR`) | Kelola & cari staf (`?search=&role=`); proteksi hapus/nonaktifkan diri sendiri (`400`) & *soft delete*. |
| **Categories (CRUDS)** | `GET /api/categories`, `POST /api/categories`, `PUT /api/categories/:id`, `DELETE /api/categories/:id` | `GET`: Semua; Mutasi: `OWNER` | Kelola & cari kategori beserta `total_produk`; tolak hapus kategori berproduk aktif (`409`). |
| **Products & Restock (CRUDS)** | `GET /api/products`, `POST /api/products`, `PUT /api/products/:id`, `DELETE /api/products/:id`, `PATCH /api/products/:id/restock` | `GET`: Semua (tanpa `harga_modal` utk `KASIR`); Mutasi: `OWNER` | Kelola varian produk, filter kategori/ukuran/`low_stock`, pencarian multi-field, dan restock atomik. |
| **Transactions (CRUDS)** | `GET /api/transactions`, `GET /api/transactions/:id`, `POST /api/transactions`, `PUT /api/transactions/:id`, `DELETE /api/transactions/:id` | Create/Read/Update: Semua; Delete: `OWNER` | Checkout atomik SQL Transaction, riwayat/detail/cari, ubah pelanggan/catatan, dan pembatalan pengembalian stok. |
| **AI Insights (CRUDS)** | `GET /api/ai-insights`, `GET /api/ai-insights/:id`, `POST /api/ai-insights/generate`, `PUT /api/ai-insights/:id`, `DELETE /api/ai-insights/:id` | `OWNER` (`403` utk `KASIR`) | Generate analisis Multi-Model AI (`AUTO` / `GEMINI_1` / `GEMINI_2` / `OPENAI`), daftar, detail, edit judul/catatan, hapus, cari. |

---

## 8. REKOMENDASI PENGUATAN PROYEK, STRATEGI COMMIT & KESIAPAN DEMO
- **Siapkan `seed.js` dengan Data 30 Hari Realistis:** Sediakan *seeder* idempoten berisi pola penjualan nyata 30 hari terakhir (termasuk beberapa varian berstok kritis `<= batas_stok_min`) agar analisis Multi-Model AI terlihat konkret saat demo.
- **Gunakan *Cart Bottom Sheet* di Layar Kasir (POS):** Pertahankan *sticky floating checkout bar* pada `PosScreen` yang membuka `CartCheckoutBottomSheet`.
- **Pintu Akses Khusus `OWNER` di Dashboard:** Sediakan tombol akses cepat khusus `OWNER` di `DashboardScreen` menuju **Manajemen Staf (`Users`)**, **Kelola Kategori**, **Restock Cepat**, dan **Arsip Laporan Lokal (`CSV`)**.
- **Kebersihan Rilis Final Sebelum Demo:** Seragamkan format invoice `INV-YYYYMMDD-XXX`, hapus tombol sementara *Demo Owner / Demo Kasir* pada `AuthScreen`, dan rotasi API key di `.env` sebelum presentasi.
- **Pecah Target 30+ Commit & Update `README.md`:** Pisahkan commit per sub-fitur (skema DB, backend controller/routes, data layer & ViewModel Android, UI Compose, integrasi navigasi/RBAC, seeder, dan dokumentasi) serta perbarui tabel progres mingguan di `README.md` pada repositori `0027_WearIQPOS`.