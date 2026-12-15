-- ============================================================================
-- Migrasi 05: Tabel system_settings untuk Pengaturan Sistem & Kop Laporan
-- Database  : simasec (MariaDB 10.4.32 / MySQL InnoDB)
-- ============================================================================

CREATE TABLE IF NOT EXISTS system_settings (
    setting_id INT PRIMARY KEY,
    company_name VARCHAR(150) NOT NULL,
    company_address TEXT NOT NULL,
    company_phone VARCHAR(50) DEFAULT NULL,
    company_email VARCHAR(120) DEFAULT NULL,
    company_logo_path VARCHAR(255) DEFAULT NULL,
    report_city VARCHAR(100) NOT NULL,
    signer_name VARCHAR(150) NOT NULL,
    signer_title VARCHAR(150) NOT NULL,
    toleransi_terlambat_menit INT NOT NULL DEFAULT 15,
    peringatan_kontrak_hari INT NOT NULL DEFAULT 30,
    peringatan_sertifikasi_hari INT NOT NULL DEFAULT 30,
    min_password_length INT NOT NULL DEFAULT 8,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT IGNORE INTO system_settings (
    setting_id, company_name, company_address, company_phone, company_email,
    company_logo_path, report_city, signer_name, signer_title,
    toleransi_terlambat_menit, peringatan_kontrak_hari, peringatan_sertifikasi_hari, min_password_length
) VALUES (
    1,
    'PT. SIMASEC GUARD NUSANTARA',
    'Jl. Jend. Sudirman Kav. 52, Kebayoran Baru, Jakarta Selatan 12190',
    '(021) 555-1234',
    'operasional@simasec.id',
    NULL,
    'Jakarta Selatan',
    'Rahmat Hidayat',
    'Direktur Operasional',
    15,
    30,
    30,
    8
);
