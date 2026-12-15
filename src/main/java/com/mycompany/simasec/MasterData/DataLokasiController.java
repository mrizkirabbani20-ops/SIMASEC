package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.LokasiModel;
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

public class DataLokasiController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiNon;
    @FXML private Label lblTotal, lblAktif, lblNonAktif, lblPctAktif, lblPctNon;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbTipeArea, cbStatus;
    @FXML private TableView<LokasiModel> tableView;
    @FXML private TableColumn<LokasiModel, String> colNo, colKode, colNama, colClient, colTipe, colKota, colStatus;
    @FXML private TableColumn<LokasiModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<LokasiModel> pagination = new PaginationComponent<>();
    private List<LokasiModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.LOKASI_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiNon.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeLokasi"));
        colKode.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaLokasi"));
        colClient.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNamaClient() != null ? c.getValue().getNamaClient() : "-"));
        colTipe.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTipeArea() != null ? c.getValue().getTipeArea() : "-"));
        colKota.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getKotaKabupaten() != null ? c.getValue().getKotaKabupaten() : "-"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.LOKASI_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.LOKASI_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data lokasi."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbTipeArea.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllLokasi, list -> {
            masterList = list;
            int total = list.size();
            double div = Math.max(1.0, total);
            long aktif = list.stream().filter(l -> "Aktif".equalsIgnoreCase(l.getStatus())).count();
            long non = total - aktif;
            lblTotal.setText(String.valueOf(total));
            lblAktif.setText(String.valueOf(aktif));
            lblNonAktif.setText(String.valueOf(non));
            lblPctAktif.setText(String.format("%.0f%% dari total", aktif * 100.0 / div));
            lblPctNon.setText(String.format("%.0f%% dari total", non * 100.0 / div));

            List<String> tipeList = new ArrayList<>();
            tipeList.add("Semua Tipe Area");
            list.stream().map(LokasiModel::getTipeArea).filter(t -> t != null && !t.isBlank())
                    .distinct().sorted().forEach(tipeList::add);
            cbTipeArea.setItems(FXCollections.observableArrayList(tipeList));
            cbTipeArea.getSelectionModel().selectFirst();
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String tipe = cbTipeArea.getValue();
        String st = cbStatus.getValue();
        List<LokasiModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getKodeLokasi() != null && m.getKodeLokasi().toLowerCase().contains(kw))
                    || (m.getNamaLokasi() != null && m.getNamaLokasi().toLowerCase().contains(kw))
                    || (m.getNamaClient() != null && m.getNamaClient().toLowerCase().contains(kw))
                    || (m.getKotaKabupaten() != null && m.getKotaKabupaten().toLowerCase().contains(kw));
            boolean matchTipe = tipe == null || "Semua Tipe Area".equals(tipe) || tipe.equalsIgnoreCase(m.getTipeArea());
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getStatus());
            return matchKw && matchTipe && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbTipeArea.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("lokasi", "/com/mycompany/simasec/views/masterdata/TambahLokasi.fxml",
                "Master Data", "Data Lokasi", "Tambah Lokasi", null);
    }

    private void bukaDetail(LokasiModel m) {
        NavigationManager.getInstance().<DetailLokasiController>navigate("lokasi",
                "/com/mycompany/simasec/views/masterdata/DetailLokasi.fxml",
                "Master Data", "Data Lokasi", "Detail Lokasi", c -> c.isiDetail(m));
    }

    private void bukaEdit(LokasiModel m) {
        NavigationManager.getInstance().<TambahLokasiController>navigate("lokasi",
                "/com/mycompany/simasec/views/masterdata/TambahLokasi.fxml",
                "Master Data", "Data Lokasi", "Edit Lokasi", c -> c.isiUntukEdit(m));
    }

    private void hapusData(LokasiModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Lokasi",
                "Yakin ingin menghapus lokasi " + m.getNamaLokasi() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteLokasi(m.getKodeLokasi()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(),
                "Gagal Menghapus", "Lokasi tidak dapat dihapus karena masih digunakan."));
    }
}
