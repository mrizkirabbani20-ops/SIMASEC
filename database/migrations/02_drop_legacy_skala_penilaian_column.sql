-- ============================================================================
-- Migrasi 02 (OPSIONAL / LANGKAH TERPISAH): Hapus kolom legacy skala_penilaian
-- PERINGATAN:
--   Jalankan HANYA setelah:
--   1. Backup database tersedia.
--   2. Seluruh data di detail_skala_kriteria terverifikasi lengkap (1..5 per kriteria).
--   3. Aplikasi sudah diuji dan tidak ada lagi query ke kriteria_spk.skala_penilaian.
-- ============================================================================

-- ALTER TABLE kriteria_spk DROP COLUMN skala_penilaian;
