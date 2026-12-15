package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.KontrakModel;
import com.mycompany.simasec.Model.SertifikasiModel;
import com.mycompany.simasec.Repository.DokumenRepository;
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

public class LaporanDokumenController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private StackPane icoKpiTotal, icoKpiAktif, icoKpiSegera, icoKpiExpired;
    @FXML private Label lblTotal, lblAktif, lblSegera, lblExpired;
    @FXML private ComboBox<String> cbKategori, cbStatus;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private TableView<DokumenRow> tableView;
    @FXML private TableColumn<DokumenRow, String> colNo, colNama, colKategori, colDetail, colBerlaku, colStatus;
    @FXML private StackPane paginationHost;

    private final DokumenRepository repo = new DokumenRepository();
    private final PaginationComponent<DokumenRow> pagination = new PaginationComponent<>();
    private final List<DokumenRow> masterList = new ArrayList<>();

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
        icoKpiTotal.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 18, "#001B3D"));
        icoKpiAktif.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiSegera.getChildren().setAll(IconHelper.icon(IconHelper.WARNING, 18, "#321200"));
        icoKpiExpired.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));

        cbKategori.setItems(FXCollections.observableArrayList("Semua", "Sertifikasi", "Kontrak"));
        cbKategori.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Semua", "Aktif", "Segera Berakhir", "Berakhir"));
        cbStatus.getSelectionModel().selectFirst();
        DateUtil.configurePicker(dpMulai, dpSelesai);

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colKategori.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        colDetail.setCellValueFactory(new PropertyValueFactory<>("detail"));
        colBerlaku.setCellValueFactory(new PropertyValueFactory<>("berlaku"));
        colBerlaku.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(TableCellHelper.badgeCell());

        tableView.setPlaceholder(new Label("Tidak ada dokumen."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        cbKategori.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());
        dpMulai.valueProperty().addListener((o, a, b) -> applyFilter());
        dpSelesai.valueProperty().addListener((o, a, b) -> applyFilter());

        AsyncUtil.runAsync(() -> new Object[]{repo.findAllSertifikasi(), repo.findAllKontrak()}, res -> {
            @SuppressWarnings("unchecked") List<SertifikasiModel> serts = (List<SertifikasiModel>) res[0];
            @SuppressWarnings("unchecked") List<KontrakModel> konts = (List<KontrakModel>) res[1];
            masterList.clear();
            for (SertifikasiModel s : serts) {
                masterList.add(new DokumenRow("Sertifikasi", s.getNamaSecurity(),
                        s.getJenisSertifikasi(), DateUtil.formatShort(s.getTanggalBerlaku()),
                        s.getTanggalBerlaku(), s.getComputedStatus()));
            }
            for (KontrakModel k : konts) {
                masterList.add(new DokumenRow("Kontrak", k.getNamaSecurity(),
                        k.getNomorKontrak(),
                        k.getTanggalSelesai() != null ? DateUtil.formatShort(k.getTanggalSelesai()) : "Tetap",
                        k.getTanggalSelesai(), k.getComputedStatus()));
            }
            lblTotal.setText(String.valueOf(masterList.size()));
            lblAktif.setText(String.valueOf(masterList.stream().filter(d -> "Aktif".equals(d.getStatus())).count()));
            lblSegera.setText(String.valueOf(masterList.stream().filter(d -> d.getStatus().startsWith("Segera")).count()));
            lblExpired.setText(String.valueOf(masterList.stream().filter(d -> "Expired".equals(d.getStatus()) || "Berakhir".equals(d.getStatus())).count()));
            applyFilter();
        }, err -> {
        });
    }

    private void applyFilter() {
        String kat = cbKategori.getValue();
        String st = cbStatus.getValue();
        LocalDate start = dpMulai.getValue();
        LocalDate end = dpSelesai.getValue();

        List<DokumenRow> filtered = masterList.stream().filter(m -> {
            boolean matchKat = kat == null || "Semua".equals(kat) || kat.equalsIgnoreCase(m.getKategori());
            boolean matchSt = st == null || "Semua".equals(st) || st.equalsIgnoreCase(m.getStatus());
            boolean matchDate = true;
            if (start != null && m.berlakuDate != null && m.berlakuDate.isBefore(start)) matchDate = false;
            if (end != null && m.berlakuDate != null && m.berlakuDate.isAfter(end)) matchDate = false;
            return matchKat && matchSt && matchDate;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        cbKategori.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
        dpMulai.setValue(null);
        dpSelesai.setValue(null);
    }

    @FXML
    private void handleExportPdf() {
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanDokumen.jrxml",
                "Laporan Dokumen Security",
                "Data seluruh sertifikasi kompetensi dan kontrak kerja personel security",
                "Laporan_Dokumen",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanDokumen.jrxml",
                "Laporan Dokumen Security",
                "Data seluruh sertifikasi kompetensi dan kontrak kerja personel security",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }

    public static class DokumenRow {
        private final String kategori, namaSecurity, detail, berlaku, status;
        private final LocalDate berlakuDate;

        public DokumenRow(String kategori, String namaSecurity, String detail, String berlaku, LocalDate berlakuDate, String status) {
            this.kategori = kategori;
            this.namaSecurity = namaSecurity;
            this.detail = detail;
            this.berlaku = berlaku;
            this.berlakuDate = berlakuDate;
            this.status = status;
        }

        public String getKategori() { return kategori; }
        public String getNamaSecurity() { return namaSecurity; }
        public String getDetail() { return detail; }
        public String getBerlaku() { return berlaku; }
        public String getStatus() { return status; }
    }
}
