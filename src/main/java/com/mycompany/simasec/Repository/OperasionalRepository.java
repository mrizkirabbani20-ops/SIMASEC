package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.*;
import com.mycompany.simasec.Service.AuthorizationService;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository untuk modul Operasional: Penempatan, Jadwal, Absensi, Pengajuan Izin.
 */
public class OperasionalRepository {

    // ======================== PENEMPATAN ========================

    public List<PenempatanModel> findAllPenempatan() throws SQLException {
        List<PenempatanModel> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_client, s.nama_lengkap, j.nama_jabatan, l.nama_lokasi "
                + "FROM penempatan p "
                + "LEFT JOIN client c ON c.kode_client = p.kode_client "
                + "LEFT JOIN security s ON s.nik = p.nik "
                + "LEFT JOIN jabatan j ON j.kode_jabatan = p.kode_jabatan "
                + "LEFT JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                + "ORDER BY p.tanggal_mulai DESC, p.kode_penempatan DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PenempatanModel m = new PenempatanModel();
                m.setKodePenempatan(rs.getString("kode_penempatan"));
                m.setKodeClient(rs.getString("kode_client"));
                m.setNamaClient(rs.getString("nama_client"));
                m.setNik(rs.getString("nik"));
                m.setNamaSecurity(rs.getString("nama_lengkap"));
                m.setKodeJabatan(rs.getString("kode_jabatan"));
                m.setNamaJabatan(rs.getString("nama_jabatan"));
                m.setKodeLokasi(rs.getString("kode_lokasi"));
                m.setNamaLokasi(rs.getString("nama_lokasi"));
                Date tm = rs.getDate("tanggal_mulai");
                Date ts = rs.getDate("tanggal_selesai");
                java.time.LocalDate tmDate = tm != null ? tm.toLocalDate() : null;
                java.time.LocalDate tsDate = ts != null ? ts.toLocalDate() : null;
                m.setTanggalMulai(tmDate);
                m.setTanggalSelesai(tsDate);
                String status = rs.getString("status");
                if ("Aktif".equalsIgnoreCase(status) && tsDate != null) {
                    long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), tsDate);
                    if (daysLeft >= 0 && daysLeft <= 7) {
                        status = "Hampir Berakhir";
                    }
                }
                m.setStatus(status);
                m.setKeterangan(rs.getString("keterangan"));
                list.add(m);
            }
        }
        return list;
    }

    public String findActivePenempatanKode(String nik, String excludeKode) throws SQLException {
        String sql = "SELECT kode_penempatan FROM penempatan WHERE nik = ? AND status IN ('Aktif', 'Hampir Berakhir') AND kode_penempatan <> ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.setString(2, excludeKode == null ? "" : excludeKode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public String findActiveLokasiByNik(String nik) throws SQLException {
        String sql = "SELECT kode_lokasi FROM penempatan WHERE nik = ? AND status IN ('Aktif', 'Hampir Berakhir') ORDER BY tanggal_mulai DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public java.util.Map<String, PenempatanModel> findActivePenempatanByNikMap() throws SQLException {
        java.util.Map<String, PenempatanModel> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT * FROM penempatan WHERE status IN ('Aktif', 'Hampir Berakhir') ORDER BY tanggal_mulai DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String nik = rs.getString("nik");
                if (nik == null || map.containsKey(nik)) continue;
                PenempatanModel m = new PenempatanModel();
                m.setKodePenempatan(rs.getString("kode_penempatan"));
                m.setKodeClient(rs.getString("kode_client"));
                m.setNik(nik);
                m.setKodeJabatan(rs.getString("kode_jabatan"));
                m.setKodeLokasi(rs.getString("kode_lokasi"));
                Date tm = rs.getDate("tanggal_mulai");
                Date ts = rs.getDate("tanggal_selesai");
                m.setTanggalMulai(tm != null ? tm.toLocalDate() : null);
                m.setTanggalSelesai(ts != null ? ts.toLocalDate() : null);
                m.setStatus(rs.getString("status"));
                map.put(nik, m);
            }
        }
        return map;
    }

    public void savePenempatan(PenempatanModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.PENEMPATAN_UPDATE : Permission.PENEMPATAN_CREATE);
        String sql = isUpdate
                ? "UPDATE penempatan SET kode_client=?, nik=?, kode_jabatan=?, kode_lokasi=?, tanggal_mulai=?, tanggal_selesai=?, status=?, keterangan=? WHERE kode_penempatan=?"
                : "INSERT INTO penempatan (kode_penempatan, kode_client, nik, kode_jabatan, kode_lokasi, tanggal_mulai, tanggal_selesai, status, keterangan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getKodeClient());
                ps.setString(2, m.getNik());
                ps.setString(3, m.getKodeJabatan());
                ps.setString(4, m.getKodeLokasi());
                ps.setDate(5, m.getTanggalMulai() != null ? Date.valueOf(m.getTanggalMulai()) : null);
                ps.setDate(6, m.getTanggalSelesai() != null ? Date.valueOf(m.getTanggalSelesai()) : null);
                ps.setString(7, m.getStatus());
                ps.setString(8, m.getKeterangan());
                ps.setString(9, m.getKodePenempatan());
            } else {
                ps.setString(1, m.getKodePenempatan());
                ps.setString(2, m.getKodeClient());
                ps.setString(3, m.getNik());
                ps.setString(4, m.getKodeJabatan());
                ps.setString(5, m.getKodeLokasi());
                ps.setDate(6, m.getTanggalMulai() != null ? Date.valueOf(m.getTanggalMulai()) : null);
                ps.setDate(7, m.getTanggalSelesai() != null ? Date.valueOf(m.getTanggalSelesai()) : null);
                ps.setString(8, m.getStatus());
                ps.setString(9, m.getKeterangan());
            }
            ps.executeUpdate();
        }
    }

    public void akhiriPenempatan(String kodePenempatan) throws SQLException {
        String sql = "UPDATE penempatan SET status = 'Selesai', "
                + "tanggal_selesai = COALESCE(tanggal_selesai, GREATEST(CURDATE(), tanggal_mulai)) "
                + "WHERE kode_penempatan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePenempatan);
            ps.executeUpdate();
        }
    }

    public String generateNextKodePenempatan() throws SQLException {
        int maxNum = 0;
        String sql = "SELECT kode_penempatan FROM penempatan WHERE kode_penempatan REGEXP '^K[0-9]+$'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kode = rs.getString(1);
                if (kode != null && kode.length() > 1) {
                    try {
                        int n = Integer.parseInt(kode.substring(1));
                        if (n > maxNum) maxNum = n;
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("K%03d", maxNum + 1);
    }

    public void deletePenempatan(String kodePenempatan) throws SQLException {
        AuthorizationService.requirePermission(Permission.PENEMPATAN_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM penempatan WHERE kode_penempatan = ?")) {
            ps.setString(1, kodePenempatan);
            ps.executeUpdate();
        }
    }

    // ======================== JADWAL ========================

    public List<JadwalModel> findJadwalByRange(LocalDate start, LocalDate end) throws SQLException {
        List<JadwalModel> list = new ArrayList<>();
        String sql = "SELECT j.*, s.nama_lengkap, l.nama_lokasi, c.nama_client, sh.nama_shift "
                + "FROM jadwal j "
                + "LEFT JOIN security s ON s.nik = j.nik "
                + "LEFT JOIN lokasi l ON l.kode_lokasi = j.kode_lokasi "
                + "LEFT JOIN client c ON c.kode_client = l.kode_client "
                + "LEFT JOIN shift sh ON sh.kode_shift = j.kode_shift "
                + "WHERE j.tanggal BETWEEN ? AND ? "
                + "ORDER BY j.tanggal ASC, s.nama_lengkap ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(start));
            ps.setDate(2, Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJadwal(rs));
                }
            }
        }
        return list;
    }

    public JadwalModel findJadwalByNikAndDate(String nik, LocalDate tanggal) throws SQLException {
        String sql = "SELECT j.*, s.nama_lengkap, l.nama_lokasi, c.nama_client, sh.nama_shift "
                + "FROM jadwal j "
                + "LEFT JOIN security s ON s.nik = j.nik "
                + "LEFT JOIN lokasi l ON l.kode_lokasi = j.kode_lokasi "
                + "LEFT JOIN client c ON c.kode_client = l.kode_client "
                + "LEFT JOIN shift sh ON sh.kode_shift = j.kode_shift "
                + "WHERE j.nik = ? AND j.tanggal = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapJadwal(rs) : null;
            }
        }
    }

    public void saveJadwal(JadwalModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.JADWAL_UPDATE : Permission.JADWAL_CREATE);
        String sql = isUpdate
                ? "UPDATE jadwal SET nik=?, kode_lokasi=?, tanggal=?, kode_shift=?, jam_kerja=?, status=?, catatan=? WHERE id_jadwal=?"
                : "INSERT INTO jadwal (nik, kode_lokasi, tanggal, kode_shift, jam_kerja, status, catatan) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNik());
            ps.setString(2, m.getKodeLokasi());
            ps.setDate(3, Date.valueOf(m.getTanggal()));
            ps.setString(4, m.getKodeShift());
            ps.setString(5, m.getJamKerja());
            ps.setString(6, m.getStatus());
            ps.setString(7, m.getCatatan());
            if (isUpdate) {
                ps.setInt(8, m.getIdJadwal());
            }
            ps.executeUpdate();
        }
    }

    public void deleteJadwal(int idJadwal) throws SQLException {
        AuthorizationService.requirePermission(Permission.JADWAL_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM jadwal WHERE id_jadwal = ?")) {
            ps.setInt(1, idJadwal);
            ps.executeUpdate();
        }
    }

    private JadwalModel mapJadwal(ResultSet rs) throws SQLException {
        JadwalModel m = new JadwalModel();
        m.setIdJadwal(rs.getInt("id_jadwal"));
        m.setNik(rs.getString("nik"));
        m.setNamaSecurity(rs.getString("nama_lengkap"));
        m.setKodeLokasi(rs.getString("kode_lokasi"));
        m.setNamaLokasi(rs.getString("nama_lokasi"));
        m.setNamaClient(rs.getString("nama_client"));
        Date t = rs.getDate("tanggal");
        m.setTanggal(t != null ? t.toLocalDate() : null);
        m.setKodeShift(rs.getString("kode_shift"));
        m.setNamaShift(rs.getString("nama_shift"));
        m.setJamKerja(rs.getString("jam_kerja"));
        m.setStatus(rs.getString("status"));
        m.setCatatan(rs.getString("catatan"));
        return m;
    }

    // ======================== ABSENSI ========================

    public List<AbsensiModel> findAbsensiByRange(LocalDate start, LocalDate end) throws SQLException {
        List<AbsensiModel> list = new ArrayList<>();
        String sql = "SELECT a.*, s.nama_lengkap, j.nama_jabatan, l.nama_lokasi, l.kode_client, c.nama_client, sh.nama_shift "
                + "FROM absensi a "
                + "LEFT JOIN security s ON s.nik = a.nik "
                + "LEFT JOIN jabatan j ON j.kode_jabatan = s.kode_jabatan "
                + "LEFT JOIN lokasi l ON l.kode_lokasi = a.kode_lokasi "
                + "LEFT JOIN client c ON c.kode_client = l.kode_client "
                + "LEFT JOIN shift sh ON sh.kode_shift = a.kode_shift "
                + "WHERE a.tanggal BETWEEN ? AND ? "
                + "ORDER BY a.tanggal DESC, s.nama_lengkap ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(start));
            ps.setDate(2, Date.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AbsensiModel m = new AbsensiModel();
                    m.setIdAbsensi(rs.getInt("id_absensi"));
                    Date t = rs.getDate("tanggal");
                    m.setTanggal(t != null ? t.toLocalDate() : null);
                    m.setNik(rs.getString("nik"));
                    m.setNamaSecurity(rs.getString("nama_lengkap"));
                    m.setKodeLokasi(rs.getString("kode_lokasi"));
                    m.setNamaLokasi(rs.getString("nama_lokasi"));
                    m.setKodeClient(rs.getString("kode_client"));
                    m.setNamaClient(rs.getString("nama_client"));
                    m.setNamaJabatan(rs.getString("nama_jabatan"));
                    m.setKodeShift(rs.getString("kode_shift"));
                    m.setNamaShift(rs.getString("nama_shift"));
                    Time jm = rs.getTime("jam_masuk");
                    Time jp = rs.getTime("jam_pulang");
                    m.setJamMasuk(jm != null ? jm.toLocalTime() : null);
                    m.setJamPulang(jp != null ? jp.toLocalTime() : null);
                    m.setStatusKehadiran(rs.getString("status_kehadiran"));
                    m.setKeterangan(rs.getString("keterangan"));
                    list.add(m);
                }
            }
        }
        return list;
    }

    public boolean existsAbsensi(String nik, LocalDate tanggal, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM absensi WHERE nik = ? AND tanggal = ? AND id_absensi <> ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void saveAbsensi(AbsensiModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.ATTENDANCE_UPDATE : Permission.ATTENDANCE_CREATE);
        if (existsAbsensi(m.getNik(), m.getTanggal(), isUpdate ? m.getIdAbsensi() : 0)) {
            throw new SQLException("Personel sudah memiliki catatan absensi pada tanggal " + m.getTanggal() + ".");
        }
        String sql = isUpdate
                ? "UPDATE absensi SET tanggal=?, nik=?, kode_lokasi=?, kode_shift=?, jam_masuk=?, jam_pulang=?, status_kehadiran=?, keterangan=? WHERE id_absensi=?"
                : "INSERT INTO absensi (tanggal, nik, kode_lokasi, kode_shift, jam_masuk, jam_pulang, status_kehadiran, keterangan) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(m.getTanggal()));
            ps.setString(2, m.getNik());
            ps.setString(3, m.getKodeLokasi());
            ps.setString(4, m.getKodeShift());
            ps.setTime(5, m.getJamMasuk() != null ? Time.valueOf(m.getJamMasuk()) : null);
            ps.setTime(6, m.getJamPulang() != null ? Time.valueOf(m.getJamPulang()) : null);
            ps.setString(7, m.getStatusKehadiran());
            ps.setString(8, m.getKeterangan());
            if (isUpdate) {
                ps.setInt(9, m.getIdAbsensi());
            }
            ps.executeUpdate();
        }
    }

    public void deleteAbsensi(int idAbsensi) throws SQLException {
        AuthorizationService.requirePermission(Permission.ATTENDANCE_DELETE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM absensi WHERE id_absensi = ?")) {
            ps.setInt(1, idAbsensi);
            ps.executeUpdate();
        }
    }

    // ======================== PENGAJUAN IZIN ========================

    public List<PengajuanIzinModel> findAllPengajuanIzin() throws SQLException {
        List<PengajuanIzinModel> list = new ArrayList<>();
        String sql = "SELECT c.*, s.nama_lengkap, j.nama_jabatan, "
                + "(SELECT l.nama_lokasi FROM penempatan p JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                + " WHERE p.nik = c.nik AND p.status = 'Aktif' ORDER BY p.tanggal_mulai DESC LIMIT 1) AS nama_lokasi "
                + "FROM pengajuan_izin c "
                + "LEFT JOIN security s ON s.nik = c.nik "
                + "LEFT JOIN jabatan j ON j.kode_jabatan = s.kode_jabatan "
                + "ORDER BY c.tanggal_mulai DESC, c.nomor_pengajuan DESC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            syncSecurityIzinStatuses(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PengajuanIzinModel m = new PengajuanIzinModel();
                    m.setNomorPengajuan(rs.getString("nomor_pengajuan"));
                    m.setNik(rs.getString("nik"));
                    m.setNamaSecurity(rs.getString("nama_lengkap"));
                    m.setNamaJabatan(rs.getString("nama_jabatan"));
                    m.setNamaLokasi(rs.getString("nama_lokasi"));
                    m.setJenisPengajuan(rs.getString("jenis_pengajuan"));
                    Date tm = rs.getDate("tanggal_mulai");
                    Date ts = rs.getDate("tanggal_selesai");
                    m.setTanggalMulai(tm != null ? tm.toLocalDate() : null);
                    m.setTanggalSelesai(ts != null ? ts.toLocalDate() : null);
                    m.setLamaIzin(rs.getInt("lama_izin"));
                    m.setAlasan(rs.getString("alasan"));
                    m.setFilePengajuan(rs.getString("file_pengajuan"));
                    m.setStatusPengajuan(rs.getString("status_pengajuan"));
                    list.add(m);
                }
            }
        }
        return list;
    }

    public String generateNextNomorPengajuanIzin(int year) throws SQLException {
        String prefix = "PI-" + year + "-";
        String sql = "SELECT nomor_pengajuan FROM pengajuan_izin WHERE nomor_pengajuan LIKE ? ORDER BY nomor_pengajuan DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next()) {
                    String last = rs.getString(1);
                    String tail = last.substring(prefix.length());
                    try {
                        next = Integer.parseInt(tail) + 1;
                    } catch (NumberFormatException ignored) {
                    }
                }
                return prefix + String.format("%05d", next);
            }
        }
    }

    public boolean hasOverlappingPengajuanIzin(String nik, LocalDate start, LocalDate end, String excludeNomor) throws SQLException {
        String sql = "SELECT 1 FROM pengajuan_izin WHERE nik = ? AND status_pengajuan <> 'Ditolak' "
                + "AND nomor_pengajuan <> ? AND tanggal_mulai <= ? AND tanggal_selesai >= ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.setString(2, excludeNomor == null ? "" : excludeNomor);
            ps.setDate(3, Date.valueOf(end));
            ps.setDate(4, Date.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void savePengajuanIzin(PengajuanIzinModel m, boolean isUpdate) throws SQLException {
        AuthorizationService.requirePermission(isUpdate ? Permission.LEAVE_UPDATE : Permission.LEAVE_CREATE);
        String sql = isUpdate
                ? "UPDATE pengajuan_izin SET nik=?, jenis_pengajuan=?, tanggal_mulai=?, tanggal_selesai=?, lama_izin=?, alasan=?, file_pengajuan=?, status_pengajuan=? WHERE nomor_pengajuan=?"
                : "INSERT INTO pengajuan_izin (nomor_pengajuan, nik, jenis_pengajuan, tanggal_mulai, tanggal_selesai, lama_izin, alasan, file_pengajuan, status_pengajuan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isUpdate) {
                ps.setString(1, m.getNik());
                ps.setString(2, m.getJenisPengajuan());
                ps.setDate(3, Date.valueOf(m.getTanggalMulai()));
                ps.setDate(4, Date.valueOf(m.getTanggalSelesai()));
                ps.setInt(5, m.getLamaIzin());
                ps.setString(6, m.getAlasan());
                ps.setString(7, m.getFilePengajuan());
                ps.setString(8, m.getStatusPengajuan());
                ps.setString(9, m.getNomorPengajuan());
            } else {
                ps.setString(1, m.getNomorPengajuan());
                ps.setString(2, m.getNik());
                ps.setString(3, m.getJenisPengajuan());
                ps.setDate(4, Date.valueOf(m.getTanggalMulai()));
                ps.setDate(5, Date.valueOf(m.getTanggalSelesai()));
                ps.setInt(6, m.getLamaIzin());
                ps.setString(7, m.getAlasan());
                ps.setString(8, m.getFilePengajuan());
                ps.setString(9, m.getStatusPengajuan());
            }
            ps.executeUpdate();
            syncSecurityIzinStatuses(conn);
        }
    }

    public void updateStatusPengajuanIzin(String nomorPengajuan, String newStatus) throws SQLException {
        AuthorizationService.requirePermission(Permission.LEAVE_APPROVE);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE pengajuan_izin SET status_pengajuan = ? WHERE nomor_pengajuan = ?")) {
            ps.setString(1, newStatus);
            ps.setString(2, nomorPengajuan);
            ps.executeUpdate();
            syncSecurityIzinStatuses(conn);
        }
    }

    public void deletePengajuanIzin(String nomorPengajuan) throws SQLException {
        AuthorizationService.requirePermission(Permission.LEAVE_DELETE);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String nik = null;
            String prevStatus = null;
            try (PreparedStatement sel = conn.prepareStatement("SELECT nik, status_pengajuan FROM pengajuan_izin WHERE nomor_pengajuan = ?")) {
                sel.setString(1, nomorPengajuan);
                try (ResultSet rs = sel.executeQuery()) {
                    if (rs.next()) {
                        nik = rs.getString("nik");
                        prevStatus = rs.getString("status_pengajuan");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM pengajuan_izin WHERE nomor_pengajuan = ?")) {
                ps.setString(1, nomorPengajuan);
                ps.executeUpdate();
            }
            syncSecurityIzinStatuses(conn);
            if (nik != null && "Disetujui".equalsIgnoreCase(prevStatus)) {
                String revertSql = "UPDATE security s SET s.status = 'Aktif' "
                        + "WHERE s.nik = ? AND s.status = 'Izin' "
                        + "AND NOT EXISTS (SELECT 1 FROM pengajuan_izin c WHERE c.nik = s.nik "
                        + "AND c.status_pengajuan = 'Disetujui' AND CURDATE() BETWEEN c.tanggal_mulai AND c.tanggal_selesai)";
                try (PreparedStatement rev = conn.prepareStatement(revertSql)) {
                    rev.setString(1, nik);
                    rev.executeUpdate();
                }
            }
        }
    }

    /**
     * Sinkronisasi otomatis status security ('Aktif' &lt;-&gt; 'Izin') berdasarkan
     * pengajuan izin berstatus 'Disetujui' yang sedang berjalan hari ini.
     */
    public static void syncSecurityIzinStatuses(Connection conn) throws SQLException {
        String toIzinSql = "UPDATE security s "
                + "SET s.status = 'Izin' "
                + "WHERE s.status = 'Aktif' "
                + "AND EXISTS ("
                + "    SELECT 1 FROM pengajuan_izin c "
                + "    WHERE c.nik = s.nik "
                + "      AND c.status_pengajuan = 'Disetujui' "
                + "      AND CURDATE() BETWEEN c.tanggal_mulai AND c.tanggal_selesai"
                + ")";
        try (PreparedStatement ps = conn.prepareStatement(toIzinSql)) {
            ps.executeUpdate();
        }

        String toAktifSql = "UPDATE security s "
                + "SET s.status = 'Aktif' "
                + "WHERE s.status = 'Izin' "
                + "AND EXISTS ("
                + "    SELECT 1 FROM pengajuan_izin c "
                + "    WHERE c.nik = s.nik AND c.status_pengajuan = 'Disetujui'"
                + ") "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM pengajuan_izin c "
                + "    WHERE c.nik = s.nik "
                + "      AND c.status_pengajuan = 'Disetujui' "
                + "      AND CURDATE() BETWEEN c.tanggal_mulai AND c.tanggal_selesai"
                + ")";
        try (PreparedStatement ps = conn.prepareStatement(toAktifSql)) {
            ps.executeUpdate();
        }
    }
}
