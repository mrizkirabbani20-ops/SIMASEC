package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Core.SessionManager;
import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SystemSettingModel;
import com.mycompany.simasec.Service.AuthorizationService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Repository JDBC untuk membaca dan memperbarui konfigurasi `system_settings`.
 */
public class SystemSettingRepository {

    private final UserRepository userRepo = new UserRepository();
    private static volatile boolean schemaChecked = false;

    private void ensureSchema(Connection conn) throws SQLException {
        if (schemaChecked) return;
        String checkSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'system_settings' AND COLUMN_NAME = 'ambang_skor_spk'";
        boolean hasNewCols = false;
        try (PreparedStatement ps = conn.prepareStatement(checkSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                hasNewCols = rs.getInt(1) > 0;
            }
        }
        if (!hasNewCols) {
            String alter = "ALTER TABLE system_settings "
                    + "ADD COLUMN ambang_skor_spk INT NOT NULL DEFAULT 75, "
                    + "ADD COLUMN durasi_default_kontrak_bulan INT NOT NULL DEFAULT 12, "
                    + "ADD COLUMN max_lama_izin_hari INT NOT NULL DEFAULT 7, "
                    + "ADD COLUMN require_password_alphanumeric TINYINT(1) NOT NULL DEFAULT 1, "
                    + "ADD COLUMN max_login_attempts INT NOT NULL DEFAULT 5, "
                    + "ADD COLUMN lockout_minutes INT NOT NULL DEFAULT 15";
            try (PreparedStatement ps = conn.prepareStatement(alter)) {
                ps.executeUpdate();
            }
        }
        String checkRecSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'system_settings' AND COLUMN_NAME = 'superadmin_recovery_hash'";
        boolean hasRecCol = false;
        try (PreparedStatement ps = conn.prepareStatement(checkRecSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                hasRecCol = rs.getInt(1) > 0;
            }
        }
        if (!hasRecCol) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "ALTER TABLE system_settings ADD COLUMN superadmin_recovery_hash VARCHAR(255) NULL")) {
                ps.executeUpdate();
            }
        }
        schemaChecked = true;
    }

    public String loadSuperAdminRecoveryHash() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureSchema(conn);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT superadmin_recovery_hash FROM system_settings WHERE setting_id = 1 LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("superadmin_recovery_hash");
                }
            }
        }
        return null;
    }

    public void saveSuperAdminRecoveryHash(String hash) throws SQLException {
        AuthorizationService.requirePermission(Permission.SYSTEM_SETTINGS_UPDATE);
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureSchema(conn);
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE system_settings SET superadmin_recovery_hash = ? WHERE setting_id = 1")) {
                    ps.setString(1, hash);
                    ps.executeUpdate();
                }
                SessionManager s = SessionManager.getInstance();
                userRepo.insertAuditLog(conn, s.getUserId(), s.getEmail(),
                        "RECOVERY_KEY_UPDATE", "system_settings", "1",
                        "Membuat / memperbarui kode pemulihan darurat Super Admin");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public int[] loadSystemStats() throws SQLException {
        int activeUsers = 0;
        int totalLogs = 0;
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE account_status = 'ACTIVE'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) activeUsers = rs.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM audit_log");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalLogs = rs.getInt(1);
            }
        }
        return new int[]{activeUsers, totalLogs};
    }

    public SystemSettingModel load() throws SQLException {
        String sql = "SELECT company_name, company_address, company_phone, company_email, company_logo_path, "
                + "report_city, signer_name, signer_title, toleransi_terlambat_menit, "
                + "peringatan_kontrak_hari, peringatan_sertifikasi_hari, min_password_length, "
                + "ambang_skor_spk, durasi_default_kontrak_bulan, max_lama_izin_hari, "
                + "require_password_alphanumeric, max_login_attempts, lockout_minutes, superadmin_recovery_hash "
                + "FROM system_settings WHERE setting_id = 1 LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureSchema(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SystemSettingModel m = new SystemSettingModel();
                    m.setCompanyName(rs.getString("company_name"));
                    m.setCompanyAddress(rs.getString("company_address"));
                    m.setCompanyPhone(rs.getString("company_phone"));
                    m.setCompanyEmail(rs.getString("company_email"));
                    m.setCompanyLogoPath(rs.getString("company_logo_path"));
                    m.setReportCity(rs.getString("report_city"));
                    m.setSignerName(rs.getString("signer_name"));
                    m.setSignerTitle(rs.getString("signer_title"));
                    m.setToleransiTerlambatMenit(rs.getInt("toleransi_terlambat_menit"));
                    m.setPeringatanKontrakHari(rs.getInt("peringatan_kontrak_hari"));
                    m.setPeringatanSertifikasiHari(rs.getInt("peringatan_sertifikasi_hari"));
                    m.setMinPasswordLength(rs.getInt("min_password_length"));
                    m.setAmbangSkorSpk(rs.getInt("ambang_skor_spk"));
                    m.setDurasiDefaultKontrakBulan(rs.getInt("durasi_default_kontrak_bulan"));
                    m.setMaxLamaIzinHari(rs.getInt("max_lama_izin_hari"));
                    m.setRequirePasswordAlphanumeric(rs.getInt("require_password_alphanumeric") == 1);
                    m.setMaxLoginAttempts(rs.getInt("max_login_attempts"));
                    m.setLockoutMinutes(rs.getInt("lockout_minutes"));
                    String recHash = rs.getString("superadmin_recovery_hash");
                    m.setRecoveryKeyConfigured(recHash != null && !recHash.isBlank());
                    return m;
                }
            }
        }
        return new SystemSettingModel();
    }

    public void save(SystemSettingModel m) throws SQLException {
        AuthorizationService.requirePermission(Permission.SYSTEM_SETTINGS_UPDATE);
        String sql = "INSERT INTO system_settings ("
                + "setting_id, company_name, company_address, company_phone, company_email, company_logo_path, "
                + "report_city, signer_name, signer_title, toleransi_terlambat_menit, "
                + "peringatan_kontrak_hari, peringatan_sertifikasi_hari, min_password_length, "
                + "ambang_skor_spk, durasi_default_kontrak_bulan, max_lama_izin_hari, "
                + "require_password_alphanumeric, max_login_attempts, lockout_minutes"
                + ") VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "company_name = VALUES(company_name), company_address = VALUES(company_address), "
                + "company_phone = VALUES(company_phone), company_email = VALUES(company_email), "
                + "company_logo_path = VALUES(company_logo_path), report_city = VALUES(report_city), "
                + "signer_name = VALUES(signer_name), signer_title = VALUES(signer_title), "
                + "toleransi_terlambat_menit = VALUES(toleransi_terlambat_menit), "
                + "peringatan_kontrak_hari = VALUES(peringatan_kontrak_hari), "
                + "peringatan_sertifikasi_hari = VALUES(peringatan_sertifikasi_hari), "
                + "min_password_length = VALUES(min_password_length), "
                + "ambang_skor_spk = VALUES(ambang_skor_spk), "
                + "durasi_default_kontrak_bulan = VALUES(durasi_default_kontrak_bulan), "
                + "max_lama_izin_hari = VALUES(max_lama_izin_hari), "
                + "require_password_alphanumeric = VALUES(require_password_alphanumeric), "
                + "max_login_attempts = VALUES(max_login_attempts), "
                + "lockout_minutes = VALUES(lockout_minutes)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureSchema(conn);
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, m.getCompanyName());
                    ps.setString(2, m.getCompanyAddress());
                    ps.setString(3, m.getCompanyPhone());
                    ps.setString(4, m.getCompanyEmail());
                    ps.setString(5, m.getCompanyLogoPath());
                    ps.setString(6, m.getReportCity());
                    ps.setString(7, m.getSignerName());
                    ps.setString(8, m.getSignerTitle());
                    ps.setInt(9, m.getToleransiTerlambatMenit());
                    ps.setInt(10, m.getPeringatanKontrakHari());
                    ps.setInt(11, m.getPeringatanSertifikasiHari());
                    ps.setInt(12, m.getMinPasswordLength());
                    ps.setInt(13, m.getAmbangSkorSpk());
                    ps.setInt(14, m.getDurasiDefaultKontrakBulan());
                    ps.setInt(15, m.getMaxLamaIzinHari());
                    ps.setInt(16, m.isRequirePasswordAlphanumeric() ? 1 : 0);
                    ps.setInt(17, m.getMaxLoginAttempts());
                    ps.setInt(18, m.getLockoutMinutes());
                    ps.executeUpdate();
                }
                SessionManager s = SessionManager.getInstance();
                userRepo.insertAuditLog(conn, s.getUserId(), s.getEmail(),
                        "SETTINGS_UPDATE", "system_settings", "1",
                        "Memperbarui pengaturan sistem & kop laporan (" + m.getCompanyName() + ")");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
