package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.SecurityModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.JasperReportUtil;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;

public class LaporanDataSecurityController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private ComboBox<String> cbSecurity, cbJabatan, cbGender, cbLokasi, cbStatus;
    @FXML private TableView<SecurityModel> tableView;
    @FXML private TableColumn<SecurityModel, String> colNik, colNama, colJabatan, colGender, colLokasi, colStatus;
    @FXML private StackPane paginationHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private final PaginationComponent<SecurityModel> pagination = new PaginationComponent<>();
    private List<SecurityModel> masterList = new ArrayList<>();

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

        cbSecurity.setItems(FXCollections.observableArrayList("Semua"));
        cbSecurity.getSelectionModel().selectFirst();
        cbJabatan.setItems(FXCollections.observableArrayList("Semua"));
        cbJabatan.getSelectionModel().selectFirst();
        cbGender.setItems(FXCollections.observableArrayList("Semua", "Laki-Laki", "Perempuan"));
        cbGender.getSelectionModel().selectFirst();
        cbLokasi.setItems(FXCollections.observableArrayList("Semua"));
        cbLokasi.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Semua", "Aktif", "Izin", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();

        colNik.setCellValueFactory(new PropertyValueFactory<>("nik"));
        colNik.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaLengkap"));
        colJabatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaJabatan() != null ? c.getValue().getNamaJabatan() : "-"));
        colGender.setCellValueFactory(c -> new SimpleStringProperty(formatGender(c.getValue().getJenisKelamin())));
        colLokasi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLokasiPenempatan() != null ? c.getValue().getLokasiPenempatan() : "Belum Ditempatkan"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());

        tableView.setPlaceholder(new Label("Tidak ada data security."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        cbSecurity.valueProperty().addListener((o, a, b) -> applyFilter());
        cbJabatan.valueProperty().addListener((o, a, b) -> applyFilter());
        cbGender.valueProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());

        AsyncUtil.runAsync(repo::findAllSecurity, list -> {
            masterList = list;
            List<String> secs = new ArrayList<>();
            secs.add("Semua");
            list.stream().map(SecurityModel::getNamaLengkap).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(secs::add);
            cbSecurity.setItems(FXCollections.observableArrayList(secs));
            cbSecurity.getSelectionModel().selectFirst();

            List<String> jabs = new ArrayList<>();
            jabs.add("Semua");
            list.stream().map(SecurityModel::getNamaJabatan).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(jabs::add);
            cbJabatan.setItems(FXCollections.observableArrayList(jabs));
            cbJabatan.getSelectionModel().selectFirst();

            List<String> loks = new ArrayList<>();
            loks.add("Semua");
            list.stream().map(SecurityModel::getLokasiPenempatan).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> {
        });
    }

    private String formatGender(String g) {
        if (g == null || g.isBlank()) return "-";
        if ("L".equalsIgnoreCase(g.trim()) || "Laki-laki".equalsIgnoreCase(g.trim())) return "Laki-Laki";
        if ("P".equalsIgnoreCase(g.trim()) || "Perempuan".equalsIgnoreCase(g.trim())) return "Perempuan";
        return g;
    }

    private void applyFilter() {
        String sec = cbSecurity.getValue();
        String jab = cbJabatan.getValue();
        String gen = cbGender.getValue();
        String lok = cbLokasi.getValue();
        String st = cbStatus.getValue();

        List<SecurityModel> filtered = masterList.stream().filter(m -> {
            boolean matchSec = sec == null || "Semua".equals(sec) || sec.equalsIgnoreCase(m.getNamaLengkap());
            boolean matchJab = jab == null || "Semua".equals(jab) || jab.equalsIgnoreCase(m.getNamaJabatan());
            boolean matchGen = gen == null || "Semua".equals(gen) || gen.equalsIgnoreCase(formatGender(m.getJenisKelamin()));
            boolean matchLok = lok == null || "Semua".equals(lok) || lok.equalsIgnoreCase(m.getLokasiPenempatan());
            boolean matchSt = st == null || "Semua".equals(st) || st.equalsIgnoreCase(m.getStatus());
            return matchSec && matchJab && matchGen && matchLok && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        cbSecurity.getSelectionModel().selectFirst();
        cbJabatan.getSelectionModel().selectFirst();
        cbGender.getSelectionModel().selectFirst();
        cbLokasi.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleExportPdf() {
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanDataSecurity.jrxml",
                "Laporan Data Security",
                "Data seluruh personel security terdaftar berdasarkan jabatan, lokasi, dan status",
                "Laporan_Data_Security",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanDataSecurity.jrxml",
                "Laporan Data Security",
                "Data seluruh personel security terdaftar berdasarkan jabatan, lokasi, dan status",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }
}
