package com.mycompany.simasec.Dokumen;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.KontrakModel;
import com.mycompany.simasec.Repository.DokumenRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import com.mycompany.simasec.Utils.FileUploadUtil;
import java.io.File;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailKontrakController {

    @FXML private Label lblNomor, lblJenis, lblSisaHeader, lblSecurity, lblIdSecurity, lblNik, lblJabatan, lblPenempatan, lblClient, lblJenisDetail, lblMulai, lblSelesai, lblDurasi, lblSisa, lblKeterangan, lblFile, lblFileMeta;
    @FXML private StackPane badgeHost, icoHeader, icoSecurity, icoKontrak, icoLampiran;
    @FXML private Button btnKembali, btnHapus, btnEdit, btnBukaFile;

    private final DokumenRepository repo = new DokumenRepository();
    private KontrakModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnHapus.setGraphic(IconHelper.icon(IconHelper.DELETE, 15, "#DC2626"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.KONTRAK_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        btnBukaFile.setGraphic(IconHelper.icon(IconHelper.VISIBILITY, 15, "#111C2D"));
        icoHeader.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 28, "#FFFFFF"));
        icoSecurity.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 16, "#325F9E"));
        icoKontrak.getChildren().setAll(IconHelper.icon(IconHelper.VERIFIED, 16, "#325F9E"));
        icoLampiran.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 20, "#325F9E"));
    }

    public void isiDetail(KontrakModel m) {
        this.current = m;
        lblJenis.setText((m.getJenisKontrak() != null ? m.getJenisKontrak() : "-") + " \u2022 Nomor: " + (m.getNomorKontrak() != null ? m.getNomorKontrak() : "-"));
        badgeHost.getChildren().setAll(StatusBadge.create(m.getComputedStatus()));

        String sisaText;
        if (m.getTanggalSelesai() == null) {
            sisaText = "Tetap";
        } else {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), m.getTanggalSelesai());
            sisaText = days <= 0 ? "Berakhir" : days + " Hari";
        }
        lblSisaHeader.setText(sisaText);
        lblSisa.setText(sisaText);

        lblSecurity.setText(m.getNamaSecurity() != null ? m.getNamaSecurity() : "-");
        lblIdSecurity.setText(m.getNik() != null ? m.getNik() : "-");
        lblNik.setText(m.getNik() != null ? m.getNik() : "-");
        lblJabatan.setText(m.getNamaJabatan() != null && !m.getNamaJabatan().isBlank() ? m.getNamaJabatan() : "Security");
        lblPenempatan.setText(m.getNamaLokasi() != null && !m.getNamaLokasi().isBlank() ? m.getNamaLokasi() : "-");
        lblClient.setText(m.getNamaClient() != null ? m.getNamaClient() : "-");

        lblJenisDetail.setText(m.getJenisKontrak() != null ? m.getJenisKontrak() : "-");
        lblNomor.setText(m.getNomorKontrak() != null ? m.getNomorKontrak() : "-");
        lblMulai.setText(DateUtil.formatDate(m.getTanggalMulai()));
        lblSelesai.setText(m.getTanggalSelesai() != null ? DateUtil.formatDate(m.getTanggalSelesai()) : "Tetap (PKWTT)");
        lblDurasi.setText(m.getDurasiBulan() > 0 ? m.getDurasiBulan() + " Bulan" : "Tidak Terbatas");
        lblKeterangan.setText(m.getKeterangan() != null && !m.getKeterangan().isBlank() ? m.getKeterangan() : "Tidak ada catatan tambahan.");

        boolean hasFile = m.getFileKontrak() != null && !m.getFileKontrak().isBlank();
        if (hasFile) {
            File f = new File(m.getFileKontrak());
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
        if (current == null || current.getFileKontrak() == null) return;
        try {
            FileUploadUtil.openExternalFile(current.getFileKontrak());
        } catch (Exception e) {
            ConfirmDialog.error(lblNomor.getScene().getWindow(), "Gagal Membuka File", e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahKontrakController>navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/TambahKontrak.fxml",
                "Dokumen", "Kontrak", "Edit Kontrak", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblNomor.getScene().getWindow(), "Hapus Kontrak",
                "Yakin ingin menghapus kontrak " + current.getNomorKontrak() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteKontrak(current.getIdKontrak()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblNomor.getScene().getWindow(), "Gagal Menghapus", err.getMessage()));
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("kontrak",
                "/com/mycompany/simasec/views/dokumen/Kontrak.fxml",
                "Dokumen", "Kontrak", null);
    }
}
