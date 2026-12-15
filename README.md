# SIMASEC — Sistem Informasi Manajemen Security (Desktop Edition v2.0)

Aplikasi desktop enterprise berbasis **Java 11+**, **JavaFX 13**, **FXML**, **JavaFX CSS**, dan **MySQL (JDBC)** yang dirancang ulang dengan arsitektur modular dan Design System modern **SIMASEC NEW UI**.

## 1. Struktur Folder & Arsitektur Baru

```text
SIMASEC/
├── src/main/java/
│   ├── module-info.java
│   ├── Koneksi/Koneksi.java                         # Wrapper kompatibilitas koneksi
│   └── com/mycompany/simasec/
│       ├── config/                                  # AppConfig, DatabaseConfig
│       ├── Core/                                    # App, NavigationManager, SessionManager, AppShellController, LoginController, DashboardController
│       ├── Koneksi/                                 # DatabaseConnection (terpusat)
│       ├── Model/                                   # SecurityModel, ClientModel, LokasiModel, JabatanModel, ShiftModel, KriteriaSpkModel, PenempatanModel, RekomendasiSpkModel, JadwalModel, AbsensiModel, CutiIzinModel, SertifikasiModel, KontrakModel, DashboardSummary
│       ├── Repository/                              # AuthRepository, DashboardRepository, MasterDataRepository, OperasionalRepository, DokumenRepository
│       ├── Service/                                 # SpkService (Metode SAW & Profil Area)
│       ├── Components/                              # IconHelper (SVG), StatusBadge, PaginationComponent, TableCellHelper, ConfirmDialog
│       ├── Utils/                                   # AsyncUtil, DateUtil, FileUploadUtil, PasswordUtil, ReportPrintUtil, ValidationUtil
│       ├── MasterData/                              # Controller CRUD & Detail Master Data + Penilaian Kompetensi
│       ├── Operasional/                             # Controller Penempatan, Rekomendasi SPK, Jadwal, Absensi, Cuti & Izin
│       ├── Dokumen/                                 # Controller Sertifikasi & Kontrak Kerja
│       └── Laporan/                                 # Controller Laporan Hub & 7 Sub-Laporan + Export CSV/Cetak
├── src/main/resources/com/mycompany/simasec/
│   ├── styles/                                      # theme.css, global.css, components.css, pages.css
│   └── views/
│       ├── core/                                    # AppShell.fxml
│       ├── auth/                                    # Login.fxml
│       ├── dashboard/                               # Dashboard.fxml
│       ├── masterdata/                              # 19 FXML Master Data
│       ├── operasional/                             # 13 FXML Operasional
│       ├── dokumen/                                 # 6 FXML Dokumen
│       └── laporan/                                 # 8 FXML Laporan
├── pom.xml
├── nbactions.xml
└── README.md
```

## 2. Teknologi & Library

- **Java:** 11+ (kompatibel penuh dengan JDK 11–21 & Apache NetBeans IDE 21)
- **UI Framework:** JavaFX (`javafx-controls`, `javafx-fxml` v13)
- **Database Driver:** `mysql-connector-j` v9.6.0
- **Build System:** Apache Maven

## 3. Konfigurasi Database

Secara default aplikasi terhubung ke database MySQL lokal `simasec` (`jdbc:mysql://localhost:3306/simasec`, user `root`, password kosong) yang dikonfigurasi di `DatabaseConfig.java`. Anda dapat menimpanya melalui environment variable:
- `SIMASEC_DB_URL`
- `SIMASEC_DB_USER`
- `SIMASEC_DB_PASSWORD`

## 4. Cara Menjalankan di Apache NetBeans IDE 21

1. Buka Apache NetBeans IDE 21 -> **File > Open Project** -> pilih folder `SIMASEC - Copy`.
2. Pastikan MySQL server aktif dan database `simasec` tersedia.
3. Klik kanan project -> **Clean and Build**, lalu klik **Run** (atau jalankan `mvn clean javafx:run`).
4. Login menggunakan akun yang tersedia (`admin` / `admin123` atau `petugas` / `petugas123`, atau akun dari tabel `users` jika tersedia).

## 5. Perubahan Arsitektur & Peningkatan Utama

- **Main Layout & NavigationManager:** Menggantikan 1440x900 fixed `AnchorPane` scaling dengan `AppShell` (`BorderPane`) yang responsif terhadap ukuran jendela, sidebar collapsible (`#0F2747`), topbar, breadcrumb dinamis, dan `NavigationManager` terpusat.
- **Dashboard Operasional:** Halaman Dashboard lengkap dengan 4 KPI cards, progress bar kehadiran harian, status personel, peringatan kontrak/sertifikasi/cuti, jadwal shift hari ini, dan tabel aktivitas terbaru.
- **Separation of Concerns:** Seluruh query SQL dipisahkan dari Controller ke `Repository` dengan `PreparedStatement`, menggunakan `AsyncUtil` (background thread + `Platform.runLater`) agar UI tidak freeze.
- **Keamanan & Perbaikan Bug:** Hashing password via `PasswordUtil` (SHA-256 + salt), perbaikan typo `DetaiPenempatan.fxml` menjadi `DetailPenempatan.fxml`, serta implementasi fitur **Cetak** (`PrinterJob`) dan **Export CSV/Excel** pada seluruh 7 modul laporan.
