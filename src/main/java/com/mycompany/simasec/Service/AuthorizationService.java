package com.mycompany.simasec.Service;

import com.mycompany.simasec.Core.SessionManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.RoleCode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Sumber kebenaran terpusat untuk pemetaan 3 role tetap ke permission granular.
 */
public final class AuthorizationService {

    private static final Map<RoleCode, Set<Permission>> ROLE_PERMISSIONS = new EnumMap<>(RoleCode.class);

    static {
        // 1. SUPERADMIN: seluruh permission sistem
        ROLE_PERMISSIONS.put(RoleCode.SUPERADMIN, Collections.unmodifiableSet(EnumSet.allOf(Permission.class)));

        // 2. ADMIN_OPERASIONAL: Master Data (kecuali Kriteria hanya READ), Operasional (+Approve Cuti), Dokumen, Laporan (+Export/Print)
        EnumSet<Permission> adminOps = EnumSet.of(
                Permission.DASHBOARD_VIEW,
                Permission.SECURITY_VIEW, Permission.SECURITY_CREATE, Permission.SECURITY_UPDATE, Permission.SECURITY_DELETE,
                Permission.CLIENT_VIEW, Permission.CLIENT_CREATE, Permission.CLIENT_UPDATE, Permission.CLIENT_DELETE,
                Permission.LOKASI_VIEW, Permission.LOKASI_CREATE, Permission.LOKASI_UPDATE, Permission.LOKASI_DELETE,
                Permission.JABATAN_VIEW, Permission.JABATAN_CREATE, Permission.JABATAN_UPDATE, Permission.JABATAN_DELETE,
                Permission.SHIFT_VIEW, Permission.SHIFT_CREATE, Permission.SHIFT_UPDATE, Permission.SHIFT_DELETE,
                Permission.KRITERIA_VIEW,
                Permission.PENEMPATAN_VIEW, Permission.PENEMPATAN_CREATE, Permission.PENEMPATAN_UPDATE, Permission.PENEMPATAN_DELETE,
                Permission.JADWAL_VIEW, Permission.JADWAL_CREATE, Permission.JADWAL_UPDATE, Permission.JADWAL_DELETE,
                Permission.ATTENDANCE_VIEW, Permission.ATTENDANCE_CREATE, Permission.ATTENDANCE_UPDATE, Permission.ATTENDANCE_DELETE,
                Permission.LEAVE_VIEW, Permission.LEAVE_CREATE, Permission.LEAVE_UPDATE, Permission.LEAVE_DELETE, Permission.LEAVE_APPROVE,
                Permission.SERTIFIKASI_VIEW, Permission.SERTIFIKASI_CREATE, Permission.SERTIFIKASI_UPDATE, Permission.SERTIFIKASI_DELETE,
                Permission.KONTRAK_VIEW, Permission.KONTRAK_CREATE, Permission.KONTRAK_UPDATE, Permission.KONTRAK_DELETE,
                Permission.REPORT_VIEW, Permission.REPORT_EXPORT, Permission.REPORT_PRINT
        );
        ROLE_PERMISSIONS.put(RoleCode.ADMIN_OPERASIONAL, Collections.unmodifiableSet(adminOps));

        // 3. OPERATOR: READ pada master/dokumen/penempatan/jadwal/laporan, LIMITED pada absensi & cuti (hanya VIEW & CREATE)
        EnumSet<Permission> operator = EnumSet.of(
                Permission.DASHBOARD_VIEW,
                Permission.SECURITY_VIEW,
                Permission.CLIENT_VIEW,
                Permission.LOKASI_VIEW,
                Permission.JABATAN_VIEW,
                Permission.SHIFT_VIEW,
                Permission.PENEMPATAN_VIEW,
                Permission.JADWAL_VIEW,
                Permission.ATTENDANCE_VIEW, Permission.ATTENDANCE_CREATE,
                Permission.LEAVE_VIEW, Permission.LEAVE_CREATE,
                Permission.SERTIFIKASI_VIEW,
                Permission.KONTRAK_VIEW,
                Permission.REPORT_VIEW
        );
        ROLE_PERMISSIONS.put(RoleCode.OPERATOR, Collections.unmodifiableSet(operator));
    }

    private AuthorizationService() {
    }

    public static Set<Permission> getPermissions(RoleCode role) {
        if (role == null) {
            return Collections.emptySet();
        }
        return ROLE_PERMISSIONS.getOrDefault(role, Collections.emptySet());
    }

    public static boolean hasPermission(Permission permission) {
        if (permission == null) {
            return false;
        }
        SessionManager session = SessionManager.getInstance();
        if (!session.isAuthenticated()) {
            return false;
        }
        return getPermissions(session.getRoleCode()).contains(permission);
    }

    public static void requirePermission(Permission permission) {
        if (!hasPermission(permission)) {
            RoleCode role = SessionManager.getInstance().getRoleCode();
            throw new SecurityException("Akses ditolak. Peran "
                    + (role != null ? role.getLabel() : "Anda")
                    + " tidak memiliki hak untuk melakukan tindakan ini.");
        }
    }

    /**
     * Menghitung ringkasan hak akses modul langsung dari permission aktual role.
     */
    public static String summarizePermissions(RoleCode role) {
        Set<Permission> perms = getPermissions(role);
        if (perms.isEmpty()) {
            return "Tidak ada akses";
        }
        if (perms.containsAll(EnumSet.allOf(Permission.class))) {
            return "Semua Modul (Full Access)";
        }
        List<String> modules = new ArrayList<>();
        boolean fullMaster = perms.contains(Permission.SECURITY_CREATE)
                && perms.contains(Permission.CLIENT_CREATE)
                && perms.contains(Permission.LOKASI_CREATE);
        if (fullMaster) {
            modules.add("Master Data" + (perms.contains(Permission.KRITERIA_CREATE) ? "" : " (Kriteria SPK Read)"));
        } else if (perms.contains(Permission.SECURITY_VIEW)) {
            modules.add("Lihat Master Data, Penempatan, Jadwal, Dokumen & Laporan (Read)");
        }

        if (perms.contains(Permission.PENEMPATAN_CREATE) && perms.contains(Permission.LEAVE_APPROVE)) {
            modules.add("Operasional & Approval Izin");
        } else if (perms.contains(Permission.ATTENDANCE_CREATE) || perms.contains(Permission.LEAVE_CREATE)) {
            modules.add("Input Absensi & Pengajuan Izin");
        }

        if (perms.contains(Permission.SERTIFIKASI_CREATE) || perms.contains(Permission.KONTRAK_CREATE)) {
            modules.add("Dokumen");
        }

        if (perms.contains(Permission.REPORT_EXPORT) || perms.contains(Permission.REPORT_PRINT)) {
            modules.add("Laporan (Export & Print)");
        }
        return String.join("; ", modules);
    }

    public static String getRoleInfoText(RoleCode role) {
        if (role == null) {
            return "Pilih role akses untuk melihat ringkasan hak akses.";
        }
        switch (role) {
            case SUPERADMIN:
                return "Hak akses penuh ke seluruh modul SIMASEC, termasuk User Management, Kriteria SPK, dan Audit Log.";
            case ADMIN_OPERASIONAL:
                return "Hak akses modul administrasi dan operasional sesuai matriks permission Admin Operasional (Master Data, Penempatan, Jadwal, Absensi, Approval Izin, Dokumen, Laporan).";
            case OPERATOR:
                return "Hak akses terbatas sesuai matriks permission Operator: melihat data operasional serta input absensi dan pengajuan izin.";
            default:
                return "";
        }
    }
}
