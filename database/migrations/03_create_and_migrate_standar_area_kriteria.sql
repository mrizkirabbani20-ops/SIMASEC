-- ============================================================================
-- Migrasi 03: Tabel Standar Skor Minimum per Tipe Area (standar_area_kriteria)
-- Database  : simasec (MariaDB 10.4.32 / MySQL InnoDB)
-- ============================================================================

CREATE TABLE IF NOT EXISTS standar_area_kriteria (
    id_standar INT AUTO_INCREMENT PRIMARY KEY,
    kode_kriteria VARCHAR(10) NOT NULL,
    tipe_area VARCHAR(50) NOT NULL,
    nilai_standar TINYINT NOT NULL DEFAULT 4,

    CONSTRAINT fk_standar_kriteria
        FOREIGN KEY (kode_kriteria)
        REFERENCES kriteria_spk(kode_kriteria)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT chk_standar_area_skor
        CHECK (nilai_standar BETWEEN 1 AND 5),

    UNIQUE KEY unique_kriteria_area (kode_kriteria, tipe_area)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
