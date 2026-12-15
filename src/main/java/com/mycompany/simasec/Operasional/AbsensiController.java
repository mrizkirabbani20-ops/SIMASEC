package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.AbsensiModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.OperasionalRepository;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;

public class AbsensiController {

    @FXML private Button btnTambah;
    @FXML private StackPane icoKpiTotal, icoKpiHadir, icoKpiTerlambat, icoKpiIzin, icoKpiAlpa;
    @FXML private Label lblTotal, lblHadir, lblTerlambat, lblIzin, lblAlpa;
    @FXML private Label lblHadirPct, lblTerlambatPct, lblIzinPct, lblAlpaPct;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbLokasi, cbShift, cbStatus;
    @FXML private TableView<AbsensiModel> tableView;
    @FXML private TableColumn<AbsensiModel, String> colNo, colNama, colLokasi, colShift, colMasuk, colPulang, colStatus;
    @FXML private TableColumn<AbsensiModel, Void> colAksi;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<AbsensiModel> pagination = new PaginationComponent<>();
    private List<AbsensiModel> masterList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnTambah.setGraphic(IconHelper.icon(IconHelper.ADD, 16, "#FFFFFF"));
        boolean canCreate = AuthorizationService.hasPermission(Permission.ATTENDANCE_CREATE);
        btnTambah.setVisible(canCreate);
        btnTambah.setManaged(canCreate);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#001B3D"));
        icoKpiHadir.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiTerlambat.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#321200"));
        icoKpiIzin.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 18, "#001B3D"));
        icoKpiAlpa.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));

        dpTanggal.setValue(LocalDate.now());
        DateUtil.configurePicker(dpTanggal);
        cbStatus.setItems(FXCollections.observableArrayList("Semua Status", "Hadir", "Terlambat", "Izin", "Sakit", "Alpha"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colLokasi.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNamaLokasi() != null ? c.getValue().getNamaLokasi() : "-"));
        colShift.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNamaShift() != null ? c.getValue().getNamaShift() : "-"));
        colMasuk.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTime(c.getValue().getJamMasuk())));
        colMasuk.setCellFactory(TableCellHelper.monoCell());
        colPulang.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatTime(c.getValue().getJamPulang())));
        colPulang.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusKehadiran"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());
        colAksi.setCellFactory(TableCellHelper.actionCell(
                this::bukaDetail,
                AuthorizationService.hasPermission(Permission.ATTENDANCE_UPDATE) ? this::bukaEdit : null,
                AuthorizationService.hasPermission(Permission.ATTENDANCE_DELETE) ? this::hapusData : null));

        tableView.setPlaceholder(new Label("Belum ada catatan absensi pada tanggal ini."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        dpTanggal.valueProperty().addListener((o, a, b) -> loadData());
        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbShift.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());

        loadData();
    }

    private void loadData() {
        LocalDate tgl = dpTanggal.getValue() != null ? dpTanggal.getValue() : LocalDate.now();
        AsyncUtil.runAsync(() -> repo.findAbsensiByRange(tgl, tgl), list -> {
            masterList = list;
            int total = list.size();
            long hadir = list.stream().filter(a -> "Hadir".equalsIgnoreCase(a.getStatusKehadiran())).count();
            long terlambat = list.stream().filter(a -> "Terlambat".equalsIgnoreCase(a.getStatusKehadiran())).count();
            long izin = list.stream().filter(a -> "Izin".equalsIgnoreCase(a.getStatusKehadiran()) || "Sakit".equalsIgnoreCase(a.getStatusKehadiran())).count();
            long alpa = list.stream().filter(a -> "Alpa".equalsIgnoreCase(a.getStatusKehadiran()) || "Alpha".equalsIgnoreCase(a.getStatusKehadiran())).count();

            lblTotal.setText(String.valueOf(total));
            lblHadir.setText(String.valueOf(hadir));
            lblTerlambat.setText(String.valueOf(terlambat));
            lblIzin.setText(String.valueOf(izin));
            lblAlpa.setText(String.valueOf(alpa));

            lblHadirPct.setText(pct(hadir, total));
            lblTerlambatPct.setText(pct(terlambat, total));
            lblIzinPct.setText(pct(izin, total));
            lblAlpaPct.setText(pct(alpa, total));

            List<String> loks = new ArrayList<>();
            loks.add("Semua Lokasi");
            list.stream().map(AbsensiModel::getNamaLokasi).filter(l -> l != null && !l.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            List<String> shifts = new ArrayList<>();
            shifts.add("Semua Shift");
            list.stream().map(AbsensiModel::getNamaShift).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(shifts::add);
            cbShift.setItems(FXCollections.observableArrayList(shifts));
            cbShift.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Memuat", err.getMessage()));
    }

    private String pct(long val, int total) {
        return total > 0 ? Math.round(val * 100.0 / total) + "%" : "0%";
    }

    private void applyFilter() {
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String lok = cbLokasi.getValue();
        String shf = cbShift.getValue();
        String st = cbStatus.getValue();
        List<AbsensiModel> filtered = masterList.stream().filter(m -> {
            boolean matchKw = kw.isEmpty()
                    || (m.getNik() != null && m.getNik().toLowerCase().contains(kw))
                    || (m.getNamaSecurity() != null && m.getNamaSecurity().toLowerCase().contains(kw))
                    || (m.getNamaLokasi() != null && m.getNamaLokasi().toLowerCase().contains(kw));
            boolean matchLok = lok == null || "Semua Lokasi".equals(lok) || lok.equalsIgnoreCase(m.getNamaLokasi());
            boolean matchShf = shf == null || "Semua Shift".equals(shf) || shf.equalsIgnoreCase(m.getNamaShift());
            boolean matchSt = st == null || "Semua Status".equals(st) || st.equalsIgnoreCase(m.getStatusKehadiran());
            return matchKw && matchLok && matchShf && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML private void handlePrevDay() { dpTanggal.setValue((dpTanggal.getValue() != null ? dpTanggal.getValue() : LocalDate.now()).minusDays(1)); }
    @FXML private void handleNextDay() { dpTanggal.setValue((dpTanggal.getValue() != null ? dpTanggal.getValue() : LocalDate.now()).plusDays(1)); }

    @FXML
    private void handleReset() {
        txtSearch.clear();
        cbLokasi.getSelectionModel().selectFirst();
        cbShift.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleTambah() {
        NavigationManager.getInstance().navigate("absensi",
                "/com/mycompany/simasec/views/operasional/TambahAbsensi.fxml",
                "Operasional", "Absensi", "Input Absensi", null);
    }

    private void bukaDetail(AbsensiModel m) {
        NavigationManager.getInstance().<DetailAbsensiController>navigate("absensi",
                "/com/mycompany/simasec/views/operasional/DetailAbsensi.fxml",
                "Operasional", "Absensi", "Detail Absensi", c -> c.isiDetail(m));
    }

    private void bukaEdit(AbsensiModel m) {
        NavigationManager.getInstance().<TambahAbsensiController>navigate("absensi",
                "/com/mycompany/simasec/views/operasional/TambahAbsensi.fxml",
                "Operasional", "Absensi", "Edit Absensi", c -> c.isiUntukEdit(m));
    }

    private void hapusData(AbsensiModel m) {
        if (!ConfirmDialog.confirm(tableView.getScene().getWindow(), "Hapus Absensi",
                "Yakin ingin menghapus catatan absensi " + m.getNamaSecurity() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteAbsensi(m.getIdAbsensi()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::loadData, err -> ConfirmDialog.error(tableView.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }
}
