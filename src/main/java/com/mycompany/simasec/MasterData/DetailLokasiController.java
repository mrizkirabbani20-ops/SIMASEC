package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.LokasiModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailLokasiController {

    @FXML private Button btnKembali, btnEdit;
    @FXML private StackPane icoLokasiBox, badgeHost;
    @FXML private Label lblNama, lblKode, lblTipe, lblPic, lblTelepon, lblTipeDetail, lblClient, lblWilayah, lblKodePos, lblAlamat;

    private final MasterDataRepository repo = new MasterDataRepository();
    private LokasiModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.LOKASI_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoLokasiBox.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 26, "#FFFFFF"));
    }

    public void isiDetail(LokasiModel m) {
        this.current = m;
        lblNama.setText(m.getNamaLokasi());
        lblKode.setText("Kode Lokasi: " + m.getKodeLokasi());
        lblTipe.setText(m.getTipeArea() != null ? m.getTipeArea() : "-");
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));

        lblPic.setText(m.getNamaPicSite() != null && !m.getNamaPicSite().isBlank() ? m.getNamaPicSite() : "-");
        lblTelepon.setText(m.getNoTeleponSite() != null && !m.getNoTeleponSite().isBlank() ? m.getNoTeleponSite() : "-");
        lblTipeDetail.setText(m.getTipeArea() != null ? m.getTipeArea() : "-");
        lblClient.setText(m.getNamaClient() != null ? m.getNamaClient() : "-");

        String kota = m.getKotaKabupaten() != null ? m.getKotaKabupaten() : "-";
        String prov = m.getProvinsi() != null ? m.getProvinsi() : "-";
        lblWilayah.setText(kota + ", " + prov);
        lblKodePos.setText(m.getKodePos() != null && !m.getKodePos().isBlank() ? m.getKodePos() : "-");
        lblAlamat.setText(m.getAlamatLengkap() != null && !m.getAlamatLengkap().isBlank() ? m.getAlamatLengkap() : "-");
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("lokasi",
                "/com/mycompany/simasec/views/masterdata/DataLokasi.fxml",
                "Master Data", "Data Lokasi", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahLokasiController>navigate("lokasi",
                "/com/mycompany/simasec/views/masterdata/TambahLokasi.fxml",
                "Master Data", "Data Lokasi", "Edit Lokasi", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblNama.getScene().getWindow(), "Hapus Lokasi",
                "Yakin ingin menghapus lokasi " + current.getNamaLokasi() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteLokasi(current.getKodeLokasi()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblNama.getScene().getWindow(),
                "Gagal Menghapus", "Lokasi tidak dapat dihapus karena masih digunakan."));
    }
}
