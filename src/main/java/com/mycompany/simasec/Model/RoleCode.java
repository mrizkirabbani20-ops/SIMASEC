package com.mycompany.simasec.Model;

/**
 * Tiga kode role tetap pada sistem SIMASEC.
 * Tidak dapat ditambah, dihapus, atau diubah dari UI.
 */
public enum RoleCode {
    SUPERADMIN("SUPERADMIN", "Super Admin"),
    ADMIN_OPERASIONAL("ADMIN_OPERASIONAL", "Admin Operasional"),
    OPERATOR("OPERATOR", "Operator");

    private final String code;
    private final String label;

    RoleCode(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static RoleCode fromStrictCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String trimmed = code.trim();
        for (RoleCode r : values()) {
            if (r.code.equalsIgnoreCase(trimmed)) {
                return r;
            }
        }
        return null;
    }

    public static RoleCode fromAny(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String norm = raw.trim().toUpperCase().replaceAll("[\\s-]+", "_");
        if ("SUPERADMIN".equals(norm) || "SUPER_ADMIN".equals(norm)) {
            return SUPERADMIN;
        }
        if ("ADMIN_OPERASIONAL".equals(norm) || "PUSAT_KENDALI".equals(norm) || "ADMIN".equals(norm)) {
            return ADMIN_OPERASIONAL;
        }
        if ("OPERATOR".equals(norm)) {
            return OPERATOR;
        }
        return null;
    }
}
