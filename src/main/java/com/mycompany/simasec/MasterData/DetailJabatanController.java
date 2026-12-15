package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.JabatanModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailJabatanController {

    @FXML private Button btnKembali, btnEdit;
    @FXML private Label lblNama, lblKode, lblLevel, lblJumlah, lblDeskripsi, lblKeterangan;
    @FXML private StackPane icoBox, badgeHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private JabatanModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.JABATAN_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoBox.getChildren().setAll(IconHelper.icon(IconHelper.WORK, 26, "#FFFFFF"));
    }

    public void isiDetail(JabatanModel m) {
        this.current = m;
        lblNama.setText(m.getNamaJabatan());
        lblKode.setText("Kode Jabatan: " + m.getKodeJabatan());
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));
        lblLevel.setText(m.getLevelJabatan() != null ? m.getLevelJabatan() : "-");
        lblJumlah.setText(m.getJumlahSecurity() + " Personel");
        lblDeskripsi.setText(m.getDeskripsiTugas() != null && !m.getDeskripsiTugas().isBlank() ? m.getDeskripsiTugas() : "-");
        lblKeterangan.setText(m.getKeterangan() != null && !m.getKeterangan().isBlank() ? m.getKeterangan() : "-");
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("jabatan",
                "/com/mycompany/simasec/views/masterdata/Jabatan.fxml",
                "Master Data", "Jabatan", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahJabatanController>navigate("jabatan",
                "/com/mycompany/simasec/views/masterdata/TambahJabatan.fxml",
                "Master Data", "Jabatan", "Edit Jabatan", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblNama.getScene().getWindow(), "Hapus Jabatan",
                "Yakin ingin menghapus jabatan " + current.getNamaJabatan() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteJabatan(current.getKodeJabatan()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblNama.getScene().getWindow(),
                "Gagal Menghapus", "Jabatan tidak dapat dihapus karena masih digunakan."));
    }
}
