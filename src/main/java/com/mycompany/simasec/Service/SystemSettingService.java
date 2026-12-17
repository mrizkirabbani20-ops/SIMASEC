package com.mycompany.simasec.Service;

import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SystemSettingModel;
import com.mycompany.simasec.Repository.SystemSettingRepository;
import com.mycompany.simasec.Utils.PasswordUtil;
import java.security.SecureRandom;
import java.sql.SQLException;

/**
 * Service terpusat untuk konfigurasi sistem, kop surat laporan, dan parameter operasional.
 */
public class SystemSettingService {

    private final SystemSettingRepository repo = new SystemSettingRepository();
    private static volatile SystemSettingModel cached;

    public int[] getSystemStats() throws SQLException {
        return repo.loadSystemStats();
    }

    public String regenerateSuperAdminRecoveryKey() throws SQLException {
        AuthorizationService.requirePermission(Permission.SYSTEM_SETTINGS_UPDATE);
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom rnd = new SecureRandom();
        StringBuilder code = new StringBuilder("SEC");
        for (int g = 0; g < 3; g++) {
            code.append('-');
            for (int i = 0; i < 4; i++) {
                code.append(chars.charAt(rnd.nextInt(chars.length())));
            }
        }
        String plainCode = code.toString();
        String hash = PasswordUtil.hashPassword(plainCode);
        repo.saveSuperAdminRecoveryHash(hash);
        cached = null;
        return plainCode;
    }

    public SystemSettingModel getSettingsForAdmin() throws SQLException {
        AuthorizationService.requirePermission(Permission.SYSTEM_SETTINGS_VIEW);
        SystemSettingModel loaded = repo.load();
        cached = loaded;
        return loaded;
    }

    public static SystemSettingModel getEffectiveSettings() {
        SystemSettingModel current = cached;
        if (current != null) {
            return current;
        }
        try {
            current = new SystemSettingRepository().load();
            cached = current;
            return current;
        } catch (SQLException ignored) {
            return new SystemSettingModel();
        }
    }

    public void saveSettings(SystemSettingModel m) throws SQLException {
        AuthorizationService.requirePermission(Permission.SYSTEM_SETTINGS_UPDATE);
        if (m == null) {
            throw new IllegalArgumentException("Data pengaturan tidak valid.");
        }
        if (isBlank(m.getCompanyName())) {
            throw new IllegalArgumentException("Nama perusahaan wajib diisi.");
        }
        if (isBlank(m.getCompanyAddress())) {
            throw new IllegalArgumentException("Alamat kantor wajib diisi.");
        }
        if (isBlank(m.getReportCity())) {
            throw new IllegalArgumentException("Kota laporan wajib diisi.");
        }
        if (isBlank(m.getSignerName())) {
            throw new IllegalArgumentException("Nama penandatangan wajib diisi.");
        }
        if (isBlank(m.getSignerTitle())) {
            throw new IllegalArgumentException("Jabatan penandatangan wajib diisi.");
        }
        if (m.getToleransiTerlambatMenit() < 0 || m.getToleransiTerlambatMenit() > 180) {
            throw new IllegalArgumentException("Toleransi keterlambatan harus antara 0 sampai 180 menit.");
        }
        if (m.getPeringatanKontrakHari() < 1 || m.getPeringatanKontrakHari() > 365) {
            throw new IllegalArgumentException("Batas peringatan kontrak harus antara 1 sampai 365 hari.");
        }
        if (m.getPeringatanSertifikasiHari() < 1 || m.getPeringatanSertifikasiHari() > 365) {
            throw new IllegalArgumentException("Batas peringatan sertifikasi harus antara 1 sampai 365 hari.");
        }
        if (m.getMinPasswordLength() < 6 || m.getMinPasswordLength() > 32) {
            throw new IllegalArgumentException("Panjang minimum password harus antara 6 sampai 32 karakter.");
        }
        if (m.getAmbangSkorSpk() < 1 || m.getAmbangSkorSpk() > 100) {
            throw new IllegalArgumentException("Ambang batas skor SPK harus antara 1 sampai 100%.");
        }
        if (m.getDurasiDefaultKontrakBulan() < 1 || m.getDurasiDefaultKontrakBulan() > 60) {
            throw new IllegalArgumentException("Durasi default kontrak harus antara 1 sampai 60 bulan.");
        }
        if (m.getMaxLamaIzinHari() < 1 || m.getMaxLamaIzinHari() > 30) {
            throw new IllegalArgumentException("Batas maksimal lama izin harus antara 1 sampai 30 hari.");
        }
        if (m.getMaxLoginAttempts() < 3 || m.getMaxLoginAttempts() > 10) {
            throw new IllegalArgumentException("Maksimal percobaan login gagal harus antara 3 sampai 10 kali.");
        }
        if (m.getLockoutMinutes() < 1 || m.getLockoutMinutes() > 60) {
            throw new IllegalArgumentException("Durasi kunci akun harus antara 1 sampai 60 menit.");
        }

        m.setCompanyName(m.getCompanyName().trim());
        m.setCompanyAddress(m.getCompanyAddress().trim());
        m.setCompanyPhone(m.getCompanyPhone() != null ? m.getCompanyPhone().trim() : "");
        m.setCompanyEmail(m.getCompanyEmail() != null ? m.getCompanyEmail().trim() : "");
        m.setReportCity(m.getReportCity().trim());
        m.setSignerName(m.getSignerName().trim());
        m.setSignerTitle(m.getSignerTitle().trim());

        repo.save(m);
        cached = m;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
