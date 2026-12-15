package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.PaginationComponent;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.JasperReportUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

public class LaporanKinerjaController {

    @FXML private Button btnKembali, btnCetak, btnPdf;
    @FXML private StackPane icoKpiPersonel, icoKpiHadir, icoKpiTerlambat, icoKpiAlpa;
    @FXML private Label lblPersonel, lblHadir, lblHadirPct, lblTerlambat, lblTerlambatPct, lblAlpa, lblAlpaPct;
    @FXML private ComboBox<LaporanController.PeriodeItem> cbPeriode;
    @FXML private ComboBox<String> cbClient, cbLokasi, cbSecurity;
    @FXML private TableView<KinerjaRow> tableView;
    @FXML private TableColumn<KinerjaRow, String> colNo, colNama, colPersen;
    @FXML private TableColumn<KinerjaRow, Integer> colHariKerja, colHadir, colTerlambat, colIzin, colAlpa;
    @FXML private StackPane paginationHost;

    private final PaginationComponent<KinerjaRow> pagination = new PaginationComponent<>();
    private List<KinerjaRow> masterRows = new ArrayList<>();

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
        icoKpiPersonel.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#001B3D"));
        icoKpiHadir.getChildren().setAll(IconHelper.icon(IconHelper.CHECK_CIRCLE, 18, "#00210F"));
        icoKpiTerlambat.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 18, "#321200"));
        icoKpiAlpa.getChildren().setAll(IconHelper.icon(IconHelper.BLOCK, 18, "#410000"));

        List<LaporanController.PeriodeItem> items = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            YearMonth ym = now.minusMonths(i);
            String label = ym.atDay(1).format(DateUtil.FMT_MONTH_YEAR);
            label = Character.toUpperCase(label.charAt(0)) + label.substring(1);
            items.add(new LaporanController.PeriodeItem(ym, label));
        }
        cbPeriode.setItems(FXCollections.observableArrayList(items));
        cbPeriode.getSelectionModel().selectFirst();

        cbClient.setItems(FXCollections.observableArrayList("Semua"));
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.setItems(FXCollections.observableArrayList("Semua"));
        cbLokasi.getSelectionModel().selectFirst();
        cbSecurity.setItems(FXCollections.observableArrayList("Semua"));
        cbSecurity.getSelectionModel().selectFirst();

        colNo.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(tableView.getItems().indexOf(c.getValue()) + 1)));
        colNo.setCellFactory(TableCellHelper.monoCell());
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colHariKerja.setCellValueFactory(new PropertyValueFactory<>("hariKerja"));
        colHadir.setCellValueFactory(new PropertyValueFactory<>("hadir"));
        colTerlambat.setCellValueFactory(new PropertyValueFactory<>("terlambat"));
        colIzin.setCellValueFactory(new PropertyValueFactory<>("izin"));
        colAlpa.setCellValueFactory(new PropertyValueFactory<>("alpa"));
        colPersen.setCellValueFactory(new PropertyValueFactory<>("persenText"));
        colPersen.setCellFactory(TableCellHelper.badgeCell());

        tableView.setPlaceholder(new Label("Belum ada data rekap kinerja pada periode ini."));
        pagination.bindAutoFit(tableView);
        paginationHost.getChildren().setAll(pagination);

        cbPeriode.valueProperty().addListener((o, a, b) -> loadData());
        cbClient.valueProperty().addListener((o, a, b) -> applyFilter());
        cbLokasi.valueProperty().addListener((o, a, b) -> applyFilter());
        cbSecurity.valueProperty().addListener((o, a, b) -> applyFilter());
        loadData();
    }

    public void isiPeriode(YearMonth ym) {
        for (LaporanController.PeriodeItem item : cbPeriode.getItems()) {
            if (item.ym.equals(ym)) {
                cbPeriode.setValue(item);
                loadData();
                break;
            }
        }
    }

    @FXML
    private void loadData() {
        LaporanController.PeriodeItem p = cbPeriode.getValue();
        if (p == null) return;
        LocalDate start = p.ym.atDay(1);
        LocalDate end = p.ym.atEndOfMonth();

        AsyncUtil.runAsync(() -> {
            List<KinerjaRow> rows = new ArrayList<>();
            String sql = "SELECT s.nik, s.nama_lengkap, "
                    + "(SELECT c.nama_client FROM penempatan p JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                    + " LEFT JOIN client c ON c.kode_client = l.kode_client "
                    + " WHERE p.nik = s.nik AND p.status = 'Aktif' ORDER BY p.tanggal_mulai DESC LIMIT 1) AS nama_client, "
                    + "(SELECT l.nama_lokasi FROM penempatan p JOIN lokasi l ON l.kode_lokasi = p.kode_lokasi "
                    + " WHERE p.nik = s.nik AND p.status = 'Aktif' ORDER BY p.tanggal_mulai DESC LIMIT 1) AS nama_lokasi, "
                    + "SUM(CASE WHEN a.status_kehadiran = 'Hadir' THEN 1 ELSE 0 END) AS j_hadir, "
                    + "SUM(CASE WHEN a.status_kehadiran = 'Terlambat' THEN 1 ELSE 0 END) AS j_telat, "
                    + "SUM(CASE WHEN a.status_kehadiran IN ('Izin','Sakit') THEN 1 ELSE 0 END) AS j_izin, "
                    + "SUM(CASE WHEN a.status_kehadiran IN ('Alpa','Alpha') THEN 1 ELSE 0 END) AS j_alpa "
                    + "FROM security s "
                    + "LEFT JOIN absensi a ON a.nik = s.nik AND a.tanggal BETWEEN ? AND ? "
                    + "WHERE s.status = 'Aktif' "
                    + "GROUP BY s.nik, s.nama_lengkap ORDER BY s.nama_lengkap ASC";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(start));
                ps.setDate(2, Date.valueOf(end));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int h = rs.getInt("j_hadir");
                        int t = rs.getInt("j_telat");
                        int i = rs.getInt("j_izin");
                        int a = rs.getInt("j_alpa");
                        int total = h + t + i + a;
                        double pct = total > 0 ? (h * 100.0 / total) : 0.0;
                        rows.add(new KinerjaRow(
                                rs.getString("nik"),
                                rs.getString("nama_lengkap"),
                                rs.getString("nama_client"),
                                rs.getString("nama_lokasi"),
                                total, h, t, i, a, pct));
                    }
                }
            }
            return rows;
        }, rows -> {
            masterRows = rows;
            List<String> clients = new ArrayList<>();
            clients.add("Semua");
            rows.stream().map(KinerjaRow::getClient).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(clients::add);
            cbClient.setItems(FXCollections.observableArrayList(clients));
            cbClient.getSelectionModel().selectFirst();

            List<String> loks = new ArrayList<>();
            loks.add("Semua");
            rows.stream().map(KinerjaRow::getLokasi).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(loks::add);
            cbLokasi.setItems(FXCollections.observableArrayList(loks));
            cbLokasi.getSelectionModel().selectFirst();

            List<String> secs = new ArrayList<>();
            secs.add("Semua");
            rows.stream().map(KinerjaRow::getNama).filter(s -> s != null && !s.isBlank()).distinct().sorted().forEach(secs::add);
            cbSecurity.setItems(FXCollections.observableArrayList(secs));
            cbSecurity.getSelectionModel().selectFirst();

            applyFilter();
        }, err -> {
        });
    }

    private void applyFilter() {
        String cl = cbClient.getValue();
        String lok = cbLokasi.getValue();
        String sec = cbSecurity.getValue();

        List<KinerjaRow> filtered = masterRows.stream().filter(r -> {
            boolean matchCl = cl == null || "Semua".equals(cl) || cl.equalsIgnoreCase(r.getClient());
            boolean matchLok = lok == null || "Semua".equals(lok) || lok.equalsIgnoreCase(r.getLokasi());
            boolean matchSec = sec == null || "Semua".equals(sec) || sec.equalsIgnoreCase(r.getNama());
            return matchCl && matchLok && matchSec;
        }).collect(Collectors.toList());

        lblPersonel.setText(String.valueOf(filtered.size()));
        int sumH = filtered.stream().mapToInt(KinerjaRow::getHadir).sum();
        int sumT = filtered.stream().mapToInt(KinerjaRow::getTerlambat).sum();
        int sumA = filtered.stream().mapToInt(KinerjaRow::getAlpa).sum();
        int sumAll = filtered.stream().mapToInt(KinerjaRow::getHariKerja).sum();
        double div = Math.max(1.0, sumAll);

        lblHadir.setText(String.valueOf(sumH));
        lblHadirPct.setText(sumAll > 0 ? Math.round(sumH * 100.0 / div) + "%" : "0%");
        lblTerlambat.setText(String.valueOf(sumT));
        lblTerlambatPct.setText(sumAll > 0 ? String.format("%.1f%%", sumT * 100.0 / div) : "0%");
        lblAlpa.setText(String.valueOf(sumA));
        lblAlpaPct.setText(sumAll > 0 ? String.format("%.1f%%", sumA * 100.0 / div) : "0%");

        pagination.setItems(filtered);
    }

    @FXML
    private void handleReset() {
        cbPeriode.getSelectionModel().selectFirst();
        cbClient.getSelectionModel().selectFirst();
        cbLokasi.getSelectionModel().selectFirst();
        cbSecurity.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleExportPdf() {
        String periode = cbPeriode.getValue() != null ? cbPeriode.getValue().label : "";
        JasperReportUtil.exportToPdf(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanKinerja.jrxml",
                "Laporan Kinerja & Rekap Bulanan",
                "Periode: " + periode,
                "Laporan_Kinerja_Bulanan",
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleCetak() {
        String periode = cbPeriode.getValue() != null ? cbPeriode.getValue().label : "";
        JasperReportUtil.previewReport(tableView, pagination.getAllItems(),
                "/com/mycompany/simasec/reports/LaporanKinerja.jrxml",
                "Laporan Kinerja & Rekap Bulanan",
                "Periode: " + periode,
                tableView.getScene().getWindow());
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/Laporan.fxml",
                "Laporan", "Pusat Laporan", null);
    }

    public static class KinerjaRow {
        private final String nik, nama, client, lokasi, persenText;
        private final int hariKerja, hadir, terlambat, izin, alpa;
        private final double persen;

        public KinerjaRow(String nik, String nama, String client, String lokasi,
                          int hariKerja, int hadir, int terlambat, int izin, int alpa, double persen) {
            this.nik = nik;
            this.nama = nama;
            this.client = client;
            this.lokasi = lokasi;
            this.hariKerja = hariKerja;
            this.hadir = hadir;
            this.terlambat = terlambat;
            this.izin = izin;
            this.alpa = alpa;
            this.persen = persen;
            this.persenText = String.format("%.0f%%", persen);
        }

        public String getNik() { return nik; }
        public String getNama() { return nama; }
        public String getClient() { return client; }
        public String getLokasi() { return lokasi; }
        public int getHariKerja() { return hariKerja; }
        public int getHadir() { return hadir; }
        public int getTerlambat() { return terlambat; }
        public int getIzin() { return izin; }
        public int getAlpa() { return alpa; }
        public double getPersen() { return persen; }
        public String getPersenText() { return persenText; }
    }
}
