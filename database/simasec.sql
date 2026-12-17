-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: simasec
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `absensi`
--

DROP TABLE IF EXISTS `absensi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `absensi` (
  `id_absensi` int(11) NOT NULL AUTO_INCREMENT,
  `tanggal` date NOT NULL,
  `nik` varchar(30) NOT NULL,
  `kode_lokasi` varchar(20) NOT NULL,
  `kode_shift` varchar(20) NOT NULL,
  `jam_masuk` time DEFAULT NULL,
  `jam_pulang` time DEFAULT NULL,
  `status_kehadiran` enum('Hadir','Izin','Sakit','Alpha','Terlambat') DEFAULT 'Hadir',
  `keterangan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id_absensi`),
  KEY `nik` (`nik`),
  KEY `kode_lokasi` (`kode_lokasi`),
  KEY `kode_shift` (`kode_shift`),
  CONSTRAINT `absensi_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `absensi_ibfk_2` FOREIGN KEY (`kode_lokasi`) REFERENCES `lokasi` (`kode_lokasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `absensi_ibfk_3` FOREIGN KEY (`kode_shift`) REFERENCES `shift` (`kode_shift`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `absensi`
--

LOCK TABLES `absensi` WRITE;
/*!40000 ALTER TABLE `absensi` DISABLE KEYS */;
/*!40000 ALTER TABLE `absensi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `audit_log` (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actor_user_id` bigint(20) DEFAULT NULL,
  `actor_email` varchar(190) DEFAULT NULL,
  `action_type` varchar(50) NOT NULL,
  `target_entity` varchar(50) NOT NULL,
  `target_id` varchar(100) DEFAULT NULL,
  `details` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`log_id`),
  KEY `idx_audit_created` (`created_at`),
  KEY `idx_audit_action` (`action_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `client`
--

DROP TABLE IF EXISTS `client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `client` (
  `kode_client` varchar(20) NOT NULL,
  `nama_client` varchar(100) NOT NULL,
  `alamat` text DEFAULT NULL,
  `nama_pic` varchar(100) DEFAULT NULL,
  `no_telepon` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`kode_client`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `client`
--

LOCK TABLES `client` WRITE;
/*!40000 ALTER TABLE `client` DISABLE KEYS */;
/*!40000 ALTER TABLE `client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detail_skala_kriteria`
--

DROP TABLE IF EXISTS `detail_skala_kriteria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `detail_skala_kriteria` (
  `id_skala` int(11) NOT NULL AUTO_INCREMENT,
  `kode_kriteria` varchar(10) NOT NULL,
  `skor` tinyint(4) NOT NULL,
  `deskripsi_skor` text NOT NULL,
  PRIMARY KEY (`id_skala`),
  UNIQUE KEY `unique_kriteria_skor` (`kode_kriteria`,`skor`),
  CONSTRAINT `fk_skala_kriteria` FOREIGN KEY (`kode_kriteria`) REFERENCES `kriteria_spk` (`kode_kriteria`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_detail_skala_skor` CHECK (`skor` between 1 and 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detail_skala_kriteria`
--

LOCK TABLES `detail_skala_kriteria` WRITE;
/*!40000 ALTER TABLE `detail_skala_kriteria` DISABLE KEYS */;
/*!40000 ALTER TABLE `detail_skala_kriteria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jabatan`
--

DROP TABLE IF EXISTS `jabatan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `jabatan` (
  `kode_jabatan` varchar(20) NOT NULL,
  `nama_jabatan` varchar(100) NOT NULL,
  `level_jabatan` varchar(50) DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `keterangan` text DEFAULT NULL,
  `deskripsi_tugas` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`kode_jabatan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jabatan`
--

LOCK TABLES `jabatan` WRITE;
/*!40000 ALTER TABLE `jabatan` DISABLE KEYS */;
/*!40000 ALTER TABLE `jabatan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `jadwal`
--

DROP TABLE IF EXISTS `jadwal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `jadwal` (
  `id_jadwal` int(11) NOT NULL AUTO_INCREMENT,
  `nik` varchar(30) NOT NULL,
  `kode_lokasi` varchar(20) NOT NULL,
  `tanggal` date NOT NULL,
  `kode_shift` varchar(20) NOT NULL,
  `jam_kerja` varchar(50) DEFAULT NULL,
  `status` enum('Terjadwal','Selesai','Izin','Alpha') DEFAULT 'Terjadwal',
  `catatan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id_jadwal`),
  KEY `nik` (`nik`),
  KEY `kode_lokasi` (`kode_lokasi`),
  KEY `kode_shift` (`kode_shift`),
  CONSTRAINT `jadwal_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `jadwal_ibfk_2` FOREIGN KEY (`kode_lokasi`) REFERENCES `lokasi` (`kode_lokasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `jadwal_ibfk_3` FOREIGN KEY (`kode_shift`) REFERENCES `shift` (`kode_shift`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `jadwal`
--

LOCK TABLES `jadwal` WRITE;
/*!40000 ALTER TABLE `jadwal` DISABLE KEYS */;
/*!40000 ALTER TABLE `jadwal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kontrak`
--

DROP TABLE IF EXISTS `kontrak`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `kontrak` (
  `id_kontrak` int(11) NOT NULL AUTO_INCREMENT,
  `nik` varchar(30) NOT NULL,
  `kode_client` varchar(20) DEFAULT NULL,
  `nomor_kontrak` varchar(50) NOT NULL,
  `jenis_kontrak` enum('PKWT','PKWTT','Harian Lepas','Lainnya') NOT NULL DEFAULT 'PKWT',
  `tanggal_mulai` date NOT NULL,
  `tanggal_selesai` date DEFAULT NULL COMMENT 'NULL = tanpa batas waktu (mis. PKWTT)',
  `durasi_bulan` int(11) DEFAULT NULL COMMENT 'Lama kontrak dalam bulan',
  `status` enum('Aktif','Berakhir') NOT NULL DEFAULT 'Aktif' COMMENT 'Berakhir = ditutup manual / diakhiri lebih awal',
  `keterangan` text DEFAULT NULL COMMENT 'Nilai kontrak / catatan tambahan',
  `file_kontrak` varchar(255) DEFAULT NULL COMMENT 'Path file upload (PDF/JPG/PNG, maks. 10 MB)',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id_kontrak`),
  UNIQUE KEY `uk_kontrak_nomor` (`nomor_kontrak`),
  KEY `idx_kontrak_nik` (`nik`),
  KEY `idx_kontrak_client` (`kode_client`),
  KEY `idx_kontrak_selesai` (`tanggal_selesai`),
  CONSTRAINT `fk_kontrak_client` FOREIGN KEY (`kode_client`) REFERENCES `client` (`kode_client`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_kontrak_security` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kontrak`
--

LOCK TABLES `kontrak` WRITE;
/*!40000 ALTER TABLE `kontrak` DISABLE KEYS */;
/*!40000 ALTER TABLE `kontrak` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kriteria_spk`
--

DROP TABLE IF EXISTS `kriteria_spk`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `kriteria_spk` (
  `kode_kriteria` varchar(10) NOT NULL,
  `nama_kriteria` varchar(100) NOT NULL,
  `jenis_kriteria` enum('Benefit','Cost') DEFAULT 'Benefit',
  `bobot_persen` decimal(5,2) NOT NULL,
  `keterangan` text DEFAULT NULL,
  `skala_penilaian` text DEFAULT NULL COMMENT 'Panduan skor 1-5 untuk metode SAW',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`kode_kriteria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kriteria_spk`
--

LOCK TABLES `kriteria_spk` WRITE;
/*!40000 ALTER TABLE `kriteria_spk` DISABLE KEYS */;
/*!40000 ALTER TABLE `kriteria_spk` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lokasi`
--

DROP TABLE IF EXISTS `lokasi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `lokasi` (
  `kode_lokasi` varchar(20) NOT NULL,
  `nama_lokasi` varchar(100) NOT NULL,
  `tipe_area` enum('Gudang','Perkantoran / Mall','Perbankan','Kawasan Industri','Perumahan / Residential') DEFAULT 'Perkantoran / Mall',
  `kode_client` varchar(20) DEFAULT NULL,
  `nama_pic_site` varchar(100) DEFAULT NULL,
  `alamat_lengkap` text DEFAULT NULL,
  `provinsi` varchar(100) DEFAULT NULL,
  `kota_kabupaten` varchar(100) DEFAULT NULL,
  `kode_pos` varchar(10) DEFAULT NULL,
  `no_telepon_site` varchar(20) DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`kode_lokasi`),
  KEY `kode_client` (`kode_client`),
  CONSTRAINT `lokasi_ibfk_1` FOREIGN KEY (`kode_client`) REFERENCES `client` (`kode_client`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lokasi`
--

LOCK TABLES `lokasi` WRITE;
/*!40000 ALTER TABLE `lokasi` DISABLE KEYS */;
/*!40000 ALTER TABLE `lokasi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `password_reset_requests`
--

DROP TABLE IF EXISTS `password_reset_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `password_reset_requests` (
  `request_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `status` enum('PENDING','COMPLETED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `requested_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `resolved_at` timestamp NULL DEFAULT NULL,
  `resolved_by` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`request_id`),
  KEY `fk_reset_user` (`user_id`),
  CONSTRAINT `fk_reset_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `password_reset_requests`
--

LOCK TABLES `password_reset_requests` WRITE;
/*!40000 ALTER TABLE `password_reset_requests` DISABLE KEYS */;
/*!40000 ALTER TABLE `password_reset_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `penempatan`
--

DROP TABLE IF EXISTS `penempatan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `penempatan` (
  `kode_penempatan` varchar(20) NOT NULL,
  `kode_client` varchar(20) NOT NULL,
  `nik` varchar(30) NOT NULL,
  `kode_jabatan` varchar(20) NOT NULL,
  `kode_lokasi` varchar(20) NOT NULL,
  `tanggal_mulai` date NOT NULL,
  `tanggal_selesai` date DEFAULT NULL,
  `status` enum('Aktif','Selesai','Dibatalkan') DEFAULT 'Aktif',
  `keterangan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`kode_penempatan`),
  KEY `kode_client` (`kode_client`),
  KEY `nik` (`nik`),
  KEY `kode_jabatan` (`kode_jabatan`),
  KEY `kode_lokasi` (`kode_lokasi`),
  CONSTRAINT `penempatan_ibfk_1` FOREIGN KEY (`kode_client`) REFERENCES `client` (`kode_client`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `penempatan_ibfk_2` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `penempatan_ibfk_3` FOREIGN KEY (`kode_jabatan`) REFERENCES `jabatan` (`kode_jabatan`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `penempatan_ibfk_4` FOREIGN KEY (`kode_lokasi`) REFERENCES `lokasi` (`kode_lokasi`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `penempatan`
--

LOCK TABLES `penempatan` WRITE;
/*!40000 ALTER TABLE `penempatan` DISABLE KEYS */;
/*!40000 ALTER TABLE `penempatan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pengajuan_izin`
--

DROP TABLE IF EXISTS `pengajuan_izin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pengajuan_izin` (
  `nomor_pengajuan` varchar(30) NOT NULL,
  `nik` varchar(30) NOT NULL,
  `jenis_pengajuan` enum('Izin Sakit','Izin Keperluan Keluarga','Izin Urusan Pribadi','Izin Tugas / Pelatihan','Izin Tinjau Lokasi','Izin Lainnya') NOT NULL,
  `tanggal_mulai` date NOT NULL,
  `tanggal_selesai` date NOT NULL,
  `lama_izin` int(11) DEFAULT NULL COMMENT 'Dalam hitungan hari',
  `alasan` text NOT NULL,
  `file_pengajuan` varchar(255) DEFAULT NULL COMMENT 'Path/URL lokasi upload dokumen pendukung',
  `status_pengajuan` enum('Pending','Disetujui','Ditolak') DEFAULT 'Pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`nomor_pengajuan`),
  KEY `nik` (`nik`),
  CONSTRAINT `pengajuan_izin_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pengajuan_izin`
--

LOCK TABLES `pengajuan_izin` WRITE;
/*!40000 ALTER TABLE `pengajuan_izin` DISABLE KEYS */;
/*!40000 ALTER TABLE `pengajuan_izin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `penilaian_security`
--

DROP TABLE IF EXISTS `penilaian_security`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `penilaian_security` (
  `id_penilaian` int(11) NOT NULL AUTO_INCREMENT,
  `nik` varchar(30) NOT NULL,
  `kode_kriteria` varchar(10) NOT NULL,
  `skor_nilai` int(11) DEFAULT NULL CHECK (`skor_nilai` between 1 and 5),
  `tanggal_penilaian` date DEFAULT NULL,
  `dinilai_oleh` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id_penilaian`),
  KEY `nik` (`nik`),
  KEY `kode_kriteria` (`kode_kriteria`),
  CONSTRAINT `penilaian_security_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE,
  CONSTRAINT `penilaian_security_ibfk_2` FOREIGN KEY (`kode_kriteria`) REFERENCES `kriteria_spk` (`kode_kriteria`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `penilaian_security`
--

LOCK TABLES `penilaian_security` WRITE;
/*!40000 ALTER TABLE `penilaian_security` DISABLE KEYS */;
/*!40000 ALTER TABLE `penilaian_security` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `security`
--

DROP TABLE IF EXISTS `security`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `security` (
  `nik` varchar(30) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `tempat_lahir` varchar(100) DEFAULT NULL,
  `tanggal_lahir` date DEFAULT NULL,
  `jenis_kelamin` enum('Laki-Laki','Perempuan') NOT NULL,
  `no_telepon` varchar(20) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `foto_profil` varchar(255) DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif','Izin') DEFAULT 'Aktif',
  `kode_jabatan` varchar(20) DEFAULT NULL,
  `tanggal_bergabung` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`nik`),
  KEY `kode_jabatan` (`kode_jabatan`),
  CONSTRAINT `security_ibfk_1` FOREIGN KEY (`kode_jabatan`) REFERENCES `jabatan` (`kode_jabatan`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `security`
--

LOCK TABLES `security` WRITE;
/*!40000 ALTER TABLE `security` DISABLE KEYS */;
/*!40000 ALTER TABLE `security` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sertifikasi`
--

DROP TABLE IF EXISTS `sertifikasi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sertifikasi` (
  `id_sertifikasi` int(11) NOT NULL AUTO_INCREMENT,
  `nik` varchar(30) NOT NULL,
  `jenis_sertifikasi` enum('Gada Pratama','Gada Madya','Gada Utama','KTA Security','Pelatihan Khusus','Lainnya') NOT NULL,
  `nomor_sertifikat` varchar(50) NOT NULL,
  `tanggal_terbit` date NOT NULL,
  `tanggal_berlaku` date DEFAULT NULL COMMENT 'Berlaku sampai. NULL = berlaku tanpa batas waktu',
  `instansi_penerbit` varchar(150) DEFAULT NULL,
  `file_sertifikat` varchar(255) DEFAULT NULL COMMENT 'Path file upload (PDF/JPG/PNG, maks. 5 MB)',
  `keterangan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id_sertifikasi`),
  KEY `idx_sertifikasi_nik` (`nik`),
  KEY `idx_sertifikasi_berlaku` (`tanggal_berlaku`),
  CONSTRAINT `fk_sertifikasi_security` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sertifikasi`
--

LOCK TABLES `sertifikasi` WRITE;
/*!40000 ALTER TABLE `sertifikasi` DISABLE KEYS */;
/*!40000 ALTER TABLE `sertifikasi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shift`
--

DROP TABLE IF EXISTS `shift`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shift` (
  `kode_shift` varchar(20) NOT NULL,
  `nama_shift` varchar(50) NOT NULL,
  `jam_masuk` time NOT NULL,
  `jam_pulang` time NOT NULL,
  `melewati_hari_berikutnya` enum('Ya','Tidak') DEFAULT 'Tidak',
  `keterangan` text DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`kode_shift`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shift`
--

LOCK TABLES `shift` WRITE;
/*!40000 ALTER TABLE `shift` DISABLE KEYS */;
/*!40000 ALTER TABLE `shift` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `standar_area_kriteria`
--

DROP TABLE IF EXISTS `standar_area_kriteria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `standar_area_kriteria` (
  `id_standar` int(11) NOT NULL AUTO_INCREMENT,
  `kode_kriteria` varchar(10) NOT NULL,
  `tipe_area` varchar(50) NOT NULL,
  `nilai_standar` tinyint(4) NOT NULL DEFAULT 4,
  PRIMARY KEY (`id_standar`),
  UNIQUE KEY `unique_kriteria_area` (`kode_kriteria`,`tipe_area`),
  CONSTRAINT `fk_standar_kriteria` FOREIGN KEY (`kode_kriteria`) REFERENCES `kriteria_spk` (`kode_kriteria`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_standar_area_skor` CHECK (`nilai_standar` between 1 and 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `standar_area_kriteria`
--

LOCK TABLES `standar_area_kriteria` WRITE;
/*!40000 ALTER TABLE `standar_area_kriteria` DISABLE KEYS */;
/*!40000 ALTER TABLE `standar_area_kriteria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_settings`
--

DROP TABLE IF EXISTS `system_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `system_settings` (
  `setting_id` int(11) NOT NULL,
  `company_name` varchar(150) NOT NULL,
  `company_address` text NOT NULL,
  `company_phone` varchar(50) DEFAULT NULL,
  `company_email` varchar(120) DEFAULT NULL,
  `company_logo_path` varchar(255) DEFAULT NULL,
  `report_city` varchar(100) NOT NULL,
  `signer_name` varchar(150) NOT NULL,
  `signer_title` varchar(150) NOT NULL,
  `toleransi_terlambat_menit` int(11) NOT NULL DEFAULT 15,
  `peringatan_kontrak_hari` int(11) NOT NULL DEFAULT 30,
  `peringatan_sertifikasi_hari` int(11) NOT NULL DEFAULT 30,
  `min_password_length` int(11) NOT NULL DEFAULT 8,
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `ambang_skor_spk` int(11) NOT NULL DEFAULT 75,
  `durasi_default_kontrak_bulan` int(11) NOT NULL DEFAULT 12,
  `max_lama_izin_hari` int(11) NOT NULL DEFAULT 7,
  `require_password_alphanumeric` tinyint(1) NOT NULL DEFAULT 1,
  `max_login_attempts` int(11) NOT NULL DEFAULT 5,
  `lockout_minutes` int(11) NOT NULL DEFAULT 15,
  `superadmin_recovery_hash` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`setting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_settings`
--

LOCK TABLES `system_settings` WRITE;
/*!40000 ALTER TABLE `system_settings` DISABLE KEYS */;
INSERT INTO `system_settings` VALUES (1,'PT. WING KIT JAYA','Jl. Sinoman No.878A, RT.10/RW.08, Sidorejo Lor, Kec. Sidorejo, Kota Salatiga, Jawa Tengah 50714','(0298) 343-2406 | 0813-2624-2076','pt_wingkitjaya@simasec.id','logo_perusahaan/company_logo_1797398810812.png','Salatiga','Arnold Jefry Lumingas','Direktur Utama',15,30,30,8,'2026-12-17 09:30:03',75,12,7,1,5,1,'pbkdf2$65536$q+6PqjTSlceQDoQFcMBsug==$ajjPl7Yg9mxvKq/YLu4hMlen5WjID0EdgXXQ2wGTyng=');
/*!40000 ALTER TABLE `system_settings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `full_name` varchar(150) NOT NULL,
  `email` varchar(190) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role_code` varchar(30) NOT NULL,
  `account_status` varchar(20) NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `last_login_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`),
  CONSTRAINT `chk_users_role` CHECK (`role_code` in ('SUPERADMIN','ADMIN_OPERASIONAL','OPERATOR')),
  CONSTRAINT `chk_users_status` CHECK (`account_status` in ('ACTIVE','INACTIVE'))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'Super Admin Default','superadmin@simasec.id','pbkdf2$65536$P1+C0+eN1izsJPRCDRbPaA==$6kzF2W96kgCF5TWXOaxvPeHFJQ833bGAJyzKElrfTII=','SUPERADMIN','ACTIVE','2026-12-14 18:35:19','2026-12-17 09:46:06','2026-12-17 09:46:06'),(2,'Admin Operasional','operasional@simasec.id','pbkdf2$65536$ZcnyvTnByv8Ub1keztnbDw==$7BPBd9XGEi3MGQD0ZJgonBTXCIjiTVM3jnq/P/xYIMA=','ADMIN_OPERASIONAL','ACTIVE','2026-12-14 18:35:20','2026-12-17 09:19:03','2026-12-17 09:19:03'),(3,'Bagus Pratama','operator@simasec.id','pbkdf2$65536$nH1I4oC3fvf0vkOCMtU43A==$5qWgOjlgVC5d/KwNunEwdnB+40BWCGzME8buBWmScH4=','OPERATOR','ACTIVE','2026-12-14 18:35:20','2026-12-17 09:33:14','2026-12-17 09:21:37');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'simasec'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-17 17:51:40
