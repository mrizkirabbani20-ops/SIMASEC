package com.mycompany.simasec.Repository;

import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Model.RoleCode;
import com.mycompany.simasec.Utils.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * Autentikasi pengguna terhadap tabel `users` (email korporat + 3 role tetap)
 * dengan fallback aman jika database tidak dapat dijangkau saat mode uji UI.
 */
public class AuthRepository {

    public static class AuthResult {
        private final boolean success;
        private final long userId;
        private final String username;
        private final String displayName;
        private final RoleCode roleCode;
        private final String errorMessage;

        public AuthResult(boolean success, long userId, String username, String displayName, RoleCode roleCode, String errorMessage) {
            this.success = success;
            this.userId = userId;
            this.username = username;
            this.displayName = displayName;
            this.roleCode = roleCode;
            this.errorMessage = errorMessage;
        }

        public boolean isSuccess() { return success; }
        public long getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getDisplayName() { return displayName; }
        public RoleCode getRoleCode() { return roleCode; }
        public String getRole() { return roleCode != null ? roleCode.getLabel() : null; }
        public String getErrorMessage() { return errorMessage; }
    }

    private static final Map<String, String> LEGACY_EMAIL_ALIAS = Map.of(
            "superadmin", "superadmin@simasec.id",
            "admin", "operasional@simasec.id",
            "petugas", "operator@simasec.id"
    );

    public AuthResult authenticate(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank() || password == null || password.isEmpty()) {
            return new AuthResult(false, 0L, null, null, null, "Email/username dan password wajib diisi.");
        }
        String input = usernameOrEmail.trim().toLowerCase();
        String resolvedEmail = LEGACY_EMAIL_ALIAS.getOrDefault(input, input);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT user_id, full_name, email, password_hash, role_code, account_status "
                    + "FROM users WHERE LOWER(email) = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, resolvedEmail);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        long userId = rs.getLong("user_id");
                        String fullName = rs.getString("full_name");
                        String email = rs.getString("email");
                        String storedHash = rs.getString("password_hash");
                        RoleCode roleCode = RoleCode.fromStrictCode(rs.getString("role_code"));
                        String status = rs.getString("account_status");

                        if (!PasswordUtil.verifyPassword(password, storedHash)) {
                            return new AuthResult(false, 0L, null, null, null, "Email atau password salah.");
                        }
                        if (!"ACTIVE".equalsIgnoreCase(status)) {
                            return new AuthResult(false, 0L, null, null, null, "Akun Anda sedang dinonaktifkan. Hubungi Super Admin.");
                        }
                        if (roleCode == null) {
                            return new AuthResult(false, 0L, null, null, null, "Role akun tidak valid.");
                        }

                        try (PreparedStatement psUpd = conn.prepareStatement(
                                "UPDATE users SET last_login_at = CURRENT_TIMESTAMP WHERE user_id = ?")) {
                            psUpd.setLong(1, userId);
                            psUpd.executeUpdate();
                        } catch (SQLException ignored) {
                        }

                        try (PreparedStatement psAudit = conn.prepareStatement(
                                "INSERT INTO audit_log (actor_user_id, actor_email, action_type, target_entity, target_id, details) "
                                + "VALUES (?, ?, 'AUTH_LOGIN', 'users', ?, ?)")) {
                            psAudit.setLong(1, userId);
                            psAudit.setString(2, email);
                            psAudit.setString(3, String.valueOf(userId));
                            psAudit.setString(4, "Login berhasil sebagai " + roleCode.getCode());
                            psAudit.executeUpdate();
                        } catch (SQLException ignored) {
                        }

                        return new AuthResult(true, userId, email, fullName, roleCode, null);
                    }
                    return new AuthResult(false, 0L, null, null, null, "Email atau password salah.");
                }
            }
        } catch (SQLException e) {
            return new AuthResult(false, 0L, null, null, null, "Gagal terhubung ke database: " + e.getMessage());
        }
    }
}
