# 🛡️ SIMASEC — Security Management Information System

**SIMASEC** (*Sistem Informasi Manajemen Security*) is a modular JavaFX desktop application (v2.0.0) designed to manage security personnel, client placements, shift scheduling, attendance, leave/permissions, certification & contract documents, and operational reporting.

---

## 📖 About The Project

SIMASEC streamlines day-to-day security operations for security service providers. Built on a layered architecture (`Controller` → `Service` / `Repository` → `MySQL`), it separates UI rendering from database queries, runs data operations asynchronously via `AsyncUtil` to keep the interface responsive, and provides a Decision Support System (SPK) using the **Simple Additive Weighting (SAW)** method to recommend optimal security personnel placements.

---

## ✨ Features

- **🔐 Authentication & Session Management**: Secure login with PBKDF2 password hashing (`PasswordUtil`), configurable login attempt lockout, **Password Reset Request & Recovery Key** flow, remember-username preference, role-based session handling (`SessionManager`), and audit logging.
- **📊 Operational Dashboard**: Real-time overview with KPI cards, daily attendance progress, personnel status summary, expiring contract/certification & leave alerts, today's shift schedule, and recent activity logs.
- **🗂️ Master Data Management**: Full CRUD and detail views for Security Personnel, Clients, Work Locations, Positions (*Jabatan*), Shifts, SPK Criteria, and Competency Assessments.
- **⚙️ Operational Management**:
  - Personnel Placement (*Penempatan*) and **SAW-based Placement Recommendations** (*Rekomendasi Penempatan*)
  - Shift Scheduling (*Jadwal*)
  - Attendance Tracking (*Absensi*)
  - Leave & Permission Requests (*Pengajuan Izin*) with supporting document uploads
- **📄 Document Management**: Tracking for Employment Contracts (*Kontrak*) and Security Certifications (*Sertifikasi*) with configurable expiration alerts (60 days for contracts, 90 days for certifications).
- **📑 Reporting Hub**: 7 report modules (Security Data, Placement, Schedule, Attendance, Leave & Permissions, Documents, and Performance) supporting **JasperReports** (`.jrxml`), direct printing, and CSV export.
- **🛠️ System Settings**: Configurable application and operational settings (*Pengaturan Sistem*).

---

## 🛠️ Built With

- **Language**: Java 11
- **UI Framework**: JavaFX 13 (`javafx-controls`, `javafx-fxml`) + FXML & CSS
- **Database**: MySQL (`mysql-connector-j` 9.6.0)
- **Reporting**: JasperReports 6.21.3
- **Build System**: Apache Maven (`javafx-maven-plugin` 0.0.4)
- **IDE**: Apache NetBeans IDE

---

## 📸 Screenshots

### 1. Login Page
![Login Page](KKP/UIUX%20SIMASEC/01_Auth_Dashboard/01_Login.png)

### 2. Operational Dashboard
![Operational Dashboard](KKP/UIUX%20SIMASEC/01_Auth_Dashboard/02_Dashboard.png)

### 3. Data Security
![Data Security](KKP/UIUX%20SIMASEC/02_MasterData/03_DataSecurity.png)

### 4. Penilaian Kompetensi
![Penilaian Kompetensi](KKP/UIUX%20SIMASEC/02_MasterData/06_PenilaianKompetensi.png)

### 5. Kriteria SPK
![Kriteria SPK](KKP/UIUX%20SIMASEC/02_MasterData/19_KriteriaSpk.png)

### 6. Rekomendasi Penempatan (SPK SAW)
![Rekomendasi Penempatan](KKP/UIUX%20SIMASEC/03_Operasional/25_RekomendasiPenempatan.png)

### 7. Jadwal Shift
![Jadwal Shift](KKP/UIUX%20SIMASEC/03_Operasional/26_Jadwal.png)

### 8. Absensi Harian
![Absensi Harian](KKP/UIUX%20SIMASEC/03_Operasional/29_Absensi.png)

### 9. Kontrak Kerja
![Kontrak Kerja](KKP/UIUX%20SIMASEC/04_Dokumen/38_Kontrak.png)

### 10. Pusat Laporan
![Pusat Laporan](KKP/UIUX%20SIMASEC/05_Laporan/41_LaporanHub.png)

---

## 📋 Requirements

- **JDK**: Java Development Kit 11 or higher (compatible with JDK 11–21)
- **IDE**: Apache NetBeans IDE (with Maven support)
- **Build Tool**: Apache Maven (bundled with NetBeans or standalone)
- **Database**: MySQL Server

---

## 🚀 Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/mrizkirabbani20-ops/SIMASEC.git
   cd SIMASEC
   ```

2. **Configure the database**
   - Ensure MySQL Server is running and create the `simasec` database (see [Database Configuration](#-database-configuration)).

3. **Open in Apache NetBeans IDE**
   - Launch Apache NetBeans IDE.
   - Select **File > Open Project...** and choose the `SIMASEC` folder.
   - Wait for Maven to resolve and download project dependencies.

---

## ▶️ How to Run

### Using Apache NetBeans IDE
1. Ensure your MySQL Server is running and the `simasec` database is configured.
2. Right-click the `SIMASEC` project in the **Projects** panel and select **Clean and Build**.
3. Click **Run** (or press `F6`) to launch the application.

### Using Maven CLI
```bash
mvn clean javafx:run
```

---

## 📁 Project Structure

```text
SIMASEC/
├── database/
│   ├── simasec.sql                  # Clean database schema & essential seed dump (users & system_settings)
│   └── migrations/                  # SQL migration scripts (01–05)
├── foto_profil/                     # Security personnel profile photos
├── logo_perusahaan/                 # Company logo assets
├── KKP/
│   ├── DIAGRAM UML/                 # UML diagrams (.drawio & .pdf)
│   ├── LAPORAN/                     # KKP report documents
│   └── UIUX SIMASEC/                # UI/UX application screenshots (49 pages)
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── module-info.java
│   │   │   ├── Koneksi/             # Legacy connection compatibility wrapper
│   │   │   └── com/mycompany/simasec/
│   │   │       ├── Components/      # Reusable UI components (IconHelper, StatusBadge, Pagination, Dialogs)
│   │   │       ├── config/          # AppConfig & DatabaseConfig
│   │   │       ├── Core/            # App entry point, Login, AppShell, Dashboard, Navigation & Session
│   │   │       ├── Dokumen/         # Contract & Certification controllers
│   │   │       ├── Koneksi/         # Centralized DatabaseConnection
│   │   │       ├── Laporan/         # Report Hub & 7 sub-report controllers
│   │   │       ├── MasterData/      # Master Data & Competency Assessment controllers
│   │   │       ├── Model/           # Domain models
│   │   │       ├── Operasional/     # Placement, SPK Recommendation, Schedule, Attendance, Leave controllers
│   │   │       ├── Repository/      # JDBC data access layer
│   │   │       ├── Service/         # Business logic (e.g., SpkService for SAW)
│   │   │       └── Utils/           # Async, Date, FileUpload, Password, Print, Validation utilities
│   │   └── resources/
│   │       └── com/mycompany/simasec/
│   │           ├── reports/         # JasperReports (.jrxml) templates
│   │           ├── styles/          # theme.css, global.css, components.css, pages.css
│   │           └── views/           # FXML views (auth, core, dashboard, masterdata, operasional, dokumen, laporan)
├── nbactions.xml                    # NetBeans Maven run/debug/profile actions
├── pom.xml                          # Maven project & dependency configuration
└── README.md
```

---

## 🗄️ Database Configuration

By default, the application connects to a local MySQL database named `simasec` as configured in `src/main/java/com/mycompany/simasec/config/DatabaseConfig.java`:

- **URL**: `jdbc:mysql://localhost:3306/simasec?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true`
- **User**: `root`
- **Password**: *(empty)*

You can override these defaults using environment variables or Java system properties:

| Setting | Environment Variable | System Property |
| :--- | :--- | :--- |
| Database URL | `SIMASEC_DB_URL` | `simasec.db.url` |
| Username | `SIMASEC_DB_USER` | `simasec.db.user` |
| Password | `SIMASEC_DB_PASSWORD` | `simasec.db.password` |

### Database Import & Migrations
1. Create a MySQL database named `simasec` and import `database/simasec.sql` via MySQL CLI or phpMyAdmin (contains all 19 table structures plus essential `users` and `system_settings` data, with operational tables emptied for a clean start):
   ```bash
   mysql -u root -p simasec < database/simasec.sql
   ```
2. If upgrading an existing schema, incremental SQL migration scripts are located in `database/migrations/`:
   1. `01_create_and_migrate_detail_skala_kriteria.sql`
   2. `02_drop_legacy_skala_penilaian_column.sql`
   3. `03_create_and_migrate_standar_area_kriteria.sql`
   4. `04_create_users_and_audit_log.sql`
   5. `05_create_system_settings.sql`

---

## 💡 Usage

1. **Login**: Launch the application to open the Login screen. Enter a valid corporate email (or username alias) and password from your `users` table (with optional *Remember Me* username saving) and click **Login**.
2. **Dashboard**: After authentication, the main `AppShell` opens on the **Dashboard**, displaying KPI summaries, attendance progress, expiring document alerts, today's shift schedule, and recent activities.
3. **Navigation**: Use the collapsible left sidebar to switch between **Master Data**, **Operasional**, **Dokumen**, **Laporan**, and **Pengaturan Sistem** (visible modules and actions adapt to your role).

---

## 🔐 Roles & Permissions

SIMASEC enforces role-based access control (`AuthorizationService`) with **3 fixed roles**:

| Role | Code | Access Scope |
| :--- | :--- | :--- |
| **Super Admin** | `SUPERADMIN` | **Full Access** across all modules, including Master Data (with SPK Criteria CRUD), Operational & Leave Approval, Documents, Reports (View/Export/Print), User Management, Audit Logs, and System Settings. |
| **Admin Operasional** | `ADMIN_OPERASIONAL` | **Operational & Master Management**: Full CRUD on Master Data (*Kriteria SPK* is **read-only**), full CRUD on Operational modules + Leave Approval, full CRUD on Documents (Certifications & Contracts), and Reports (View, Export CSV, Print). Cannot manage users or system settings. |
| **Operator** | `OPERATOR` | **Frontline / Read & Input**: Read-only access to Dashboard, Master Data, Placement, Schedule, Documents, and Reports (View only). Can **View & Create** Attendance (*Absensi*) and Leave/Permission requests (*Cuti & Izin*), without update, delete, or approval permissions. |

---

## 👤 User Accounts

The seed data in `database/simasec.sql` includes the following accounts. `AuthRepository` supports logging in using either the **Corporate Email** or the **Username Alias**:

| Role | Full Name | Corporate Email | Username Alias | Password | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `SUPERADMIN` | Super Admin Default | `superadmin@simasec.id` | `superadmin` | *PBKDF2-hashed in `simasec.sql` (replace with your password)* | `ACTIVE` |
| `ADMIN_OPERASIONAL` | Admin Operasional | `operasional@simasec.id` | `admin` | *PBKDF2-hashed in `simasec.sql` (replace with your password)* | `ACTIVE` |
| `OPERATOR` | Bagus Pratama | `operator@simasec.id` | `petugas` | *PBKDF2-hashed in `simasec.sql` (replace with your password)* | `ACTIVE` |

> **Note:** Passwords are stored using PBKDF2 (`pbkdf2$65536$...`) in the `users` table. Super Admin can create, update, deactivate, or reset user accounts—as well as approve user password reset requests—from the **Dashboard** user management panel. A **Recovery Key** mechanism is also available for Super Admin password recovery from the Login screen.

---

## 🔄 Workflow

```mermaid
flowchart LR
    A["1. Login (Auth & Role)"] --> B["2. Master Data Setup"]
    B --> C["3. Competency & SPK Criteria"]
    C --> D["4. SAW Placement Recommendation"]
    D --> E["5. Placement & Shift Scheduling"]
    E --> F["6. Daily Attendance & Leave/Permission"]
    F --> G["7. Contract & Certification Monitoring"]
    G --> H["8. Reports (JasperReports / CSV / Print)"]
```

1. **Authentication (`Login`)**: Users sign in with corporate email/alias and password; `SessionManager` loads the user's role (`SUPERADMIN`, `ADMIN_OPERASIONAL`, or `OPERATOR`) and records the login in `audit_log`.
2. **Master Data Setup**: Admin configures Clients, Work Locations, Positions (*Jabatan*), Shifts, and Security Personnel (*Data Security*).
3. **SPK Criteria & Competency Assessment**: Super Admin defines SPK criteria weights/scales (*Kriteria SPK*), and personnel are scored via *Penilaian Kompetensi*.
4. **SAW Placement Recommendation & Placement**: `SpkService` calculates **Simple Additive Weighting (SAW)** scores against location area standards (*Rekomendasi Penempatan*) to assist creating official Placements (*Penempatan*).
5. **Scheduling, Attendance & Leave**: Personnel are assigned to shift schedules (*Jadwal*); daily attendance (*Absensi*) and leave/permission requests (*Pengajuan Izin*) are recorded by Operators/Admins and approved by Admin Operasional/Super Admin.
6. **Document Monitoring**: Contracts (*Kontrak*) and Certifications (*Sertifikasi*) are tracked with automatic expiration alerts (60 days for contracts, 90 days for certifications).
7. **Reporting & Audit**: Authorized users generate, print, or export CSV reports across all 7 report modules in *Pusat Laporan*.

---

## 🤝 Contributing

Contributions are welcome! To contribute:

1. Fork the repository.
2. Create a new feature branch (`git checkout -b feature/your-feature`).
3. Commit your changes (`git commit -m "Add your feature"`).
4. Push to the branch (`git push origin feature/your-feature`).
5. Open a Pull Request.

---

## 📄 License

This project currently has no specified license.

---

## 👤 Author

**Muhammad Rizki Rabbani**
- GitHub: [@mrizkirabbani20-ops](https://github.com/mrizkirabbani20-ops)
- Email: `mrizkirabbani20@gmail.com`
