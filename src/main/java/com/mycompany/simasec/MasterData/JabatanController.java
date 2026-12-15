package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.JabatanModel;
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
import javafx.scene.layout.StackPane;

public class JabatanController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiNon;
    @FXML private Label lblTotal, lblAktif, lblNonAktif, lblPctAktif, lblPctNon;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TableView<JabatanModel> tableView;
    @FXML private TableColumn<JabatanModel, String> colNo, colKode, colNama, colLevel, colJumlah, colStatus;
    @FXML private TableColumn<JabatanModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<JabatanModel> pagination = new PaginationComponent<>();
    private List<JabatanModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.JABATAN_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.WORK, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiNon.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeJabatan"));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaJabatan"));
        colLevel.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getLevelJabatan() != null ? c.getValue().getLevelJabatan() : "-"));
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJumlahSecurity() + " Personel"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.JABATAN_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.JABATAN_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data jabatan."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllJabatan, list -> {
            masterList = list;
            int total = list.size();
            double div = Math.max(1.0, total);
            long aktif = list.stream().filter(j -> "Aktif".equalsIgnoreCase(j.getStatus())).count();
            long non = total - aktif;
            lblTotal.setText(String.valueOf(total));
            lblAktif.setText(String.valueOf(aktif));
            lblNonAktif.setText(String.valueOf(non));
            lblPctAktif.setText(String.format("%.0f%% dari total", aktif * 100.0 / div));
            lblPctNon.setText(String.format("%.0f%% dari total", non * 100.0 / div));
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String st = cbStatus.getValue();
        List<JabatanModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getKodeJabatan() != null && m.getKodeJabatan().toLowerCase().contains(kw))
                    || (m.getNamaJabatan() != null && m.getNamaJabatan().toLowerCase().contains(kw))
                    || (m.getLevelJabatan() != null && m.getLevelJabatan().toLowerCase().contains(kw));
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
        NavigationManager.getInstance().navigate("jabatan", "/com/mycompany/simasec/views/masterdata/TambahJabatan.fxml",
                "Master Data", "Jabatan", "Tambah Jabatan", null);
    }

    private void bukaDetail(JabatanModel m) {
        NavigationManager.getInstance().<DetailJabatanController>navigate("jabatan",
                "/com/mycompany/simasec/views/masterdata/DetailJabatan.fxml",
                "Master Data", "Jabatan", "Detail Jabatan", c -> c.isiDetail(m));
    }

    private void bukaEdit(JabatanModel m) {
        NavigationManager.getInstance().<TambahJabatanController>navigate("jabatan",
                "/com/mycompany/simasec/views/masterdata/TambahJabatan.fxml",
                "Master Data", "Jabatan", "Edit Jabatan", c -> c.isiUntukEdit(m));
    }

    private void hapusData(JabatanModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Jabatan",
                "Yakin ingin menghapus jabatan " + m.getNamaJabatan() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteJabatan(m.getKodeJabatan()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(),
                "Gagal Menghapus", "Jabatan tidak dapat dihapus karena masih digunakan."));
    }
}
