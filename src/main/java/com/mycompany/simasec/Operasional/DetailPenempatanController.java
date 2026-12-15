package com.mycompany.simasec.Operasional;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.PenempatanModel;
import com.mycompany.simasec.Repository.OperasionalRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.DateUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailPenempatanController {

    @FXML private Button btnKembali, btnAkhiri, btnEdit;
    @FXML private StackPane icoBox, badgeHost, icoPersonel, icoClientLokasi;
    @FXML private Label lblKodeHeader, lblSubHeader, lblDurasiHeader;
    @FXML private Label lblNamaSecurity, lblIdSecurity, lblJabatan, lblNik;
    @FXML private Label lblClient, lblLokasi, lblMulai, lblSelesai, lblStatusText, lblKeterangan;

    private final OperasionalRepository repo = new OperasionalRepository();
    private PenempatanModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnAkhiri.setGraphic(IconHelper.icon(IconHelper.EVENT_BUSY, 15, "#BA1A1A"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.PENEMPATAN_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoBox.getChildren().setAll(IconHelper.icon(IconHelper.ASSIGNMENT, 28, "#FFFFFF"));
        icoPersonel.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 16, "#325F9E"));
        icoClientLokasi.getChildren().setAll(IconHelper.icon(IconHelper.APARTMENT, 16, "#325F9E"));
    }

    public void isiDetail(PenempatanModel m) {
        this.current = m;
        lblKodeHeader.setText("Penempatan #" + m.getKodePenempatan());
        String jab = m.getNamaJabatan() != null ? m.getNamaJabatan() : "Security";
        lblSubHeader.setText(m.getNamaSecurity() + " (" + m.getNik() + ") • " + jab);
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));
        lblDurasiHeader.setText(DateUtil.formatDurationText(m.getTanggalMulai(), m.getTanggalSelesai()));

        lblNamaSecurity.setText(m.getNamaSecurity() != null ? m.getNamaSecurity() : "-");
        lblIdSecurity.setText(m.getNik() != null ? m.getNik() : "-");
        lblJabatan.setText(jab);
        lblNik.setText(m.getNik() != null ? m.getNik() : "-");

        lblClient.setText((m.getNamaClient() != null ? m.getNamaClient() : "-")
                + (m.getKodeClient() != null ? " (" + m.getKodeClient() + ")" : ""));
        lblLokasi.setText((m.getNamaLokasi() != null ? m.getNamaLokasi() : "-")
                + (m.getKodeLokasi() != null ? " (" + m.getKodeLokasi() + ")" : ""));

        lblMulai.setText(DateUtil.formatDate(m.getTanggalMulai()));
        lblSelesai.setText(m.getTanggalSelesai() != null ? DateUtil.formatDate(m.getTanggalSelesai()) : "— (Masih Berjalan)");

        boolean hampirBerakhir = "Hampir Berakhir".equalsIgnoreCase(m.getStatus());
        boolean aktif = "Aktif".equalsIgnoreCase(m.getStatus()) || hampirBerakhir;
        lblStatusText.setText(hampirBerakhir ? "Hampir Berakhir" : (aktif ? "Aktif Bertugas" : (m.getStatus() != null ? m.getStatus() : "-")));
        lblStatusText.setStyle(hampirBerakhir ? "-fx-text-fill: #B45309; -fx-font-weight: bold;"
                : (aktif ? "-fx-text-fill: #006C46; -fx-font-weight: bold;" : ""));
        lblKeterangan.setText(m.getKeterangan() != null && !m.getKeterangan().isBlank() ? m.getKeterangan() : "-");

        btnAkhiri.setVisible(aktif);
        btnAkhiri.setManaged(aktif);
    }

    @FXML
    private void handleAkhiriPenempatan() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblKodeHeader.getScene().getWindow(), "Akhiri Penempatan",
                "Akhiri penempatan " + current.getKodePenempatan() + " sekarang?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.akhiriPenempatan(current.getKodePenempatan()); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            ConfirmDialog.info(lblKodeHeader.getScene().getWindow(), "Berhasil", "Penempatan telah diakhiri.");
            handleKembali();
        }, err -> ConfirmDialog.error(lblKodeHeader.getScene().getWindow(), "Gagal", err.getMessage()));
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/Penempatan.fxml",
                "Operasional", "Penempatan", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahPenempatanController>navigate("penempatan",
                "/com/mycompany/simasec/views/operasional/TambahPenempatan.fxml",
                "Operasional", "Penempatan", "Edit Penempatan", c -> c.isiUntukEdit(current));
    }
}
