package com.mycompany.simasec.Service;

import com.mycompany.simasec.Core.SessionManager;
import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.AuditLogModel;
import com.mycompany.simasec.Model.PasswordResetRequestModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.RoleCode;
import com.mycompany.simasec.Model.UserModel;
import com.mycompany.simasec.Repository.SystemSettingRepository;
import com.mycompany.simasec.Repository.UserRepository;
import com.mycompany.simasec.Utils.PasswordUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service manajemen user dengan validasi input, otorisasi granular, transaksi JDBC,
 * perlindungan Super Admin terakhir, dan audit log.
 */
public class UserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private final UserRepository userRepo = new UserRepository();

    public List<UserModel> listUsers() throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_VIEW);
        return userRepo.findAllUsers();
    }

    public List<AuditLogModel> listAuditLogs() throws SQLException {
        AuthorizationService.requirePermission(Permission.AUDIT_LOG_VIEW);
        return userRepo.findAuditLogs(200);
    }

    public UserModel createUser(String fullName, String email, RoleCode roleCode, String accountStatus,
                                String password, String confirmPassword) throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_CREATE);
        validateCommonFields(fullName, email, roleCode, accountStatus);
        validatePasswordPair(password, confirmPassword, true);

        String cleanEmail = email.trim().toLowerCase();
        if (userRepo.existsByEmail(cleanEmail, null)) {
            throw new IllegalArgumentException("Email korporat '" + cleanEmail + "' sudah terdaftar.");
        }

        UserModel u = new UserModel();
        u.setFullName(fullName.trim());
        u.setEmail(cleanEmail);
        u.setRoleCode(roleCode);
        u.setAccountStatus(accountStatus.trim().toUpperCase());

        String hash = PasswordUtil.hashPassword(password);
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long id = userRepo.insertUser(conn, u, hash);
                u.setUserId(id);
                SessionManager s = SessionManager.getInstance();
                userRepo.insertAuditLog(conn, s.getUserId(), s.getEmail(),
                        "USER_CREATE", "users", String.valueOf(id),
                        "Menambahkan user " + cleanEmail + " dengan role " + roleCode.getCode());
                conn.commit();
                return u;
            } catch (SQLException e) {
                conn.rollback();
                if (e.getErrorCode() == 1062) {
                    throw new IllegalArgumentException("Email korporat '" + cleanEmail + "' sudah terdaftar.");
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateUser(long userId, String fullName, String email, RoleCode roleCode, String accountStatus,
                           String newPasswordOptional, String confirmPasswordOptional) throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_UPDATE);
        validateCommonFields(fullName, email, roleCode, accountStatus);
        boolean hasNewPass = newPasswordOptional != null && !newPasswordOptional.isEmpty();
        boolean hasConfirm = confirmPasswordOptional != null && !confirmPasswordOptional.isEmpty();
        if (hasNewPass || hasConfirm) {
            validatePasswordPair(newPasswordOptional, confirmPasswordOptional, false);
        }

        UserModel existing = userRepo.findById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("Pengguna tidak ditemukan.");
        }

        String cleanEmail = email.trim().toLowerCase();
        if (userRepo.existsByEmail(cleanEmail, userId)) {
            throw new IllegalArgumentException("Email korporat '" + cleanEmail + "' sudah digunakan akun lain.");
        }

        String normalizedStatus = accountStatus.trim().toUpperCase();
        SessionManager session = SessionManager.getInstance();
        boolean isSelf = isCurrentUser(existing, session);
        if (isSelf && !"ACTIVE".equals(normalizedStatus)) {
            throw new IllegalArgumentException("Anda tidak dapat menonaktifkan akun yang sedang digunakan untuk login.");
        }
        if (isSelf && existing.getRoleCode() == RoleCode.SUPERADMIN && roleCode != RoleCode.SUPERADMIN) {
            throw new IllegalArgumentException("Anda tidak dapat menurunkan role Super Admin akun Anda sendiri.");
        }

        String newHash = hasNewPass ? PasswordUtil.hashPassword(newPasswordOptional) : null;
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (existing.getRoleCode() == RoleCode.SUPERADMIN
                        && (roleCode != RoleCode.SUPERADMIN || !"ACTIVE".equals(normalizedStatus))) {
                    int remaining = userRepo.countActiveSuperAdmins(conn, userId);
                    if (remaining == 0) {
                        throw new IllegalArgumentException("Sistem harus memiliki minimal satu akun Super Admin aktif.");
                    }
                }

                UserModel updated = new UserModel();
                updated.setUserId(userId);
                updated.setFullName(fullName.trim());
                updated.setEmail(cleanEmail);
                updated.setRoleCode(roleCode);
                updated.setAccountStatus(normalizedStatus);

                userRepo.updateUser(conn, updated, newHash);
                userRepo.insertAuditLog(conn, session.getUserId(), session.getEmail(),
                        "USER_UPDATE", "users", String.valueOf(userId),
                        "Memperbarui user " + cleanEmail + " (role=" + roleCode.getCode() + ", status=" + normalizedStatus + ")");
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                if (e instanceof SQLException && ((SQLException) e).getErrorCode() == 1062) {
                    throw new IllegalArgumentException("Email korporat '" + cleanEmail + "' sudah digunakan akun lain.");
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void setUserStatus(long userId, String newStatus) throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_UPDATE);
        if (!"ACTIVE".equalsIgnoreCase(newStatus) && !"INACTIVE".equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("Status akun tidak valid.");
        }
        String normStatus = newStatus.trim().toUpperCase();
        UserModel existing = userRepo.findById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("Pengguna tidak ditemukan.");
        }
        SessionManager session = SessionManager.getInstance();
        if (isCurrentUser(existing, session) && !"ACTIVE".equals(normStatus)) {
            throw new IllegalArgumentException("Anda tidak dapat menonaktifkan akun yang sedang digunakan untuk login.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (existing.getRoleCode() == RoleCode.SUPERADMIN && !"ACTIVE".equals(normStatus)) {
                    int remaining = userRepo.countActiveSuperAdmins(conn, userId);
                    if (remaining == 0) {
                        throw new IllegalArgumentException("Tidak dapat menonaktifkan akun Super Admin aktif terakhir.");
                    }
                }
                userRepo.updateAccountStatus(conn, userId, normStatus);
                userRepo.insertAuditLog(conn, session.getUserId(), session.getEmail(),
                        "ACTIVE".equals(normStatus) ? "USER_ACTIVATE" : "USER_DEACTIVATE",
                        "users", String.valueOf(userId),
                        "Mengubah status akun " + existing.getEmail() + " menjadi " + normStatus);
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteUser(long userId) throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_DELETE);
        UserModel existing = userRepo.findById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("Pengguna tidak ditemukan.");
        }
        SessionManager session = SessionManager.getInstance();
        if (isCurrentUser(existing, session)) {
            throw new IllegalArgumentException("Anda tidak dapat menghapus akun yang sedang digunakan untuk login.");
        }
        if (existing.getRoleCode() == RoleCode.SUPERADMIN) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                int remaining = userRepo.countActiveSuperAdmins(conn, userId);
                if (remaining == 0) {
                    throw new IllegalArgumentException("Tidak dapat menghapus akun Super Admin aktif terakhir.");
                }
            }
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                userRepo.deleteUser(conn, userId);
                userRepo.insertAuditLog(conn, session.getUserId(), session.getEmail(),
                        "USER_DELETE", "users", String.valueOf(userId),
                        "Menghapus akun " + existing.getEmail() + " (" + existing.getRoleCode().getCode() + ")");
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private boolean isCurrentUser(UserModel target, SessionManager session) {
        if (!session.isAuthenticated()) {
            return false;
        }
        if (session.getUserId() > 0 && target.getUserId() == session.getUserId()) {
            return true;
        }
        return session.getEmail() != null && session.getEmail().equalsIgnoreCase(target.getEmail());
    }

    private void validateCommonFields(String fullName, String email, RoleCode roleCode, String accountStatus) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        if (email == null || email.trim().isEmpty() || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Format email korporat tidak valid.");
        }
        if (roleCode == null) {
            throw new IllegalArgumentException("Role akses harus salah satu dari 3 role tetap (Super Admin, Admin Operasional, Operator).");
        }
        if (!"ACTIVE".equalsIgnoreCase(accountStatus) && !"INACTIVE".equalsIgnoreCase(accountStatus)) {
            throw new IllegalArgumentException("Status akun harus Aktif atau Nonaktif.");
        }
    }

    private void validatePasswordPair(String password, String confirmPassword, boolean required) {
        if (password == null || password.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Password wajib diisi.");
            }
            return;
        }
        int minLen = Math.max(6, SystemSettingService.getEffectiveSettings().getMinPasswordLength());
        if (password.length() < minLen) {
            throw new IllegalArgumentException("Password minimal harus " + minLen + " karakter.");
        }
        if (SystemSettingService.getEffectiveSettings().isRequirePasswordAlphanumeric()) {
            boolean hasLetter = password.chars().anyMatch(Character::isLetter);
            boolean hasDigit = password.chars().anyMatch(Character::isDigit);
            if (!hasLetter || !hasDigit) {
                throw new IllegalArgumentException("Password wajib mengandung kombinasi huruf dan angka.");
            }
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama.");
        }
    }

    public void submitPasswordResetRequest(String email, String reason) throws SQLException {
        if (email == null || email.trim().isEmpty() || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Masukkan format email korporat yang valid.");
        }
        String cleanEmail = email.trim().toLowerCase();
        String cleanReason = reason != null ? reason.trim() : "";
        if (cleanReason.length() > 255) {
            cleanReason = cleanReason.substring(0, 255);
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                UserModel u = userRepo.findByEmail(conn, cleanEmail);
                if (u != null) {
                    if (u.getRoleCode() == RoleCode.SUPERADMIN) {
                        throw new IllegalArgumentException(
                                "Akun Super Admin tidak dapat direset melalui permintaan biasa.\n"
                                + "Gunakan tab 'Pemulihan Darurat Super Admin' dengan Kode Pemulihan.");
                    }
                    if (!"ACTIVE".equalsIgnoreCase(u.getAccountStatus())) {
                        throw new IllegalArgumentException("Akun ini sedang nonaktif. Hubungi Super Admin secara langsung.");
                    }
                    userRepo.insertResetRequest(conn, u.getUserId(), u.getEmail(), cleanReason);
                }
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<PasswordResetRequestModel> listPendingResetRequests() throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_UPDATE);
        return userRepo.findPendingResetRequests();
    }

    public void approvePasswordReset(PasswordResetRequestModel req, String newPassword, String confirmPassword) throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_UPDATE);
        if (req == null) {
            throw new IllegalArgumentException("Permintaan tidak valid.");
        }
        validatePasswordPair(newPassword, confirmPassword, true);
        String newHash = PasswordUtil.hashPassword(newPassword);
        SessionManager session = SessionManager.getInstance();
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                userRepo.updatePasswordHash(conn, req.getUserId(), newHash);
                userRepo.resolveResetRequest(conn, req.getRequestId(), "COMPLETED", session.getUserId());
                userRepo.insertAuditLog(conn, session.getUserId(), session.getEmail(),
                        "PASSWORD_RESET_ADMIN", "users", String.valueOf(req.getUserId()),
                        "Mereset password akun " + req.getEmail() + " atas permintaan lupa password");
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void rejectPasswordReset(PasswordResetRequestModel req) throws SQLException {
        AuthorizationService.requirePermission(Permission.USER_UPDATE);
        if (req == null) return;
        SessionManager session = SessionManager.getInstance();
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                userRepo.resolveResetRequest(conn, req.getRequestId(), "REJECTED", session.getUserId());
                userRepo.insertAuditLog(conn, session.getUserId(), session.getEmail(),
                        "PASSWORD_RESET_REJECT", "users", String.valueOf(req.getUserId()),
                        "Menolak permintaan reset password akun " + req.getEmail());
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void recoverSuperAdminPassword(String email, String recoveryKey, String newPassword, String confirmPassword) throws SQLException {
        if (email == null || email.trim().isEmpty() || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Masukkan format email Super Admin yang valid.");
        }
        if (recoveryKey == null || recoveryKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode Pemulihan Darurat wajib diisi.");
        }
        validatePasswordPair(newPassword, confirmPassword, true);

        String storedRecoveryHash = new SystemSettingRepository().loadSuperAdminRecoveryHash();
        if (storedRecoveryHash == null || storedRecoveryHash.isBlank()) {
            throw new IllegalArgumentException("Kode Pemulihan Darurat belum pernah dikonfigurasi oleh Super Admin.");
        }
        if (!PasswordUtil.verifyPassword(recoveryKey.trim().toUpperCase(), storedRecoveryHash)
                && !PasswordUtil.verifyPassword(recoveryKey.trim(), storedRecoveryHash)) {
            throw new IllegalArgumentException("Kode Pemulihan Darurat tidak valid.");
        }

        String cleanEmail = email.trim().toLowerCase();
        String newHash = PasswordUtil.hashPassword(newPassword);
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                UserModel u = userRepo.findByEmail(conn, cleanEmail);
                if (u == null || u.getRoleCode() != RoleCode.SUPERADMIN || !"ACTIVE".equalsIgnoreCase(u.getAccountStatus())) {
                    throw new IllegalArgumentException("Email tidak terdaftar sebagai akun Super Admin aktif.");
                }
                userRepo.updatePasswordHash(conn, u.getUserId(), newHash);
                userRepo.insertAuditLog(conn, u.getUserId(), u.getEmail(),
                        "SUPERADMIN_RECOVERY_RESET", "users", String.valueOf(u.getUserId()),
                        "Pemulihan password darurat Super Admin menggunakan Kode Pemulihan");
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
