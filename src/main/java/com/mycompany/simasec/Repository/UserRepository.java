package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.AuditLogModel;
import com.mycompany.simasec.Model.PasswordResetRequestModel;
import com.mycompany.simasec.Model.RoleCode;
import com.mycompany.simasec.Model.UserModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository JDBC untuk manajemen tabel `users` dan pencatatan `audit_log`.
 */
public class UserRepository {

    public List<UserModel> findAllUsers() throws SQLException {
        List<UserModel> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email, role_code, account_status, created_at, updated_at, last_login_at "
                + "FROM users ORDER BY FIELD(role_code, 'SUPERADMIN', 'ADMIN_OPERASIONAL', 'OPERATOR'), user_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public UserModel findById(long userId) throws SQLException {
        String sql = "SELECT user_id, full_name, email, role_code, account_status, created_at, updated_at, last_login_at "
                + "FROM users WHERE user_id = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByEmail(String email, Long excludeUserId) throws SQLException {
        String sql = excludeUserId != null
                ? "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?) AND user_id <> ?"
                : "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            if (excludeUserId != null) {
                ps.setLong(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int countActiveSuperAdmins(Connection conn, Long excludeUserId) throws SQLException {
        String sql = excludeUserId != null
                ? "SELECT COUNT(*) FROM users WHERE role_code = 'SUPERADMIN' AND account_status = 'ACTIVE' AND user_id <> ?"
                : "SELECT COUNT(*) FROM users WHERE role_code = 'SUPERADMIN' AND account_status = 'ACTIVE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (excludeUserId != null) {
                ps.setLong(1, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public long insertUser(Connection conn, UserModel u, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role_code, account_status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getFullName().trim());
            ps.setString(2, u.getEmail().trim().toLowerCase());
            ps.setString(3, passwordHash);
            ps.setString(4, u.getRoleCode().getCode());
            ps.setString(5, u.getAccountStatus());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Gagal menyimpan akun pengguna.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return 0L;
    }

    public void updateUser(Connection conn, UserModel u, String newPasswordHashOrNull) throws SQLException {
        boolean updatePassword = newPasswordHashOrNull != null && !newPasswordHashOrNull.isBlank();
        String sql = updatePassword
                ? "UPDATE users SET full_name = ?, email = ?, role_code = ?, account_status = ?, password_hash = ? WHERE user_id = ?"
                : "UPDATE users SET full_name = ?, email = ?, role_code = ?, account_status = ? WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getFullName().trim());
            ps.setString(2, u.getEmail().trim().toLowerCase());
            ps.setString(3, u.getRoleCode().getCode());
            ps.setString(4, u.getAccountStatus());
            if (updatePassword) {
                ps.setString(5, newPasswordHashOrNull);
                ps.setLong(6, u.getUserId());
            } else {
                ps.setLong(5, u.getUserId());
            }
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Akun pengguna tidak ditemukan.");
            }
        }
    }

    public void updateAccountStatus(Connection conn, long userId, String status) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET account_status = ? WHERE user_id = ?")) {
            ps.setString(1, status);
            ps.setLong(2, userId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Akun pengguna tidak ditemukan.");
            }
        }
    }

    public void deleteUser(Connection conn, long userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            ps.setLong(1, userId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Akun pengguna tidak ditemukan.");
            }
        }
    }

    public void insertAuditLog(Connection conn, Long actorUserId, String actorEmail,
                               String actionType, String targetEntity, String targetId, String details) throws SQLException {
        String sql = "INSERT INTO audit_log (actor_user_id, actor_email, action_type, target_entity, target_id, details) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (actorUserId != null && actorUserId > 0) {
                ps.setLong(1, actorUserId);
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }
            ps.setString(2, actorEmail);
            ps.setString(3, actionType);
            ps.setString(4, targetEntity);
            ps.setString(5, targetId);
            ps.setString(6, details);
            ps.executeUpdate();
        }
    }

    public List<AuditLogModel> findAuditLogs(int limit) throws SQLException {
        List<AuditLogModel> list = new ArrayList<>();
        String sql = "SELECT log_id, actor_user_id, actor_email, action_type, target_entity, target_id, details, created_at "
                + "FROM audit_log ORDER BY created_at DESC, log_id DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditLogModel a = new AuditLogModel();
                    a.setLogId(rs.getLong("log_id"));
                    long actorId = rs.getLong("actor_user_id");
                    a.setActorUserId(rs.wasNull() ? null : actorId);
                    a.setActorEmail(rs.getString("actor_email"));
                    a.setActionType(rs.getString("action_type"));
                    a.setTargetEntity(rs.getString("target_entity"));
                    a.setTargetId(rs.getString("target_id"));
                    a.setDetails(rs.getString("details"));
                    Timestamp t = rs.getTimestamp("created_at");
                    a.setCreatedAt(t != null ? t.toLocalDateTime() : null);
                    list.add(a);
                }
            }
        }
        return list;
    }

    private UserModel mapRow(ResultSet rs) throws SQLException {
        UserModel u = new UserModel();
        u.setUserId(rs.getLong("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setRoleCode(RoleCode.fromStrictCode(rs.getString("role_code")));
        u.setAccountStatus(rs.getString("account_status"));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp up = rs.getTimestamp("updated_at");
        Timestamp l = rs.getTimestamp("last_login_at");
        u.setCreatedAt(c != null ? c.toLocalDateTime() : null);
        u.setUpdatedAt(up != null ? up.toLocalDateTime() : null);
        u.setLastLoginAt(l != null ? l.toLocalDateTime() : null);
        return u;
    }

    private static volatile boolean resetTableChecked = false;

    public void ensureResetTable(Connection conn) throws SQLException {
        if (resetTableChecked) return;
        String ddl = "CREATE TABLE IF NOT EXISTS password_reset_requests ("
                + "request_id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "user_id BIGINT NOT NULL, "
                + "reason VARCHAR(255) DEFAULT NULL, "
                + "status ENUM('PENDING','COMPLETED','REJECTED') NOT NULL DEFAULT 'PENDING', "
                + "requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "resolved_at TIMESTAMP NULL DEFAULT NULL, "
                + "resolved_by BIGINT NULL DEFAULT NULL, "
                + "CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci";
        try (PreparedStatement ps = conn.prepareStatement(ddl)) {
            ps.executeUpdate();
        }
        resetTableChecked = true;
    }

    public UserModel findByEmail(Connection conn, String email) throws SQLException {
        String sql = "SELECT user_id, full_name, email, role_code, account_status, created_at, updated_at, last_login_at "
                + "FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void insertResetRequest(Connection conn, long userId, String email, String reason) throws SQLException {
        ensureResetTable(conn);
        String check = "SELECT request_id FROM password_reset_requests WHERE user_id = ? AND status = 'PENDING' LIMIT 1";
        Long existingId = null;
        try (PreparedStatement ps = conn.prepareStatement(check)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) existingId = rs.getLong(1);
            }
        }
        if (existingId != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE password_reset_requests SET reason = ?, requested_at = CURRENT_TIMESTAMP WHERE request_id = ?")) {
                ps.setString(1, reason);
                ps.setLong(2, existingId);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO password_reset_requests (user_id, reason, status) VALUES (?, ?, 'PENDING')")) {
                ps.setLong(1, userId);
                ps.setString(2, reason);
                ps.executeUpdate();
            }
        }
        insertAuditLog(conn, userId, email, "PASSWORD_RESET_REQUEST", "users", String.valueOf(userId),
                "Mengajukan permintaan reset password" + (reason != null && !reason.isBlank() ? ": " + reason : ""));
    }

    public List<PasswordResetRequestModel> findPendingResetRequests() throws SQLException {
        List<PasswordResetRequestModel> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureResetTable(conn);
            String sql = "SELECT r.request_id, r.user_id, u.full_name, u.email, u.role_code, r.reason, r.status, r.requested_at "
                    + "FROM password_reset_requests r JOIN users u ON u.user_id = r.user_id "
                    + "WHERE r.status = 'PENDING' ORDER BY r.requested_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PasswordResetRequestModel m = new PasswordResetRequestModel();
                    m.setRequestId(rs.getLong("request_id"));
                    m.setUserId(rs.getLong("user_id"));
                    m.setFullName(rs.getString("full_name"));
                    m.setEmail(rs.getString("email"));
                    m.setRoleCode(RoleCode.fromStrictCode(rs.getString("role_code")));
                    m.setReason(rs.getString("reason"));
                    m.setStatus(rs.getString("status"));
                    Timestamp t = rs.getTimestamp("requested_at");
                    m.setRequestedAt(t != null ? t.toLocalDateTime() : null);
                    list.add(m);
                }
            }
        }
        return list;
    }

    public void updatePasswordHash(Connection conn, long userId, String passwordHash) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET password_hash = ? WHERE user_id = ?")) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Akun pengguna tidak ditemukan.");
            }
        }
    }

    public void resolveResetRequest(Connection conn, long requestId, String status, long resolverUserId) throws SQLException {
        ensureResetTable(conn);
        String sql = "UPDATE password_reset_requests SET status = ?, resolved_at = CURRENT_TIMESTAMP, resolved_by = ? WHERE request_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, resolverUserId);
            ps.setLong(3, requestId);
            ps.executeUpdate();
        }
    }
}
