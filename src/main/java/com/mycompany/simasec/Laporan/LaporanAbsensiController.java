package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.AbsensiModel;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.JasperReportUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import javafx.scene.layout.StackPane;

public class LaporanAbsensiController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private StackPane icoKpiTotal, icoKpiHadir, icoKpiTerlambat, icoKpiIzin, icoKpiAlpa;
    @FXML private Label lblTotal, lblHadir, lblTerlambat, lblIzin, lblAlpa;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private ComboBox<String> cbClient, cbLokasi, cbStatus;
    @FXML private TableView<RekapRow> tableView;
    @FXML private TableColumn<RekapRow, String> colNo, colNama, colLokasi, colHadir, colTerlambat, colIzin, colAlpa;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<RekapRow> pagination = new PaginationComponent<>();
    private List<AbsensiModel> rawList = new ArrayList<>();

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnPdf.setGraphic(IconHelper.icon(IconHelper.DESCRIPTION, 15, "#111C2D"));
        btnCetak.setGraphic(IconHelper.icon(IconHelper.PRINT, 15, "#FFFFFF"));
        boolean canExport = AuthorizationService.hasPermission(Permission.REPORT_EXPORT);
        btnPdf.setVisible(canExport);
        btnPdf.setManaged(canExport);
        boolean canPrint = AuthorizationService.hasPermission(Permission.REPORT_PRINT);
        btnCetak.setVisible(canPrint);
        btnCetak.setManaged(canPrint);
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#001B3D"));
        icoKpiHadir.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiTerlambat.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#321200"));
        icoKpiIzin.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 18, "#001B3D"));
        icoKpiAlpa.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));

        dpMulai.setValue(LocalDate.now().withDayOfMonth(1));
        dpSelesai.setValue(LocalDate.now());
        DateUtil.configurePicker(dpMulai, dpSelesai);

        cbClient.setItems(FXCollections.observableArrayList("Semua"));
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.setItems(FXCollections.observableArrayList("Semua"));
        cbLokasi.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Semua", "Hadir", "Terlambat", "Izin", "Sakit", "Alpha"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().namaSecurity));
        colLokasi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().namaLokasi));
        colHadir.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().hadir)));
        colHadir.setCellFactory(TableCellHelper.monoCell());
        colTerlambat.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().terlambat)));
        colTerlambat.setCellFactory(TableCellHelper.monoCell());
        colIzin.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().izin)));
        colIzin.setCellFactory(TableCellHelper.monoCell());
        colAlpa.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().alpa)));
        colAlpa.setCellFactory(TableCellHelper.monoCell());

        tableView.setPlaceholder(new Label("Tidak ada data absensi pada periode ini."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        dpMulai.valueProperty().addListener((o, a, b) -> loadData());
        dpSelesai.valueProperty().addListener((o, a, b) -> loadData());
        cbClient.valueProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private void loadData() {
        LocalDate start = dpMulai.getValue() != null ? dpMulai.getValue() : LocalDate.now().withDayOfMonth(1);
        LocalDate end = dpSelesai.getValue() != null ? dpSelesai.getValue() : LocalDate.now();
        AsyncUtil.runAsync(() -> repo.findAbsensiByRange(start, end), list -> {
            rawList = list;
            List<String> clients = new ArrayList<>();
            clients.add("Semua");
            list.stream().map(AbsensiModel::getNamaClient).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(clients::add);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbClient.getSelectionModel().selectFirst();

            List<String> loks = new ArrayList<>();
            loks.add("Semua");
            list.stream().map(AbsensiModel::getNamaLokasi).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> {
        });
    }

    private void applyFilter() {
        String cl = cbClient.getValue();
        String lok = cbLokasi.getValue();
        String st = cbStatus.getValue();

        List<AbsensiModel> filtered = rawList.stream().filter(a -> {
            boolean matchCl = cl == null || "Semua".equals(cl) || cl.equalsIgnoreCase(a.getNamaClient());
            boolean matchLok = lok == null || "Semua".equals(lok) || lok.equalsIgnoreCase(a.getNamaLokasi());
            boolean matchSt = st == null || "Semua".equals(st) || st.equalsIgnoreCase(a.getStatusKehadiran());
            return matchCl && matchLok && matchSt;
        }).collect(Collectors.toList());

        lblTotal.setText(String.valueOf(filtered.size()));
        lblHadir.setText(String.valueOf(filtered.stream().filter(a -> "Hadir".equalsIgnoreCase(a.getStatusKehadiran())).count()));
        lblTerlambat.setText(String.valueOf(filtered.stream().filter(a -> "Terlambat".equalsIgnoreCase(a.getStatusKehadiran())).count()));
        lblIzin.setText(String.valueOf(filtered.stream().filter(a -> "Izin".equalsIgnoreCase(a.getStatusKehadiran()) || "Sakit".equalsIgnoreCase(a.getStatusKehadiran())).count()));
        lblAlpa.setText(String.valueOf(filtered.stream().filter(a -> "Alpa".equalsIgnoreCase(a.getStatusKehadiran()) || "Alpha".equalsIgnoreCase(a.getStatusKehadiran())).count()));

        Map<String, RekapRow> grouped = new LinkedHashMap<>();
        for (AbsensiModel a : filtered) {
            String secName = a.getNamaSecurity() != null ? a.getNamaSecurity() : a.getNik();
            String lokName = a.getNamaLokasi() != null ? a.getNamaLokasi() : "-";
            String key = (a.getNik() != null ? a.getNik() : secName) + "|" + lokName;
            RekapRow row = grouped.computeIfAbsent(key, k -> new RekapRow(secName, lokName));
            String s = a.getStatusKehadiran() == null ? "" : a.getStatusKehadiran();
            if ("Hadir".equalsIgnoreCase(s)) row.hadir++;
            else if ("Terlambat".equalsIgnoreCase(s)) row.terlambat++;
            else if ("Izin".equalsIgnoreCase(s) || "Sakit".equalsIgnoreCase(s)) row.izin++;
            else if ("Alpa".equalsIgnoreCase(s) || "Alpha".equalsIgnoreCase(s)) row.alpa++;
        }
        pagination.setItems(new ArrayList<>(grouped.values()));
    }

    @FXML
    private void handleReset() {
        dpMulai.setValue(LocalDate.now().withDayOfMonth(1));
        dpSelesai.setValue(LocalDate.now());
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
        loadData();
    }

    @FXML
    private void handleExportPdf() {
        String periode = DateUtil.formatShort(dpMulai.getValue()) + " s/d " + DateUtil.formatShort(dpSelesai.getValue());
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanAbsensi.jrxml",
                "Laporan Absensi Security",
                "Periode: " + periode,
                "Laporan_Absensi",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        String periode = DateUtil.formatShort(dpMulai.getValue()) + " s/d " + DateUtil.formatShort(dpSelesai.getValue());
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanAbsensi.jrxml",
                "Laporan Absensi Security",
                "Periode: " + periode,
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }

    public static class RekapRow {
        public final String namaSecurity;
        public final String namaLokasi;
        public int hadir;
        public int terlambat;
        public int izin;
        public int alpa;

        public RekapRow(String namaSecurity, String namaLokasi) {
            this.namaSecurity = namaSecurity;
            this.namaLokasi = namaLokasi;
        }
    }
}
