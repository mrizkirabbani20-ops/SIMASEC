package com.mycompany.simasec.Core;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Model.AuditLogModel;
import com.mycompany.simasec.Model.DashboardSummary;
import com.mycompany.simasec.Model.PasswordResetRequestModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.RoleCode;
import com.mycompany.simasec.Model.UserModel;
import com.mycompany.simasec.Repository.DashboardRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Service.UserService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Controller halaman Dashboard SIMASEC (100% selaras desain 0.2_dashboard).
 */
public class DashboardController {

    @FXML private StackPane iconKpiSecurity, iconKpiClient, iconKpiLokasi, iconKpiHadir;
    @FXML private StackPane icoRekap, icoStatusSec, icoWarning, icoJadwal, icoAktivitas;

    @FXML private Label lblTotalSecurity, lblSubSecurity;
    @FXML private Label lblClientAktif, lblSubClient;
    @FXML private Label lblLokasiAktif, lblSubLokasi;
    @FXML private Label lblHadirHariIni, lblSubHadir;

    @FXML private ComboBox<String> cbBulanRekap;
    @FXML private VBox boxRekapBars, boxJadwalHariIni;

    @FXML private Label lblStAktif, lblStIzin, lblStNonaktif, lblStBertugas, lblStTotal;
    @FXML private Label lblBadgeTindakan, lblWarnKontrak, lblWarnSertifikat, lblWarnIzin, lblTotalJadwal;

    @FXML private TableView<DashboardSummary.AktivitasRow> tblAktivitas;
    @FXML private TableColumn<DashboardSummary.AktivitasRow, String> colAktKet, colAktModul, colAktWaktu;

    // User Management Card & Modal
    @FXML private VBox cardUserManagement;
    @FXML private StackPane icoUserMgmt, userPaginationHost, userModalOverlay, icoModalUser, icoModalInfo;
    @FXML private TextField txtSearchUser, txtUserFullName, txtUserEmail, txtSearchAudit;
    @FXML private Button btnAuditLog, btnResetRequests, btnTambahUser, btnBatalUser, btnSimpanUser, btnCloseModal, btnRefreshAudit;
    @FXML private TableView<UserModel> tblUsers;
    @FXML private TableColumn<UserModel, String> colUserPengguna, colUserRole, colUserAkses, colUserStatus;
    @FXML private TableColumn<UserModel, Void> colUserAksi;
    @FXML private Label lblModalTitle, lblModalSubtitle, lblModalRoleInfo, lblUserPass, lblUserConfirm, lblModalError;
    @FXML private ComboBox<RoleCode> cbUserRole;
    @FXML private ComboBox<String> cbUserStatus, cbFilterAuditAction;
    @FXML private PasswordField txtUserPassword, txtUserConfirmPassword;
    @FXML private ProgressIndicator modalLoading;
    @FXML private StackPane auditModalOverlay, icoModalAudit, auditPaginationHost;
    @FXML private TableView<AuditLogModel> tblAuditLog;
    @FXML private TableColumn<AuditLogModel, String> colAuditWaktu, colAuditPelaku, colAuditAksi, colAuditTarget, colAuditDetail;

    private final DashboardRepository repo = new DashboardRepository();
    private final UserService userService = new UserService();
    private final PaginationComponent<UserModel> userPagination = new PaginationComponent<>();
    private final PaginationComponent<AuditLogModel> auditPagination = new PaginationComponent<>();
    private List<UserModel> masterUsers = new ArrayList<>();
    private List<AuditLogModel> masterAuditLogs = new ArrayList<>();
    private final List<YearMonth> rekapMonths = new ArrayList<>();
    private UserModel editingUser = null;
    private static final DateTimeFormatter AUDIT_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML
    private void initialize() {
        iconKpiSecurity.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#00210F"));
        iconKpiClient.getChildren().setAll(IconHelper.icon(IconHelper.APARTMENT, 18, "#001B3D"));
        iconKpiLokasi.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 18, "#410000"));
        iconKpiHadir.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#001848"));

        icoRekap.getChildren().setAll(IconHelper.icon(IconHelper.BAR_CHART, 18, "#325F9E"));
        icoStatusSec.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 18, "#325F9E"));
        icoWarning.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#9A4600"));
        icoJadwal.getChildren().setAll(IconHelper.icon(IconHelper.CALENDAR, 18, "#325F9E"));
        icoAktivitas.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#325F9E"));

        List<String> months = new ArrayList<>();
        rekapMonths.clear();
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = now.minusMonths(i);
            rekapMonths.add(ym);
            String lbl = ym.atDay(1).format(DateUtil.FMT_MONTH_YEAR);
            months.add(Character.toUpperCase(lbl.charAt(0)) + lbl.substring(1));
        }
        cbBulanRekap.setItems(FXCollections.observableArrayList(months));
        cbBulanRekap.getSelectionModel().selectFirst();
        cbBulanRekap.getSelectionModel().selectedIndexProperty().addListener((o, oldIdx, newIdx) -> {
            int idx = newIdx != null ? newIdx.intValue() : -1;
            if (idx >= 0 && idx < rekapMonths.size()) {
                loadRekapForMonth(rekapMonths.get(idx));
            }
        });

        colAktKet.setCellValueFactory(new PropertyValueFactory<>("keterangan"));
        colAktModul.setCellValueFactory(new PropertyValueFactory<>("modul"));
        colAktModul.setCellFactory(TableCellHelper.monoCell());
        colAktWaktu.setCellValueFactory(new PropertyValueFactory<>("waktu"));
        colAktWaktu.setCellFactory(TableCellHelper.monoCell());

        tblAktivitas.setPlaceholder(new Label("Belum ada aktivitas operasional terbaru."));
        TableCellHelper.forwardScrollToParent(tblAktivitas);

        initUserManagementSection();
        loadDashboard();
    }

    private void initUserManagementSection() {
        boolean canViewUsers = AuthorizationService.hasPermission(Permission.USER_VIEW);
        cardUserManagement.setVisible(canViewUsers);
        cardUserManagement.setManaged(canViewUsers);
        if (!canViewUsers) {
            return;
        }

        icoUserMgmt.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#325F9E"));
        icoModalUser.getChildren().setAll(IconHelper.icon(IconHelper.PERSON_ADD, 20, "#FFFFFF"));
        icoModalInfo.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 16, "#325F9E"));
        btnTambahUser.setGraphic(IconHelper.icon(IconHelper.PERSON_ADD, 15, "#FFFFFF"));
        btnSimpanUser.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));

        boolean canCreate = AuthorizationService.hasPermission(Permission.USER_CREATE);
        btnTambahUser.setVisible(canCreate);
        btnTambahUser.setManaged(canCreate);
        boolean canUpdate = AuthorizationService.hasPermission(Permission.USER_UPDATE);
        btnResetRequests.setVisible(canUpdate);
        btnResetRequests.setManaged(canUpdate);

        initAuditLogModal();

        cbUserRole.setItems(FXCollections.observableArrayList(RoleCode.values()));
        cbUserRole.valueProperty().addListener((o, a, role) ->
                lblModalRoleInfo.setText(AuthorizationService.getRoleInfoText(role)));
        cbUserStatus.setItems(FXCollections.observableArrayList("Aktif", "Nonaktif"));

        colUserPengguna.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        colUserPengguna.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                UserModel u = (!empty && getTableRow() != null) ? getTableRow().getItem() : null;
                if (u == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                StackPane avatar = new StackPane(new Label(u.getInitials()));
                avatar.setMinSize(32, 32);
                avatar.setPrefSize(32, 32);
                avatar.setMaxSize(32, 32);
                avatar.setStyle("-fx-background-color: #0F2747; -fx-background-radius: 999px;");
                ((Label) avatar.getChildren().get(0)).setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 11px; -fx-font-weight: bold;");

                Label lblName = new Label(u.getFullName());
                lblName.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-size: 13px;");
                Label lblEmail = new Label(u.getEmail());
                lblEmail.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11.5px;");
                VBox textBox = new VBox(1, lblName, lblEmail);

                HBox root = new HBox(10, avatar, textBox);
                root.setAlignment(Pos.CENTER_LEFT);
                setGraphic(root);
            }
        });

        colUserRole.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getRoleCode() != null ? c.getValue().getRoleCode().getLabel() : "-"));
        colUserRole.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                UserModel u = (!empty && getTableRow() != null) ? getTableRow().getItem() : null;
                if (u == null || u.getRoleCode() == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(u.getRoleCode().getLabel());
                switch (u.getRoleCode()) {
                    case SUPERADMIN:
                        badge.setStyle("-fx-background-color: #0F2747; -fx-text-fill: #FFFFFF; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 999px;");
                        break;
                    case ADMIN_OPERASIONAL:
                        badge.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1E40AF; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 999px;");
                        break;
                    default:
                        badge.setStyle("-fx-background-color: #EDE9FE; -fx-text-fill: #5B21B6; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 999px;");
                        break;
                }
                setGraphic(badge);
            }
        });

        colUserAkses.setCellValueFactory(c -> new SimpleStringProperty(
                AuthorizationService.summarizePermissions(c.getValue().getRoleCode())));
        colUserAkses.setCellFactory(col -> new TableCell<>() {
            private final Label lbl = new Label();
            {
                lbl.setWrapText(true);
                lbl.setStyle("-fx-text-fill: #334155; -fx-font-size: 12.5px;");
                lbl.setMaxWidth(Double.MAX_VALUE);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setTooltip(null);
                } else {
                    lbl.setText(item);
                    setGraphic(lbl);
                    setTooltip(new Tooltip(item));
                }
            }
        });

        colUserStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusLabel()));
        colUserStatus.setCellFactory(TableCellHelper.badgeCell());

        colUserAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button();
            private final Button btnDelete = new Button();
            private final HBox box = new HBox(4, btnEdit, btnDelete);

            {
                box.setAlignment(Pos.CENTER_LEFT);
                btnEdit.getStyleClass().add("btn-icon");
                btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#475569"));
                btnEdit.setTooltip(new Tooltip("Edit User"));

                btnDelete.getStyleClass().add("btn-icon-danger");
                btnDelete.setGraphic(IconHelper.icon(IconHelper.DELETE, 15, "#475569"));
                btnDelete.setTooltip(new Tooltip("Hapus User"));

                btnDelete.setOnAction(e -> {
                    UserModel u = getTableRow() != null ? getTableRow().getItem() : null;
                    if (u != null) onDeleteUser(u);
                });
                btnEdit.setOnAction(e -> {
                    UserModel u = getTableRow() != null ? getTableRow().getItem() : null;
                    if (u != null) onOpenEditUser(u);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                UserModel u = (!empty && getTableRow() != null) ? getTableRow().getItem() : null;
                if (u == null) {
                    setGraphic(null);
                    return;
                }
                boolean canEdit = AuthorizationService.hasPermission(Permission.USER_UPDATE);
                btnEdit.setVisible(canEdit);
                btnEdit.setManaged(canEdit);

                boolean isSelf = isLoggedInUser(u);
                boolean isSuperAdmin = u.getRoleCode() == RoleCode.SUPERADMIN;
                boolean canDelete = AuthorizationService.hasPermission(Permission.USER_DELETE) && !isSelf && !isSuperAdmin;
                btnDelete.setVisible(canDelete);
                btnDelete.setManaged(canDelete);
                setGraphic(box);
            }
        });

        tblUsers.setPlaceholder(new Label("Belum ada pengguna terdaftar."));
        tblUsers.setFixedCellSize(64.0);
        TableCellHelper.forwardScrollToParent(tblUsers);
        userPagination.bind(tblUsers, 5);
        tblUsers.getItems().addListener((javafx.collections.ListChangeListener<UserModel>) c -> updateUsersTableHeight());
        tblUsers.itemsProperty().addListener((obs, oldL, newL) -> {
            if (newL != null) {
                newL.addListener((javafx.collections.ListChangeListener<UserModel>) c -> updateUsersTableHeight());
            }
            updateUsersTableHeight();
        });
        updateUsersTableHeight();
        userPaginationHost.getChildren().setAll(userPagination);

        txtSearchUser.textProperty().addListener((o, a, b) -> applyUserFilter());
        loadUsers();
    }

    private boolean isLoggedInUser(UserModel u) {
        SessionManager s = SessionManager.getInstance();
        if (s.getUserId() > 0 && u.getUserId() == s.getUserId()) return true;
        return s.getEmail() != null && s.getEmail().equalsIgnoreCase(u.getEmail());
    }

    private void updateUsersTableHeight() {
        int count = tblUsers.getItems() == null ? 0 : Math.min(5, tblUsers.getItems().size());
        double h = count == 0 ? 120.0 : (42.0 + count * 64.0 + 4.0);
        tblUsers.setMinHeight(h);
        tblUsers.setPrefHeight(h);
        tblUsers.setMaxHeight(h);
    }

    private void loadUsers() {
        if (!AuthorizationService.hasPermission(Permission.USER_VIEW)) return;
        AsyncUtil.runAsync(userService::listUsers, list -> {
            masterUsers = list;
            applyUserFilter();
        }, err -> {
        });
        refreshResetRequestCount();
    }

    private void refreshResetRequestCount() {
        if (!AuthorizationService.hasPermission(Permission.USER_UPDATE) || btnResetRequests == null) return;
        AsyncUtil.runAsync(userService::listPendingResetRequests, list -> {
            int n = list.size();
            btnResetRequests.setText("Permintaan Reset (" + n + ")");
            if (n > 0) {
                btnResetRequests.setStyle("-fx-border-color: #F59E0B; -fx-background-color: #FFFBEB; -fx-text-fill: #92400E;");
            } else {
                btnResetRequests.setStyle("");
            }
        }, err -> {
        });
    }

    @FXML
    private void onOpenResetRequests() {
        if (!AuthorizationService.hasPermission(Permission.USER_UPDATE)) return;
        AsyncUtil.runAsync(userService::listPendingResetRequests, list -> {
            showResetRequestsDialog(list);
        }, err -> ConfirmDialog.error(tblUsers.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void showResetRequestsDialog(List<PasswordResetRequestModel> requests) {
        javafx.stage.Window owner = tblUsers.getScene().getWindow();
        javafx.stage.Stage dialog = new javafx.stage.Stage(javafx.stage.StageStyle.TRANSPARENT);
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.initOwner(owner);

        Label lblTitle = new Label("Permintaan Reset Password");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label lblSub = new Label("Daftar akun Admin Operasional / Operator yang mengajukan reset kata sandi.");
        lblSub.setWrapText(true);
        lblSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");
        VBox headText = new VBox(2, lblTitle, lblSub);
        HBox.setHgrow(headText, Priority.ALWAYS);
        Button btnClose = new Button("Tutup");
        btnClose.setMinWidth(Region.USE_PREF_SIZE);
        String closeBase = "-fx-background-color: #FFFFFF; -fx-text-fill: #334155; -fx-border-color: #CBD5E1; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8px 16px; -fx-cursor: hand;";
        String closeHover = "-fx-background-color: #F8FAFC; -fx-text-fill: #0F172A; -fx-border-color: #94A3B8; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8px 16px; -fx-cursor: hand;";
        btnClose.setStyle(closeBase);
        btnClose.setOnMouseEntered(e -> btnClose.setStyle(closeHover));
        btnClose.setOnMouseExited(e -> btnClose.setStyle(closeBase));
        btnClose.setOnAction(e -> dialog.close());
        HBox header = new HBox(12, headText, btnClose);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox listContainer = new VBox(10);
        if (requests.isEmpty()) {
            Label empty = new Label("Tidak ada permintaan reset password yang menunggu.");
            empty.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px; -fx-padding: 18px 0;");
            listContainer.getChildren().add(empty);
        } else {
            for (PasswordResetRequestModel req : requests) {
                Label lblNama = new Label(req.getFullName() + " (" + req.getEmail() + ")");
                lblNama.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-size: 13px;");
                String roleStr = req.getRoleCode() != null ? req.getRoleCode().getLabel() : "-";
                String waktuStr = req.getRequestedAt() != null ? req.getRequestedAt().format(AUDIT_TIME_FMT) : "-";
                String ket = roleStr + "  \u2022  " + waktuStr
                        + (req.getReason() != null && !req.getReason().isBlank() ? "\nAlasan: " + req.getReason() : "");
                Label lblInfo = new Label(ket);
                lblInfo.setWrapText(true);
                lblInfo.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");
                VBox infoBox = new VBox(3, lblNama, lblInfo);
                HBox.setHgrow(infoBox, Priority.ALWAYS);

                Button btnReject = new Button("Tolak");
                btnReject.setMinWidth(Region.USE_PREF_SIZE);
                btnReject.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #DC2626; -fx-border-color: #FECACA; -fx-border-radius: 7px; -fx-background-radius: 7px; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6px 12px; -fx-cursor: hand;");
                btnReject.setOnAction(e -> {
                    if (!ConfirmDialog.confirm(dialog, "Tolak Permintaan", "Tolak permintaan reset password untuk " + req.getEmail() + "?")) return;
                    AsyncUtil.runBg(() -> {
                        try { userService.rejectPasswordReset(req); } catch (Exception ex) { throw new RuntimeException(ex.getMessage(), ex); }
                    }, () -> {
                        dialog.close();
                        refreshResetRequestCount();
                        javafx.application.Platform.runLater(() ->
                                ConfirmDialog.info(owner, "Ditolak", "Permintaan reset password ditolak."));
                    }, err -> ConfirmDialog.error(dialog, "Gagal", err.getMessage()));
                });

                Button btnSetPass = new Button("Set Password Baru");
                btnSetPass.setMinWidth(Region.USE_PREF_SIZE);
                btnSetPass.setStyle("-fx-background-color: #0F2747; -fx-text-fill: #FFFFFF; -fx-background-radius: 7px; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6px 12px; -fx-cursor: hand;");
                btnSetPass.setOnAction(e -> {
                    showSetResetPasswordDialog(dialog, req, () -> {
                        dialog.close();
                        loadUsers();
                    });
                });

                HBox row = new HBox(10, infoBox, btnReject, btnSetPass);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 12px 14px;");
                listContainer.getChildren().add(row);
            }
        }

        ScrollPane sp = new ScrollPane(listContainer);
        sp.setFitToWidth(true);
        sp.setMaxHeight(360);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        VBox card = new VBox(16, header, sp);
        card.setMinWidth(560);
        card.setPrefWidth(620);
        card.setMaxWidth(660);
        card.setPadding(new javafx.geometry.Insets(22, 24, 22, 24));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1px; -fx-border-radius: 14px; -fx-background-radius: 14px; -fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.22), 26, 0.15, 0, 8);");

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new javafx.geometry.Insets(24));
        wrapper.setStyle("-fx-background-color: transparent;");

        javafx.scene.Scene scene = new javafx.scene.Scene(wrapper);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) dialog.close();
        });
        dialog.setScene(scene);
        dialog.setOnShown(e -> {
            dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0);
            dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0);
        });
        dialog.showAndWait();
    }

    private void showSetResetPasswordDialog(javafx.stage.Window owner, PasswordResetRequestModel req, Runnable onSuccess) {
        javafx.stage.Stage dialog = new javafx.stage.Stage(javafx.stage.StageStyle.TRANSPARENT);
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.initOwner(owner);

        Label lblTitle = new Label("Atur Password Baru");
        lblTitle.setStyle("-fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label lblUser = new Label("Akun: " + req.getFullName() + " (" + req.getEmail() + ")");
        lblUser.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748B;");

        PasswordField pf1 = new PasswordField();
        pf1.setPromptText("Masukkan password baru");
        PasswordField pf2 = new PasswordField();
        pf2.setPromptText("Ulangi password baru");

        Label lblErr = new Label();
        lblErr.setWrapText(true);
        lblErr.setVisible(false);
        lblErr.setManaged(false);
        lblErr.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        Button btnBatal = new Button("Batal");
        btnBatal.setMinWidth(Region.USE_PREF_SIZE);
        btnBatal.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #334155; -fx-border-color: #CBD5E1; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-font-weight: bold; -fx-padding: 8px 16px; -fx-cursor: hand;");
        btnBatal.setOnAction(e -> dialog.close());

        Button btnSimpan = new Button("Simpan Password Baru");
        btnSimpan.setMinWidth(Region.USE_PREF_SIZE);
        btnSimpan.setStyle("-fx-background-color: #0F2747; -fx-text-fill: #FFFFFF; -fx-background-radius: 8px; -fx-font-weight: bold; -fx-padding: 8px 16px; -fx-cursor: hand;");
        btnSimpan.setOnAction(e -> {
            lblErr.setVisible(false);
            lblErr.setManaged(false);
            btnSimpan.setDisable(true);
            String p1 = pf1.getText();
            String p2 = pf2.getText();
            AsyncUtil.runBg(() -> {
                try { userService.approvePasswordReset(req, p1, p2); } catch (Exception ex) { throw new RuntimeException(ex.getMessage(), ex); }
            }, () -> {
                btnSimpan.setDisable(false);
                dialog.close();
                onSuccess.run();
                javafx.stage.Window mainWin = tblUsers.getScene() != null ? tblUsers.getScene().getWindow() : owner;
                javafx.application.Platform.runLater(() ->
                        ConfirmDialog.info(mainWin, "Password Diperbarui", "Password baru untuk " + req.getEmail() + " berhasil disimpan."));
            }, err -> {
                btnSimpan.setDisable(false);
                lblErr.setText(err.getMessage());
                lblErr.setVisible(true);
                lblErr.setManaged(true);
            });
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(10, spacer, btnBatal, btnSimpan);
        footer.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(12, lblTitle, lblUser, pf1, pf2, lblErr, footer);
        card.setMinWidth(380);
        card.setPrefWidth(420);
        card.setPadding(new javafx.geometry.Insets(20, 22, 18, 22));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1px; -fx-border-radius: 14px; -fx-background-radius: 14px; -fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.22), 26, 0.15, 0, 8);");

        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new javafx.geometry.Insets(24));
        wrapper.setStyle("-fx-background-color: transparent;");
        javafx.scene.Scene scene = new javafx.scene.Scene(wrapper);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) dialog.close();
        });
        dialog.setScene(scene);
        dialog.setOnShown(e -> {
            dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0);
            dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0);
        });
        dialog.showAndWait();
    }

    private void applyUserFilter() {
        String kw = txtSearchUser.getText() == null ? "" : txtSearchUser.getText().trim().toLowerCase();
        List<UserModel> filtered = masterUsers.stream().filter(u ->
                kw.isEmpty()
                        || (u.getFullName() != null && u.getFullName().toLowerCase().contains(kw))
                        || (u.getEmail() != null && u.getEmail().toLowerCase().contains(kw))
        ).collect(Collectors.toList());
        userPagination.setItems(filtered);
    }

    @FXML
    private void onOpenTambahUser() {
        if (!AuthorizationService.hasPermission(Permission.USER_CREATE)) {
            ConfirmDialog.error(tblUsers.getScene().getWindow(), "Akses Ditolak", "Anda tidak memiliki izin menambah user.");
            return;
        }
        editingUser = null;
        lblModalTitle.setText("Tambah User Baru");
        lblModalSubtitle.setText("Buat akun pengguna baru dan tetapkan role akses sistem.");
        lblUserPass.setText("Password");
        lblUserConfirm.setText("Konfirmasi Password");
        txtUserPassword.setPromptText("Minimal 8 karakter");
        txtUserConfirmPassword.setPromptText("Ulangi password");
        txtUserFullName.clear();
        txtUserEmail.clear();
        cbUserRole.setValue(RoleCode.ADMIN_OPERASIONAL);
        cbUserStatus.setValue("Aktif");
        txtUserPassword.clear();
        txtUserConfirmPassword.clear();
        hideModalError();
        setModalVisible(true);
    }

    private void onOpenEditUser(UserModel u) {
        if (!AuthorizationService.hasPermission(Permission.USER_UPDATE)) {
            ConfirmDialog.error(tblUsers.getScene().getWindow(), "Akses Ditolak", "Anda tidak memiliki izin mengubah user.");
            return;
        }
        editingUser = u;
        lblModalTitle.setText("Edit User");
        lblModalSubtitle.setText("Perbarui data pengguna, role akses, atau status akun.");
        lblUserPass.setText("Password Baru (Opsional)");
        lblUserConfirm.setText("Konfirmasi Password Baru");
        txtUserPassword.setPromptText("Kosongkan jika tidak diubah");
        txtUserConfirmPassword.setPromptText("Ulangi password baru");
        txtUserFullName.setText(u.getFullName());
        txtUserEmail.setText(u.getEmail());
        cbUserRole.setValue(u.getRoleCode());
        cbUserStatus.setValue(u.isActive() ? "Aktif" : "Nonaktif");
        txtUserPassword.clear();
        txtUserConfirmPassword.clear();
        hideModalError();
        setModalVisible(true);
    }

    @FXML
    private void onCloseUserModal() {
        setModalVisible(false);
    }

    private void setModalVisible(boolean show) {
        userModalOverlay.setVisible(show);
        userModalOverlay.setManaged(show);
    }

    private void showModalError(String msg) {
        lblModalError.setText(msg);
        lblModalError.setVisible(true);
        lblModalError.setManaged(true);
    }

    private void hideModalError() {
        lblModalError.setVisible(false);
        lblModalError.setManaged(false);
    }

    private void setModalBusy(boolean busy) {
        btnSimpanUser.setDisable(busy);
        btnBatalUser.setDisable(busy);
        btnCloseModal.setDisable(busy);
        modalLoading.setVisible(busy);
        modalLoading.setManaged(busy);
    }

    @FXML
    private void onSaveUser() {
        hideModalError();
        String fullName = txtUserFullName.getText();
        String email = txtUserEmail.getText();
        RoleCode role = cbUserRole.getValue();
        String statusCode = "Nonaktif".equalsIgnoreCase(cbUserStatus.getValue()) ? "INACTIVE" : "ACTIVE";
        String pass = txtUserPassword.getText();
        String confirm = txtUserConfirmPassword.getText();

        setModalBusy(true);
        final UserModel targetEdit = editingUser;
        AsyncUtil.runBg(() -> {
            try {
                if (targetEdit == null) {
                    userService.createUser(fullName, email, role, statusCode, pass, confirm);
                } else {
                    userService.updateUser(targetEdit.getUserId(), fullName, email, role, statusCode, pass, confirm);
                }
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        }, () -> {
            setModalBusy(false);
            setModalVisible(false);
            loadUsers();
            ConfirmDialog.info(tblUsers.getScene().getWindow(), "Berhasil",
                    targetEdit == null ? "Akun pengguna baru berhasil ditambahkan." : "Data pengguna berhasil diperbarui.");
        }, err -> {
            setModalBusy(false);
            String msg = err.getCause() != null && err.getCause().getMessage() != null
                    ? err.getCause().getMessage()
                    : err.getMessage();
            showModalError(msg != null ? msg : "Gagal menyimpan data user.");
        });
    }

    private void initAuditLogModal() {
        boolean canViewAudit = AuthorizationService.hasPermission(Permission.AUDIT_LOG_VIEW);
        btnAuditLog.setVisible(canViewAudit);
        btnAuditLog.setManaged(canViewAudit);
        if (!canViewAudit) {
            return;
        }
        btnAuditLog.setGraphic(IconHelper.icon(IconHelper.FACT_CHECK, 15, "#111C2D"));
        icoModalAudit.getChildren().setAll(IconHelper.icon(IconHelper.FACT_CHECK, 20, "#FFFFFF"));

        cbFilterAuditAction.setItems(FXCollections.observableArrayList(
                "Semua Aksi", "AUTH_LOGIN", "USER_CREATE", "USER_UPDATE", "USER_ACTIVATE", "USER_DEACTIVATE", "USER_DELETE"
        ));
        cbFilterAuditAction.getSelectionModel().selectFirst();

        colAuditWaktu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(AUDIT_TIME_FMT) : "-"));
        colAuditWaktu.setCellFactory(TableCellHelper.monoCell());
        colAuditPelaku.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getActorEmail() != null ? c.getValue().getActorEmail() : "-"));
        colAuditAksi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActionType()));
        colAuditAksi.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(item);
                String style;
                if ("AUTH_LOGIN".equals(item)) {
                    style = "-fx-background-color: #DBEAFE; -fx-text-fill: #1E40AF;";
                } else if (item.contains("CREATE") || item.contains("ACTIVATE")) {
                    style = "-fx-background-color: #DCFCE7; -fx-text-fill: #166534;";
                } else if (item.contains("DEACTIVATE") || item.contains("DELETE")) {
                    style = "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;";
                } else {
                    style = "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E;";
                }
                badge.setStyle(style + " -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3px 8px; -fx-background-radius: 999px;");
                setGraphic(badge);
            }
        });
        colAuditTarget.setCellValueFactory(c -> {
            String ent = c.getValue().getTargetEntity() != null ? c.getValue().getTargetEntity() : "-";
            String tid = c.getValue().getTargetId();
            return new SimpleStringProperty(tid != null && !tid.isBlank() ? ent + " #" + tid : ent);
        });
        colAuditTarget.setCellFactory(TableCellHelper.monoCell());
        colAuditDetail.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDetails() != null ? c.getValue().getDetails() : "-"));

        tblAuditLog.setPlaceholder(new Label("Belum ada catatan audit log."));
        tblAuditLog.setFixedCellSize(44.0);
        TableCellHelper.forwardScrollToParent(tblAuditLog);
        auditPagination.bind(tblAuditLog, 8);
        auditPaginationHost.getChildren().setAll(auditPagination);

        txtSearchAudit.textProperty().addListener((o, a, b) -> applyAuditFilter());
        cbFilterAuditAction.valueProperty().addListener((o, a, b) -> applyAuditFilter());
    }

    @FXML
    private void onOpenAuditLog() {
        if (!AuthorizationService.hasPermission(Permission.AUDIT_LOG_VIEW)) {
            ConfirmDialog.error(tblUsers.getScene().getWindow(), "Akses Ditolak",
                    "Hanya Super Admin yang dapat melihat riwayat audit log.");
            return;
        }
        auditModalOverlay.setVisible(true);
        auditModalOverlay.setManaged(true);
        onRefreshAuditLog();
    }

    @FXML
    private void onCloseAuditModal() {
        auditModalOverlay.setVisible(false);
        auditModalOverlay.setManaged(false);
    }

    @FXML
    private void onRefreshAuditLog() {
        btnRefreshAudit.setDisable(true);
        AsyncUtil.runAsync(userService::listAuditLogs, list -> {
            btnRefreshAudit.setDisable(false);
            masterAuditLogs = list;
            applyAuditFilter();
        }, err -> {
            btnRefreshAudit.setDisable(false);
            ConfirmDialog.error(tblUsers.getScene().getWindow(), "Gagal Memuat Audit Log", err.getMessage());
        });
    }

    private void applyAuditFilter() {
        String kw = txtSearchAudit.getText() == null ? "" : txtSearchAudit.getText().trim().toLowerCase();
        String act = cbFilterAuditAction.getValue();
        List<AuditLogModel> filtered = masterAuditLogs.stream().filter(a -> {
            boolean matchAct = act == null || "Semua Aksi".equals(act) || act.equals(a.getActionType());
            boolean matchKw = kw.isEmpty()
                    || (a.getActorEmail() != null && a.getActorEmail().toLowerCase().contains(kw))
                    || (a.getActionType() != null && a.getActionType().toLowerCase().contains(kw))
                    || (a.getDetails() != null && a.getDetails().toLowerCase().contains(kw));
            return matchAct && matchKw;
        }).collect(Collectors.toList());
        auditPagination.setItems(filtered);
    }

    private void onDeleteUser(UserModel u) {
        if (!ConfirmDialog.confirm(tblUsers.getScene().getWindow(), "Hapus Akun Pengguna",
                "Yakin ingin menghapus akun " + u.getFullName() + " (" + u.getEmail() + ")?")) {
            return;
        }
        AsyncUtil.runBg(() -> {
            try {
                userService.deleteUser(u.getUserId());
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        }, () -> {
            loadUsers();
            ConfirmDialog.info(tblUsers.getScene().getWindow(), "Berhasil",
                    "Akun " + u.getFullName() + " berhasil dihapus.");
        }, err -> {
            String msg = err.getCause() != null && err.getCause().getMessage() != null
                    ? err.getCause().getMessage()
                    : err.getMessage();
            ConfirmDialog.error(tblUsers.getScene().getWindow(), "Gagal Menghapus Akun",
                    msg != null ? msg : "Terjadi kesalahan.");
        });
    }

    @FXML
    public void loadDashboard() {
        AsyncUtil.runAsync(repo::loadSummary, this::applySummary, err -> {
        });
    }

    private void applySummary(DashboardSummary s) {
        lblTotalSecurity.setText(String.valueOf(s.getTotalSecurity()));
        lblSubSecurity.setText(s.getSecurityAktif() + " aktif");

        lblClientAktif.setText(String.valueOf(s.getTotalClientAktif()));
        lblSubClient.setText("Mitra aktif");

        lblLokasiAktif.setText(String.valueOf(s.getTotalLokasiAktif()));
        lblSubLokasi.setText(s.getPenempatanAktif() + " penempatan");

        int totalAbs = s.getTotalAbsensiHariIni();
        double hadirPct = totalAbs > 0 ? (s.getHadirHariIni() * 100.0 / totalAbs) : 0.0;
        lblHadirHariIni.setText(String.valueOf(s.getHadirHariIni()));
        lblSubHadir.setText(String.format("%.0f%% hadir", hadirPct));

        renderRekapBars(s, totalAbs);

        lblStAktif.setText(String.valueOf(s.getSecurityAktif()));
        lblStIzin.setText(String.valueOf(s.getSecurityIzin()));
        lblStNonaktif.setText(String.valueOf(s.getSecurityNonAktif()));
        lblStBertugas.setText(String.valueOf(s.getSecurityBertugas()));
        lblStTotal.setText(String.valueOf(s.getTotalSecurity()));

        int tindakan = s.getKontrakSegeraBerakhir() + s.getSertifikasiSegeraExpired() + s.getIzinPending();
        lblBadgeTindakan.setText(tindakan + " Perlu Tindakan");
        lblWarnKontrak.setText(s.getKontrakSegeraBerakhir() + " Kontrak Segera Berakhir");
        lblWarnSertifikat.setText(s.getSertifikasiSegeraExpired() + " Sertifikat Segera Berakhir");
        lblWarnIzin.setText(s.getIzinPending() + " Pengajuan Izin Diproses");

        boxJadwalHariIni.getChildren().clear();
        int totalJadwal = 0;
        if (s.getJadwalHariIni().isEmpty()) {
            Label empty = new Label("Belum ada jadwal shift hari ini.");
            empty.getStyleClass().add("section-subtitle");
            boxJadwalHariIni.getChildren().add(empty);
        } else {
            for (int idx = 0; idx < s.getJadwalHariIni().size(); idx++) {
                DashboardSummary.ShiftJadwalCount sh = s.getJadwalHariIni().get(idx);
                totalJadwal += sh.getJumlahPersonel();
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.getStyleClass().add(idx == s.getJadwalHariIni().size() - 1 ? "list-row-last" : "list-row-divider");

                VBox left = new VBox(2);
                Label lblNama = new Label(sh.getNamaShift());
                Label lblJam = new Label(sh.getJamKerja());
                lblJam.getStyleClass().add("mono-text");
                lblJam.setStyle("-fx-text-fill: #44474E; -fx-font-size: 12px;");
                left.getChildren().addAll(lblNama, lblJam);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label count = new Label(String.valueOf(sh.getJumlahPersonel()));
                count.getStyleClass().add("field-label");
                row.getChildren().addAll(left, spacer, count);
                boxJadwalHariIni.getChildren().add(row);
            }
        }
        lblTotalJadwal.setText(String.valueOf(totalJadwal));

        tblAktivitas.setItems(FXCollections.observableArrayList(s.getAktivitasTerbaru()));
    }

    private void loadRekapForMonth(YearMonth ym) {
        AsyncUtil.runAsync(() -> repo.loadRekapBulan(ym), counts -> {
            renderRekapCounts(counts[0], counts[1], counts[2], counts[3]);
        }, err -> {
        });
    }

    private void renderRekapBars(DashboardSummary s, int totalAbs) {
        renderRekapCounts(s.getRekapHadirBulan(), s.getRekapTerlambatBulan(),
                s.getRekapIzinBulan(), s.getRekapAlpaBulan());
    }

    private void renderRekapCounts(int hadir, int terlambat, int izin, int alpa) {
        boxRekapBars.getChildren().clear();
        double div = Math.max(1.0, hadir + terlambat + izin + alpa);
        boxRekapBars.getChildren().addAll(
                createBarRow("Hadir", hadir / div, "progress-fill-secondary"),
                createBarRow("Terlambat", terlambat / div, "progress-fill-warning"),
                createBarRow("Izin / Sakit", izin / div, "progress-fill-tertiary"),
                createBarRow("Alpa", alpa / div, "progress-fill-error")
        );
    }

    private HBox createBarRow(String labelText, double ratio, String fillClass) {
        double clamped = Math.max(0.0, Math.min(1.0, ratio));
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);

        Label lblName = new Label(labelText);
        lblName.setMinWidth(85);
        lblName.setPrefWidth(85);

        StackPane track = new StackPane();
        track.setAlignment(Pos.CENTER_LEFT);
        track.getStyleClass().add("progress-track");
        HBox.setHgrow(track, Priority.ALWAYS);

        Region fill = new Region();
        fill.getStyleClass().add(fillClass);
        fill.setMaxHeight(12);
        fill.setPrefHeight(12);
        fill.prefWidthProperty().bind(track.widthProperty().multiply(clamped));
        fill.maxWidthProperty().bind(track.widthProperty().multiply(clamped));
        track.getChildren().add(fill);

        Label lblPct = new Label(String.format("%.0f%%", clamped * 100.0));
        lblPct.getStyleClass().add("field-label");
        lblPct.setMinWidth(44);
        lblPct.setAlignment(Pos.CENTER_RIGHT);

        row.getChildren().addAll(lblName, track, lblPct);
        return row;
    }

    @FXML
    private void onLihatKontrak() {
        NavigationManager.getInstance().navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/Kontrak.fxml", "Dokumen", "Kontrak", null);
    }

    @FXML
    private void onPeriksaSertifikat() {
        NavigationManager.getInstance().navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/Sertifikasi.fxml", "Dokumen", "Sertifikasi", null);
    }

    @FXML
    private void onTinjauPengajuanIzin() {
        NavigationManager.getInstance().navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/PengajuanIzin.fxml", "Operasional", "Pengajuan Izin", null);
    }
}
