package com.mycompany.simasec.Core;

import com.mycompany.simasec.Model.RoleCode;

/**
 * Menyimpan state sesi pengguna yang sedang login.
 */
public final class SessionManager {

    private static SessionManager instance;

    private long userId;
    private String username;
    private String displayName;
    private RoleCode roleCode;
    private boolean authenticated;

    private SessionManager() {
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(long userId, String email, String displayName, RoleCode roleCode) {
        this.userId = userId;
        this.username = email;
        this.displayName = displayName != null && !displayName.isBlank() ? displayName : email;
        this.roleCode = roleCode != null ? roleCode : RoleCode.OPERATOR;
        this.authenticated = true;
    }

    public void login(String username, String displayName, String role) {
        RoleCode parsed = RoleCode.fromAny(role);
        login(0L, username, displayName, parsed != null ? parsed : RoleCode.ADMIN_OPERASIONAL);
    }

    public void logout() {
        this.userId = 0L;
        this.username = null;
        this.displayName = null;
        this.roleCode = null;
        this.authenticated = false;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return username;
    }

    public String getDisplayName() {
        return displayName != null ? displayName : "Admin Operasional";
    }

    public RoleCode getRoleCode() {
        return roleCode;
    }

    public String getRole() {
        return roleCode != null ? roleCode.getLabel() : "Super Admin";
    }

    public String getInitials() {
        String name = getDisplayName().trim();
        if (name.isEmpty()) {
            return "AO";
        }
        String[] parts = name.split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }
}
