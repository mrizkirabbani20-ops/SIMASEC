package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.JadwalModel;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.JasperReportUtil;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;

public class LaporanJadwalController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private ComboBox<String> cbClient, cbLokasi, cbShift;
    @FXML private TableView<JadwalModel> tableView;
    @FXML private TableColumn<JadwalModel, String> colTanggal, colNama, colLokasi, colShift, colJam;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<JadwalModel> pagination = new PaginationComponent<>();
    private List<JadwalModel> rawList = new ArrayList<>();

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

        dpMulai.setValue(LocalDate.now().withDayOfMonth(1));
        dpSelesai.setValue(LocalDate.now().plusDays(14));
        DateUtil.configurePicker(dpMulai, dpSelesai);

        cbClient.setItems(FXCollections.observableArrayList("Semua"));
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.setItems(FXCollections.observableArrayList("Semua"));
        cbLokasi.getSelectionModel().selectFirst();
        cbShift.setItems(FXCollections.observableArrayList("Semua"));
        cbShift.getSelectionModel().selectFirst();

        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatDate(c.getValue().getTanggal())));
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colLokasi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaLokasi() != null ? c.getValue().getNamaLokasi() : "-"));
        colShift.setCellValueFactory(c -> new SimpleStringProperty(resolveShiftLabel(c.getValue())));
        colShift.setCellFactory(TableCellHelper.badgeCell());
        colJam.setCellValueFactory(c -> new SimpleStringProperty(
                "Libur".equalsIgnoreCase(c.getValue().getStatus()) || c.getValue().getJamKerja() == null
                        ? "\u2014" : c.getValue().getJamKerja()));
        colJam.setCellFactory(TableCellHelper.monoCell());

        tableView.setPlaceholder(new Label("Tidak ada jadwal pada rentang tanggal ini."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        dpMulai.valueProperty().addListener((o, a, b) -> loadData());
        dpSelesai.valueProperty().addListener((o, a, b) -> loadData());
        cbClient.valueProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbShift.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    private String resolveShiftLabel(JadwalModel j) {
        if ("Libur".equalsIgnoreCase(j.getStatus())) return "Libur";
        if (j.getNamaShift() != null && !j.getNamaShift().isBlank()) return j.getNamaShift();
        return j.getKodeShift() != null ? j.getKodeShift() : "-";
    }

    private void loadData() {
        LocalDate start = dpMulai.getValue() != null ? dpMulai.getValue() : LocalDate.now().withDayOfMonth(1);
        LocalDate end = dpSelesai.getValue() != null ? dpSelesai.getValue() : LocalDate.now().plusDays(14);
        AsyncUtil.runAsync(() -> repo.findJadwalByRange(start, end), list -> {
            rawList = list;
            List<String> clients = new ArrayList<>();
            clients.add("Semua");
            list.stream().map(JadwalModel::getNamaClient).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(clients::add);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbClient.getSelectionModel().selectFirst();

            List<String> loks = new ArrayList<>();
            loks.add("Semua");
            list.stream().map(JadwalModel::getNamaLokasi).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            List<String> shifts = new ArrayList<>();
            shifts.add("Semua");
            list.stream().map(this::resolveShiftLabel).filter(s -> s != null && !s.isBlank() && !"-".equals(s)).distinct().sorted().forEach(shifts::add);
            cbShift.setItems(FXCollections.observableArrayList(shifts));
            cbShift.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> {
        });
    }

    private void applyFilter() {
        String cl = cbClient.getValue();
        String lok = cbLokasi.getValue();
        String sh = cbShift.getValue();
        List<JadwalModel> filtered = rawList.stream().filter(m -> {
            boolean matchCl = cl == null || "Semua".equals(cl) || cl.equalsIgnoreCase(m.getNamaClient());
            boolean matchLok = lok == null || "Semua".equals(lok) || lok.equalsIgnoreCase(m.getNamaLokasi());
            boolean matchSh = sh == null || "Semua".equals(sh) || sh.equalsIgnoreCase(resolveShiftLabel(m));
            return matchCl && matchLok && matchSh;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        dpMulai.setValue(LocalDate.now().withDayOfMonth(1));
        dpSelesai.setValue(LocalDate.now().plusDays(14));
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.getSelectionModel().selectFirst();
        cbShift.getSelectionModel().selectFirst();
        loadData();
    }

    @FXML
    private void handleExportPdf() {
        String periode = DateUtil.formatShort(dpMulai.getValue()) + " s/d " + DateUtil.formatShort(dpSelesai.getValue());
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanJadwal.jrxml",
                "Laporan Jadwal Security",
                "Periode: " + periode,
                "Laporan_Jadwal",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        String periode = DateUtil.formatShort(dpMulai.getValue()) + " s/d " + DateUtil.formatShort(dpSelesai.getValue());
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanJadwal.jrxml",
                "Laporan Jadwal Security",
                "Periode: " + periode,
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }
}
