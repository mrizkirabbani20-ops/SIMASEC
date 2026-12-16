package com.mycompany.simasec.Core;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.DateUtil;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Controller shell utama aplikasi dengan Sidebar Dropdown Accordion bebas scroll.
 */
public class AppShellController {

    @FXML private BorderPane rootPane;
    @FXML private VBox sidebarPane;
    @FXML private StackPane brandLogoBox;
    @FXML private VBox brandTextBox;
    @FXML private StackPane contentHost;

    @FXML private Button grpMaster, grpClient, grpOperasional, grpDokumen;
    @FXML private VBox subMaster, subClient, subOperasional, subDokumen;
    @FXML private Button navDashboard, navSecurity, navClient, navLokasi, navJabatan, navShift, navKriteria;
    @FXML private Button navPenempatan, navJadwal, navAbsensi, navPengajuanIzin;
    @FXML private Button navSertifikasi, navKontrak, navLaporan, navPengaturan, btnLogout;

    @FXML private Button btnToggleSidebar;
    @FXML private Label lblBreadcrumbGroup, lblSep1, lblBreadcrumbModule, lblSep2, lblBreadcrumbPage;
    @FXML private HBox periodPillBox;
    @FXML private Label lblPeriode, lblUserInitials, lblUserName, lblUserRole;

    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final Map<Button, String> navLabels = new LinkedHashMap<>();
    private final Map<String, String> navToGroup = new LinkedHashMap<>();
    private boolean collapsed = false;

    @FXML
    private void initialize() {
        brandLogoBox.getChildren().setAll(IconHelper.icon(IconHelper.SHIELD, 22, "#0F2747"));
        btnToggleSidebar.setGraphic(IconHelper.icon(IconHelper.MENU, 18, "#111C2D"));
        btnToggleSidebar.setTooltip(new Tooltip("Ciutkan / Lebarkan Sidebar"));

        periodPillBox.getChildren().add(0, IconHelper.icon(IconHelper.CALENDAR, 14, "#325F9E"));
        lblPeriode.setText(DateUtil.formatCurrentMonthYear());

        SessionManager session = SessionManager.getInstance();
        lblUserInitials.setText(session.getInitials());
        lblUserName.setText(session.getDisplayName());
        lblUserRole.setText(session.getRole());

        registerGroup(grpMaster, IconHelper.WORK, "Master Data");
        registerSubGroup(grpClient, IconHelper.GROUP, "Data Client");
        registerGroup(grpOperasional, IconHelper.ASSIGNMENT, "Operasional");
        registerGroup(grpDokumen, IconHelper.DESCRIPTION, "Dokumen");

        registerNav("dashboard", null, navDashboard, IconHelper.HOME);
        registerNav("security", "master", navSecurity, IconHelper.GROUP);
        registerNav("client", "master", navClient, IconHelper.APARTMENT);
        registerNav("lokasi", "master", navLokasi, IconHelper.LOCATION);
        registerNav("jabatan", "master", navJabatan, IconHelper.WORK);
        registerNav("shift", "master", navShift, IconHelper.SCHEDULE);
        registerNav("kriteria", "master", navKriteria, IconHelper.VERIFIED);

        registerNav("penempatan", "operasional", navPenempatan, IconHelper.ASSIGNMENT);
        registerNav("jadwal", "operasional", navJadwal, IconHelper.CALENDAR);
        registerNav("absensi", "operasional", navAbsensi, IconHelper.FACT_CHECK);
        registerNav("pengajuan-izin", "operasional", navPengajuanIzin, IconHelper.EVENT_BUSY);

        registerNav("sertifikasi", "dokumen", navSertifikasi, IconHelper.AWARD);
        registerNav("kontrak", "dokumen", navKontrak, IconHelper.DESCRIPTION);
        registerNav("laporan", null, navLaporan, IconHelper.BAR_CHART);
        registerNav("pengaturan", null, navPengaturan, IconHelper.SETTINGS);

        btnLogout.setGraphic(IconHelper.icon(IconHelper.LOGOUT, 18, "#FFDAD5"));
        navLabels.put(btnLogout, btnLogout.getText());
        applyRoleMenuVisibility();
        updateGroupLabels();
    }

    private void applyRoleMenuVisibility() {
        boolean canViewKriteria = AuthorizationService.hasPermission(Permission.KRITERIA_VIEW);
        navKriteria.setVisible(canViewKriteria);
        navKriteria.setManaged(canViewKriteria);

        boolean canViewLaporan = AuthorizationService.hasPermission(Permission.REPORT_VIEW);
        navLaporan.setVisible(canViewLaporan);
        navLaporan.setManaged(canViewLaporan);

        boolean canViewSettings = AuthorizationService.hasPermission(Permission.SYSTEM_SETTINGS_VIEW);
        navPengaturan.setVisible(canViewSettings);
        navPengaturan.setManaged(canViewSettings);
    }

    private void registerGroup(Button btn, String svgPath, String baseLabel) {
        navLabels.put(btn, baseLabel);
        btn.setGraphic(IconHelper.icon(svgPath, 18, "#D5E3FF"));
        btn.setTooltip(new Tooltip(baseLabel));
    }

    private void registerSubGroup(Button btn, String svgPath, String baseLabel) {
        navLabels.put(btn, baseLabel);
        btn.setGraphic(IconHelper.icon(svgPath, 16, "#D5E3FF"));
        btn.setTooltip(new Tooltip(baseLabel));
    }

    private void registerNav(String key, String groupKey, Button btn, String svgPath) {
        navButtons.put(key, btn);
        navLabels.put(btn, btn.getText());
        if (groupKey != null) {
            navToGroup.put(key, groupKey);
        }
        btn.setGraphic(IconHelper.icon(svgPath, 16, "#D5E3FF"));
        btn.setTooltip(new Tooltip(btn.getText()));
    }

    public void setContent(Node node) {
        contentHost.getChildren().setAll(node);
    }

    public void setActiveNav(String key) {
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            Button btn = entry.getValue();
            btn.getStyleClass().remove("nav-item-active");
            if (entry.getKey().equals(key)) {
                btn.getStyleClass().add("nav-item-active");
            }
        }
        String group = navToGroup.get(key);
        if (!collapsed && group != null) {
            openGroupOnly(group);
            if ("client".equals(key) || "lokasi".equals(key)) {
                setGroupOpen(grpClient, subClient, true);
                updateGroupLabels();
            }
        }
    }

    private void openGroupOnly(String groupKey) {
        setGroupOpen(grpMaster, subMaster, "master".equals(groupKey));
        if (!"master".equals(groupKey)) {
            setGroupOpen(grpClient, subClient, false);
        }
        setGroupOpen(grpOperasional, subOperasional, "operasional".equals(groupKey));
        setGroupOpen(grpDokumen, subDokumen, "dokumen".equals(groupKey));
        updateGroupLabels();
    }

    private void toggleGroup(Button grpBtn, VBox subBox) {
        if (collapsed) {
            onToggleSidebar();
        }
        boolean willOpen = !subBox.isVisible();
        setGroupOpen(grpMaster, subMaster, grpBtn == grpMaster && willOpen);
        setGroupOpen(grpOperasional, subOperasional, grpBtn == grpOperasional && willOpen);
        setGroupOpen(grpDokumen, subDokumen, grpBtn == grpDokumen && willOpen);
        updateGroupLabels();
    }

    private void setGroupOpen(Button grpBtn, VBox subBox, boolean open) {
        subBox.setVisible(open);
        subBox.setManaged(open);
        grpBtn.getStyleClass().remove("nav-group-open");
        if (open) {
            grpBtn.getStyleClass().add("nav-group-open");
        }
    }

    private void updateGroupLabels() {
        if (collapsed) {
            grpMaster.setText("");
            grpClient.setText("");
            grpOperasional.setText("");
            grpDokumen.setText("");
            return;
        }
        grpMaster.setText(navLabels.get(grpMaster) + (subMaster.isVisible() ? "  ▾" : "  ▸"));
        grpClient.setText(navLabels.get(grpClient) + (subClient.isVisible() ? "  ▾" : "  ▸"));
        grpOperasional.setText(navLabels.get(grpOperasional) + (subOperasional.isVisible() ? "  ▾" : "  ▸"));
        grpDokumen.setText(navLabels.get(grpDokumen) + (subDokumen.isVisible() ? "  ▾" : "  ▸"));
    }

    public void setBreadcrumb(String group, String module, String page) {
        lblBreadcrumbGroup.setText(group != null ? group : "");
        boolean hasModule = module != null && !module.isBlank();
        lblBreadcrumbModule.setVisible(hasModule);
        lblBreadcrumbModule.setManaged(hasModule);
        lblSep2.setVisible(hasModule);
        lblSep2.setManaged(hasModule);
        lblBreadcrumbModule.setText(hasModule ? module : "");
        lblBreadcrumbPage.setText(page != null ? page : "");
    }

    @FXML
    private void onToggleSidebar() {
        collapsed = !collapsed;
        if (collapsed) {
            sidebarPane.getStyleClass().add("sidebar-collapsed");
            setGroupOpen(grpMaster, subMaster, false);
            setGroupOpen(grpClient, subClient, false);
            setGroupOpen(grpOperasional, subOperasional, false);
            setGroupOpen(grpDokumen, subDokumen, false);
        } else {
            sidebarPane.getStyleClass().remove("sidebar-collapsed");
        }
        brandTextBox.setVisible(!collapsed);
        brandTextBox.setManaged(!collapsed);

        for (Map.Entry<Button, String> e : navLabels.entrySet()) {
            e.getKey().setText(collapsed ? "" : e.getValue());
        }
        updateGroupLabels();
    }

    @FXML private void onToggleMaster() { toggleGroup(grpMaster, subMaster); }
    @FXML private void onToggleClient() {
        if (collapsed) {
            onToggleSidebar();
            setGroupOpen(grpMaster, subMaster, true);
        }
        setGroupOpen(grpClient, subClient, !subClient.isVisible());
        updateGroupLabels();
    }
    @FXML private void onToggleOperasional() { toggleGroup(grpOperasional, subOperasional); }
    @FXML private void onToggleDokumen() { toggleGroup(grpDokumen, subDokumen); }

    @FXML private void onNavDashboard() {
        NavigationManager.getInstance().navigate("dashboard", "/com/mycompany/simasec/views/dashboard/Dashboard.fxml", "Dashboard", "Ringkasan Operasional", null);
    }
    @FXML private void onNavSecurity() {
        NavigationManager.getInstance().navigate("security", "/com/mycompany/simasec/views/masterdata/DataSecurity.fxml", "Master Data", "Data Security", null);
    }
    @FXML private void onNavClient() {
        NavigationManager.getInstance().navigate("client", "/com/mycompany/simasec/views/masterdata/DataClient.fxml", "Master Data", "Data Client", null);
    }
    @FXML private void onNavLokasi() {
        NavigationManager.getInstance().navigate("lokasi", "/com/mycompany/simasec/views/masterdata/DataLokasi.fxml", "Master Data", "Data Lokasi", null);
    }
    @FXML private void onNavJabatan() {
        NavigationManager.getInstance().navigate("jabatan", "/com/mycompany/simasec/views/masterdata/Jabatan.fxml", "Master Data", "Jabatan", null);
    }
    @FXML private void onNavShift() {
        NavigationManager.getInstance().navigate("shift", "/com/mycompany/simasec/views/masterdata/Shift.fxml", "Master Data", "Shift", null);
    }
    @FXML private void onNavKriteria() {
        if (!AuthorizationService.hasPermission(Permission.KRITERIA_VIEW)) {
            ConfirmDialog.error(rootPane.getScene().getWindow(), "Akses Ditolak", "Anda tidak memiliki izin mengakses Kriteria SPK.");
            return;
        }
        NavigationManager.getInstance().navigate("kriteria", "/com/mycompany/simasec/views/masterdata/KriteriaSpk.fxml", "Master Data", "Kriteria SPK", null);
    }
    @FXML private void onNavPenempatan() {
        NavigationManager.getInstance().navigate("penempatan", "/com/mycompany/simasec/views/operasional/Penempatan.fxml", "Operasional", "Penempatan Security", null);
    }
    @FXML private void onNavJadwal() {
        NavigationManager.getInstance().navigate("jadwal", "/com/mycompany/simasec/views/operasional/Jadwal.fxml", "Operasional", "Jadwal Shift", null);
    }
    @FXML private void onNavAbsensi() {
        NavigationManager.getInstance().navigate("absensi", "/com/mycompany/simasec/views/operasional/Absensi.fxml", "Operasional", "Absensi Harian", null);
    }
    @FXML private void onNavPengajuanIzin() {
        NavigationManager.getInstance().navigate("pengajuan-izin", "/com/mycompany/simasec/views/operasional/PengajuanIzin.fxml", "Operasional", "Pengajuan Izin", null);
    }
    @FXML private void onNavSertifikasi() {
        NavigationManager.getInstance().navigate("sertifikasi", "/com/mycompany/simasec/views/dokumen/Sertifikasi.fxml", "Dokumen", "Sertifikasi", null);
    }
    @FXML private void onNavKontrak() {
        NavigationManager.getInstance().navigate("kontrak", "/com/mycompany/simasec/views/dokumen/Kontrak.fxml", "Dokumen", "Kontrak", null);
    }
    @FXML private void onNavLaporan() {
        if (!AuthorizationService.hasPermission(Permission.REPORT_VIEW)) {
            ConfirmDialog.error(rootPane.getScene().getWindow(), "Akses Ditolak", "Anda tidak memiliki izin mengakses Pusat Laporan.");
            return;
        }
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml", "Laporan", "Pusat Laporan", null);
    }
    @FXML private void onNavPengaturan() {
        if (!AuthorizationService.hasPermission(Permission.SYSTEM_SETTINGS_VIEW)) {
            ConfirmDialog.error(rootPane.getScene().getWindow(), "Akses Ditolak", "Hanya Super Admin yang dapat mengakses Pengaturan Sistem.");
            return;
        }
        NavigationManager.getInstance().navigate("pengaturan", "/com/mycompany/simasec/views/core/PengaturanSistem.fxml", "Sistem", "Pengaturan Sistem", null);
    }

    @FXML
    private void onLogout() {
        boolean ok = ConfirmDialog.confirm(rootPane.getScene().getWindow(), "Konfirmasi Logout", "Apakah Anda yakin ingin keluar dari aplikasi SIMASEC?");
        if (ok) {
            NavigationManager.getInstance().showLogin();
        }
    }
}
