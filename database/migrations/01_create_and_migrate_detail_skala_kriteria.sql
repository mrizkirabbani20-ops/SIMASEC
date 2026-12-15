-- ============================================================================
-- Migrasi 01: Pemisahan Skala Penilaian SPK (SAW) ke detail_skala_kriteria
-- Database  : simasec (MariaDB 10.4.32 / MySQL InnoDB)
-- Catatan   : Jalankan backup database (mysqldump) sebelum mengeksekusi skrip.
--             Kolom legacy kriteria_spk.skala_penilaian TIDAK dihapus di sini.
-- ============================================================================

-- 1. Backup tabel kriteria_spk sebagai pengaman tambahan di dalam database
CREATE TABLE IF NOT EXISTS kriteria_spk_backup_skala AS
SELECT * FROM kriteria_spk;

-- 2. Buat tabel detail_skala_kriteria
CREATE TABLE IF NOT EXISTS detail_skala_kriteria (
    id_skala INT AUTO_INCREMENT PRIMARY KEY,
    kode_kriteria VARCHAR(10) NOT NULL,
    skor TINYINT NOT NULL,
    deskripsi_skor TEXT NOT NULL,

    CONSTRAINT fk_skala_kriteria
        FOREIGN KEY (kode_kriteria)
        REFERENCES kriteria_spk(kode_kriteria)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT chk_detail_skala_skor
        CHECK (skor BETWEEN 1 AND 5),

    UNIQUE KEY unique_kriteria_skor (kode_kriteria, skor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 3. Catatan migrasi data lama:
-- Data pada kriteria_spk.skala_penilaian diparsing baris demi baris:
--   - "Skor 5: <desc>"   -> skor = 5
--   - "Skor 4: <desc>"   -> skor = 4
--   - "Skor 3: <desc>"   -> skor = 3
--   - "Skor 2: <desc>"   -> skor = 2
--   - "Skor 1: <desc>"   -> skor = 1
--   - "Skor 1-2: <desc>" -> skor = 1 dan skor = 2 dengan deskripsi yang sama
-- Proses parsing dan insert dijalankan secara transaksional melalui MigrateSkalaSpk
-- agar setiap baris divalidasi (rentang 1..5, tidak kosong, tidak duplikat).

-- 4. Query verifikasi pasca migrasi:
-- SELECT k.kode_kriteria, k.nama_kriteria, COUNT(d.id_skala) AS jumlah_skala
-- FROM kriteria_spk k
-- LEFT JOIN detail_skala_kriteria d ON d.kode_kriteria = k.kode_kriteria
-- GROUP BY k.kode_kriteria, k.nama_kriteria
-- ORDER BY k.kode_kriteria;
