package com.mycompany.simasec.Dokumen;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.KontrakModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.util.ArrayList;
import java.util.Comparator;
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

public class KontrakController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiAktif, icoKpiSegera, icoKpiBerakhir;
    @FXML private Label lblAktif, lblSegera, lblBerakhir;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatus, cbClient, cbPeriode;
    @FXML private TableView<KontrakModel> tableView;
    @FXML private TableColumn<KontrakModel, String> colNo, colNama, colNomor, colMulai, colSelesai, colStatus;
    @FXML private TableColumn<KontrakModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final DokumenRepository repo = new DokumenRepository();
    private final PaginationComponent<KontrakModel> pagination = new PaginationComponent<>();
    private List<KontrakModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.KONTRAK_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiSegera.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#321200"));
        icoKpiBerakhir.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Segera Berakhir", "Berakhir"));
        cbStatus.getSelectionModel().selectFirst();
        cbClient.setItems(FXCollections.observableArrayList("Semua Client"));
        cbClient.getSelectionModel().selectFirst();
        cbPeriode.setItems(FXCollections.observableArrayList("Semua Periode"));
        cbPeriode.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colNomor.setCellValueFactory(new PropertyValueFactory<>("nomorKontrak"));
        colNomor.setCellFactory(TableCellHelper.monoCell());
        colMulai.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalMulai())));
        colMulai.setCellFactory(TableCellHelper.monoCell());
        colSelesai.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTanggalSelesai() != null ? DateUtil.formatShort(c.getValue().getTanggalSelesai()) : "Tetap"));
        colSelesai.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComputedStatus()));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.KONTRAK_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.KONTRAK_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data kontrak."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        cbClient.valueProperty().addListener((o, a, b) -> applyFilter());
        cbPeriode.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllKontrak, list -> {
            masterList = list;
            lblAktif.setText(String.valueOf(list.stream().filter(k -> "Aktif".equals(k.getComputedStatus())).count()));
            lblSegera.setText(String.valueOf(list.stream().filter(k -> "Segera Berakhir".equals(k.getComputedStatus())).count()));
            lblBerakhir.setText(String.valueOf(list.stream().filter(k -> "Berakhir".equals(k.getComputedStatus())).count()));

            List<String> clients = new ArrayList<>();
            clients.add("Semua Client");
            list.stream().map(KontrakModel::getNamaClient).filter(c -> c != null && !c.isBlank())
                    .distinct().sorted().forEach(clients::add);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbClient.getSelectionModel().selectFirst();

            List<String> periodes = new ArrayList<>();
            periodes.add("Semua Periode");
            list.stream().map(KontrakModel::getTanggalMulai).filter(d -> d != null)
                    .map(d -> String.valueOf(d.getYear())).distinct().sorted(Comparator.reverseOrder())
                    .forEach(periodes::add);
            cbPeriode.setItems(FXCollections.observableArrayList(periodes));
            cbPeriode.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String st = cbStatus.getValue();
        String cl = cbClient.getValue();
        String pr = cbPeriode.getValue();
        List<KontrakModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getNomorKontrak() != null && m.getNomorKontrak().toLowerCase().contains(kw))
                    || (m.getNamaSecurity() != null && m.getNamaSecurity().toLowerCase().contains(kw))
                    || (m.getNamaClient() != null && m.getNamaClient().toLowerCase().contains(kw));
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getComputedStatus());
            boolean matchCl = cl == null || "Semua Client".equals(cl) || cl.equalsIgnoreCase(m.getNamaClient());
            boolean matchPr = pr == null || "Semua Periode".equals(pr)
                    || (m.getTanggalMulai() != null && pr.equals(String.valueOf(m.getTanggalMulai().getYear())));
            return matchKw && matchSt && matchCl && matchPr;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbStatus.getSelectionModel().selectFirst();
        cbClient.getSelectionModel().selectFirst();
        cbPeriode.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/TambahKontrak.fxml",
                "Dokumen", "Kontrak", "Tambah Kontrak", null);
    }

    private void bukaDetail(KontrakModel m) {
        NavigationManager.getInstance().<DetailKontrakController>navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/DetailKontrak.fxml",
                "Dokumen", "Kontrak", "Detail Kontrak", c -> c.isiDetail(m));
    }

    private void bukaEdit(KontrakModel m) {
        NavigationManager.getInstance().<TambahKontrakController>navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/TambahKontrak.fxml",
                "Dokumen", "Kontrak", "Edit Kontrak", c -> c.isiUntukEdit(m));
    }

    private void hapusData(KontrakModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Kontrak",
                "Yakin ingin menghapus kontrak " + m.getNomorKontrak() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteKontrak(m.getIdKontrak()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }
}
