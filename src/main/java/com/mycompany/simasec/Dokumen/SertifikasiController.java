package com.mycompany.simasec.Dokumen;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Model.SertifikasiModel;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.time.LocalDate;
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

public class SertifikasiController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiAktif, icoKpiSegera, icoKpiExpired;
    @FXML private Label lblAktif, lblSegera, lblExpired;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbJenis, cbStatus, cbMasaBerlaku;
    @FXML private TableView<SertifikasiModel> tableView;
    @FXML private TableColumn<SertifikasiModel, String> colNo, colNama, colJenis, colTerbit, colBerlaku, colStatus;
    @FXML private TableColumn<SertifikasiModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final DokumenRepository repo = new DokumenRepository();
    private final PaginationComponent<SertifikasiModel> pagination = new PaginationComponent<>();
    private List<SertifikasiModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.SERTIFIKASI_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiSegera.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#321200"));
        icoKpiExpired.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Aktif", "Segera Berakhir", "Berakhir"));
        cbStatus.getSelectionModel().selectFirst();
        cbMasaBerlaku.setItems(FXCollections.observableArrayList("Masa Berlaku", "30 Hari Lagi", "90 Hari Lagi", "Sudah Berakhir"));
        cbMasaBerlaku.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenisSertifikasi"));
        colTerbit.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalTerbit())));
        colTerbit.setCellFactory(TableCellHelper.monoCell());
        colBerlaku.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalBerlaku())));
        colBerlaku.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComputedStatus()));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.SERTIFIKASI_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.SERTIFIKASI_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data sertifikasi."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbJenis.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        cbMasaBerlaku.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllSertifikasi, list -> {
            masterList = list;
            lblAktif.setText(String.valueOf(list.stream().filter(s -> "Aktif".equals(s.getComputedStatus())).count()));
            lblSegera.setText(String.valueOf(list.stream().filter(s -> "Segera Berakhir".equals(s.getComputedStatus())).count()));
            lblExpired.setText(String.valueOf(list.stream().filter(s -> "Berakhir".equals(s.getComputedStatus())).count()));

            List<String> jenisList = new ArrayList<>();
            jenisList.add("Semua Jenis");
            list.stream().map(SertifikasiModel::getJenisSertifikasi).filter(j -> j != null && !j.isBlank())
                    .distinct().sorted().forEach(jenisList::add);
            cbJenis.setItems(FXCollections.observableArrayList(jenisList));
            cbJenis.getSelectionModel().selectFirst();
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String jn = cbJenis.getValue();
        String st = cbStatus.getValue();
        String mb = cbMasaBerlaku.getValue();
        LocalDate today = LocalDate.now();
        List<SertifikasiModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getNomorSertifikat() != null && m.getNomorSertifikat().toLowerCase().contains(kw))
                    || (m.getNamaSecurity() != null && m.getNamaSecurity().toLowerCase().contains(kw))
                    || (m.getJenisSertifikasi() != null && m.getJenisSertifikasi().toLowerCase().contains(kw))
                    || (m.getInstansiPenerbit() != null && m.getInstansiPenerbit().toLowerCase().contains(kw));
            boolean matchJn = jn == null || "Semua Jenis".equals(jn) || jn.equalsIgnoreCase(m.getJenisSertifikasi());
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getComputedStatus());
            boolean matchMb = true;
            if (mb != null && !"Masa Berlaku".equals(mb)) {
                LocalDate tb = m.getTanggalBerlaku();
                if ("30 Hari Lagi".equals(mb)) {
                    matchMb = tb != null && !tb.isBefore(today) && !tb.isAfter(today.plusDays(30));
                } else if ("90 Hari Lagi".equals(mb)) {
                    matchMb = tb != null && !tb.isBefore(today) && !tb.isAfter(today.plusDays(90));
                } else if ("Sudah Berakhir".equals(mb)) {
                    matchMb = tb != null && tb.isBefore(today);
                }
            }
            return matchKw && matchJn && matchSt && matchMb;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbJenis.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
        cbMasaBerlaku.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/TambahSertifikasi.fxml",
                "Dokumen", "Sertifikasi", "Tambah Sertifikasi", null);
    }

    private void bukaDetail(SertifikasiModel m) {
        NavigationManager.getInstance().<DetailSertifikasiController>navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/DetailSertifikasi.fxml",
                "Dokumen", "Sertifikasi", "Detail Sertifikasi", c -> c.isiDetail(m));
    }

    private void bukaEdit(SertifikasiModel m) {
        NavigationManager.getInstance().<TambahSertifikasiController>navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/TambahSertifikasi.fxml",
                "Dokumen", "Sertifikasi", "Edit Sertifikasi", c -> c.isiUntukEdit(m));
    }

    private void hapusData(SertifikasiModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Sertifikasi",
                "Yakin ingin menghapus sertifikat " + m.getNomorSertifikat() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteSertifikasi(m.getIdSertifikasi()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }
}
