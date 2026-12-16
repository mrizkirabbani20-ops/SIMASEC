package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.PengajuanIzinModel;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.JasperReportUtil;
import java.time.LocalDate;
import java.time.YearMonth;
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

public class LaporanPengajuanIzinController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private ComboBox<LaporanPenempatanController.PeriodeOption> cbPeriode;
    @FXML private ComboBox<String> cbJenis, cbStatus;
    @FXML private TableView<PengajuanIzinModel> tableView;
    @FXML private TableColumn<PengajuanIzinModel, String> colNo, colNama, colJenis, colMulai, colSelesai, colStatus;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<PengajuanIzinModel> pagination = new PaginationComponent<>();
    private List<PengajuanIzinModel> masterList = new ArrayList<>();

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

        List<LaporanPenempatanController.PeriodeOption> periodes = new ArrayList<>();
        periodes.add(new LaporanPenempatanController.PeriodeOption(null, "Semua Periode"));
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            YearMonth ym = now.minusMonths(i);
            String label = ym.atDay(1).format(DateUtil.FMT_MONTH_YEAR);
            label = Character.toUpperCase(label.charAt(0)) + label.substring(1);
            periodes.add(new LaporanPenempatanController.PeriodeOption(ym, label));
        }
        cbPeriode.setItems(FXCollections.observableArrayList(periodes));
        cbPeriode.getSelectionModel().selectFirst();

        cbJenis.setItems(FXCollections.observableArrayList(
                "Semua",
                "Izin Sakit",
                "Izin Keperluan Keluarga",
                "Izin Urusan Pribadi",
                "Izin Tugas / Pelatihan",
                "Izin Tinjau Lokasi",
                "Izin Lainnya"));
        cbJenis.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Semua", "Disetujui", "Diproses", "Ditolak"));
        cbStatus.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaSecurity"));
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenisPengajuan"));
        colMulai.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalMulai())));
        colMulai.setCellFactory(TableCellHelper.monoCell());
        colSelesai.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatShort(c.getValue().getTanggalSelesai())));
        colSelesai.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisplayStatus()));
        colStatus.setCellFactory(TableCellHelper.badgeCell());

        tableView.setPlaceholder(new Label("Tidak ada data pengajuan izin."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        cbPeriode.valueProperty().addListener((o, a, b) -> applyFilter());
        cbJenis.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());

        AsyncUtil.runAsync(repo::findAllPengajuanIzin, list -> {
            masterList = list;
            applyFilter();
        }, err -> {
        });
    }

    private void applyFilter() {
        LaporanPenempatanController.PeriodeOption pr = cbPeriode.getValue();
        String jn = cbJenis.getValue();
        String st = cbStatus.getValue();
        List<PengajuanIzinModel> filtered = masterList.stream().filter(m -> {
            boolean matchPr = true;
            if (pr != null && pr.ym != null && m.getTanggalMulai() != null) {
                LocalDate pStart = pr.ym.atDay(1);
                LocalDate pEnd = pr.ym.atEndOfMonth();
                matchPr = !m.getTanggalMulai().isAfter(pEnd)
                        && (m.getTanggalSelesai() == null || !m.getTanggalSelesai().isBefore(pStart));
            }
            boolean matchJn = jn == null || "Semua".equals(jn) || jn.equalsIgnoreCase(m.getJenisPengajuan());
            boolean matchSt = st == null || "Semua".equals(st) || st.equalsIgnoreCase(m.getDisplayStatus());
            return matchPr && matchJn && matchSt;
        }).collect(Collectors.toList());
        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        cbPeriode.getSelectionModel().selectFirst();
        cbJenis.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleExportPdf() {
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanPengajuanIzin.jrxml",
                "Laporan Pengajuan Izin",
                "Rekapitulasi pengajuan dan status persetujuan izin personel security",
                "Laporan_Pengajuan_Izin",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanPengajuanIzin.jrxml",
                "Laporan Pengajuan Izin",
                "Rekapitulasi pengajuan dan status persetujuan izin personel security",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }
}
