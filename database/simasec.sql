-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 15 Des 2026 pada 23.29
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `simasec`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `absensi`
--

CREATE TABLE `absensi` (
  `id_absensi` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `nik` varchar(30) NOT NULL,
  `kode_lokasi` varchar(20) NOT NULL,
  `kode_shift` varchar(20) NOT NULL,
  `jam_masuk` time DEFAULT NULL,
  `jam_pulang` time DEFAULT NULL,
  `status_kehadiran` enum('Hadir','Izin','Sakit','Alpha','Terlambat') DEFAULT 'Hadir',
  `keterangan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `absensi`
--

INSERT INTO `absensi` (`id_absensi`, `tanggal`, `nik`, `kode_lokasi`, `kode_shift`, `jam_masuk`, `jam_pulang`, `status_kehadiran`, `keterangan`, `created_at`, `updated_at`) VALUES
(1, '2026-12-03', '31750519108805', 'LOK-001', 'SHF-01', '07:00:00', '15:56:00', 'Hadir', 'Hadir', '2026-12-03 04:16:24', '2026-12-11 14:53:44'),
(2, '2026-12-07', '31750325129003', 'LOK-001', 'SHF-01', '06:55:00', '15:05:00', 'Hadir', '', '2026-12-07 13:33:34', '2026-12-11 14:53:44'),
(3, '2026-12-15', '31750325129003', 'LOK-001', 'SHF-01', '06:50:00', '15:14:00', 'Hadir', '', '2026-12-14 19:47:48', '2026-12-14 19:47:48'),
(4, '2026-12-15', '31750428020004', 'LOK-001', 'SHF-01', '06:58:00', '15:15:00', 'Hadir', '', '2026-12-14 20:07:51', '2026-12-14 20:07:51'),
(5, '2026-12-16', '31750325129003', 'LOK-001', 'SHF-01', '07:58:00', '15:01:00', 'Terlambat', '', '2026-12-15 17:42:18', '2026-12-15 17:42:18'),
(6, '2026-12-16', '31750428020004', 'LOK-001', 'SHF-01', '06:54:00', '15:01:00', 'Hadir', '', '2026-12-15 17:42:47', '2026-12-15 17:42:47');

-- --------------------------------------------------------

--
-- Struktur dari tabel `audit_log`
--

CREATE TABLE `audit_log` (
  `log_id` bigint(20) NOT NULL,
  `actor_user_id` bigint(20) DEFAULT NULL,
  `actor_email` varchar(190) DEFAULT NULL,
  `action_type` varchar(50) NOT NULL,
  `target_entity` varchar(50) NOT NULL,
  `target_id` varchar(100) DEFAULT NULL,
  `details` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `audit_log`
--

INSERT INTO `audit_log` (`log_id`, `actor_user_id`, `actor_email`, `action_type`, `target_entity`, `target_id`, `details`, `created_at`) VALUES
(1, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 18:59:09'),
(2, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-14 18:59:09'),
(3, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-14 18:59:09'),
(4, 1, 'superadmin@simasec.id', 'USER_CREATE', 'users', '4', 'Menambahkan user siti.test@simasec.id dengan role OPERATOR', '2026-12-14 18:59:10'),
(5, 1, 'superadmin@simasec.id', 'USER_UPDATE', 'users', '4', 'Memperbarui user siti.test@simasec.id (role=ADMIN_OPERASIONAL, status=ACTIVE)', '2026-12-14 18:59:10'),
(6, 1, 'superadmin@simasec.id', 'USER_DEACTIVATE', 'users', '4', 'Mengubah status akun siti.test@simasec.id menjadi INACTIVE', '2026-12-14 18:59:10'),
(7, 1, 'superadmin@simasec.id', 'USER_DELETE', 'users', '4', 'Menghapus akun siti.test@simasec.id (ADMIN_OPERASIONAL)', '2026-12-14 18:59:10'),
(8, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 19:21:20'),
(9, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-14 19:23:09'),
(10, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-14 19:24:01'),
(11, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 19:36:36'),
(12, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-14 19:37:05'),
(13, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 19:43:04'),
(14, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-14 19:48:25'),
(15, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-14 19:52:59'),
(16, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-14 19:54:39'),
(17, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-14 20:04:39'),
(18, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-14 20:05:19'),
(19, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-14 20:39:36'),
(20, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-14 20:52:17'),
(21, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 20:56:20'),
(22, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 21:15:36'),
(23, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 21:43:01'),
(24, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 21:57:37'),
(25, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 22:15:31'),
(26, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 22:18:28'),
(27, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 22:23:18'),
(28, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 22:34:31'),
(29, 1, 'superadmin@simasec.id', 'USER_UPDATE', 'users', '2', 'Memperbarui user operasional@simasec.id (role=ADMIN_OPERASIONAL, status=INACTIVE)', '2026-12-14 22:35:12'),
(30, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-14 22:42:22'),
(31, 1, 'superadmin@simasec.id', 'USER_UPDATE', 'users', '2', 'Memperbarui user operasional@simasec.id (role=ADMIN_OPERASIONAL, status=ACTIVE)', '2026-12-14 22:42:35'),
(32, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 03:13:43'),
(33, 2, 'operasional@simasec.id', 'AUTH_LOGIN', 'users', '2', 'Login berhasil sebagai ADMIN_OPERASIONAL', '2026-12-15 03:18:34'),
(34, 3, 'operator@simasec.id', 'AUTH_LOGIN', 'users', '3', 'Login berhasil sebagai OPERATOR', '2026-12-15 03:30:42'),
(35, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 03:49:51'),
(36, 1, 'superadmin@simasec.id', 'SETTINGS_UPDATE', 'system_settings', '1', 'Memperbarui pengaturan sistem & kop laporan (PT. SIMASEC GUARD NUSANTARA)', '2026-12-15 14:50:35'),
(37, 1, 'superadmin@simasec.id', 'SETTINGS_UPDATE', 'system_settings', '1', 'Memperbarui pengaturan sistem & kop laporan (PT. SIMASEC GUARD NUSANTARA)', '2026-12-15 14:56:59'),
(38, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:02:11'),
(39, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:06:29'),
(40, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:18:25'),
(41, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:24:49'),
(42, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:36:36'),
(43, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:49:35'),
(44, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 15:59:18'),
(45, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 16:27:47'),
(46, 1, 'superadmin@simasec.id', 'SETTINGS_UPDATE', 'system_settings', '1', 'Memperbarui pengaturan sistem & kop laporan (PT. SIMASEC GUARD NUSANTARA)', '2026-12-15 17:07:12'),
(47, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 17:31:21'),
(48, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 17:40:57'),
(49, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 17:45:31'),
(50, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 17:59:58'),
(51, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 18:17:17'),
(52, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 18:32:23'),
(53, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 18:45:36'),
(54, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 18:50:09'),
(55, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 19:02:39'),
(56, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 19:04:45'),
(57, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 19:28:34'),
(58, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 19:38:00'),
(59, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 19:44:24'),
(60, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 20:06:45'),
(61, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 20:35:08'),
(62, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 20:41:20'),
(63, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 20:46:41'),
(64, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 20:55:38'),
(65, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 21:01:04'),
(66, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 21:08:20'),
(67, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 21:27:53'),
(68, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 21:47:22'),
(69, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 21:53:19'),
(70, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 22:01:46'),
(71, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 22:27:06'),
(72, 1, 'superadmin@simasec.id', 'AUTH_LOGIN', 'users', '1', 'Login berhasil sebagai SUPERADMIN', '2026-12-15 22:28:18');

-- --------------------------------------------------------

--
-- Struktur dari tabel `client`
--

CREATE TABLE `client` (
  `kode_client` varchar(20) NOT NULL,
  `nama_client` varchar(100) NOT NULL,
  `alamat` text DEFAULT NULL,
  `nama_pic` varchar(100) DEFAULT NULL,
  `no_telepon` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `client`
--

INSERT INTO `client` (`kode_client`, `nama_client`, `alamat`, `nama_pic`, `no_telepon`, `email`, `status`, `created_at`, `updated_at`) VALUES
('CL-001', 'PT Bank Mandiri Utama', 'Jl. Jend. Sudirman No. 55, Jakarta Selatan', 'Budi Santoso', '021-5551234', 'pic.facility@bankmandiri.co.id', 'Aktif', '2026-10-09 23:06:09', '2026-12-11 14:53:44'),
('CL-002', 'PT Mal Nusantara Jaya', 'Jl. HR Rasuna Said Blok X-5, Jakarta Selatan', 'Siska Handayani', '021-5229876', 'siska.property@malnusantara.com', 'Aktif', '2026-10-09 23:06:42', '2026-12-11 14:53:44'),
('CL-003', 'PT Logistik Terpadu Indonesia', 'Kawasan Industri MM2100 Blok C-3, Cikarang', 'Hendra Wijaya', '021-8984321', 'h.wijaya@logistikterpadu.co.id', 'Aktif', '2026-10-09 23:07:16', '2026-12-11 14:53:44');

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_skala_kriteria`
--

CREATE TABLE `detail_skala_kriteria` (
  `id_skala` int(11) NOT NULL,
  `kode_kriteria` varchar(10) NOT NULL,
  `skor` tinyint(4) NOT NULL,
  `deskripsi_skor` text NOT NULL
) ;

--
-- Dumping data untuk tabel `detail_skala_kriteria`
--

INSERT INTO `detail_skala_kriteria` (`id_skala`, `kode_kriteria`, `skor`, `deskripsi_skor`) VALUES
(1, 'C01', 1, '< 1 Tahun / Pemula'),
(2, 'C01', 2, '< 1 Tahun / Pemula'),
(3, 'C01', 3, '1 - 2 Tahun Pengalaman'),
(4, 'C01', 4, '3 - 5 Tahun Pengalaman'),
(5, 'C01', 5, '> 5 Tahun Pengalaman'),
(6, 'C02', 1, 'SMP / Sederajat ke bawah'),
(7, 'C02', 2, 'SMP / Sederajat ke bawah'),
(8, 'C02', 3, 'SMA / Sederajat'),
(9, 'C02', 4, 'D3'),
(10, 'C02', 5, 'S1 / S2'),
(11, 'C03', 1, 'Belum Bersertifikat / Non-Gada'),
(12, 'C03', 2, 'KTA Security'),
(13, 'C03', 3, 'Gada Pratama Aktif'),
(14, 'C03', 4, 'Gada Madya'),
(15, 'C03', 5, 'Gada Utama + Pelatihan Khusus'),
(16, 'C04', 1, 'Kurang Sehat / Sering Izin Sakit'),
(17, 'C04', 2, 'Kurang Sehat / Sering Izin Sakit'),
(18, 'C04', 3, 'Cukup Sehat (Ada riwayat ringan)'),
(19, 'C04', 4, 'Sehat'),
(20, 'C04', 5, 'Sangat Sehat (Lolos tes fisik & medis tanpa catatan)'),
(21, 'C05', 1, 'Sering terlambat / ada catatan indisipliner'),
(22, 'C05', 2, 'Sering terlambat / ada catatan indisipliner'),
(23, 'C05', 3, 'Kehadiran 85% - 94%'),
(24, 'C05', 4, 'Kehadiran > 95%, pelanggaran sangat minor'),
(25, 'C05', 5, 'Kehadiran 100% tepat waktu, nihil pelanggaran'),
(26, 'C06', 1, 'Kurang komunikatif / kaku'),
(27, 'C06', 2, 'Kurang komunikatif / kaku'),
(28, 'C06', 3, 'Cukup (bisa menyampaikan informasi standar)'),
(29, 'C06', 4, 'Komunikatif dan sopan'),
(30, 'C06', 5, 'Sangat komunikatif, sopan, dan menguasai public relation baik'),
(31, 'C07', 1, 'Belum terlatih penanganan darurat'),
(32, 'C07', 2, 'Belum terlatih penanganan darurat'),
(33, 'C07', 3, 'Cukup memahami prosedur dasar darurat'),
(34, 'C07', 4, 'Pernah dilatih dan sigap menghadapi darurat'),
(35, 'C07', 5, 'Sangat berpengalaman & bersertifikat evakuasi/pemadam'),
(36, 'C08', 1, 'Kurang awas terhadap lingkungan sekitar'),
(37, 'C08', 2, 'Kurang awas terhadap lingkungan sekitar'),
(38, 'C08', 3, 'Cukup teliti'),
(39, 'C08', 4, 'Teliti dan tanggap'),
(40, 'C08', 5, 'Sangat teliti, cekatan, dan proaktif mengawasi area/CCTV'),
(41, 'C09', 1, 'Nilai Evaluasi D (< 70)'),
(42, 'C09', 2, 'Nilai Evaluasi D (< 70)'),
(43, 'C09', 3, 'Nilai Evaluasi C (Cukup / 70 - 79)'),
(44, 'C09', 4, 'Nilai Evaluasi B (Baik / 80 - 89)'),
(45, 'C09', 5, 'Nilai Evaluasi A (Sangat Baik / 90 - 100)'),
(76, 'C11', 1, 'Tidak mampu mengoperasikan peralatan keamanan dan belum memahami fungsi dasarnya.'),
(77, 'C11', 2, 'Mampu mengoperasikan peralatan keamanan sederhana dengan banyak arahan.'),
(78, 'C11', 3, 'Mampu mengoperasikan peralatan keamanan dasar secara mandiri.'),
(79, 'C11', 4, 'Mampu mengoperasikan berbagai peralatan keamanan dengan baik dan memahami prosedur penggunaannya.'),
(80, 'C11', 5, 'Sangat mahir mengoperasikan berbagai peralatan keamanan serta mampu menangani gangguan operasional sederhana.'),
(91, 'C10', 1, 'Tidak siap ditempatkan di lokasi berbeda / sulit beradaptasi'),
(92, 'C10', 2, 'Kurang siap (terbatas pada area tertentu / butuh adaptasi lama)'),
(93, 'C10', 3, 'Cukup siap & cukup mudah beradaptasi di lokasi baru'),
(94, 'C10', 4, 'Siap ditempatkan di sebagian besar area & cepat beradaptasi'),
(95, 'C10', 5, 'Sangat siap ditempatkan di seluruh area klien & sangat adaptif');

-- --------------------------------------------------------

--
-- Struktur dari tabel `jabatan`
--

CREATE TABLE `jabatan` (
  `kode_jabatan` varchar(20) NOT NULL,
  `nama_jabatan` varchar(100) NOT NULL,
  `level_jabatan` varchar(50) DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `keterangan` text DEFAULT NULL,
  `deskripsi_tugas` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `jabatan`
--

INSERT INTO `jabatan` (`kode_jabatan`, `nama_jabatan`, `level_jabatan`, `status`, `keterangan`, `deskripsi_tugas`, `created_at`, `updated_at`) VALUES
('JBT-01', 'Chief Security', 'Management/Head', 'Aktif', 'Penanggung jawab tertinggi seluruh operasional pengamanan di area klien', 'Menyusun strategi pengamanan, mengordinasikan komandan regu, melakukan evaluasi kinerja mingguan/bulanan, dan menjadi penghubung utama dengan manajemen klien', '2026-10-06 23:58:43', '2026-12-11 15:00:54'),
('JBT-02', 'Supervisor Security', 'Supervisor', 'Aktif', 'Pengawas operasional lapangan di beberapa lokasi/site', 'Mengawasi pelaksanaan SOP di lapangan, melakukan pembinaan personel, mengecek kesiapan anggota, dan menangani masalah operasional skala menengah', '2026-10-06 23:59:51', '2026-12-11 15:00:54'),
('JBT-03', 'Komandan Regu (Danru)', 'Team Leader', 'Aktif', 'Pemimpin regu pengamanan pada shift berjalan', 'Memimpin serah terima shift (aplusan), membagi plotting anggota, memeriksa kelengkapan seragam dan atribut, serta melaporkan kejadian harian kepada Supervisor/Chief', '2026-10-07 00:01:20', '2026-12-11 15:00:54'),
('JBT-04', 'Anggota Security', 'Staff/Officer', 'Aktif', 'Personel pengamanan garis depan', 'Melakukan patroli area, menjaga pos pemeriksaan, mencatat keluar masuk tamu dan kendaraan, serta menjalankan tindakan pencegahan gangguan keamanan', '2026-10-07 00:02:41', '2026-12-11 15:00:54'),
('JBT-05', 'Petugas CCTV/Command Center', 'Staff/Operator', 'Aktif', 'Operator ruang kendali dan pemantauan elektronik', 'Memantau seluruh sudut area melalui layar CCTV, mencatat riwayat pemantauan, dan memberikan informasi rujukan cepat ke personel lapangan jika ditemukan hal mencurigakan', '2026-10-07 00:03:28', '2026-12-11 15:00:54');

-- --------------------------------------------------------

--
-- Struktur dari tabel `jadwal`
--

CREATE TABLE `jadwal` (
  `id_jadwal` int(11) NOT NULL,
  `nik` varchar(30) NOT NULL,
  `kode_lokasi` varchar(20) NOT NULL,
  `tanggal` date NOT NULL,
  `kode_shift` varchar(20) NOT NULL,
  `jam_kerja` varchar(50) DEFAULT NULL,
  `status` enum('Terjadwal','Selesai','Izin','Alpha') DEFAULT 'Terjadwal',
  `catatan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `jadwal`
--

INSERT INTO `jadwal` (`id_jadwal`, `nik`, `kode_lokasi`, `tanggal`, `kode_shift`, `jam_kerja`, `status`, `catatan`, `created_at`, `updated_at`) VALUES
(2, '31750325129003', 'LOK-001', '2026-12-07', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-07 12:28:53', '2026-12-11 14:53:44'),
(3, '31750325129003', 'LOK-001', '2026-12-15', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-14 19:45:46', '2026-12-14 19:45:46'),
(4, '31750325129003', 'LOK-001', '2026-12-16', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-14 19:46:26', '2026-12-14 19:46:26'),
(5, '31750325129003', 'LOK-001', '2026-12-17', 'SHF-02', '15:00 - 23:00', 'Terjadwal', '', '2026-12-14 19:46:31', '2026-12-14 19:46:31'),
(6, '31750325129003', 'LOK-001', '2026-12-18', 'SHF-02', '15:00 - 23:00', 'Terjadwal', '', '2026-12-14 19:46:36', '2026-12-14 19:46:36'),
(7, '31750325129003', 'LOK-001', '2026-12-20', 'SHF-03', '23:00 - 07:00', 'Terjadwal', '', '2026-12-14 19:46:48', '2026-12-14 19:46:48'),
(8, '31750325129003', 'LOK-001', '2026-12-21', 'SHF-03', '23:00 - 07:00', 'Terjadwal', '', '2026-12-14 19:47:06', '2026-12-14 19:47:06'),
(9, '31750428020004', 'LOK-001', '2026-12-15', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-14 20:06:34', '2026-12-14 20:06:34'),
(10, '31750428020004', 'LOK-001', '2026-12-16', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-14 20:06:37', '2026-12-14 20:06:37'),
(11, '31750428020004', 'LOK-001', '2026-12-17', 'SHF-03', '23:00 - 07:00', 'Terjadwal', '', '2026-12-14 20:06:45', '2026-12-14 20:06:45'),
(12, '31750428020004', 'LOK-001', '2026-12-18', 'SHF-03', '23:00 - 07:00', 'Terjadwal', '', '2026-12-14 20:06:49', '2026-12-14 20:06:49'),
(13, '31750428020004', 'LOK-001', '2026-12-20', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-14 20:06:52', '2026-12-14 20:06:52'),
(14, '31750428020004', 'LOK-001', '2026-12-21', 'SHF-01', '07:00 - 15:00', 'Terjadwal', '', '2026-12-14 20:06:59', '2026-12-14 20:06:59');

-- --------------------------------------------------------

--
-- Struktur dari tabel `kontrak`
--

CREATE TABLE `kontrak` (
  `id_kontrak` int(11) NOT NULL,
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
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `kontrak`
--

INSERT INTO `kontrak` (`id_kontrak`, `nik`, `kode_client`, `nomor_kontrak`, `jenis_kontrak`, `tanggal_mulai`, `tanggal_selesai`, `durasi_bulan`, `status`, `keterangan`, `file_kontrak`, `created_at`, `updated_at`) VALUES
(1, '31750128020001', 'CL-001', 'KTR-001/2026', 'PKWT', '2026-01-28', '2027-01-12', 12, 'Aktif', NULL, NULL, '2026-11-28 09:45:15', '2026-12-11 14:53:44'),
(2, '31750214089802', 'CL-001', 'KTR-002/2026', 'PKWT', '2026-10-28', '2027-10-28', 12, 'Aktif', NULL, NULL, '2026-11-28 09:45:15', '2026-12-11 14:53:44'),
(3, '31750325129003', 'CL-001', 'KTR-003/2026', 'PKWT', '2024-11-28', '2026-11-18', 24, 'Aktif', NULL, NULL, '2026-11-28 09:45:15', '2026-12-11 14:53:44');

-- --------------------------------------------------------

--
-- Struktur dari tabel `kriteria_spk`
--

CREATE TABLE `kriteria_spk` (
  `kode_kriteria` varchar(10) NOT NULL,
  `nama_kriteria` varchar(100) NOT NULL,
  `jenis_kriteria` enum('Benefit','Cost') DEFAULT 'Benefit',
  `bobot_persen` decimal(5,2) NOT NULL,
  `keterangan` text DEFAULT NULL,
  `skala_penilaian` text DEFAULT NULL COMMENT 'Panduan skor 1-5 untuk metode SAW',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `kriteria_spk`
--

INSERT INTO `kriteria_spk` (`kode_kriteria`, `nama_kriteria`, `jenis_kriteria`, `bobot_persen`, `keterangan`, `skala_penilaian`, `created_at`, `updated_at`) VALUES
('C01', 'Pengalaman Kerja', 'Benefit', 10.00, 'Lama pengalaman kerja satpam dalam bidang pengamanan dihitung berdasarkan masa aktif.', '- Skor 5: > 5 Tahun Pengalaman\n- Skor 4: 3 - 5 Tahun Pengalaman\n- Skor 3: 1 - 2 Tahun Pengalaman\n- Skor 1-2: < 1 Tahun / Pemula', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C02', 'Tingkat Pendidikan', 'Benefit', 10.00, 'Pendidikan formal terakhir yang dimiliki oleh personel satpam.', '- Skor 5: S1 / S2\n- Skor 4: D3\n- Skor 3: SMA / Sederajat\n- Skor 1-2: SMP / Sederajat ke bawah', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C03', 'Sertifikasi Satpam', 'Benefit', 10.00, 'Kepemilikan sertifikat resmi pelatihan satpam yang masih berlaku.', '- Skor 5: Gada Utama + Pelatihan Khusus\n- Skor 4: Gada Madya\n- Skor 3: Gada Pratama Aktif\n- Skor 2: KTA Security\n- Skor 1: Belum Bersertifikat / Non-Gada', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C04', 'Kondisi Kesehatan', 'Benefit', 10.00, 'Kemampuan fisik dan kondisi kesehatan jasmani untuk menjalankan tugas.', '- Skor 5: Sangat Sehat (Lolos tes fisik & medis tanpa catatan)\n- Skor 4: Sehat\n- Skor 3: Cukup Sehat (Ada riwayat ringan)\n- Skor 1-2: Kurang Sehat / Sering Izin Sakit', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C05', 'Kedisiplinan', 'Benefit', 10.00, 'Tingkat kepatuhan terhadap aturan perusahaan dan ketepatan jadwal kerja.', '- Skor 5: Kehadiran 100% tepat waktu, nihil pelanggaran\n- Skor 4: Kehadiran > 95%, pelanggaran sangat minor\n- Skor 3: Kehadiran 85% - 94%\n- Skor 1-2: Sering terlambat / ada catatan indisipliner', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C06', 'Kemampuan Komunikasi', 'Benefit', 10.00, 'Kemampuan berkomunikasi secara efektif dengan karyawan, tamu, dan pihak manajemen.', '- Skor 5: Sangat komunikatif, sopan, dan menguasai public relation baik\n- Skor 4: Komunikatif dan sopan\n- Skor 3: Cukup (bisa menyampaikan informasi standar)\n- Skor 1-2: Kurang komunikatif / kaku', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C07', 'Kemampuan Penanganan Keadaan Darurat', 'Benefit', 10.00, 'Kesiapsiagaan dan keahlian dalam menangani kebakaran, konflik, atau situasi darurat.', '- Skor 5: Sangat berpengalaman & bersertifikat evakuasi/pemadam\n- Skor 4: Pernah dilatih dan sigap menghadapi darurat\n- Skor 3: Cukup memahami prosedur dasar darurat\n- Skor 1-2: Belum terlatih penanganan darurat', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C08', 'Kemampuan Observasi', 'Benefit', 10.00, 'Ketelitian dan kepekaan dalam mengawasi lingkungan serta mendeteksi potensi ancaman.', '- Skor 5: Sangat teliti, cekatan, dan proaktif mengawasi area/CCTV\n- Skor 4: Teliti dan tanggap\n- Skor 3: Cukup teliti\n- Skor 1-2: Kurang awas terhadap lingkungan sekitar', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C09', 'Hasil Evaluasi Kinerja', 'Benefit', 10.00, 'Nilai akumulasi hasil penilaian kinerja (KPI) satpam selama masa bekerja.', '- Skor 5: Nilai Evaluasi A (Sangat Baik / 90 - 100)\n- Skor 4: Nilai Evaluasi B (Baik / 80 - 89)\n- Skor 3: Nilai Evaluasi C (Cukup / 70 - 79)\n- Skor 1-2: Nilai Evaluasi D (< 70)', '2026-11-08 00:17:20', '2026-12-07 09:15:55'),
('C10', 'Kesiapan & Adaptabilitas Penempatan', 'Benefit', 5.00, 'Kesesuaian profil kemampuan satpam dengan karakteristik dan risiko lokasi kerja.', '- Skor 5: Sangat sesuai dengan karakteristik & risiko lokasi (Bank/Mall/Gudang)\n- Skor 4: Sesuai\n- Skor 3: Cukup sesuai\n- Skor 1-2: Kurang sesuai dengan profil lokasi', '2026-11-08 00:17:20', '2026-12-15 19:21:10'),
('C11', 'Kemampuan Penggunaan Peralatan Keamanan', 'Benefit', 5.00, 'Kemampuan anggota security dalam mengoperasikan dan menggunakan peralatan keamanan seperti CCTV, handy talky (HT), access control, dan perangkat pendukung pengamanan lainnya.', NULL, '2026-12-11 18:39:58', '2026-12-11 18:40:58');

-- --------------------------------------------------------

--
-- Struktur dari tabel `lokasi`
--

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
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `lokasi`
--

INSERT INTO `lokasi` (`kode_lokasi`, `nama_lokasi`, `tipe_area`, `kode_client`, `nama_pic_site`, `alamat_lengkap`, `provinsi`, `kota_kabupaten`, `kode_pos`, `no_telepon_site`, `status`, `created_at`, `updated_at`) VALUES
('LOK-001', 'Gedung Menara Mandiri HQ', 'Perbankan', 'CL-001', 'Agus Pratama', 'Jl. Jend. Sudirman No. 55, Senayan, Kebayoran Baru', 'DKI Jakarta', 'Jakarta Selatan', '12190', '021-5551235', 'Aktif', '2026-10-09 23:08:08', '2026-12-11 14:53:44'),
('LOK-002', 'Mal Nusantara Mall & Center', 'Perkantoran / Mall', 'CL-002', 'Rian Ardianto', 'Jl. HR Rasuna Said Klik X-5, Kuningan', 'DKI Jakarta', 'Jakarta Selatan', '12950', '021-5229877', 'Aktif', '2026-10-09 23:09:24', '2026-12-11 14:53:44'),
('LOK-003', 'Gudang Central Cikarang', 'Perkantoran / Mall', 'CL-003', 'Joko Susilo', 'Kawasan Industri MM2100 Blok C-3, Danau Indah', 'Jawa Barat', 'Kab. Bekasi', '17530', '021-8984322', 'Aktif', '2026-10-09 23:10:40', '2026-12-11 14:53:44');

-- --------------------------------------------------------

--
-- Struktur dari tabel `penempatan`
--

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
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `penempatan`
--

INSERT INTO `penempatan` (`kode_penempatan`, `kode_client`, `nik`, `kode_jabatan`, `kode_lokasi`, `tanggal_mulai`, `tanggal_selesai`, `status`, `keterangan`, `created_at`, `updated_at`) VALUES
('K001', 'CL-001', '31750325129003', 'JBT-03', 'LOK-001', '2026-12-03', '2026-12-31', 'Aktif', '', '2026-12-03 04:22:13', '2026-12-11 15:00:54'),
('K002', 'CL-001', '31750428020004', 'JBT-01', 'LOK-001', '2026-12-15', '2027-07-15', 'Aktif', '', '2026-12-14 20:06:23', '2026-12-14 20:06:23');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pengajuan_izin`
--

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
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pengajuan_izin`
--

INSERT INTO `pengajuan_izin` (`nomor_pengajuan`, `nik`, `jenis_pengajuan`, `tanggal_mulai`, `tanggal_selesai`, `lama_izin`, `alasan`, `file_pengajuan`, `status_pengajuan`, `created_at`, `updated_at`) VALUES
('CI-2026-00003', '31750428020004', 'Izin Urusan Pribadi', '2026-12-08', '2026-12-10', 3, 'Cuti Tahunan', NULL, 'Disetujui', '2026-12-08 03:07:06', '2026-12-15 16:16:05'),
('CI-2026-00004', '31750904049609', 'Izin Keperluan Keluarga', '2026-12-08', '2026-12-15', 8, 'Cuti sehabis melahirkan', NULL, 'Disetujui', '2026-12-08 03:53:58', '2026-12-15 16:16:05'),
('CI-2026-00005', '31750428020004', 'Izin Urusan Pribadi', '2026-12-15', '2026-12-16', 2, 'Urusan Pribadi', NULL, 'Ditolak', '2026-12-14 19:24:53', '2026-12-15 16:16:05'),
('CI-2026-00006', '31750405079204', 'Izin Tinjau Lokasi', '2026-12-15', '2026-12-16', 2, 'Tinjau Lapangan', NULL, 'Disetujui', '2026-12-15 03:28:12', '2026-12-15 16:16:05'),
('PI-2026-00001', '31750830099408', 'Izin Sakit', '2026-12-16', '2026-12-16', 1, 'Demam', NULL, 'Disetujui', '2026-12-15 19:40:30', '2026-12-15 19:40:45'),
('PI-2026-00002', '31750904049609', 'Izin Tinjau Lokasi', '2026-12-16', '2026-12-16', 1, 'tinjau lokasi cabang a', NULL, 'Disetujui', '2026-12-15 20:08:38', '2026-12-15 20:08:50');

-- --------------------------------------------------------

--
-- Struktur dari tabel `penilaian_security`
--

CREATE TABLE `penilaian_security` (
  `id_penilaian` int(11) NOT NULL,
  `nik` varchar(30) NOT NULL,
  `kode_kriteria` varchar(10) NOT NULL,
  `skor_nilai` int(11) DEFAULT NULL CHECK (`skor_nilai` between 1 and 5),
  `tanggal_penilaian` date DEFAULT NULL,
  `dinilai_oleh` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `penilaian_security`
--

INSERT INTO `penilaian_security` (`id_penilaian`, `nik`, `kode_kriteria`, `skor_nilai`, `tanggal_penilaian`, `dinilai_oleh`) VALUES
(11, '31750325129003', 'C01', 4, '2026-11-21', 'Admin Operasional'),
(12, '31750325129003', 'C02', 5, '2026-11-21', 'Admin Operasional'),
(13, '31750325129003', 'C03', 2, '2026-11-21', 'Admin Operasional'),
(14, '31750325129003', 'C04', 4, '2026-11-21', 'Admin Operasional'),
(15, '31750325129003', 'C05', 4, '2026-11-21', 'Admin Operasional'),
(16, '31750325129003', 'C06', 5, '2026-11-21', 'Admin Operasional'),
(17, '31750325129003', 'C07', 5, '2026-11-21', 'Admin Operasional'),
(18, '31750325129003', 'C08', 4, '2026-11-21', 'Admin Operasional'),
(19, '31750325129003', 'C09', 4, '2026-11-21', 'Admin Operasional'),
(20, '31750325129003', 'C10', 5, '2026-11-21', 'Admin Operasional'),
(21, '31750711018507', 'C01', 1, '2026-11-21', 'Admin Operasional'),
(22, '31750711018507', 'C02', 4, '2026-11-21', 'Admin Operasional'),
(23, '31750711018507', 'C03', 1, '2026-11-21', 'Admin Operasional'),
(24, '31750711018507', 'C04', 5, '2026-11-21', 'Admin Operasional'),
(25, '31750711018507', 'C05', 3, '2026-11-21', 'Admin Operasional'),
(26, '31750711018507', 'C06', 3, '2026-11-21', 'Admin Operasional'),
(27, '31750711018507', 'C07', 3, '2026-11-21', 'Admin Operasional'),
(28, '31750711018507', 'C08', 3, '2026-11-21', 'Admin Operasional'),
(29, '31750711018507', 'C09', 4, '2026-11-21', 'Admin Operasional'),
(30, '31750711018507', 'C10', 3, '2026-11-21', 'Admin Operasional'),
(41, '31750428020004', 'C01', 4, '2026-12-15', 'Rahmat Hidayat'),
(42, '31750428020004', 'C02', 3, '2026-12-15', 'Rahmat Hidayat'),
(43, '31750428020004', 'C03', 3, '2026-12-15', 'Rahmat Hidayat'),
(44, '31750428020004', 'C04', 5, '2026-12-15', 'Rahmat Hidayat'),
(45, '31750428020004', 'C05', 4, '2026-12-15', 'Rahmat Hidayat'),
(46, '31750428020004', 'C06', 4, '2026-12-15', 'Rahmat Hidayat'),
(47, '31750428020004', 'C07', 3, '2026-12-15', 'Rahmat Hidayat'),
(48, '31750428020004', 'C08', 4, '2026-12-15', 'Rahmat Hidayat'),
(49, '31750428020004', 'C09', 4, '2026-12-15', 'Rahmat Hidayat'),
(50, '31750428020004', 'C10', 5, '2026-12-15', 'Rahmat Hidayat'),
(51, '31750428020004', 'C11', 4, '2026-12-15', 'Rahmat Hidayat'),
(63, '31750519108805', 'C01', 3, '2026-12-16', 'Rahmat Hidayat'),
(64, '31750519108805', 'C02', 3, '2026-12-16', 'Rahmat Hidayat'),
(65, '31750519108805', 'C03', 3, '2026-12-16', 'Rahmat Hidayat'),
(66, '31750519108805', 'C04', 3, '2026-12-16', 'Rahmat Hidayat'),
(67, '31750519108805', 'C05', 3, '2026-12-16', 'Rahmat Hidayat'),
(68, '31750519108805', 'C06', 3, '2026-12-16', 'Rahmat Hidayat'),
(69, '31750519108805', 'C07', 3, '2026-12-16', 'Rahmat Hidayat'),
(70, '31750519108805', 'C08', 3, '2026-12-16', 'Rahmat Hidayat'),
(71, '31750519108805', 'C09', 3, '2026-12-16', 'Rahmat Hidayat'),
(72, '31750519108805', 'C10', 3, '2026-12-16', 'Rahmat Hidayat'),
(73, '31750519108805', 'C11', 3, '2026-12-16', 'Rahmat Hidayat'),
(74, '31750214089802', 'C01', 4, '2026-12-16', 'Rahmat Hidayat'),
(75, '31750214089802', 'C02', 5, '2026-12-16', 'Rahmat Hidayat'),
(76, '31750214089802', 'C03', 1, '2026-12-16', 'Rahmat Hidayat'),
(77, '31750214089802', 'C04', 4, '2026-12-16', 'Rahmat Hidayat'),
(78, '31750214089802', 'C05', 4, '2026-12-16', 'Rahmat Hidayat'),
(79, '31750214089802', 'C06', 3, '2026-12-16', 'Rahmat Hidayat'),
(80, '31750214089802', 'C07', 3, '2026-12-16', 'Rahmat Hidayat'),
(81, '31750214089802', 'C08', 3, '2026-12-16', 'Rahmat Hidayat'),
(82, '31750214089802', 'C09', 4, '2026-12-16', 'Rahmat Hidayat'),
(83, '31750214089802', 'C10', 3, '2026-12-16', 'Rahmat Hidayat'),
(84, '31750214089802', 'C11', 2, '2026-12-16', 'Rahmat Hidayat'),
(85, '31750128020001', 'C01', 1, '2026-12-16', 'Rahmat Hidayat'),
(86, '31750128020001', 'C02', 5, '2026-12-16', 'Rahmat Hidayat'),
(87, '31750128020001', 'C03', 2, '2026-12-16', 'Rahmat Hidayat'),
(88, '31750128020001', 'C04', 5, '2026-12-16', 'Rahmat Hidayat'),
(89, '31750128020001', 'C05', 5, '2026-12-16', 'Rahmat Hidayat'),
(90, '31750128020001', 'C06', 3, '2026-12-16', 'Rahmat Hidayat'),
(91, '31750128020001', 'C07', 3, '2026-12-16', 'Rahmat Hidayat'),
(92, '31750128020001', 'C08', 3, '2026-12-16', 'Rahmat Hidayat'),
(93, '31750128020001', 'C09', 4, '2026-12-16', 'Rahmat Hidayat'),
(94, '31750128020001', 'C10', 4, '2026-12-16', 'Rahmat Hidayat'),
(95, '31750128020001', 'C11', 3, '2026-12-16', 'Rahmat Hidayat');

-- --------------------------------------------------------

--
-- Struktur dari tabel `security`
--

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
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `security`
--

INSERT INTO `security` (`nik`, `nama_lengkap`, `tempat_lahir`, `tanggal_lahir`, `jenis_kelamin`, `no_telepon`, `alamat`, `foto_profil`, `status`, `kode_jabatan`, `tanggal_bergabung`, `created_at`, `updated_at`) VALUES
('31750128020001', 'Budi Santoso', 'Jakarta', '1995-05-12', 'Laki-Laki', '081234567890', 'Jl. Merdeka No. 10, Jakarta Selatan', 'budi_santoso.jpg', 'Aktif', 'JBT-04', '2023-01-15', '2026-11-09 21:34:45', '2026-12-11 15:00:54'),
('31750214089802', 'Andi Saputra', 'Bandung', '1998-08-14', 'Laki-Laki', '081398765432', 'Jl. Asia Afrika No. 45, Bandung', 'andi_saputra.jpg', 'Aktif', 'JBT-04', '2023-03-20', '2026-11-09 21:34:45', '2026-12-11 15:00:54'),
('31750325129003', 'Joko Anwar', 'Semarang', '1990-12-25', 'Laki-Laki', '082112345678', 'Jl. Pemuda No. 12, Semarang', 'joko_anwar.jpg', 'Aktif', 'JBT-03', '2021-06-10', '2026-11-09 21:34:45', '2026-12-11 15:00:54'),
('31750405079204', 'Siti Rahmawati', 'Bogor', '1992-07-05', 'Perempuan', '085678901234', 'Jl. Pajajaran No. 88, Bogor', 'siti_rahmawati.jpg', 'Izin', 'JBT-05', '2022-02-11', '2026-11-09 21:34:45', '2026-12-15 17:07:30'),
('31750428020004', 'Muhammad Rizki Rabbani', 'Jakarta', '2004-02-28', 'Laki-Laki', '087891528851', 'Jln Tanjung Sanyang No. 14', 'foto_profil/31750428020004_1791332779100.png', 'Aktif', 'JBT-01', '2026-10-06', '2026-10-06 07:41:07', '2026-12-11 15:00:54'),
('31750519108805', 'Ahmad Hidayat', 'Surabaya', '1988-10-19', 'Laki-Laki', '087788990011', 'Jl. Tunjungan No. 5, Surabaya', 'ahmad_hidayat.jpg', 'Aktif', 'JBT-02', '2020-05-01', '2026-11-09 21:34:45', '2026-12-11 15:00:54'),
('31750622039306', 'Dewi Lestari', 'Malang', '1993-03-22', 'Perempuan', '081299887766', 'Jl. Ijen No. 15, Malang', 'dewi_lestari.jpg', 'Aktif', 'JBT-05', '2023-07-01', '2026-11-09 21:34:45', '2026-12-11 15:00:54'),
('31750711018507', 'Eko Prasetyo', 'Yogyakarta', '1985-01-11', 'Laki-Laki', '081987654321', 'Jl. Malioboro No. 30, Yogyakarta', 'eko_prasetyo.jpg', 'Aktif', 'JBT-01', '2019-11-20', '2026-11-09 21:34:45', '2026-12-11 15:00:54'),
('31750830099408', 'Rian Hidayat', 'Bekasi', '1994-09-30', 'Laki-Laki', '085233445566', 'Jl. Kalimalang No. 7, Bekasi', 'rian_hidayat.jpg', 'Izin', 'JBT-04', '2024-01-10', '2026-11-09 21:34:45', '2026-12-15 19:40:45'),
('31750904049609', 'Putri Permata', 'Tangerang', '1996-04-04', 'Perempuan', '081344556677', 'Jl. Sudirman No. 99, Tangerang', 'putri_permata.jpg', 'Izin', 'JBT-04', '2024-03-01', '2026-11-09 21:34:45', '2026-12-15 20:08:50'),
('31751012069110', 'Hendra Gunawan', 'Depok', '1991-06-12', 'Laki-Laki', '087811223344', 'Jl. Margonda Raya No. 50, Depok', 'hendra_gunawan.jpg', 'Non-Aktif', 'JBT-03', '2021-08-15', '2026-11-09 21:34:45', '2026-12-11 15:00:54');

-- --------------------------------------------------------

--
-- Struktur dari tabel `sertifikasi`
--

CREATE TABLE `sertifikasi` (
  `id_sertifikasi` int(11) NOT NULL,
  `nik` varchar(30) NOT NULL,
  `jenis_sertifikasi` enum('Gada Pratama','Gada Madya','Gada Utama','KTA Security','Pelatihan Khusus','Lainnya') NOT NULL,
  `nomor_sertifikat` varchar(50) NOT NULL,
  `tanggal_terbit` date NOT NULL,
  `tanggal_berlaku` date DEFAULT NULL COMMENT 'Berlaku sampai. NULL = berlaku tanpa batas waktu',
  `instansi_penerbit` varchar(150) DEFAULT NULL,
  `file_sertifikat` varchar(255) DEFAULT NULL COMMENT 'Path file upload (PDF/JPG/PNG, maks. 5 MB)',
  `keterangan` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `sertifikasi`
--

INSERT INTO `sertifikasi` (`id_sertifikasi`, `nik`, `jenis_sertifikasi`, `nomor_sertifikat`, `tanggal_terbit`, `tanggal_berlaku`, `instansi_penerbit`, `file_sertifikat`, `keterangan`, `created_at`, `updated_at`) VALUES
(1, '31750128020001', 'Gada Pratama', 'GS-2026-00125', '2025-11-21', '2028-11-21', 'Polri / Lembaga Sertifikasi', NULL, NULL, '2026-11-21 06:17:27', '2026-11-21 06:17:27'),
(2, '31750214089802', 'Gada Madya', 'GS-2024-00310', '2021-11-21', '2026-12-21', 'Polri / Lembaga Sertifikasi', NULL, NULL, '2026-11-21 06:17:27', '2026-11-21 06:17:27'),
(3, '31750325129003', 'KTA Security', 'KTA-2023-00871', '2023-11-21', '2026-11-01', 'Polda Metro Jaya', NULL, NULL, '2026-11-21 06:17:27', '2026-11-21 06:17:27');

-- --------------------------------------------------------

--
-- Struktur dari tabel `shift`
--

CREATE TABLE `shift` (
  `kode_shift` varchar(20) NOT NULL,
  `nama_shift` varchar(50) NOT NULL,
  `jam_masuk` time NOT NULL,
  `jam_pulang` time NOT NULL,
  `melewati_hari_berikutnya` enum('Ya','Tidak') DEFAULT 'Tidak',
  `keterangan` text DEFAULT NULL,
  `status` enum('Aktif','Non-Aktif') DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `shift`
--

INSERT INTO `shift` (`kode_shift`, `nama_shift`, `jam_masuk`, `jam_pulang`, `melewati_hari_berikutnya`, `keterangan`, `status`, `created_at`, `updated_at`) VALUES
('SHF-01', 'Shift Pagi (Shift 1)', '07:00:00', '15:00:00', 'Tidak', 'Shift operasional pagi hingga sore hari.', 'Aktif', '2026-10-07 20:07:20', '2026-12-11 14:53:44'),
('SHF-02', 'Shift Siang (Shift 2)', '15:00:00', '23:00:00', 'Tidak', 'Shift operasional sore hingga malam hari.', 'Aktif', '2026-10-07 20:08:04', '2026-12-11 14:53:44'),
('SHF-03', 'Shift Malam (Shift 3)', '23:00:00', '07:00:00', 'Ya', 'Shift penjagaan malam hingga pagi hari berikutnya.', 'Aktif', '2026-10-07 20:09:35', '2026-12-11 14:53:44');

-- --------------------------------------------------------

--
-- Struktur dari tabel `standar_area_kriteria`
--

CREATE TABLE `standar_area_kriteria` (
  `id_standar` int(11) NOT NULL,
  `kode_kriteria` varchar(10) NOT NULL,
  `tipe_area` varchar(50) NOT NULL,
  `nilai_standar` tinyint(4) NOT NULL DEFAULT 4
) ;

--
-- Dumping data untuk tabel `standar_area_kriteria`
--

INSERT INTO `standar_area_kriteria` (`id_standar`, `kode_kriteria`, `tipe_area`, `nilai_standar`) VALUES
(1, 'C01', 'Perbankan', 4),
(2, 'C01', 'Perkantoran / Mall', 4),
(3, 'C01', 'Kawasan Industri', 5),
(4, 'C01', 'Gudang', 4),
(5, 'C01', 'Perumahan', 4),
(6, 'C02', 'Perbankan', 4),
(7, 'C02', 'Perkantoran / Mall', 4),
(8, 'C02', 'Kawasan Industri', 4),
(9, 'C02', 'Gudang', 4),
(10, 'C02', 'Perumahan', 3),
(11, 'C03', 'Perbankan', 4),
(12, 'C03', 'Perkantoran / Mall', 4),
(13, 'C03', 'Kawasan Industri', 4),
(14, 'C03', 'Gudang', 3),
(15, 'C03', 'Perumahan', 4),
(16, 'C04', 'Perbankan', 5),
(17, 'C04', 'Perkantoran / Mall', 4),
(18, 'C04', 'Kawasan Industri', 4),
(19, 'C04', 'Gudang', 4),
(20, 'C04', 'Perumahan', 4),
(21, 'C05', 'Perbankan', 4),
(22, 'C05', 'Perkantoran / Mall', 4),
(23, 'C05', 'Kawasan Industri', 5),
(24, 'C05', 'Gudang', 5),
(25, 'C05', 'Perumahan', 4),
(26, 'C06', 'Perbankan', 5),
(27, 'C06', 'Perkantoran / Mall', 4),
(28, 'C06', 'Kawasan Industri', 4),
(29, 'C06', 'Gudang', 4),
(30, 'C06', 'Perumahan', 4),
(31, 'C07', 'Perbankan', 4),
(32, 'C07', 'Perkantoran / Mall', 4),
(33, 'C07', 'Kawasan Industri', 4),
(34, 'C07', 'Gudang', 3),
(35, 'C07', 'Perumahan', 3),
(36, 'C08', 'Perbankan', 4),
(37, 'C08', 'Perkantoran / Mall', 4),
(38, 'C08', 'Kawasan Industri', 5),
(39, 'C08', 'Gudang', 4),
(40, 'C08', 'Perumahan', 4),
(41, 'C09', 'Perbankan', 4),
(42, 'C09', 'Perkantoran / Mall', 3),
(43, 'C09', 'Kawasan Industri', 4),
(44, 'C09', 'Gudang', 3),
(45, 'C09', 'Perumahan', 3),
(46, 'C10', 'Perbankan', 4),
(47, 'C10', 'Perkantoran / Mall', 3),
(48, 'C10', 'Kawasan Industri', 4),
(49, 'C10', 'Gudang', 3),
(50, 'C10', 'Perumahan', 3),
(51, 'C11', 'Perbankan', 4),
(52, 'C11', 'Perkantoran / Mall', 4),
(53, 'C11', 'Kawasan Industri', 4),
(54, 'C11', 'Gudang', 4),
(55, 'C11', 'Perumahan', 4);

-- --------------------------------------------------------

--
-- Struktur dari tabel `system_settings`
--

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
  `lockout_minutes` int(11) NOT NULL DEFAULT 15
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `system_settings`
--

INSERT INTO `system_settings` (`setting_id`, `company_name`, `company_address`, `company_phone`, `company_email`, `company_logo_path`, `report_city`, `signer_name`, `signer_title`, `toleransi_terlambat_menit`, `peringatan_kontrak_hari`, `peringatan_sertifikasi_hari`, `min_password_length`, `updated_at`, `ambang_skor_spk`, `durasi_default_kontrak_bulan`, `max_lama_izin_hari`, `require_password_alphanumeric`, `max_login_attempts`, `lockout_minutes`) VALUES
(1, 'PT. SIMASEC GUARD NUSANTARA', 'Jl. Jend. Sudirman Kav. 52, Kebayoran Baru, Jakarta Selatan 12190', '(021) 555-1234', 'operasional@simasec.id', 'logo_perusahaan/company_logo_1797354424341.png', 'Jakarta Selatan', 'Rahmat Hidayat', 'Direktur Operasional', 15, 30, 30, 8, '2026-12-15 17:07:12', 75, 12, 7, 1, 5, 15);

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `user_id` bigint(20) NOT NULL,
  `full_name` varchar(150) NOT NULL,
  `email` varchar(190) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role_code` varchar(30) NOT NULL,
  `account_status` varchar(20) NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `last_login_at` timestamp NULL DEFAULT NULL
) ;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`user_id`, `full_name`, `email`, `password_hash`, `role_code`, `account_status`, `created_at`, `updated_at`, `last_login_at`) VALUES
(1, 'Rahmat Hidayat', 'superadmin@simasec.id', 'pbkdf2$65536$cRhXYOhn4XJXUKH0L4ZkTg==$SofJBuezYJmb+EK5u5oxp9fy5DP+ThjickorN9ZmVeM=', 'SUPERADMIN', 'ACTIVE', '2026-12-14 18:35:19', '2026-12-15 22:28:18', '2026-12-15 22:28:18'),
(2, 'Admin Operasional', 'operasional@simasec.id', 'pbkdf2$65536$ZcnyvTnByv8Ub1keztnbDw==$7BPBd9XGEi3MGQD0ZJgonBTXCIjiTVM3jnq/P/xYIMA=', 'ADMIN_OPERASIONAL', 'ACTIVE', '2026-12-14 18:35:20', '2026-12-15 03:18:34', '2026-12-15 03:18:34'),
(3, 'Bagus Pratama', 'operator@simasec.id', 'pbkdf2$65536$nH1I4oC3fvf0vkOCMtU43A==$5qWgOjlgVC5d/KwNunEwdnB+40BWCGzME8buBWmScH4=', 'OPERATOR', 'ACTIVE', '2026-12-14 18:35:20', '2026-12-15 03:30:42', '2026-12-15 03:30:42');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `absensi`
--
ALTER TABLE `absensi`
  ADD PRIMARY KEY (`id_absensi`),
  ADD KEY `nik` (`nik`),
  ADD KEY `kode_lokasi` (`kode_lokasi`),
  ADD KEY `kode_shift` (`kode_shift`);

--
-- Indeks untuk tabel `audit_log`
--
ALTER TABLE `audit_log`
  ADD PRIMARY KEY (`log_id`),
  ADD KEY `idx_audit_created` (`created_at`),
  ADD KEY `idx_audit_action` (`action_type`);

--
-- Indeks untuk tabel `client`
--
ALTER TABLE `client`
  ADD PRIMARY KEY (`kode_client`);

--
-- Indeks untuk tabel `detail_skala_kriteria`
--
ALTER TABLE `detail_skala_kriteria`
  ADD PRIMARY KEY (`id_skala`),
  ADD UNIQUE KEY `unique_kriteria_skor` (`kode_kriteria`,`skor`);

--
-- Indeks untuk tabel `jabatan`
--
ALTER TABLE `jabatan`
  ADD PRIMARY KEY (`kode_jabatan`);

--
-- Indeks untuk tabel `jadwal`
--
ALTER TABLE `jadwal`
  ADD PRIMARY KEY (`id_jadwal`),
  ADD KEY `nik` (`nik`),
  ADD KEY `kode_lokasi` (`kode_lokasi`),
  ADD KEY `kode_shift` (`kode_shift`);

--
-- Indeks untuk tabel `kontrak`
--
ALTER TABLE `kontrak`
  ADD PRIMARY KEY (`id_kontrak`),
  ADD UNIQUE KEY `uk_kontrak_nomor` (`nomor_kontrak`),
  ADD KEY `idx_kontrak_nik` (`nik`),
  ADD KEY `idx_kontrak_client` (`kode_client`),
  ADD KEY `idx_kontrak_selesai` (`tanggal_selesai`);

--
-- Indeks untuk tabel `kriteria_spk`
--
ALTER TABLE `kriteria_spk`
  ADD PRIMARY KEY (`kode_kriteria`);

--
-- Indeks untuk tabel `lokasi`
--
ALTER TABLE `lokasi`
  ADD PRIMARY KEY (`kode_lokasi`),
  ADD KEY `kode_client` (`kode_client`);

--
-- Indeks untuk tabel `penempatan`
--
ALTER TABLE `penempatan`
  ADD PRIMARY KEY (`kode_penempatan`),
  ADD KEY `kode_client` (`kode_client`),
  ADD KEY `nik` (`nik`),
  ADD KEY `kode_jabatan` (`kode_jabatan`),
  ADD KEY `kode_lokasi` (`kode_lokasi`);

--
-- Indeks untuk tabel `pengajuan_izin`
--
ALTER TABLE `pengajuan_izin`
  ADD PRIMARY KEY (`nomor_pengajuan`),
  ADD KEY `nik` (`nik`);

--
-- Indeks untuk tabel `penilaian_security`
--
ALTER TABLE `penilaian_security`
  ADD PRIMARY KEY (`id_penilaian`),
  ADD KEY `nik` (`nik`),
  ADD KEY `kode_kriteria` (`kode_kriteria`);

--
-- Indeks untuk tabel `security`
--
ALTER TABLE `security`
  ADD PRIMARY KEY (`nik`),
  ADD KEY `kode_jabatan` (`kode_jabatan`);

--
-- Indeks untuk tabel `sertifikasi`
--
ALTER TABLE `sertifikasi`
  ADD PRIMARY KEY (`id_sertifikasi`),
  ADD KEY `idx_sertifikasi_nik` (`nik`),
  ADD KEY `idx_sertifikasi_berlaku` (`tanggal_berlaku`);

--
-- Indeks untuk tabel `shift`
--
ALTER TABLE `shift`
  ADD PRIMARY KEY (`kode_shift`);

--
-- Indeks untuk tabel `standar_area_kriteria`
--
ALTER TABLE `standar_area_kriteria`
  ADD PRIMARY KEY (`id_standar`),
  ADD UNIQUE KEY `unique_kriteria_area` (`kode_kriteria`,`tipe_area`);

--
-- Indeks untuk tabel `system_settings`
--
ALTER TABLE `system_settings`
  ADD PRIMARY KEY (`setting_id`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `absensi`
--
ALTER TABLE `absensi`
  MODIFY `id_absensi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `audit_log`
--
ALTER TABLE `audit_log`
  MODIFY `log_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=73;

--
-- AUTO_INCREMENT untuk tabel `detail_skala_kriteria`
--
ALTER TABLE `detail_skala_kriteria`
  MODIFY `id_skala` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `jadwal`
--
ALTER TABLE `jadwal`
  MODIFY `id_jadwal` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT untuk tabel `kontrak`
--
ALTER TABLE `kontrak`
  MODIFY `id_kontrak` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `penilaian_security`
--
ALTER TABLE `penilaian_security`
  MODIFY `id_penilaian` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=96;

--
-- AUTO_INCREMENT untuk tabel `sertifikasi`
--
ALTER TABLE `sertifikasi`
  MODIFY `id_sertifikasi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `standar_area_kriteria`
--
ALTER TABLE `standar_area_kriteria`
  MODIFY `id_standar` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `user_id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `absensi`
--
ALTER TABLE `absensi`
  ADD CONSTRAINT `absensi_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `absensi_ibfk_2` FOREIGN KEY (`kode_lokasi`) REFERENCES `lokasi` (`kode_lokasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `absensi_ibfk_3` FOREIGN KEY (`kode_shift`) REFERENCES `shift` (`kode_shift`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `detail_skala_kriteria`
--
ALTER TABLE `detail_skala_kriteria`
  ADD CONSTRAINT `fk_skala_kriteria` FOREIGN KEY (`kode_kriteria`) REFERENCES `kriteria_spk` (`kode_kriteria`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `jadwal`
--
ALTER TABLE `jadwal`
  ADD CONSTRAINT `jadwal_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `jadwal_ibfk_2` FOREIGN KEY (`kode_lokasi`) REFERENCES `lokasi` (`kode_lokasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `jadwal_ibfk_3` FOREIGN KEY (`kode_shift`) REFERENCES `shift` (`kode_shift`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `kontrak`
--
ALTER TABLE `kontrak`
  ADD CONSTRAINT `fk_kontrak_client` FOREIGN KEY (`kode_client`) REFERENCES `client` (`kode_client`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_kontrak_security` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `lokasi`
--
ALTER TABLE `lokasi`
  ADD CONSTRAINT `lokasi_ibfk_1` FOREIGN KEY (`kode_client`) REFERENCES `client` (`kode_client`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `penempatan`
--
ALTER TABLE `penempatan`
  ADD CONSTRAINT `penempatan_ibfk_1` FOREIGN KEY (`kode_client`) REFERENCES `client` (`kode_client`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `penempatan_ibfk_2` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `penempatan_ibfk_3` FOREIGN KEY (`kode_jabatan`) REFERENCES `jabatan` (`kode_jabatan`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `penempatan_ibfk_4` FOREIGN KEY (`kode_lokasi`) REFERENCES `lokasi` (`kode_lokasi`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `pengajuan_izin`
--
ALTER TABLE `pengajuan_izin`
  ADD CONSTRAINT `pengajuan_izin_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `penilaian_security`
--
ALTER TABLE `penilaian_security`
  ADD CONSTRAINT `penilaian_security_ibfk_1` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE,
  ADD CONSTRAINT `penilaian_security_ibfk_2` FOREIGN KEY (`kode_kriteria`) REFERENCES `kriteria_spk` (`kode_kriteria`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `security`
--
ALTER TABLE `security`
  ADD CONSTRAINT `security_ibfk_1` FOREIGN KEY (`kode_jabatan`) REFERENCES `jabatan` (`kode_jabatan`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `sertifikasi`
--
ALTER TABLE `sertifikasi`
  ADD CONSTRAINT `fk_sertifikasi_security` FOREIGN KEY (`nik`) REFERENCES `security` (`nik`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `standar_area_kriteria`
--
ALTER TABLE `standar_area_kriteria`
  ADD CONSTRAINT `fk_standar_kriteria` FOREIGN KEY (`kode_kriteria`) REFERENCES `kriteria_spk` (`kode_kriteria`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
