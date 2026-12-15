package com.mycompany.simasec.Dokumen;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.SertifikasiModel;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import java.io.File;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailSertifikasiController {

    @FXML private Label lblJenis, lblNomor, lblBerlakuHeader, lblSecurity, lblIdSecurity, lblNik, lblJabatan, lblPenempatan, lblJenisDetail, lblNomorDetail, lblTerbit, lblBerlaku, lblInstansi, lblFile, lblFileMeta;
    @FXML private StackPane badgeHost, icoHeader, icoSecurity, icoSertifikat, icoLampiran;
    @FXML private Button btnKembali, btnHapus, btnEdit, btnBukaFile;

    private final DokumenRepository repo = new DokumenRepository();
    private SertifikasiModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnHapus.setGraphic(IconHelper.icon(IconHelper.DELETE, 15, "#DC2626"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.SERTIFIKASI_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        btnBukaFile.setGraphic(IconHelper.icon(IconHelper.VISIBILITY, 15, "#111C2D"));
        icoHeader.getChildren().setAll(IconHelper.icon(IconHelper.AWARD, 28, "#FFFFFF"));
        icoSecurity.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 16, "#325F9E"));
        icoSertifikat.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 16, "#325F9E"));
        icoLampiran.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#325F9E"));
    }

    public void isiDetail(SertifikasiModel m) {
        this.current = m;
        lblJenis.setText(m.getJenisSertifikasi() != null ? m.getJenisSertifikasi() : "-");
        lblNomor.setText("Sertifikat Kompetensi Security \u2022 Nomor: " + (m.getNomorSertifikat() != null ? m.getNomorSertifikat() : "-"));
        badgeHost.getChildren().setAll(StatusBadge.create(m.getComputedStatus()));
        lblBerlakuHeader.setText(DateUtil.formatDate(m.getTanggalBerlaku()));

        lblSecurity.setText(m.getNamaSecurity() != null ? m.getNamaSecurity() : "-");
        lblIdSecurity.setText(m.getNik() != null ? m.getNik() : "-");
        lblNik.setText(m.getNik() != null ? m.getNik() : "-");
        lblJabatan.setText(m.getNamaJabatan() != null && !m.getNamaJabatan().isBlank() ? m.getNamaJabatan() : "Security");
        lblPenempatan.setText(m.getNamaLokasi() != null && !m.getNamaLokasi().isBlank() ? m.getNamaLokasi() : "-");

        lblJenisDetail.setText(m.getJenisSertifikasi() != null ? m.getJenisSertifikasi() : "-");
        lblNomorDetail.setText(m.getNomorSertifikat() != null ? m.getNomorSertifikat() : "-");
        lblTerbit.setText(DateUtil.formatDate(m.getTanggalTerbit()));
        lblBerlaku.setText(DateUtil.formatDate(m.getTanggalBerlaku()));
        lblInstansi.setText(m.getInstansiPenerbit() != null ? m.getInstansiPenerbit() : "-");

        boolean hasFile = m.getFileSertifikat() != null && !m.getFileSertifikat().isBlank();
        if (hasFile) {
            File f = new File(m.getFileSertifikat());
            lblFile.setText(f.getName());
            lblFileMeta.setText(f.exists() ? Math.max(1, f.length() / 1024) + " KB" : "File terlampir");
        } else {
            lblFile.setText("Tidak ada file");
            lblFileMeta.setText("Tidak ada file terlampir");
        }
        btnBukaFile.setVisible(hasFile);
        btnBukaFile.setManaged(hasFile);
    }

    @FXML
    private void handleBukaFile() {
        if (current == null || current.getFileSertifikat() == null) return;
        try {
            FileUploadUtil.openExternalFile(current.getFileSertifikat());
        } catch (Exception e) {
            ConfirmDialog.error(lblJenis.getScene().getWindow(), "Gagal Membuka File", e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahSertifikasiController>navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/TambahSertifikasi.fxml",
                "Dokumen", "Sertifikasi", "Edit Sertifikasi", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblJenis.getScene().getWindow(), "Hapus Sertifikasi",
                "Yakin ingin menghapus sertifikat " + current.getNomorSertifikat() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteSertifikasi(current.getIdSertifikasi()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblJenis.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("sertifikasi",
                "/com/mycompany/simasec/views/dokumen/Sertifikasi.fxml",
                "Dokumen", "Sertifikasi", null);
    }
}
