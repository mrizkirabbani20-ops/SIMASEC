package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.ShiftModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DetailShiftController {

    @FXML private Button btnKembali, btnEdit;
    @FXML private Label lblNama, lblKode, lblJam, lblLintas, lblKeterangan;
    @FXML private StackPane icoBox, badgeHost;

    private final MasterDataRepository repo = new MasterDataRepository();
    private ShiftModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.SHIFT_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoBox.getChildren().setAll(IconHelper.icon(IconHelper.SCHEDULE, 26, "#FFFFFF"));
    }

    public void isiDetail(ShiftModel m) {
        this.current = m;
        lblNama.setText(m.getNamaShift());
        lblKode.setText("Kode Shift: " + m.getKodeShift());
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));
        lblJam.setText(m.getJamKerjaFormatted());
        lblLintas.setText(m.isMelewatiHariBerikutnya() ? "Ya (Melewati Tengah Malam)" : "Tidak");
        lblKeterangan.setText(m.getKeterangan() != null && !m.getKeterangan().isBlank() ? m.getKeterangan() : "-");
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("shift",
                "/com/mycompany/simasec/views/masterdata/Shift.fxml",
                "Master Data", "Shift", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahShiftController>navigate("shift",
                "/com/mycompany/simasec/views/masterdata/TambahShift.fxml",
                "Master Data", "Shift", "Edit Shift", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblNama.getScene().getWindow(), "Hapus Shift",
                "Yakin ingin menghapus shift " + current.getNamaShift() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteShift(current.getKodeShift()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblNama.getScene().getWindow(),
                "Gagal Menghapus", "Shift tidak dapat dihapus karena masih digunakan."));
    }
}
