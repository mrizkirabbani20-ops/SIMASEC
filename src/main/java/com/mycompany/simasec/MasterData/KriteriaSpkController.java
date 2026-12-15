package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.KriteriaSpkModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class KriteriaSpkController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiMetode, icoKpiBobot, icoBannerWarning;
    @FXML private Label lblTotal, lblTotalBobot, lblBobotTrend, lblBannerWarningDesc;
    @FXML private VBox cardTotalBobot;
    @FXML private HBox bannerBobotWarning;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbJenis;
    @FXML private TableView<KriteriaSpkModel> tableView;
    @FXML private TableColumn<KriteriaSpkModel, String> colNo, colKode, colNama, colJenis, colBobot, colKeterangan;
    @FXML private TableColumn<KriteriaSpkModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<KriteriaSpkModel> pagination = new PaginationComponent<>();
    private List<KriteriaSpkModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreateKriteria = AuthorizationService.hasPermission(Permission.KRITERIA_CREATE);
        btnTambah.setVisible(canCreateKriteria);
        btnTambah.setManaged(canCreateKriteria);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 18, "#001B3D"));
        icoKpiMetode.getChildren().setAll(IconHelper.icon(IconHelper.STAR, 18, "#321200"));
        icoKpiBobot.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoBannerWarning.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 20, "#B45309"));
        cbJenis.setItems(FXCollections.observableArrayList("Semua Jenis", "Benefit", "Cost"));
        cbJenis.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeKriteria"));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaKriteria"));
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenisKriteria"));
        colJenis.setCellFactory(TableCellHelper.badgeCell());
        colBobot.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f%%", c.getValue().getBobotPersen())));
        colBobot.setCellFactory(TableCellHelper.monoCell());
        colKeterangan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getKeterangan() != null ? c.getValue().getKeterangan() : "-"));
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.KRITERIA_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.KRITERIA_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data kriteria SPK."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbJenis.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllKriteria, list -> {
            masterList = list;
            lblTotal.setText(String.valueOf(list.size()));
            double sum = list.stream().mapToDouble(KriteriaSpkModel::getBobotPersen).sum();
            lblTotalBobot.setText(sum == Math.floor(sum) ? String.format("%.0f%%", sum) : String.format("%.1f%%", sum));
            updateBobotStatus(sum);
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void updateBobotStatus(double sum) {
        icoKpiBobot.getStyleClass().removeAll("kpi-icon-success", "kpi-icon-warning", "kpi-icon-error");
        lblBobotTrend.getStyleClass().removeAll("kpi-trend-success", "kpi-trend-warning", "kpi-trend-error");

        if (sum > 100.0 + 0.001) {
            icoKpiBobot.getStyleClass().add("kpi-icon-warning");
            icoKpiBobot.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#B45309"));
            lblBobotTrend.getStyleClass().add("kpi-trend-warning");
            lblBobotTrend.setText("Melebihi Target 100%");
            cardTotalBobot.setStyle("-fx-border-color: #F59E0B; -fx-border-width: 1.5px;");
            lblBannerWarningDesc.setText(String.format(
                    "Total bobot seluruh kriteria saat ini %.1f%% (melebihi batas ideal 100%%). Perhitungan SPK SAW tetap berjalan dengan normalisasi otomatis, namun disarankan menyesuaikan bobot agar berjumlah 100%%.",
                    sum));
            bannerBobotWarning.setVisible(true);
            bannerBobotWarning.setManaged(true);
        } else if (sum < 100.0 - 0.001) {
            icoKpiBobot.getStyleClass().add("kpi-icon-warning");
            icoKpiBobot.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#B45309"));
            lblBobotTrend.getStyleClass().add("kpi-trend-warning");
            lblBobotTrend.setText("Kurang dari 100%");
            cardTotalBobot.setStyle("");
            bannerBobotWarning.setVisible(false);
            bannerBobotWarning.setManaged(false);
        } else {
            icoKpiBobot.getStyleClass().add("kpi-icon-success");
            icoKpiBobot.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
            lblBobotTrend.getStyleClass().add("kpi-trend-success");
            lblBobotTrend.setText("Target 100%");
            cardTotalBobot.setStyle("");
            bannerBobotWarning.setVisible(false);
            bannerBobotWarning.setManaged(false);
        }
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String jenis = cbJenis.getValue();
        List<KriteriaSpkModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getKodeKriteria() != null && m.getKodeKriteria().toLowerCase().contains(kw))
                    || (m.getNamaKriteria() != null && m.getNamaKriteria().toLowerCase().contains(kw));
            boolean matchJ = jenis == null || "Semua Jenis".equals(jenis) || jenis.equalsIgnoreCase(m.getJenisKriteria());
            return matchKw && matchJ;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbJenis.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("kriteria", "/com/mycompany/simasec/views/masterdata/TambahKriteriaSpk.fxml",
                "Master Data", "Kriteria SPK", "Tambah Kriteria", null);
    }

    private void bukaDetail(KriteriaSpkModel m) {
        NavigationManager.getInstance().<DetailKriteriaSpkController>navigate("kriteria",
                "/com/mycompany/simasec/views/masterdata/DetailKriteriaSpk.fxml",
                "Master Data", "Kriteria SPK", "Detail Kriteria", c -> c.isiDetail(m));
    }

    private void bukaEdit(KriteriaSpkModel m) {
        NavigationManager.getInstance().<TambahKriteriaSpkController>navigate("kriteria",
                "/com/mycompany/simasec/views/masterdata/TambahKriteriaSpk.fxml",
                "Master Data", "Kriteria SPK", "Edit Kriteria", c -> c.isiUntukEdit(m));
    }

    private void hapusData(KriteriaSpkModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Kriteria",
                "Yakin ingin menghapus kriteria " + m.getNamaKriteria() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteKriteria(m.getKodeKriteria()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> {
            String msg = err.getCause() != null && err.getCause().getMessage() != null
                    ? err.getCause().getMessage()
                    : err.getMessage();
            ConfirmDialog.error(tableView.getScene().getWindow(),
                    "Gagal Menghapus", msg != null && !msg.isBlank()
                            ? msg
                            : "Kriteria tidak dapat dihapus karena masih digunakan pada penilaian.");
        });
    }
}
