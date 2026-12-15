package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.JabatanModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import com.mycompany.simasec.Utils.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class TambahJabatanController {

    @FXML private Label lblTitle;
    @FXML private TextField txtKode, txtNama;
    @FXML private ComboBox<String> cbLevel, cbStatus;
    @FXML private TextArea txtDeskripsi, txtKeterangan;
    @FXML private Button btnSimpan, btnKembali;

    private final MasterDataRepository repo = new MasterDataRepository();
    private boolean isEdit = false;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#111C2D"));
        btnSimpan.setGraphic(IconHelper.icon(IconHelper.VERIFIED, 15, "#FFFFFF"));
        cbLevel.setItems(FXCollections.observableArrayList("Pelaksana", "Supervisor", "Komandan Regu", "Koordinator", "Manajer"));
        cbLevel.getSelectionModel().selectFirst();
        cbStatus.setItems(FXCollections.observableArrayList("Aktif", "Non-Aktif"));
        cbStatus.getSelectionModel().selectFirst();
        txtKode.setDisable(true);
        AsyncUtil.runAsync(repo::generateNextKodeJabatan, kode -> {
            if (!isEdit && kode != null) txtKode.setText(kode);
        }, err -> {
        });
    }

    public void isiUntukEdit(JabatanModel m) {
        this.isEdit = true;
        lblTitle.setText("Edit Jabatan");
        btnSimpan.setText("Simpan Perubahan");
        txtKode.setText(m.getKodeJabatan());
        txtKode.setDisable(true);
        txtNama.setText(m.getNamaJabatan());
        if (m.getLevelJabatan() != null && !m.getLevelJabatan().isBlank()) {
            if (!cbLevel.getItems().contains(m.getLevelJabatan())) {
                cbLevel.getItems().add(m.getLevelJabatan());
            }
            cbLevel.setValue(m.getLevelJabatan());
        }
        if (m.getStatus() != null) cbStatus.setValue(m.getStatus());
        txtDeskripsi.setText(m.getDeskripsiTugas());
        txtKeterangan.setText(m.getKeterangan());
    }

    @FXML
    private void handleSimpan() {
        if (ValidationUtil.isBlank(txtKode.getText()) || ValidationUtil.isBlank(txtNama.getText())) {
            ConfirmDialog.warning(txtKode.getScene().getWindow(), "Validasi Input", "Kode dan Nama Jabatan wajib diisi.");
            return;
        }
        JabatanModel m = new JabatanModel();
        m.setKodeJabatan(ValidationUtil.safeTrim(txtKode.getText()));
        m.setNamaJabatan(ValidationUtil.safeTrim(txtNama.getText()));
        m.setLevelJabatan(cbLevel.getValue());
        m.setStatus(cbStatus.getValue());
        m.setDeskripsiTugas(ValidationUtil.safeTrim(txtDeskripsi.getText()));
        m.setKeterangan(ValidationUtil.safeTrim(txtKeterangan.getText()));

        btnSimpan.setDisable(true);
        AsyncUtil.runBg(() -> {
            try { repo.saveJabatan(m, isEdit); } catch (Exception e) { throw new RuntimeException(e); }
        }, () -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.info(txtKode.getScene().getWindow(), "Berhasil", "Data jabatan berhasil disimpan.");
            handleBatal();
        }, err -> {
            btnSimpan.setDisable(false);
            ConfirmDialog.error(txtKode.getScene().getWindow(), "Gagal Menyimpan", err.getMessage());
        });
    }

    @FXML
    private void handleBatal() {
        NavigationManager.getInstance().navigate("jabatan",
                "/com/mycompany/simasec/views/masterdata/Jabatan.fxml",
                "Master Data", "Jabatan", null);
    }
}
