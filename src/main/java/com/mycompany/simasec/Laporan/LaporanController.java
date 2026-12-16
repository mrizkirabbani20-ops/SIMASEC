package com.mycompany.simasec.Laporan;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Koneksi.DatabaseConnection;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class LaporanController {

    @FXML private ComboBox<PeriodeItem> cbPeriode;
    @FXML private Label lblTotalSecurity, lblKehadiran, lblIzin, lblKontrak, lblPeriodeSub;
    @FXML private StackPane icoSec, icoAbs, icoPnp, icoJdw, icoCut, icoDok, icoKinerja;

    @FXML
    private void initialize() {
        icoSec.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 20, "#006D3D"));
        icoAbs.getChildren().setAll(IconHelper.icon(IconHelper.FACT_CHECK, 20, "#325F9E"));
        icoPnp.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 20, "#BC140D"));
        icoJdw.getChildren().setAll(IconHelper.icon(IconHelper.CALENDAR, 20, "#325F9E"));
        icoCut.getChildren().setAll(IconHelper.icon(IconHelper.EVENT_BUSY, 20, "#9A4600"));
        icoDok.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#0F2747"));
        icoKinerja.getChildren().setAll(IconHelper.icon(IconHelper.BAR_CHART, 22, "#FFFFFF"));

        List<PeriodeItem> items = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            YearMonth ym = now.minusMonths(i);
            String label = ym.atDay(1).format(DateUtil.FMT_MONTH_YEAR);
            label = Character.toUpperCase(label.charAt(0)) + label.substring(1);
            items.add(new PeriodeItem(ym, label));
        }
        cbPeriode.setItems(FXCollections.observableArrayList(items));
        cbPeriode.getSelectionModel().selectFirst();
        cbPeriode.valueProperty().addListener((o, a, b) -> loadSummary());
        loadSummary();
    }

    private void loadSummary() {
        PeriodeItem p = cbPeriode.getValue();
        if (p == null) return;
        lblPeriodeSub.setText("Ringkasan performa operasional periode " + p.label);
        LocalDate start = p.ym.atDay(1);
        LocalDate end = p.ym.atEndOfMonth();

        AsyncUtil.runAsync(() -> {
            int[] counts = new int[4];
            try (Connection conn = DatabaseConnection.getConnection()) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM security");
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) counts[0] = rs.getInt(1);
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) AS total, "
                        + "SUM(CASE WHEN status_kehadiran IN ('Hadir','Terlambat') THEN 1 ELSE 0 END) AS hadir "
                        + "FROM absensi WHERE tanggal BETWEEN ? AND ?")) {
                    ps.setDate(1, Date.valueOf(start));
                    ps.setDate(2, Date.valueOf(end));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int tot = rs.getInt("total");
                            int had = rs.getInt("hadir");
                            counts[1] = tot > 0 ? (int) Math.round(had * 100.0 / tot) : 0;
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM pengajuan_izin WHERE tanggal_mulai <= ? AND tanggal_selesai >= ?")) {
                    ps.setDate(1, Date.valueOf(end));
                    ps.setDate(2, Date.valueOf(start));
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) counts[2] = rs.getInt(1); }
                }
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM kontrak WHERE status <> 'Berakhir' AND tanggal_mulai <= ? AND COALESCE(tanggal_selesai, '9999-12-31') >= ?")) {
                    ps.setDate(1, Date.valueOf(end));
                    ps.setDate(2, Date.valueOf(start));
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) counts[3] = rs.getInt(1); }
                }
            }
            return counts;
        }, counts -> {
            lblTotalSecurity.setText(String.valueOf(counts[0]));
            lblKehadiran.setText(counts[1] + "%");
            lblIzin.setText(String.valueOf(counts[2]));
            lblKontrak.setText(String.valueOf(counts[3]));
        }, err -> {
        });
    }

    @FXML private void bukaLaporanSecurity() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/LaporanDataSecurity.fxml",
                "Laporan", "Pusat Laporan", "Laporan Data Security", null);
    }
    @FXML private void bukaLaporanAbsensi() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/LaporanAbsensi.fxml",
                "Laporan", "Pusat Laporan", "Laporan Absensi", null);
    }
    @FXML private void bukaLaporanPenempatan() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/LaporanPenempatan.fxml",
                "Laporan", "Pusat Laporan", "Laporan Penempatan", null);
    }
    @FXML private void bukaLaporanJadwal() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/LaporanJadwal.fxml",
                "Laporan", "Pusat Laporan", "Laporan Jadwal", null);
    }
    @FXML private void bukaLaporanPengajuanIzin() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/LaporanPengajuanIzin.fxml",
                "Laporan", "Pusat Laporan", "Laporan Pengajuan Izin", null);
    }
    @FXML private void bukaLaporanDokumen() {
        NavigationManager.getInstance().navigate("laporan", "/com/mycompany/simasec/views/laporan/LaporanDokumen.fxml",
                "Laporan", "Pusat Laporan", "Laporan Dokumen", null);
    }
    @FXML private void bukaLaporanKinerja() {
        PeriodeItem p = cbPeriode.getValue();
        NavigationManager.getInstance().<LaporanKinerjaController>navigate("laporan",
                "/com/mycompany/simasec/views/laporan/LaporanKinerja.fxml",
                "Laporan", "Pusat Laporan", "Laporan Kinerja Bulanan",
                c -> { if (p != null) c.isiPeriode(p.ym); });
    }

    public static class PeriodeItem {
        public final YearMonth ym;
        public final String label;
        public PeriodeItem(YearMonth ym, String label) { this.ym = ym; this.label = label; }
        @Override public String toString() { return label; }
    }
}
