package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.PengajuanIzinModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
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

public class PengajuanIzinController {

    @FXML private Button btnTambah, btnReset;
    @FXML private StackPane icoKpiTotal, icoKpiDiproses, icoKpiDisetujui, icoKpiDitolak;
    @FXML private Label lblTotal, lblDiproses, lblDisetujui, lblDitolak, lblDisetujuiPct, lblDitolakPct;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbJenis, cbStatus;
    @FXML private TableView<PengajuanIzinModel> tableView;
    @FXML private TableColumn<PengajuanIzinModel, String> colNo, colNama, colJenis, colMulai, colSelesai, colLama, colStatus;
    @FXML private TableColumn<PengajuanIzinModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<PengajuanIzinModel> pagination = new PaginationComponent<>();
    private List<PengajuanIzinModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.LEAVE_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 18, "#001B3D"));
        icoKpiDiproses.getChildren().setAll(IconHelper.icon(IconHelper.HOURGLASS, 18, "#321200"));
        icoKpiDisetujui.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiDitolak.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));
        cbJenis.setItems(FXCollections.observableArrayList(
                "Semua Jenis",
                "Izin Sakit",
                "Izin Keperluan Keluarga",
                "Izin Urusan Pribadi",
                "Izin Tugas / Pelatihan",
                "Izin Tinjau Lokasi",
                "Izin Lainnya"));
        cbJenis.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Diproses", "Disetujui", "Ditolak"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenisPengajuan"));
        colMulai.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalMulai())));
        colMulai.setCellFactory(TableCellHelper.monoCell());
        colSelesai.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalSelesai())));
        colSelesai.setCellFactory(TableCellHelper.monoCell());
        colLama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLamaIzin() + " Hari"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisplayStatus()));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.LEAVE_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.LEAVE_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada data pengajuan izin."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbJenis.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        AsyncUtil.runAsync(repo::findAllPengajuanIzin, list -> {
            masterList = list;
            int total = list.size();
            long diproses = list.stream().filter(c -> "Pending".equalsIgnoreCase(c.getStatusPengajuan())).count();
            long disetujui = list.stream().filter(c -> "Disetujui".equalsIgnoreCase(c.getStatusPengajuan())).count();
            long ditolak = list.stream().filter(c -> "Ditolak".equalsIgnoreCase(c.getStatusPengajuan())).count();
            lblTotal.setText(String.valueOf(total));
            lblDiproses.setText(String.valueOf(diproses));
            lblDisetujui.setText(String.valueOf(disetujui));
            lblDitolak.setText(String.valueOf(ditolak));
            double div = Math.max(1.0, total);
            lblDisetujuiPct.setText(Math.round(disetujui * 100.0 / div) + "% dari total");
            lblDitolakPct.setText(Math.round(ditolak * 100.0 / div) + "% dari total");
            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String jn = cbJenis.getValue();
        String st = cbStatus.getValue();

        List<PengajuanIzinModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getNomorPengajuan() != null && m.getNomorPengajuan().toLowerCase().contains(kw))
                    || (m.getNamaSecurity() != null && m.getNamaSecurity().toLowerCase().contains(kw))
                    || (m.getNik() != null && m.getNik().toLowerCase().contains(kw));
            boolean matchJn = jn == null || "Semua Jenis".equals(jn) || jn.equalsIgnoreCase(m.getJenisPengajuan());
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getDisplayStatus());
            return matchKw && matchJn && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbJenis.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/TambahPengajuanIzin.fxml",
                "Operasional", "Pengajuan Izin", "Ajukan Izin", null);
    }

    private void bukaDetail(PengajuanIzinModel m) {
        NavigationManager.getInstance().<DetailPengajuanIzinController>navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/DetailPengajuanIzin.fxml",
                "Operasional", "Pengajuan Izin", "Detail Pengajuan", c -> c.isiDetail(m));
    }

    private void bukaEdit(PengajuanIzinModel m) {
        NavigationManager.getInstance().<TambahPengajuanIzinController>navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/TambahPengajuanIzin.fxml",
                "Operasional", "Pengajuan Izin", "Edit Pengajuan", c -> c.isiUntukEdit(m));
    }

    private void hapusData(PengajuanIzinModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Pengajuan",
                "Yakin ingin menghapus pengajuan " + m.getNomorPengajuan() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deletePengajuanIzin(m.getNomorPengajuan()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }
}
