package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.AbsensiModel;
import com.mycompany.simasec.Utils.DateUtil;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailAbsensiController {

    private static final DateTimeFormatter FMT_FULL_DAY =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", DateUtil.LOCALE_ID);

    @FXML private Button btnKembali, btnEdit;
    @FXML private StackPane icoBox, badgeHost, icoPersonel, icoLog;
    @FXML private Label lblTanggalHeader, lblSubHeader, lblWaktuHeader;
    @FXML private Label lblNamaSecurity, lblIdSecurity, lblJabatan, lblNik;
    @FXML private Label lblMasuk, lblPulang, lblShift, lblDurasi, lblLokasi, lblClient, lblKeterangan;

    private AbsensiModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.ATTENDANCE_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoBox.getChildren().setAll(IconHelper.icon(IconHelper.FACT_CHECK, 28, "#FFFFFF"));
        icoPersonel.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 16, "#325F9E"));
        icoLog.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 16, "#325F9E"));
    }

    public void isiDetail(AbsensiModel m) {
        this.current = m;
        if (m.getTanggal() != null) {
            String tgl = m.getTanggal().format(FMT_FULL_DAY);
            lblTanggalHeader.setText(Character.toUpperCase(tgl.charAt(0)) + tgl.substring(1));
        } else {
            lblTanggalHeader.setText("-");
        }
        lblSubHeader.setText(m.getNamaSecurity() + " (" + m.getNik() + ")");
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatusKehadiran()));

        String jm = DateUtil.formatTime(m.getJamMasuk());
        String jp = DateUtil.formatTime(m.getJamPulang());
        lblWaktuHeader.setText((!"-".equals(jm) || !"-".equals(jp)) ? jm + " – " + jp : "-");

        lblNamaSecurity.setText(m.getNamaSecurity() != null ? m.getNamaSecurity() : "-");
        lblIdSecurity.setText(m.getNik() != null ? m.getNik() : "-");
        lblJabatan.setText(m.getNamaJabatan() != null ? m.getNamaJabatan() : "Security");
        lblNik.setText(m.getNik() != null ? m.getNik() : "-");

        lblMasuk.setText(!"-".equals(jm) ? jm + " WIB" : "-");
        lblPulang.setText(!"-".equals(jp) ? jp + " WIB" : "-");
        lblShift.setText(m.getNamaShift() != null ? m.getNamaShift() : "-");
        lblDurasi.setText(formatDuration(m.getJamMasuk(), m.getJamPulang()));

        lblLokasi.setText((m.getNamaLokasi() != null ? m.getNamaLokasi() : "-")
                + (m.getKodeLokasi() != null ? " (" + m.getKodeLokasi() + ")" : ""));
        lblClient.setText((m.getNamaClient() != null ? m.getNamaClient() : "-")
                + (m.getKodeClient() != null ? " (" + m.getKodeClient() + ")" : ""));
        lblKeterangan.setText(m.getKeterangan() != null && !m.getKeterangan().isBlank() ? m.getKeterangan() : "-");
    }

    private String formatDuration(LocalTime start, LocalTime end) {
        if (start == null || end == null) return "-";
        long mins = Duration.between(start, end).toMinutes();
        if (mins < 0) mins += 24 * 60;
        long h = mins / 60;
        long m = mins % 60;
        return m > 0 ? h + " Jam " + m + " Menit" : h + " Jam";
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("absensi",
                "/com/mycompany/simasec/views/operasional/Absensi.fxml",
                "Operasional", "Absensi", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahAbsensiController>navigate("absensi",
                "/com/mycompany/simasec/views/operasional/TambahAbsensi.fxml",
                "Operasional", "Absensi", "Edit Absensi", c -> c.isiUntukEdit(current));
    }
}
