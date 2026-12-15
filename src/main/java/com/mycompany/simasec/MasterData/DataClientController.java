package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.ClientModel;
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

public class DataClientController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiNon;
    @FXML private Label lblTotal, lblAktif, lblNonAktif, lblPctAktif, lblPctNon;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TableView<ClientModel> tableView;
    @FXML private TableColumn<ClientModel, String> colNo, colKode, colNama, colPic, colTelepon, colStatus;
    @FXML private TableColumn<ClientModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<ClientModel> pagination = new PaginationComponent<>();
    private List<ClientModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.CLIENT_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.APARTMENT, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiNon.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeClient"));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaClient"));
        colPic.setCellValueFactory(new PropertyValueFactory<>("namaPic"));
        colTelepon.setCellValueFactory(new PropertyValueFactory<>("noTelepon"));
        colTelepon.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.CLIENT_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.CLIENT_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data client."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllClient, list -> {
            masterList = list;
            int total = list.size();
            double div = Math.max(1.0, total);
            long aktif = list.stream().filter(c -> "Aktif".equalsIgnoreCase(c.getStatus())).count();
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
        List<ClientModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getKodeClient() != null && m.getKodeClient().toLowerCase().contains(kw))
                    || (m.getNamaClient() != null && m.getNamaClient().toLowerCase().contains(kw))
                    || (m.getNamaPic() != null && m.getNamaPic().toLowerCase().contains(kw))
                    || (m.getEmail() != null && m.getEmail().toLowerCase().contains(kw));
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
        NavigationManager.getInstance().navigate("client", "/com/mycompany/simasec/views/masterdata/TambahClient.fxml",
                "Master Data", "Data Client", "Tambah Client", null);
    }

    private void bukaDetail(ClientModel m) {
        NavigationManager.getInstance().<DetailClientController>navigate("client",
                "/com/mycompany/simasec/views/masterdata/DetailClient.fxml",
                "Master Data", "Data Client", "Detail Client", c -> c.isiDetail(m));
    }

    private void bukaEdit(ClientModel m) {
        NavigationManager.getInstance().<TambahClientController>navigate("client",
                "/com/mycompany/simasec/views/masterdata/TambahClient.fxml",
                "Master Data", "Data Client", "Edit Client", c -> c.isiUntukEdit(m));
    }

    private void hapusData(ClientModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Client",
                "Yakin ingin menghapus client " + m.getNamaClient() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteClient(m.getKodeClient()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(),
                "Gagal Menghapus", "Client tidak dapat dihapus karena masih memiliki lokasi atau kontrak."));
    }
}
