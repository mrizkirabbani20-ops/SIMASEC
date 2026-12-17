package com.mycompany.simasec.Core;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Repository.AuthRepository;
import com.mycompany.simasec.Service.SystemSettingService;
import com.mycompany.simasec.Service.UserService;
import com.mycompany.simasec.Utils.AsyncUtil;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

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
    private final UserService userService = new UserService();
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
        Window owner = txtUsername.getScene().getWindow();
        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(owner);

        StackPane iconBadge = new StackPane(IconHelper.icon(IconHelper.SHIELD, 22, "#0F2747"));
        iconBadge.setMinSize(44, 44);
        iconBadge.setPrefSize(44, 44);
        iconBadge.setMaxSize(44, 44);
        iconBadge.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 12px;");

        Label lblTitle = new Label("Pemulihan Kata Sandi");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label lblSub = new Label("Ajukan reset ke Super Admin atau gunakan Kode Pemulihan Darurat Super Admin.");
        lblSub.setWrapText(true);
        lblSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");
        VBox titleBox = new VBox(3, lblTitle, lblSub);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        HBox header = new HBox(14, iconBadge, titleBox);
        header.setAlignment(Pos.CENTER_LEFT);

        Button tabUser = new Button("Ajukan ke Super Admin");
        Button tabSuper = new Button("Darurat Super Admin");
        tabUser.setMaxWidth(Double.MAX_VALUE);
        tabSuper.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tabUser, Priority.ALWAYS);
        HBox.setHgrow(tabSuper, Priority.ALWAYS);
        HBox tabs = new HBox(8, tabUser, tabSuper);

        // Panel 1: User Request
        TextField txtReqEmail = new TextField();
        txtReqEmail.setPromptText("contoh: operasional@simasec.id");
        if (txtUsername.getText() != null && !txtUsername.getText().isBlank()) {
            txtReqEmail.setText(txtUsername.getText().trim());
        }
        TextArea txtReqReason = new TextArea();
        txtReqReason.setPrefRowCount(2);
        txtReqReason.setWrapText(true);
        txtReqReason.setPromptText("Alasan atau catatan singkat (opsional)");
        VBox paneUser = new VBox(10,
                labeledField("Email Korporat Akun *", txtReqEmail),
                labeledField("Catatan / Keterangan", txtReqReason));

        // Panel 2: Super Admin Emergency Recovery
        TextField txtSaEmail = new TextField();
        txtSaEmail.setPromptText("Email Super Admin aktif");
        TextField txtRecKey = new TextField();
        txtRecKey.setPromptText("Contoh: SEC-XXXX-XXXX-XXXX");
        txtRecKey.setStyle("-fx-font-family: 'Consolas', monospace;");
        PasswordField txtNewPass = new PasswordField();
        txtNewPass.setPromptText("Password baru");
        PasswordField txtConfirmPass = new PasswordField();
        txtConfirmPass.setPromptText("Ulangi password baru");
        VBox paneSuper = new VBox(10,
                labeledField("Email Super Admin *", txtSaEmail),
                labeledField("Kode Pemulihan Darurat *", txtRecKey),
                labeledField("Password Baru *", txtNewPass),
                labeledField("Konfirmasi Password Baru *", txtConfirmPass));
        paneSuper.setVisible(false);
        paneSuper.setManaged(false);

        Label lblModalErr = new Label();
        lblModalErr.setWrapText(true);
        lblModalErr.setVisible(false);
        lblModalErr.setManaged(false);
        lblModalErr.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        Runnable resizeDialog = () -> {
            if (dialog.isShowing()) {
                dialog.sizeToScene();
                dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0);
                dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0);
            }
        };

        final boolean[] superMode = {false};
        Runnable syncTabs = () -> {
            String active = "-fx-background-color: #0F2747; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-padding: 8px 12px; -fx-background-radius: 8px; -fx-cursor: hand;";
            String inactive = "-fx-background-color: #F1F5F9; -fx-text-fill: #334155; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-padding: 8px 12px; -fx-background-radius: 8px; -fx-cursor: hand;";
            tabUser.setStyle(superMode[0] ? inactive : active);
            tabSuper.setStyle(superMode[0] ? active : inactive);
            paneUser.setVisible(!superMode[0]);
            paneUser.setManaged(!superMode[0]);
            paneSuper.setVisible(superMode[0]);
            paneSuper.setManaged(superMode[0]);
            lblModalErr.setVisible(false);
            lblModalErr.setManaged(false);
            Platform.runLater(resizeDialog);
        };
        syncTabs.run();

        Button btnCancel = new Button("Batal");
        btnCancel.setMinWidth(Region.USE_PREF_SIZE);
        btnCancel.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #334155; -fx-border-color: #CBD5E1; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8px 16px; -fx-cursor: hand;");
        btnCancel.setOnAction(e -> dialog.close());

        Button btnSubmit = new Button("Kirim Permintaan");
        btnSubmit.setMinWidth(Region.USE_PREF_SIZE);
        btnSubmit.setStyle("-fx-background-color: #0F2747; -fx-text-fill: #FFFFFF; -fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8px 18px; -fx-cursor: hand;");

        tabUser.setOnAction(e -> {
            superMode[0] = false;
            btnSubmit.setText("Kirim Permintaan");
            syncTabs.run();
        });
        tabSuper.setOnAction(e -> {
            superMode[0] = true;
            btnSubmit.setText("Reset Password Super Admin");
            syncTabs.run();
        });

        btnSubmit.setOnAction(e -> {
            lblModalErr.setVisible(false);
            lblModalErr.setManaged(false);
            btnSubmit.setDisable(true);
            if (!superMode[0]) {
                String email = txtReqEmail.getText();
                String reason = txtReqReason.getText();
                AsyncUtil.runBg(() -> {
                    try {
                        userService.submitPasswordResetRequest(email, reason);
                    } catch (Exception ex) {
                        throw new RuntimeException(ex.getMessage(), ex);
                    }
                }, () -> {
                    btnSubmit.setDisable(false);
                    dialog.close();
                    Platform.runLater(() -> ConfirmDialog.info(owner, "Permintaan Terkirim",
                            "Jika email terdaftar sebagai akun Admin Operasional / Operator aktif, permintaan reset password telah diteruskan ke Super Admin."));
                }, err -> {
                    btnSubmit.setDisable(false);
                    lblModalErr.setText(err.getMessage());
                    lblModalErr.setVisible(true);
                    lblModalErr.setManaged(true);
                    Platform.runLater(resizeDialog);
                });
            } else {
                String email = txtSaEmail.getText();
                String recKey = txtRecKey.getText();
                String p1 = txtNewPass.getText();
                String p2 = txtConfirmPass.getText();
                AsyncUtil.runBg(() -> {
                    try {
                        userService.recoverSuperAdminPassword(email, recKey, p1, p2);
                    } catch (Exception ex) {
                        throw new RuntimeException(ex.getMessage(), ex);
                    }
                }, () -> {
                    btnSubmit.setDisable(false);
                    if (email != null) LOGIN_ATTEMPTS.remove(email.trim().toLowerCase());
                    dialog.close();
                    Platform.runLater(() -> ConfirmDialog.info(owner, "Password Super Admin Direset",
                            "Password akun Super Admin berhasil diperbarui. Silakan login menggunakan password baru Anda."));
                }, err -> {
                    btnSubmit.setDisable(false);
                    lblModalErr.setText(err.getMessage());
                    lblModalErr.setVisible(true);
                    lblModalErr.setManaged(true);
                    Platform.runLater(resizeDialog);
                });
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(10, spacer, btnCancel, btnSubmit);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(12, 0, 0, 0));
        footer.setStyle("-fx-border-color: #E2E8F0 transparent transparent transparent; -fx-border-width: 1px 0 0 0;");

        VBox card = new VBox(14, header, tabs, paneUser, paneSuper, lblModalErr, footer);
        card.setMinWidth(450);
        card.setPrefWidth(480);
        card.setMaxWidth(510);
        card.setMinHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(22, 24, 20, 24));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1px; -fx-border-radius: 14px; -fx-background-radius: 14px; -fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.22), 26, 0.15, 0, 8);");

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(24));
        wrapper.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(wrapper);
        scene.setFill(Color.TRANSPARENT);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) dialog.close();
        });
        dialog.setScene(scene);
        dialog.setOnShown(e -> {
            dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0);
            dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0);
        });
        dialog.showAndWait();
    }

    private VBox labeledField(String label, javafx.scene.Node field) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        return new VBox(4, lbl, field);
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
