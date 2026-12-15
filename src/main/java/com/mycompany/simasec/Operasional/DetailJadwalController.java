package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.JadwalModel;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailJadwalController {

    private static final DateTimeFormatter FMT_FULL_DAY =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", DateUtil.LOCALE_ID);

    @FXML private Button btnKembali, btnHapus, btnEdit;
    @FXML private StackPane icoBox, badgeHost, icoShift, icoLokasi;
    @FXML private Label lblTanggalHeader, lblSubHeader, lblShiftHeader;
    @FXML private Label lblNamaShift, lblJamKerja, lblDurasi, lblNik;
    @FXML private Label lblLokasi, lblClient, lblCatatan;

    private final OperasionalRepository repo = new OperasionalRepository();
    private JadwalModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnHapus.setGraphic(IconHelper.icon(IconHelper.DELETE, 15, "#BA1A1A"));
        boolean canDelete = AuthorizationService.hasPermission(Permission.JADWAL_DELETE);
        btnHapus.setVisible(canDelete);
        btnHapus.setManaged(canDelete);
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.JADWAL_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoBox.getChildren().setAll(IconHelper.icon(IconHelper.CALENDAR, 28, "#FFFFFF"));
        icoShift.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 16, "#325F9E"));
        icoLokasi.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 16, "#325F9E"));
    }

    public void isiDetail(JadwalModel m) {
        this.current = m;
        if (m.getTanggal() != null) {
            String tgl = m.getTanggal().format(FMT_FULL_DAY);
            lblTanggalHeader.setText(Character.toUpperCase(tgl.charAt(0)) + tgl.substring(1));
        } else {
            lblTanggalHeader.setText("-");
        }
        lblSubHeader.setText(m.getNamaSecurity() + " (" + m.getNik() + ")");
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));
        String namaShift = m.getNamaShift() != null ? m.getNamaShift() : m.getKodeShift();
        lblShiftHeader.setText(namaShift != null ? namaShift : "-");

        lblNamaShift.setText(namaShift != null
                ? namaShift + (m.getKodeShift() != null ? " (" + m.getKodeShift() + ")" : "") : "-");
        lblJamKerja.setText(m.getJamKerja() != null ? m.getJamKerja() : "-");
        lblDurasi.setText("8 Jam");
        lblNik.setText(m.getNik() != null ? m.getNik() : "-");

        lblLokasi.setText((m.getNamaLokasi() != null ? m.getNamaLokasi() : "-")
                + (m.getKodeLokasi() != null ? " (" + m.getKodeLokasi() + ")" : ""));
        lblClient.setText(m.getNamaClient() != null ? m.getNamaClient() : "-");
        lblCatatan.setText(m.getCatatan() != null && !m.getCatatan().isBlank() ? m.getCatatan() : "-");
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("jadwal",
                "/com/mycompany/simasec/views/operasional/Jadwal.fxml",
                "Operasional", "Jadwal", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahJadwalController>navigate("jadwal",
                "/com/mycompany/simasec/views/operasional/TambahJadwal.fxml",
                "Operasional", "Jadwal", "Edit Jadwal", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblTanggalHeader.getScene().getWindow(), "Hapus Jadwal",
                "Yakin ingin menghapus jadwal ini?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteJadwal(current.getIdJadwal()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblTanggalHeader.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }
}
