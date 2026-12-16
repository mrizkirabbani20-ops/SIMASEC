package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.PengajuanIzinModel;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import java.io.File;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailPengajuanIzinController {

    @FXML private Label lblSecurity, lblNik, lblJabatan, lblNomor, lblJenis, lblMulai, lblSelesai, lblLamaHeader, lblLama, lblLokasi, lblAlasan, lblFile, lblFileMeta;
    @FXML private StackPane badgeHost, icoHeader, icoPersonel, icoPeriode, icoLampiran;
    @FXML private Button btnKembali, btnEdit, btnSetujui, btnTolak, btnBukaFile;

    private final OperasionalRepository repo = new OperasionalRepository();
    private PengajuanIzinModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#111C2D"));
        btnTolak.setGraphic(IconHelper.icon(IconHelper.BLOCK, 15, "#DC2626"));
        btnSetujui.setGraphic(IconHelper.icon(IconHelper.CHECK_CIRCLE, 15, "#FFFFFF"));
        btnBukaFile.setGraphic(IconHelper.icon(IconHelper.VISIBILITY, 15, "#111C2D"));
        icoHeader.getChildren().setAll(IconHelper.icon(IconHelper.EVENT_BUSY, 28, "#FFFFFF"));
        icoPersonel.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 16, "#325F9E"));
        icoPeriode.getChildren().setAll(IconHelper.icon(IconHelper.CALENDAR, 16, "#325F9E"));
        icoLampiran.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#325F9E"));
    }

    public void isiDetail(PengajuanIzinModel m) {
        this.current = m;
        lblSecurity.setText(m.getNamaSecurity() != null ? m.getNamaSecurity() : "-");
        lblNik.setText(m.getNik() != null ? m.getNik() : "-");
        lblJabatan.setText(m.getNamaJabatan() != null && !m.getNamaJabatan().isBlank() ? m.getNamaJabatan() : "Security");
        lblNomor.setText("Nomor: " + m.getNomorPengajuan() + " \u2022 " + (m.getNamaSecurity() != null ? m.getNamaSecurity() : "-") + " (" + m.getNik() + ")");
        badgeHost.getChildren().setAll(StatusBadge.create(m.getDisplayStatus()));
        lblJenis.setText(m.getJenisPengajuan() != null ? m.getJenisPengajuan() : "-");
        lblMulai.setText(DateUtil.formatDate(m.getTanggalMulai()));
        lblSelesai.setText(DateUtil.formatDate(m.getTanggalSelesai()));
        lblLamaHeader.setText(m.getLamaIzin() + " Hari");
        lblLama.setText(m.getLamaIzin() + " Hari Kalender");
        lblLokasi.setText(m.getNamaLokasi() != null && !m.getNamaLokasi().isBlank() ? m.getNamaLokasi() : "-");
        lblAlasan.setText(m.getAlasan() != null ? m.getAlasan() : "-");

        boolean hasFile = m.getFilePengajuan() != null && !m.getFilePengajuan().isBlank();
        if (hasFile) {
            File f = new File(m.getFilePengajuan());
            lblFile.setText(f.getName());
            String sizeText = f.exists() ? Math.max(1, f.length() / 1024) + " KB" : "Dokumen terlampir";
            lblFileMeta.setText(sizeText);
        } else {
            lblFile.setText("Tidak ada lampiran");
            lblFileMeta.setText("Tidak ada dokumen terlampir");
        }
        btnBukaFile.setVisible(hasFile);
        btnBukaFile.setManaged(hasFile);

        boolean canEdit = AuthorizationService.hasPermission(Permission.LEAVE_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);

        boolean pending = "Pending".equalsIgnoreCase(m.getStatusPengajuan());
        boolean canApprove = AuthorizationService.hasPermission(Permission.LEAVE_APPROVE);
        btnSetujui.setVisible(pending && canApprove);
        btnSetujui.setManaged(pending && canApprove);
        btnTolak.setVisible(pending && canApprove);
        btnTolak.setManaged(pending && canApprove);
    }

    @FXML
    private void handleSetujui() {
        ubahStatus("Disetujui");
    }

    @FXML
    private void handleTolak() {
        ubahStatus("Ditolak");
    }

    private void ubahStatus(String status) {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblSecurity.getScene().getWindow(), "Konfirmasi",
                "Ubah status pengajuan " + current.getNomorPengajuan() + " menjadi " + status + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.updateStatusPengajuanIzin(current.getNomorPengajuan(), status); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            ConfirmDialog.info(lblSecurity.getScene().getWindow(), "Berhasil", "Status pengajuan diperbarui menjadi " + status + ".");
            handleKembali();
        }, err -> ConfirmDialog.error(lblSecurity.getScene().getWindow(), "Gagal", err.getMessage()));
    }

    @FXML
    private void handleBukaFile() {
        if (current == null || current.getFilePengajuan() == null) return;
        try {
            FileUploadUtil.openExternalFile(current.getFilePengajuan());
        } catch (Exception e) {
            ConfirmDialog.error(lblSecurity.getScene().getWindow(), "Gagal Membuka File", e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahPengajuanIzinController>navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/TambahPengajuanIzin.fxml",
                "Operasional", "Pengajuan Izin", "Edit Pengajuan", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("pengajuan-izin",
                "/com/mycompany/simasec/views/operasional/PengajuanIzin.fxml",
                "Operasional", "Pengajuan Izin", null);
    }
}
