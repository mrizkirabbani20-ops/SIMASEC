package com.mycompany.simasec.Core;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Repository.AuthRepository;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Utils.AsyncUtil;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

/**
 * Controller halaman Login SIMASEC.
 */
public class LoginController {

    private static final String PREF_REMEMBER_USER = "simasec.remember.username";

    @FXML private StackPane brandLogoBox, icoFeature1, icoFeature2, icoUser, icoLock;
    @FXML private Label lblError;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordVisible;
    @FXML private Button btnTogglePassword;
    @FXML private CheckBox chkRemember;
    @FXML private Button btnLogin, btnKeluar;
    @FXML private ProgressIndicator loadingIndicator;

    private final AuthRepository authRepo = new AuthRepository();
    private static final Map<String, long[]> LOGIN_ATTEMPTS = new ConcurrentHashMap<>();
    private Preferences prefs;
    private boolean passwordShown = false;

    @FXML
    private void initialize() {
        try {
            prefs = Preferences.userNodeForPackage(LoginController.class);
        } catch (Exception ignored) {
        }
        brandLogoBox.getChildren().setAll(IconHelper.icon(IconHelper.SHIELD, 24, "#0F2747"));
        icoFeature1.getChildren().setAll(IconHelper.icon(IconHelper.SHIELD, 16, "#D5E3FF"));
        icoFeature2.getChildren().setAll(IconHelper.icon(IconHelper.BAR_CHART, 16, "#D5E3FF"));
        icoUser.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 16, "#64748B"));
        icoLock.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 16, "#64748B"));
        btnTogglePassword.setGraphic(IconHelper.icon(IconHelper.VISIBILITY, 16, "#64748B"));
        btnLogin.setGraphic(IconHelper.icon(IconHelper.LOGOUT, 16, "#FFFFFF"));
        btnKeluar.setGraphic(IconHelper.icon(IconHelper.LOGOUT, 16, "#111C2D"));

        txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());

        String savedUser = prefs != null ? prefs.get(PREF_REMEMBER_USER, "") : "";
        if (!savedUser.isBlank()) {
            txtUsername.setText(savedUser);
            chkRemember.setSelected(true);
            Platform.runLater(() -> txtPassword.requestFocus());
        }
    }

    @FXML
    private void onTogglePassword() {
        passwordShown = !passwordShown;
        txtPassword.setVisible(!passwordShown);
        txtPassword.setManaged(!passwordShown);
        txtPasswordVisible.setVisible(passwordShown);
        txtPasswordVisible.setManaged(passwordShown);
        btnTogglePassword.setGraphic(IconHelper.icon(IconHelper.VISIBILITY, 16, passwordShown ? "#325F9E" : "#64748B"));
    }

    @FXML
    private void handleLupaSandi() {
        ConfirmDialog.info(txtUsername.getScene().getWindow(), "Lupa Kata Sandi",
                "Silakan hubungi Admin IT Operasional untuk melakukan reset kata sandi akun Anda.");
    }

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText() != null ? txtUsername.getText().trim() : "";
        String password = txtPassword.getText() != null ? txtPassword.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username dan password wajib diisi.");
            if (username.isEmpty()) {
                txtUsername.requestFocus();
            } else {
                txtPassword.requestFocus();
            }
            return;
        }

        String key = username.toLowerCase();
        var settings = SystemSettingService.getEffectiveSettings();
        int maxAttempts = Math.max(3, settings.getMaxLoginAttempts());
        int lockMins = Math.max(1, settings.getLockoutMinutes());
        long now = System.currentTimeMillis();
        long[] state = LOGIN_ATTEMPTS.get(key);
        if (state != null && state[1] > now) {
            long remSec = (state[1] - now + 999) / 1000;
            long remMin = (remSec + 59) / 60;
            showError("Terlalu banyak percobaan login gagal. Coba lagi dalam " + remMin + " menit.");
            return;
        }

        setLoading(true);
        hideError();

        AsyncUtil.runAsync(
                () -> authRepo.authenticate(username, password),
                result -> {
                    setLoading(false);
                    if (result.isSuccess()) {
                        LOGIN_ATTEMPTS.remove(key);
                        if (prefs != null) {
                            if (chkRemember.isSelected()) {
                                prefs.put(PREF_REMEMBER_USER, username);
                            } else {
                                prefs.remove(PREF_REMEMBER_USER);
                            }
                        }
                        SessionManager.getInstance().login(
                                result.getUserId(),
                                result.getUsername(),
                                result.getDisplayName(),
                                result.getRoleCode()
                        );
                        NavigationManager.getInstance().showMainShellAndDashboard();
                    } else {
                        long[] cur = LOGIN_ATTEMPTS.computeIfAbsent(key, k -> new long[]{0, 0});
                        if (cur[1] > 0 && cur[1] <= System.currentTimeMillis()) {
                            cur[0] = 0;
                            cur[1] = 0;
                        }
                        cur[0]++;
                        if (cur[0] >= maxAttempts) {
                            cur[1] = System.currentTimeMillis() + lockMins * 60_000L;
                            cur[0] = 0;
                            showError("Batas " + maxAttempts + "x percobaan gagal tercapai. Akun dikunci sementara selama " + lockMins + " menit.");
                        } else {
                            long sisa = maxAttempts - cur[0];
                            showError(result.getErrorMessage() + " (Sisa percobaan: " + sisa + ")");
                        }
                        txtPassword.clear();
                        txtPassword.requestFocus();
                    }
                },
                err -> {
                    setLoading(false);
                    showError("Terjadi kesalahan saat memproses login.");
                }
        );
    }

    @FXML
    private void handleKeluar() {
        Platform.exit();
    }

    private void setLoading(boolean loading) {
        btnLogin.setDisable(loading);
        loadingIndicator.setVisible(loading);
        loadingIndicator.setManaged(loading);
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void hideError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
