package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.ShiftModel;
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
import javafx.scene.layout.StackPane;

public class ShiftController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiLintas;
    @FXML private Label lblTotal, lblAktif, lblLintas;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TableView<ShiftModel> tableView;
    @FXML private TableColumn<ShiftModel, String> colNo, colKode, colNama, colJam, colLintas, colStatus;
    @FXML private TableColumn<ShiftModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<ShiftModel> pagination = new PaginationComponent<>();
    private List<ShiftModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.SHIFT_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiLintas.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#321200"));
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeShift"));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaShift"));
        colJam.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJamKerjaFormatted()));
        colJam.setCellFactory(TableCellHelper.monoCell());
        colLintas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isMelewatiHariBerikutnya() ? "Ya" : "Tidak"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.SHIFT_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.SHIFT_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data shift."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllShift, list -> {
            masterList = list;
            lblTotal.setText(String.valueOf(list.size()));
            lblAktif.setText(String.valueOf(list.stream().filter(s -> "Aktif".equalsIgnoreCase(s.getStatus())).count()));
            lblLintas.setText(String.valueOf(list.stream().filter(ShiftModel::isMelewatiHariBerikutnya).count()));
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String st = cbStatus.getValue();
        List<ShiftModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getKodeShift() != null && m.getKodeShift().toLowerCase().contains(kw))
                    || (m.getNamaShift() != null && m.getNamaShift().toLowerCase().contains(kw));
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getStatus());
            return matchKw && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("shift", "/com/mycompany/simasec/views/masterdata/TambahShift.fxml",
                "Master Data", "Shift", "Tambah Shift", null);
    }

    private void bukaDetail(ShiftModel m) {
        NavigationManager.getInstance().<DetailShiftController>navigate("shift",
                "/com/mycompany/simasec/views/masterdata/DetailShift.fxml",
                "Master Data", "Shift", "Detail Shift", c -> c.isiDetail(m));
    }

    private void bukaEdit(ShiftModel m) {
        NavigationManager.getInstance().<TambahShiftController>navigate("shift",
                "/com/mycompany/simasec/views/masterdata/TambahShift.fxml",
                "Master Data", "Shift", "Edit Shift", c -> c.isiUntukEdit(m));
    }

    private void hapusData(ShiftModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Shift",
                "Yakin ingin menghapus shift " + m.getNamaShift() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteShift(m.getKodeShift()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(),
                "Gagal Menghapus", "Shift tidak dapat dihapus karena masih digunakan di jadwal/absensi."));
    }
}
