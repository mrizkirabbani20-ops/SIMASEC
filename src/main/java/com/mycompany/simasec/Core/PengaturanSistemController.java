package com.mycompany.simasec.Core;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SystemSettingModel;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import com.mycompany.simasec.config.AppConfig;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

/**
 * Controller halaman Pengaturan Sistem (khusus SUPERADMIN).
 */
public class PengaturanSistemController {

    private static final long MAX_LOGO_BYTES = 2L * 1024L * 1024L;

    @FXML private Button btnSimpan, btnUploadLogo, btnHapusLogo, btnGenerateRecovery;
    @FXML private StackPane icoKop, icoOps, icoSec;
    @FXML private ImageView imgLogo, imgPreviewLogo;
    @FXML private Label lblNoLogo, lblPrevCompany, lblPrevAddress, lblPrevContact, lblDbStatus, lblAppVersion, lblSystemStats, lblRecoveryStatus;
    @FXML private TextField txtCompanyName, txtCompanyPhone, txtCompanyEmail, txtReportCity, txtSignerName, txtSignerTitle;
    @FXML private TextArea txtCompanyAddress;
    @FXML private TextField txtToleransiTelat, txtWarnKontrak, txtWarnSertifikat, txtAmbangSpk, txtDefaultKontrakBln, txtMaxLamaIzin;
    @FXML private TextField txtMinPass, txtMaxLoginAttempts, txtLockoutMinutes;
    @FXML private CheckBox chkPassAlphanumeric;

    private final SystemSettingService settingService = new SystemSettingService();
    private String selectedLogoPath;

    @FXML
    private void initialize() {
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        btnUploadLogo.setGraphic(IconHelper.icon(IconHelper.ADD, 14, "#111C2D"));
        icoKop.getChildren().setAll(IconHelper.icon(IconHelper.APARTMENT, 18, "#325F9E"));
        icoOps.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#325F9E"));
        icoSec.getChildren().setAll(IconHelper.icon(IconHelper.SHIELD, 18, "#325F9E"));

        boolean canUpdate = AuthorizationService.hasPermission(Permission.SYSTEM_SETTINGS_UPDATE);
        btnSimpan.setVisible(canUpdate);
        btnSimpan.setManaged(canUpdate);

        txtCompanyName.textProperty().addListener((o, a, b) -> updateKopPreview());
        txtCompanyAddress.textProperty().addListener((o, a, b) -> updateKopPreview());
        txtCompanyPhone.textProperty().addListener((o, a, b) -> updateKopPreview());
        txtCompanyEmail.textProperty().addListener((o, a, b) -> updateKopPreview());

        loadSettings();
    }

    private void loadSettings() {
        lblAppVersion.setText("v" + AppConfig.APP_VERSION);
        AsyncUtil.runAsync(() -> new Object[]{
                settingService.getSettingsForAdmin(),
                settingService.getSystemStats()
        }, res -> {
            SystemSettingModel m = (SystemSettingModel) res[0];
            int[] stats = (int[]) res[1];
            txtCompanyName.setText(m.getCompanyName());
            txtCompanyAddress.setText(m.getCompanyAddress());
            txtCompanyPhone.setText(m.getCompanyPhone());
            txtCompanyEmail.setText(m.getCompanyEmail());
            txtReportCity.setText(m.getReportCity());
            txtSignerName.setText(m.getSignerName());
            txtSignerTitle.setText(m.getSignerTitle());
            txtToleransiTelat.setText(String.valueOf(m.getToleransiTerlambatMenit()));
            txtWarnKontrak.setText(String.valueOf(m.getPeringatanKontrakHari()));
            txtWarnSertifikat.setText(String.valueOf(m.getPeringatanSertifikasiHari()));
            txtAmbangSpk.setText(String.valueOf(m.getAmbangSkorSpk()));
            txtDefaultKontrakBln.setText(String.valueOf(m.getDurasiDefaultKontrakBulan()));
            txtMaxLamaIzin.setText(String.valueOf(m.getMaxLamaIzinHari()));
            txtMinPass.setText(String.valueOf(m.getMinPasswordLength()));
            chkPassAlphanumeric.setSelected(m.isRequirePasswordAlphanumeric());
            txtMaxLoginAttempts.setText(String.valueOf(m.getMaxLoginAttempts()));
            txtLockoutMinutes.setText(String.valueOf(m.getLockoutMinutes()));

            selectedLogoPath = m.getCompanyLogoPath();
            refreshLogoPreview();
            updateKopPreview();
            lblDbStatus.setText("Terhubung ke database simasec (MySQL/MariaDB)");
            lblSystemStats.setText(stats[0] + " User Aktif  \u2022  " + stats[1] + " Catatan Audit Log");
            updateRecoveryBadge(m.isRecoveryKeyConfigured());
        }, err -> {
            lblDbStatus.setText("Gagal memuat pengaturan: " + err.getMessage());
            ConfirmDialog.error(btnSimpan.getScene().getWindow(), "Gagal Memuat", err.getMessage());
        });
    }

    private void updateRecoveryBadge(boolean configured) {
        if (lblRecoveryStatus == null) return;
        lblRecoveryStatus.getStyleClass().removeAll("badge-success", "badge-warning");
        if (configured) {
            lblRecoveryStatus.setText("Sudah Dikonfigurasi");
            lblRecoveryStatus.getStyleClass().add("badge-success");
        } else {
            lblRecoveryStatus.setText("Belum Diatur");
            lblRecoveryStatus.getStyleClass().add("badge-warning");
        }
    }

    @FXML
    private void handleGenerateRecoveryKey() {
        if (!ConfirmDialog.confirm(btnGenerateRecovery.getScene().getWindow(),
                "Buat Kode Pemulihan Darurat",
                "Kode pemulihan lama (jika ada) akan diganti dengan kode baru.\nLanjutkan membuat Kode Pemulihan Darurat Super Admin?")) {
            return;
        }
        btnGenerateRecovery.setDisable(true);
        AsyncUtil.runAsync(settingService::regenerateSuperAdminRecoveryKey, plainCode -> {
            btnGenerateRecovery.setDisable(false);
            updateRecoveryBadge(true);
            javafx.scene.input.ClipboardContent cc = new javafx.scene.input.ClipboardContent();
            cc.putString(plainCode);
            javafx.scene.input.Clipboard.getSystemClipboard().setContent(cc);
            ConfirmDialog.info(btnGenerateRecovery.getScene().getWindow(),
                    "Kode Pemulihan Darurat Dibuat",
                    "Simpan kode berikut di tempat aman (sudah otomatis disalin ke clipboard):\n\n"
                    + plainCode + "\n\nKode ini hanya ditampilkan satu kali dan digunakan untuk memulihkan akun Super Admin jika lupa password.");
        }, err -> {
            btnGenerateRecovery.setDisable(false);
            ConfirmDialog.error(btnGenerateRecovery.getScene().getWindow(), "Gagal", err.getMessage());
        });
    }

    @FXML
    private void handleUploadLogo() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Logo Perusahaan (PNG / JPG)");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Gambar Logo (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(btnUploadLogo.getScene().getWindow());
        if (file == null) return;

        if (file.length() > MAX_LOGO_BYTES) {
            ConfirmDialog.warning(btnUploadLogo.getScene().getWindow(), "Ukuran File Terlalu Besar",
                    "Ukuran logo maksimal adalah 2 MB.");
            return;
        }
        try {
            Path dir = Paths.get("logo_perusahaan");
            Files.createDirectories(dir);
            String name = file.getName();
            String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')).toLowerCase() : ".png";
            Path target = dir.resolve("company_logo_" + System.currentTimeMillis() + ext);
            Files.copy(file.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            selectedLogoPath = target.toString().replace("\\", "/");
            refreshLogoPreview();
        } catch (Exception e) {
            ConfirmDialog.error(btnUploadLogo.getScene().getWindow(), "Gagal Mengunggah Logo", e.getMessage());
        }
    }

    @FXML
    private void handleHapusLogo() {
        selectedLogoPath = null;
        refreshLogoPreview();
    }

    private void refreshLogoPreview() {
        boolean loaded = false;
        if (selectedLogoPath != null && !selectedLogoPath.isBlank()) {
            File f = new File(selectedLogoPath);
            if (f.exists()) {
                Image img = new Image(f.toURI().toString());
                imgLogo.setImage(img);
                imgPreviewLogo.setImage(img);
                loaded = true;
            }
        }
        if (!loaded) {
            imgLogo.setImage(null);
            imgPreviewLogo.setImage(null);
        }
        lblNoLogo.setVisible(!loaded);
        lblNoLogo.setManaged(!loaded);
        btnHapusLogo.setDisable(!loaded);
    }

    private void updateKopPreview() {
        String name = ValidationUtil.safeTrim(txtCompanyName.getText());
        lblPrevCompany.setText(name.isEmpty() ? "NAMA PERUSAHAAN" : name.toUpperCase());

        String addr = ValidationUtil.safeTrim(txtCompanyAddress.getText());
        lblPrevAddress.setText(addr.isEmpty() ? "-" : addr);

        String phone = ValidationUtil.safeTrim(txtCompanyPhone.getText());
        String email = ValidationUtil.safeTrim(txtCompanyEmail.getText());
        StringBuilder contact = new StringBuilder();
        if (!phone.isEmpty()) contact.append("Telp: ").append(phone);
        if (!email.isEmpty()) {
            if (contact.length() > 0) contact.append("  |  ");
            contact.append("Email: ").append(email);
        }
        lblPrevContact.setText(contact.length() > 0 ? contact.toString() : "-");
    }

    @FXML
    private void handleSimpan() {
        Integer tol = parseIntOrNull(txtToleransiTelat.getText());
        Integer warnK = parseIntOrNull(txtWarnKontrak.getText());
        Integer warnS = parseIntOrNull(txtWarnSertifikat.getText());
        Integer ambangSpk = parseIntOrNull(txtAmbangSpk.getText());
        Integer defKontrak = parseIntOrNull(txtDefaultKontrakBln.getText());
        Integer maxIzin = parseIntOrNull(txtMaxLamaIzin.getText());
        Integer minP = parseIntOrNull(txtMinPass.getText());
        Integer maxAttempts = parseIntOrNull(txtMaxLoginAttempts.getText());
        Integer lockMins = parseIntOrNull(txtLockoutMinutes.getText());

        if (tol == null || warnK == null || warnS == null || ambangSpk == null
                || defKontrak == null || maxIzin == null || minP == null
                || maxAttempts == null || lockMins == null) {
            ConfirmDialog.warning(btnSimpan.getScene().getWindow(), "Validasi Input",
                    "Seluruh parameter angka (toleransi, batas hari, skor SPK, durasi kontrak, batas izin, password, dan login) harus berupa angka valid.");
            return;
        }

        SystemSettingModel m = new SystemSettingModel();
        m.setCompanyName(txtCompanyName.getText());
        m.setCompanyAddress(txtCompanyAddress.getText());
        m.setCompanyPhone(txtCompanyPhone.getText());
        m.setCompanyEmail(txtCompanyEmail.getText());
        m.setCompanyLogoPath(selectedLogoPath);
        m.setReportCity(txtReportCity.getText());
        m.setSignerName(txtSignerName.getText());
        m.setSignerTitle(txtSignerTitle.getText());
        m.setToleransiTerlambatMenit(tol);
        m.setPeringatanKontrakHari(warnK);
        m.setPeringatanSertifikasiHari(warnS);
        m.setAmbangSkorSpk(ambangSpk);
        m.setDurasiDefaultKontrakBulan(defKontrak);
        m.setMaxLamaIzinHari(maxIzin);
        m.setMinPasswordLength(minP);
        m.setRequirePasswordAlphanumeric(chkPassAlphanumeric.isSelected());
        m.setMaxLoginAttempts(maxAttempts);
        m.setLockoutMinutes(lockMins);

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try {
                settingService.saveSettings(m);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(btnSimpan.getScene().getWindow(), "Berhasil",
                    "Pengaturan sistem dan kop laporan berhasil disimpan.");
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(btnSimpan.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    private Integer parseIntOrNull(String val) {
        if (val == null || val.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
