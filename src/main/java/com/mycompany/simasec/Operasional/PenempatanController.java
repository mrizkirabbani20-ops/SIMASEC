package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.OperasionalRepository;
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

public class PenempatanController {

    @FXML private Button btnSpk, btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiLokasi;
    @FXML private Label lblTotal, lblAktif, lblAktifPct, lblLokasiTerisi;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbClient, cbStatus;
    @FXML private TableView<PenempatanModel> tableView;
    @FXML private TableColumn<PenempatanModel, String> colKode, colSecurity, colClient, colLokasi, colJabatan, colStatus;
    @FXML private TableColumn<PenempatanModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<PenempatanModel> pagination = new PaginationComponent<>();
    private List<PenempatanModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnSpk.setGraphic(IconHelper.icon(IconHelper.STAR, 15, "#325F9E"));
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.PENEMPATAN_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        btnSpk.setVisible(canCreate);
        btnSpk.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiLokasi.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 18, "#321200"));

        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Hampir Berakhir", "Selesai", "Dibatalkan"));
        cbStatus.getSelectionModel().selectFirst();

        colKode.setCellValueFactory(new PropertyValueFactory<>("kodePenempatan"));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colSecurity.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("namaClient"));
        colLokasi.setCellValueFactory(new PropertyValueFactory<>("namaLokasi"));
        colJabatan.setCellValueFactory(new PropertyValueFactory<>("namaJabatan"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.PENEMPATAN_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.PENEMPATAN_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data penempatan."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbClient.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllPenempatan, list -> {
            masterList = list;
            int total = list.size();
            long aktif = list.stream().filter(p -> "Aktif".equalsIgnoreCase(p.getStatus())
                    || "Hampir Berakhir".equalsIgnoreCase(p.getStatus())).count();
            long lokasiAktif = list.stream()
                    .filter(p -> ("Aktif".equalsIgnoreCase(p.getStatus()) || "Hampir Berakhir".equalsIgnoreCase(p.getStatus()))
                            && p.getKodeLokasi() != null)
                    .map(PenempatanModel::getKodeLokasi)
                    .distinct().count();
            int pct = total > 0 ? (int) Math.round(aktif * 100.0 / total) : 0;

            lblTotal.setText(String.valueOf(total));
            lblAktif.setText(String.valueOf(aktif));
            lblAktifPct.setText(pct + "% dari total");
            lblLokasiTerisi.setText(String.valueOf(lokasiAktif));

            List<String> clients = new ArrayList<>();
            clients.add("Semua Client");
            list.stream().map(PenempatanModel::getNamaClient).filter(c -> c != null && !c.isBlank())
                    .distinct().sorted().forEach(clients::add);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbClient.getSelectionModel().selectFirst();
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String cl = cbClient.getValue();
        String st = cbStatus.getValue();

        List<PenempatanModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getKodePenempatan() != null && m.getKodePenempatan().toLowerCase().contains(kw))
                    || (m.getNamaSecurity() != null && m.getNamaSecurity().toLowerCase().contains(kw))
                    || (m.getNamaLokasi() != null && m.getNamaLokasi().toLowerCase().contains(kw))
                    || (m.getNamaClient() != null && m.getNamaClient().toLowerCase().contains(kw));
            boolean matchCl = cl == null || "Semua Client".equals(cl) || cl.equalsIgnoreCase(m.getNamaClient());
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getStatus());
            return matchKw && matchCl && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbClient.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleRekomendasi() {
        NavigationManager.getInstance().navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/RekomendasiPenempatan.fxml",
                "Operasional", "Penempatan", "Rekomendasi SPK", null);
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/TambahPenempatan.fxml",
                "Operasional", "Penempatan", "Tambah Penempatan", null);
    }

    private void bukaDetail(PenempatanModel m) {
        NavigationManager.getInstance().<DetailPenempatanController>navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/DetailPenempatan.fxml",
                "Operasional", "Penempatan", "Detail Penempatan", c -> c.isiDetail(m));
    }

    private void bukaEdit(PenempatanModel m) {
        NavigationManager.getInstance().<TambahPenempatanController>navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/TambahPenempatan.fxml",
                "Operasional", "Penempatan", "Edit Penempatan", c -> c.isiUntukEdit(m));
    }

    private void hapusData(PenempatanModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Penempatan",
                "Yakin ingin menghapus penempatan " + m.getKodePenempatan() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deletePenempatan(m.getKodePenempatan()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(),
                "Gagal Menghapus", err.getMessage()));
    }
}
