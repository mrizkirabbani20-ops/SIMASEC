package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.JasperReportUtil;
import java.time.LocalDate;
import java.time.YearMonth;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

public class LaporanPenempatanController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private ComboBox<PeriodeOption> cbPeriode;
    @FXML private ComboBox<String> cbClient, cbLokasi, cbStatus;
    @FXML private TableView<RekapRow> tableView;
    @FXML private TableColumn<RekapRow, String> colClient, colLokasi, colJumlah, colStatus;
    @FXML private StackPane paginationHost;

    private final OperasionalRepository repo = new OperasionalRepository();
    private final PaginationComponent<RekapRow> pagination = new PaginationComponent<>();
    private List<PenempatanModel> masterList = new ArrayList<>();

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

        List<PeriodeOption> periodes = new ArrayList<>();
        periodes.add(new PeriodeOption(null, "Semua Periode"));
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            YearMonth ym = now.minusMonths(i);
            String label = ym.atDay(1).format(DateUtil.FMT_MONTH_YEAR);
            label = Character.toUpperCase(label.charAt(0)) + label.substring(1);
            periodes.add(new PeriodeOption(ym, label));
        }
        cbPeriode.setItems(FXCollections.observableArrayList(periodes));
        cbPeriode.getSelectionModel().selectFirst();

        cbClient.setItems(FXCollections.observableArrayList("Semua"));
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.setItems(FXCollections.observableArrayList("Semua"));
        cbLokasi.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Semua", "Aktif", "Hampir Berakhir", "Selesai", "Dibatalkan"));
        cbStatus.getSelectionModel().selectFirst();

        colClient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().client));
        colLokasi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().lokasi));
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().jumlah)));
        colJumlah.setCellFactory(TableCellHelper.monoCell());
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status));
        colStatus.setCellFactory(TableCellHelper.badgeCell());

        tableView.setPlaceholder(new Label("Tidak ada data penempatan."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        cbPeriode.valueProperty().addListener((o, a, b) -> applyFilter());
        cbClient.valueProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbStatus.valueProperty().addListener((o, a, b) -> applyFilter());

        AsyncUtil.runAsync(repo::findAllPenempatan, list -> {
            masterList = list;
            List<String> clients = new ArrayList<>();
            clients.add("Semua");
            list.stream().map(PenempatanModel::getNamaClient).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(clients::add);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbClient.getSelectionModel().selectFirst();

            List<String> loks = new ArrayList<>();
            loks.add("Semua");
            list.stream().map(PenempatanModel::getNamaLokasi).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> {
        });
    }

    private void applyFilter() {
        PeriodeOption pr = cbPeriode.getValue();
        String cl = cbClient.getValue();
        String lok = cbLokasi.getValue();
        String st = cbStatus.getValue();

        List<PenempatanModel> filtered = masterList.stream().filter(m -> {
            boolean matchPr = true;
            if (pr != null && pr.ym != null && m.getTanggalMulai() != null) {
                LocalDate pStart = pr.ym.atDay(1);
                LocalDate pEnd = pr.ym.atEndOfMonth();
                boolean startsBeforeEnd = !m.getTanggalMulai().isAfter(pEnd);
                boolean endsAfterStart = m.getTanggalSelesai() == null || !m.getTanggalSelesai().isBefore(pStart);
                matchPr = startsBeforeEnd && endsAfterStart;
            }
            boolean matchCl = cl == null || "Semua".equals(cl) || cl.equalsIgnoreCase(m.getNamaClient());
            boolean matchLok = lok == null || "Semua".equals(lok) || lok.equalsIgnoreCase(m.getNamaLokasi());
            boolean matchSt = st == null || "Semua".equals(st) || st.equalsIgnoreCase(m.getStatus());
            return matchPr && matchCl && matchLok && matchSt;
        }).collect(Collectors.toList());

        Map<String, RekapRow> grouped = new LinkedHashMap<>();
        for (PenempatanModel m : filtered) {
            String client = m.getNamaClient() != null ? m.getNamaClient() : "-";
            String lokasi = m.getNamaLokasi() != null ? m.getNamaLokasi() : "-";
            String status = m.getStatus() != null ? m.getStatus() : "-";
            String key = client + "|" + lokasi + "|" + status;
            RekapRow row = grouped.computeIfAbsent(key, k -> new RekapRow(client, lokasi, status));
            row.jumlah++;
        }
        pagination.setItems(new ArrayList<>(grouped.values()));
    }

    @FXML
    private void handleReset() {
        cbPeriode.getSelectionModel().selectFirst();
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.getSelectionModel().selectFirst();
        cbStatus.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleExportPdf() {
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanPenempatan.jrxml",
                "Laporan Penempatan Security",
                "Sebaran jumlah personel security per client dan lokasi penempatan",
                "Laporan_Penempatan",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanPenempatan.jrxml",
                "Laporan Penempatan Security",
                "Sebaran jumlah personel security per client dan lokasi penempatan",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }

    public static class PeriodeOption {
        public final YearMonth ym;
        public final String label;
        public PeriodeOption(YearMonth ym, String label) { this.ym = ym; this.label = label; }
        @Override public String toString() { return label; }
    }

    public static class RekapRow {
        public final String client;
        public final String lokasi;
        public final String status;
        public int jumlah;

        public RekapRow(String client, String lokasi, String status) {
            this.client = client;
            this.lokasi = lokasi;
            this.status = status;
        }
    }
}
